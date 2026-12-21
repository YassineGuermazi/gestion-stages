#!/usr/bin/env node
'use strict';

const fs = require('fs');
const os = require('os');
const path = require('path');
const { spawnSync } = require('child_process');

const SCRIPT_DIR = __dirname;
const AGENTS_DIR = path.resolve(SCRIPT_DIR, '..');
const REPO_ROOT = path.resolve(AGENTS_DIR, '..');
const TEAM_FILE = path.join(AGENTS_DIR, 'team.json');

function loadTeam() {
  return JSON.parse(fs.readFileSync(TEAM_FILE, 'utf8'));
}

function runCmd(cmd, args, opts = {}) {
  try {
    const res = spawnSync(cmd, args, {
      cwd: opts.cwd || REPO_ROOT,
      encoding: 'utf8',
      stdio: ['ignore', 'pipe', 'pipe'],
      timeout: opts.timeout || 3000,
      windowsHide: true,
      shell: Boolean(opts.shell),
    });
    const ok = !res.error && res.status === 0;
    return {
      ok,
      stdout: (res.stdout ? String(res.stdout) : '').trim(),
      stderr: (res.stderr ? String(res.stderr) : '').trim(),
    };
  } catch (err) {
    return {
      ok: false,
      stdout: '',
      stderr: String(err && err.message ? err.message : err),
    };
  }
}

function gitConfig(key, localOnly = false) {
  const args = localOnly ? ['config', '--local', '--get', key] : ['config', '--get', key];
  const res = runCmd('git', args);
  return res.ok ? res.stdout : '';
}

function readGhHostsUser() {
  const candidates = [];
  if (process.env.GH_CONFIG_DIR) {
    candidates.push(path.join(process.env.GH_CONFIG_DIR, 'hosts.yml'));
  }
  if (process.env.APPDATA) {
    candidates.push(path.join(process.env.APPDATA, 'GitHub CLI', 'hosts.yml'));
  }
  if (process.env.XDG_CONFIG_HOME) {
    candidates.push(path.join(process.env.XDG_CONFIG_HOME, 'gh', 'hosts.yml'));
  }
  candidates.push(path.join(os.homedir(), '.config', 'gh', 'hosts.yml'));

  for (const filePath of candidates) {
    try {
      if (!filePath || !fs.existsSync(filePath)) continue;
      const content = fs.readFileSync(filePath, 'utf8');
      const lines = content.split(/\r?\n/);
      let inGithubBlock = false;
      let githubIndent = -1;
      for (const line of lines) {
        if (/^github\.com\s*:/.test(line)) {
          inGithubBlock = true;
          githubIndent = -1;
          continue;
        }
        if (inGithubBlock) {
          if (/^\S/.test(line) && !/^\s*#/.test(line)) {
            inGithubBlock = false;
            continue;
          }
          const m = line.match(/^(\s+)user:\s*["']?([^"'\s#]+)["']?/);
          if (m) {
            const indent = m[1].length;
            if (githubIndent === -1 || indent <= githubIndent) {
              return { user: m[2], sourceFile: filePath };
            }
          }
          const keyMatch = line.match(/^(\s+)\S+:/);
          if (keyMatch && githubIndent === -1) {
            githubIndent = keyMatch[1].length;
          }
        }
      }
    } catch (_) {
      // Ignore permission errors (e.g., restricted sandbox) and fall through.
    }
  }
  return { user: '', sourceFile: '' };
}

function readGhCliUserOnline() {
  const res = runCmd('gh', ['api', 'user', '--jq', '.login'], { timeout: 2500 });
  if (res.ok && res.stdout && /^[A-Za-z0-9-]+$/.test(res.stdout)) {
    return res.stdout;
  }
  return '';
}

function extractRemoteAuthUser(remoteUrl) {
  if (!remoteUrl) return '';
  // Match ONLY an explicit username before '@' in HTTPS URLs (e.g. https://mahdizouari@github.com/...)
  // Never match the repository owner path (github.com/YassineGuermazi/gestion-stages).
  const m = remoteUrl.match(/^https?:\/\/([^:@/\s]+)(?::[^@/\s]*)?@github\.com\//i);
  if (m && m[1] && m[1].toLowerCase() !== 'git' && m[1].toLowerCase() !== 'x-access-token') {
    return m[1];
  }
  return '';
}

function normalize(str) {
  return String(str || '').trim().toLowerCase();
}

function compact(str) {
  return normalize(str).replace(/[^a-z0-9]/g, '');
}

function matchMember(rawValue, members, kind = 'generic') {
  const val = normalize(rawValue);
  if (!val) return null;
  const valCompact = compact(val);

  // Special case: GitHub noreply email -> extract exact handle
  if (kind === 'email') {
    const noreply = val.match(/^(?:\d+\+)?([a-z0-9-]+)@users\.noreply\.github\.com$/i);
    if (noreply) {
      const handle = noreply[1].toLowerCase();
      const hit = members.find((m) => normalize(m.github) === handle);
      if (hit) return { member: hit, matchType: 'github_noreply_email' };
    }
    const exactEmail = members.find((m) => (m.emails || []).some((e) => normalize(e) === val));
    if (exactEmail) return { member: exactEmail, matchType: 'exact_email' };
  }

  // Pass 1: exact id, exact GitHub handle, or exact alias
  for (const m of members) {
    if (val === normalize(m.id) || val === normalize(m.github) || valCompact === compact(m.github)) {
      return { member: m, matchType: 'exact_github_or_id' };
    }
    if ((m.aliases || []).some((a) => normalize(a) === val || compact(a) === valCompact)) {
      return { member: m, matchType: 'exact_alias' };
    }
  }

  // Pass 2: unique token/substring match (email local part or display name)
  const target = kind === 'email' ? val.split('@')[0] : val;
  const targetCompact = compact(target);
  if (!targetCompact || targetCompact.length < 4) return null;

  const hits = [];
  for (const m of members) {
    const tokens = [m.github, ...(m.aliases || [])]
      .map((t) => compact(t))
      .filter((t) => t.length >= 4);
    if (tokens.some((t) => targetCompact.includes(t))) {
      hits.push(m);
    }
  }
  if (hits.length === 1) {
    return { member: hits[0], matchType: 'fuzzy_unique' };
  }
  return null;
}

function detectIdentity(team, options = {}) {
  const members = team.members;
  const envOverride = options.overrideMember || process.env.GESTION_STAGES_MEMBER || '';
  const localOverride = gitConfig('gestion-stages.member', true);
  const ghHosts = readGhHostsUser();
  const envGithubUser = process.env.GITHUB_USER || process.env.GITHUB_ACTOR || '';
  const gitGithubUser = gitConfig('github.user');
  const gitEmail = gitConfig('user.email');
  const gitName = gitConfig('user.name');
  const remoteOrigin = gitConfig('remote.origin.url');
  const remoteAuthUser = extractRemoteAuthUser(remoteOrigin);
  const branchRes = runCmd('git', ['rev-parse', '--abbrev-ref', 'HEAD']);
  const currentBranch = branchRes.ok ? branchRes.stdout : '';

  const signalDefs = [
    { source: 'cli_override', value: options.overrideMember || '', kind: 'generic', priority: 0 },
    { source: 'env_override', value: process.env.GESTION_STAGES_MEMBER || '', kind: 'generic', priority: 1 },
    { source: 'git_local_override', value: localOverride, kind: 'generic', priority: 2 },
    { source: 'github_cli_hosts', value: ghHosts.user, kind: 'github', priority: 3 },
    { source: 'env_github_actor', value: envGithubUser, kind: 'github', priority: 4 },
    { source: 'git_github_user', value: gitGithubUser, kind: 'github', priority: 5 },
    { source: 'git_user_email', value: gitEmail, kind: 'email', priority: 6 },
    { source: 'git_user_name', value: gitName, kind: 'name', priority: 7 },
    { source: 'git_remote_auth_user', value: remoteAuthUser, kind: 'github', priority: 8 },
  ];

  const matches = [];
  for (const sig of signalDefs) {
    if (!sig.value) continue;
    const hit = matchMember(sig.value, members, sig.kind);
    if (hit) {
      matches.push({
        source: sig.source,
        value: sig.value,
        memberId: hit.member.id,
        matchType: hit.matchType,
        priority: sig.priority,
      });
    }
  }

  // Optional online gh fallback only if nothing matched locally and allowed
  let ghOnlineUser = '';
  if (matches.length === 0 && (options.online || process.env.GH_TOKEN || process.env.GITHUB_TOKEN)) {
    ghOnlineUser = readGhCliUserOnline();
    if (ghOnlineUser) {
      const hit = matchMember(ghOnlineUser, members, 'github');
      if (hit) {
        matches.push({
          source: 'github_cli_api',
          value: ghOnlineUser,
          memberId: hit.member.id,
          matchType: hit.matchType,
          priority: 3,
        });
      }
    }
  }

  matches.sort((a, b) => a.priority - b.priority);
  const primary = matches.length > 0 ? matches[0] : null;
  const member = primary ? members.find((m) => m.id === primary.memberId) : null;

  const warnings = [];
  if (!gitName) {
    warnings.push('git config user.name is not set. Run: git config user.name "<YourGitHubHandle>"');
  }
  if (!gitEmail) {
    warnings.push('git config user.email is not set. Run: git config user.email "<your-github-email>"');
  }

  // Detect conflicts between different signals (e.g., gh logged in as Mahdi while git config is Yassine)
  const uniqueMatchedIds = [...new Set(matches.map((m) => m.memberId))];
  if (uniqueMatchedIds.length > 1) {
    const details = matches.map((m) => `${m.source}=${m.value} -> ${m.memberId}`).join(', ');
    warnings.push(
      `Identity mismatch detected across Git/GitHub signals (${details}). Align git user.name/user.email with your active GitHub account so commits are attributed correctly.`
    );
  }

  if (currentBranch && (team.project.branches.protected || []).includes(currentBranch)) {
    warnings.push(
      `Currently on protected branch '${currentBranch}'. Never commit feature work directly here; create a task branch (e.g. setup/..., feature/s<n>-..., fix/s<n>-..., docs/s<n>-...) from 'develop'.`
    );
  }

  return {
    detected: Boolean(member),
    member: member
      ? {
          id: member.id,
          name: member.name,
          firstName: member.firstName,
          github: member.github,
          githubUrl: member.githubUrl,
          role: member.role,
          roleShort: member.roleShort,
          githubLabel: member.githubLabel,
          primarySprints: member.primarySprints,
          profileFile: member.profileFile,
          ownedPaths: member.ownedPaths,
          forbiddenPaths: member.forbiddenPaths,
          issuesCount: member.issues.length,
          issues: member.issues,
        }
      : null,
    detection: {
      source: primary ? primary.source : null,
      matchedValue: primary ? primary.value : null,
      matchType: primary ? primary.matchType : null,
      allMatches: matches,
    },
    environment: {
      repoRoot: REPO_ROOT,
      currentBranch,
      remoteOrigin,
      gitUserName: gitName || null,
      gitUserEmail: gitEmail || null,
      gitGithubUser: gitGithubUser || null,
      ghHostsUser: ghHosts.user || null,
      ghOnlineUser: ghOnlineUser || null,
      localOverride: localOverride || null,
      envOverride: envOverride || null,
    },
    warnings,
  };
}

function findEmptyFiles(dirPath, results = []) {
  if (!fs.existsSync(dirPath)) return results;
  for (const entry of fs.readdirSync(dirPath, { withFileTypes: true })) {
    const full = path.join(dirPath, entry.name);
    if (entry.isDirectory()) {
      if (entry.name === 'target' || entry.name === 'node_modules' || entry.name === '.git') continue;
      findEmptyFiles(full, results);
    } else if (entry.isFile()) {
      const stat = fs.statSync(full);
      if (stat.size === 0) {
        results.push(path.relative(REPO_ROOT, full).replace(/\\/g, '/'));
      }
    }
  }
  return results;
}

function runPreflightCheck(team, result) {
  const checks = [];
  const add = (status, area, message) => checks.push({ status, area, message });

  if (result.detected) {
    add(
      'PASS',
      'Identity',
      `${result.member.name} (@${result.member.github}) detected via ${result.detection.source}`
    );
  } else {
    add(
      'FAIL',
      'Identity',
      'Could not auto-detect team member from Git/GitHub. Run: node .agents/scripts/detect-member.js --set <yassine|mahdi|youssef>'
    );
  }

  if (result.environment.gitUserName && result.environment.gitUserEmail) {
    add(
      'PASS',
      'Git Config',
      `user.name="${result.environment.gitUserName}", user.email="${result.environment.gitUserEmail}"`
    );
  } else {
    add('FAIL', 'Git Config', 'git user.name or user.email is missing');
  }

  const branch = result.environment.currentBranch;
  if (!branch) {
    add('FAIL', 'Git Branch', 'Unable to determine current Git branch');
  } else if ((team.project.branches.protected || []).includes(branch)) {
    add('WARN', 'Git Branch', `On protected branch '${branch}' (create a task branch before coding)`);
  } else {
    add('PASS', 'Git Branch', `On working branch '${branch}'`);
  }

  // Required tools check
  const requiredTools = result.detected
    ? team.members.find((m) => m.id === result.member.id).requiredTools
    : ['git', 'java', 'mvn'];

  for (const tool of requiredTools) {
    const versionArg = tool === 'java' ? '-version' : tool === 'mvn' ? '-version' : '--version';
    const isWinCmd = process.platform === 'win32' && (tool === 'mvn' || tool === 'npm' || tool === 'ng');
    const res = isWinCmd
      ? runCmd('cmd.exe', ['/d', '/s', '/c', `${tool}.cmd ${versionArg}`], { timeout: 5000 })
      : runCmd(tool, [versionArg], { timeout: 5000 });
    const combined = `${res.stdout}\n${res.stderr}`.trim();
    if (res.ok || (tool === 'java' && /version/i.test(combined))) {
      const firstLine = combined.split(/\r?\n/).find((l) => l.trim() && !/access is denied|warning:/i.test(l)) || 'installed';
      if (tool === 'java' && !/"21\./.test(combined) && !/21\.\d/.test(combined)) {
        add('WARN', `Tool: ${tool}`, `Found (${firstLine.trim()}), expected Java 21 LTS`);
      } else {
        add('PASS', `Tool: ${tool}`, firstLine.trim());
      }
    } else {
      add('FAIL', `Tool: ${tool}`, `${tool} not found on PATH`);
    }
  }

  // Check CODEOWNERS security/jwt ordering
  const codeownersPath = path.join(REPO_ROOT, '.github', 'CODEOWNERS');
  if (fs.existsSync(codeownersPath)) {
    const content = fs.readFileSync(codeownersPath, 'utf8');
    const secIdx = content.indexOf('security/ ');
    const jwtIdx = content.indexOf('security/jwt/');
    if (secIdx !== -1 && jwtIdx !== -1 && jwtIdx < secIdx) {
      add('FAIL', 'CODEOWNERS', 'security/ appears after security/jwt/ and overrides @yousseftrabelsii');
    } else {
      add('PASS', 'CODEOWNERS', 'Ownership rules present and security/jwt/ precedence is valid');
    }
  } else {
    add('WARN', 'CODEOWNERS', '.github/CODEOWNERS not found');
  }

  // Check for 0-byte files in backend/
  const emptyBackendFiles = findEmptyFiles(path.join(REPO_ROOT, 'backend'));
  if (emptyBackendFiles.length > 0) {
    add(
      'WARN',
      'Backend Files',
      `${emptyBackendFiles.length} empty (0-byte) file(s) found under backend/ (e.g. ${emptyBackendFiles.slice(0, 3).join(', ')}). Complete Issue #1 on setup/s1-init-project or clean them up.`
    );
  } else {
    add('PASS', 'Backend Files', 'No 0-byte placeholder files under backend/');
  }

  // Check member profile exists
  if (result.detected) {
    const profileAbs = path.join(REPO_ROOT, result.member.profileFile);
    if (fs.existsSync(profileAbs)) {
      add('PASS', 'Agent Profile', `${result.member.profileFile} exists`);
    } else {
      add('FAIL', 'Agent Profile', `${result.member.profileFile} is missing`);
    }
  }

  return checks;
}

function buildHookMessage(result) {
  if (result.detected) {
    const m = result.member;
    const firstIssues = m.issues
      .slice(0, 4)
      .map((i) => `#${i.id} (${i.branch})`)
      .join(', ');
    const warnText =
      result.warnings.length > 0
        ? `\nWarnings:\n- ${result.warnings.join('\n- ')}`
        : '';
    return [
      `[Team Identity Auto-Detected]`,
      `Active developer: ${m.name} (@${m.github}) — Role: ${m.role}`,
      `Detected via: ${result.detection.source} (${result.detection.matchedValue})`,
      `Current Git branch: ${result.environment.currentBranch || 'unknown'}`,
      `GitHub label: ${m.githubLabel} | Primary sprints: Sprint ${m.primarySprints.join(' & Sprint ')} | Assigned issues: ${m.issuesCount}`,
      `First issues: ${firstIssues}`,
      `Mandatory instructions:`,
      `1. Read ${m.profileFile} before planning or editing code to respect ${m.firstName}'s exact packages, issue list, and DoD.`,
      `2. Stay strictly inside ${m.firstName}'s owned paths; never modify another teammate's packages without explicit user confirmation.`,
      `3. Follow Gitflow: never commit directly to 'main' or 'develop'; always work on the issue's dedicated branch and use Conventional Commits.`,
      warnText,
    ]
      .filter(Boolean)
      .join('\n');
  }

  return [
    `[Team Identity Not Auto-Detected]`,
    `Could not match the local Git/GitHub configuration to Yassine (@YassineGuermazi), Mahdi (@mahdizouari), or Youssef (@yousseftrabelsii).`,
    `Observed values: git user.name=${result.environment.gitUserName || '<unset>'}, git user.email=${result.environment.gitUserEmail || '<unset>'}, gh user=${result.environment.ghHostsUser || '<unavailable>'}.`,
    `Before editing code, ask the user which team member they are (Yassine, Mahdi, or Youssef) and suggest running:`,
    `  node .agents/scripts/detect-member.js --set <yassine|mahdi|youssef>`,
    `or configuring git user.name to their GitHub handle.`,
  ].join('\n');
}

function handleSetCommand(team, targetRaw) {
  const target = normalize(targetRaw);
  if (target === 'clear' || target === 'unset' || target === 'reset') {
    runCmd('git', ['config', '--local', '--unset', 'gestion-stages.member']);
    console.log('Cleared local member override (git config --local gestion-stages.member).');
    return 0;
  }
  const hit = matchMember(targetRaw, team.members, 'generic');
  if (!hit) {
    console.error(
      `Unknown member '${targetRaw}'. Valid choices: ${team.members.map((m) => `${m.id} (@${m.github})`).join(', ')}`
    );
    return 1;
  }
  const res = runCmd('git', ['config', '--local', 'gestion-stages.member', hit.member.id]);
  if (!res.ok) {
    console.error(`Failed to set local git config: ${res.stderr}`);
    return 1;
  }
  console.log(`Local team member pinned to: ${hit.member.name} (@${hit.member.github})`);
  const currentGitName = gitConfig('user.name');
  const currentGitEmail = gitConfig('user.email');
  if (!currentGitName || !currentGitEmail) {
    console.log('');
    console.log('Tip — also make sure your Git commit identity is configured:');
    console.log(`  git config user.name "${hit.member.github}"`);
    console.log('  git config user.email "<your-github-email>"');
  }
  return 0;
}

function printHumanSummary(result, checks) {
  console.log('=== gestion-stages — Team Member Detection ===');
  if (result.detected) {
    const m = result.member;
    console.log(`Developer  : ${m.name} (@${m.github})`);
    console.log(`Role       : ${m.role}`);
    console.log(`Label      : ${m.githubLabel}`);
    console.log(`Detected by: ${result.detection.source} ("${result.detection.matchedValue}")`);
    console.log(`Branch     : ${result.environment.currentBranch || 'unknown'}`);
    console.log(`Profile    : ${m.profileFile}`);
    console.log(`Issues     : ${m.issuesCount} assigned (Primary: Sprint ${m.primarySprints.join(', Sprint ')})`);
    console.log('');
    console.log('Next issues in order:');
    for (const issue of m.issues.slice(0, 5)) {
      const deps = issue.deps.length > 0 ? ` [deps: ${issue.deps.map((d) => '#' + d).join(', ')}]` : ' [ready]';
      console.log(`  - #${issue.id} (S${issue.sprint}) ${issue.branch}${deps}`);
      console.log(`    ${issue.title}`);
    }
  } else {
    console.log('Developer  : UNKNOWN (not matched from Git/GitHub)');
    console.log(`git name   : ${result.environment.gitUserName || '<unset>'}`);
    console.log(`git email  : ${result.environment.gitUserEmail || '<unset>'}`);
    console.log(`gh user    : ${result.environment.ghHostsUser || '<unavailable>'}`);
    console.log('');
    console.log('Configure your identity with one of:');
    console.log('  1. gh auth login');
    console.log('  2. git config user.name "YassineGuermazi" | "mahdizouari" | "yousseftrabelsii"');
    console.log('  3. node .agents/scripts/detect-member.js --set <yassine|mahdi|youssef>');
  }

  if (result.warnings.length > 0) {
    console.log('');
    console.log('Warnings:');
    for (const w of result.warnings) {
      console.log(`  [!] ${w}`);
    }
  }

  if (checks) {
    console.log('');
    console.log('=== Preflight Check ===');
    for (const c of checks) {
      console.log(`  [${c.status}] ${c.area}: ${c.message}`);
    }
  }
}

function main() {
  const args = process.argv.slice(2);
  const team = loadTeam();

  const setIdx = args.indexOf('--set');
  if (setIdx !== -1) {
    const val = args[setIdx + 1] || '';
    process.exit(handleSetCommand(team, val));
  }

  const memberIdx = args.indexOf('--member');
  const overrideMember = memberIdx !== -1 ? args[memberIdx + 1] || '' : '';
  const isHook = args.includes('--hook');
  const isJson = args.includes('--json');
  const isCheck = args.includes('--check');
  const isOnline = args.includes('--online');

  const result = detectIdentity(team, { overrideMember, online: isOnline });

  if (isHook) {
    const payload = {
      injectSteps: [
        {
          systemMessage: {
            systemMessage: buildHookMessage(result),
          },
        },
      ],
    };
    process.stdout.write(JSON.stringify(payload) + '\n');
    process.exit(0);
  }

  const checks = isCheck ? runPreflightCheck(team, result) : null;

  if (isJson) {
    const out = checks ? { ...result, checks } : result;
    process.stdout.write(JSON.stringify(out, null, 2) + '\n');
    process.exit(0);
  }

  printHumanSummary(result, checks);
  if (checks && checks.some((c) => c.status === 'FAIL')) {
    process.exit(1);
  }
}

main();
