<#
.SYNOPSIS
    Detects which team member (Yassine, Mahdi, or Youssef) is using this clone
    based on GitHub CLI and Git configuration, and optionally runs preflight checks.

.EXAMPLE
    .\.agents\scripts\detect-member.ps1
    .\.agents\scripts\detect-member.ps1 -Check
    .\.agents\scripts\detect-member.ps1 -Json
    .\.agents\scripts\detect-member.ps1 -Set mahdi
#>

param(
    [switch]$Json,
    [switch]$Hook,
    [switch]$Check,
    [string]$Set = "",
    [string]$Member = ""
)

$ErrorActionPreference = "SilentlyContinue"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$AgentsDir = Split-Path -Parent $ScriptDir
$RepoRoot  = Split-Path -Parent $AgentsDir
$TeamFile  = Join-Path $AgentsDir "team.json"

$Team = Get-Content -Path $TeamFile -Raw -Encoding UTF8 | ConvertFrom-Json

function Invoke-GitValue {
    param([string[]]$GitArgs)
    try {
        $out = & git -C $RepoRoot @GitArgs 2>$null
        if ($LASTEXITCODE -eq 0 -and $null -ne $out) {
            return ($out -join "`n").Trim()
        }
    } catch {}
    return ""
}

function Normalize-Text([string]$Text) {
    if ([string]::IsNullOrWhiteSpace($Text)) { return "" }
    return $Text.Trim().ToLowerInvariant()
}

function Compact-Text([string]$Text) {
    return ((Normalize-Text $Text) -replace '[^a-z0-9]', '')
}

function Get-GhHostsUser {
    $candidates = @()
    if ($env:GH_CONFIG_DIR) { $candidates += (Join-Path $env:GH_CONFIG_DIR "hosts.yml") }
    if ($env:APPDATA)       { $candidates += (Join-Path $env:APPDATA "GitHub CLI\hosts.yml") }
    if ($env:USERPROFILE)   { $candidates += (Join-Path $env:USERPROFILE ".config\gh\hosts.yml") }

    foreach ($file in $candidates) {
        try {
            if (-not (Test-Path -LiteralPath $file)) { continue }
            $lines = Get-Content -LiteralPath $file -Encoding UTF8
            $inGh = $false
            $firstIndent = -1
            foreach ($line in $lines) {
                if ($line -match '^github\.com\s*:') {
                    $inGh = $true
                    $firstIndent = -1
                    continue
                }
                if ($inGh) {
                    if ($line -match '^\S' -and $line -notmatch '^\s*#') {
                        $inGh = $false
                        continue
                    }
                    if ($line -match '^(\s+)user:\s*["'']?([^"''\s#]+)["'']?') {
                        $indent = $Matches[1].Length
                        if ($firstIndent -eq -1 -or $indent -le $firstIndent) {
                            return $Matches[2]
                        }
                    }
                    if ($firstIndent -eq -1 -and $line -match '^(\s+)\S+:') {
                        $firstIndent = $Matches[1].Length
                    }
                }
            }
        } catch {}
    }
    return ""
}

function Match-Member {
    param([string]$RawValue, [string]$Kind = "generic")
    $val = Normalize-Text $RawValue
    if (-not $val) { return $null }
    $valCompact = Compact-Text $val

    if ($Kind -eq "email") {
        if ($val -match '^(?:\d+\+)?([a-z0-9-]+)@users\.noreply\.github\.com$') {
            $handle = $Matches[1].ToLowerInvariant()
            foreach ($m in $Team.members) {
                if ((Normalize-Text $m.github) -eq $handle) {
                    return @{ member = $m; matchType = "github_noreply_email" }
                }
            }
        }
        foreach ($m in $Team.members) {
            foreach ($e in $m.emails) {
                if ((Normalize-Text $e) -eq $val) {
                    return @{ member = $m; matchType = "exact_email" }
                }
            }
        }
    }

    foreach ($m in $Team.members) {
        if ($val -eq (Normalize-Text $m.id) -or $val -eq (Normalize-Text $m.github) -or $valCompact -eq (Compact-Text $m.github)) {
            return @{ member = $m; matchType = "exact_github_or_id" }
        }
        foreach ($a in $m.aliases) {
            if ($val -eq (Normalize-Text $a) -or $valCompact -eq (Compact-Text $a)) {
                return @{ member = $m; matchType = "exact_alias" }
            }
        }
    }

    $target = if ($Kind -eq "email") { ($val -split '@')[0] } else { $val }
    $targetCompact = Compact-Text $target
    if ($targetCompact.Length -lt 4) { return $null }

    $hits = @()
    foreach ($m in $Team.members) {
        $tokens = @($m.github) + @($m.aliases)
        $matched = $false
        foreach ($t in $tokens) {
            $tc = Compact-Text $t
            if ($tc.Length -ge 4 -and $targetCompact.Contains($tc)) {
                $matched = $true
                break
            }
        }
        if ($matched) { $hits += $m }
    }
    if ($hits.Count -eq 1) {
        return @{ member = $hits[0]; matchType = "fuzzy_unique" }
    }
    return $null
}

if (-not [string]::IsNullOrWhiteSpace($Set)) {
    $norm = Normalize-Text $Set
    if ($norm -in @("clear", "unset", "reset")) {
        & git -C $RepoRoot config --local --unset gestion-stages.member 2>$null
        Write-Output "Cleared local member override (git config --local gestion-stages.member)."
        exit 0
    }
    $hit = Match-Member -RawValue $Set
    if ($null -eq $hit) {
        Write-Error "Unknown member '$Set'. Valid values: yassine, mahdi, youssef."
        exit 1
    }
    & git -C $RepoRoot config --local gestion-stages.member $hit.member.id
    Write-Output "Local team member pinned to: $($hit.member.name) (@$($hit.member.github))"
    exit 0
}

$localOverride = Invoke-GitValue @("config", "--local", "--get", "gestion-stages.member")
$ghHostsUser   = Get-GhHostsUser
$envGhActor    = if ($env:GITHUB_USER) { $env:GITHUB_USER } elseif ($env:GITHUB_ACTOR) { $env:GITHUB_ACTOR } else { "" }
$gitGhUser     = Invoke-GitValue @("config", "--get", "github.user")
$gitEmail      = Invoke-GitValue @("config", "--get", "user.email")
$gitName       = Invoke-GitValue @("config", "--get", "user.name")
$remoteOrigin  = Invoke-GitValue @("config", "--get", "remote.origin.url")
$currentBranch = Invoke-GitValue @("rev-parse", "--abbrev-ref", "HEAD")

$remoteAuthUser = ""
if ($remoteOrigin -match '^https?://([^:@/\s]+)(?::[^@/\s]*)?@github\.com/') {
    $u = $Matches[1]
    if ($u.ToLowerInvariant() -notin @("git", "x-access-token")) { $remoteAuthUser = $u }
}

$signals = @(
    @{ source = "cli_override";         value = $Member;                       kind = "generic" },
    @{ source = "env_override";         value = $env:GESTION_STAGES_MEMBER;    kind = "generic" },
    @{ source = "git_local_override";   value = $localOverride;                kind = "generic" },
    @{ source = "github_cli_hosts";     value = $ghHostsUser;                  kind = "github"  },
    @{ source = "env_github_actor";     value = $envGhActor;                   kind = "github"  },
    @{ source = "git_github_user";      value = $gitGhUser;                    kind = "github"  },
    @{ source = "git_user_email";       value = $gitEmail;                     kind = "email"   },
    @{ source = "git_user_name";        value = $gitName;                      kind = "name"    },
    @{ source = "git_remote_auth_user"; value = $remoteAuthUser;               kind = "github"  }
)

$matches = @()
foreach ($sig in $signals) {
    if ([string]::IsNullOrWhiteSpace($sig.value)) { continue }
    $hit = Match-Member -RawValue $sig.value -Kind $sig.kind
    if ($null -ne $hit) {
        $matches += [ordered]@{
            source    = $sig.source
            value     = $sig.value
            memberId  = $hit.member.id
            matchType = $hit.matchType
        }
    }
}

$primary = if ($matches.Count -gt 0) { $matches[0] } else { $null }
$detectedMember = if ($null -ne $primary) { $Team.members | Where-Object { $_.id -eq $primary.memberId } | Select-Object -First 1 } else { $null }

$warnings = @()
if (-not $gitName)  { $warnings += 'git config user.name is not set.' }
if (-not $gitEmail) { $warnings += 'git config user.email is not set.' }
$uniqueIds = @($matches | ForEach-Object { $_.memberId } | Select-Object -Unique)
if ($uniqueIds.Count -gt 1) {
    $warnings += "Identity mismatch across Git/GitHub signals ($($uniqueIds -join ', '))."
}
if ($currentBranch -in $Team.project.branches.protected) {
    $warnings += "Currently on protected branch '$currentBranch'. Create a task branch from 'develop' before coding."
}

if ($Hook) {
    if ($null -ne $detectedMember) {
        $firstIssues = ($detectedMember.issues | Select-Object -First 4 | ForEach-Object { "#$($_.id) ($($_.branch))" }) -join ", "
        $msgLines = @(
            "[Team Identity Auto-Detected]",
            "Active developer: $($detectedMember.name) (@$($detectedMember.github)) — Role: $($detectedMember.role)",
            "Detected via: $($primary.source) ($($primary.value))",
            "Current Git branch: $currentBranch",
            "GitHub label: $($detectedMember.githubLabel) | Assigned issues: $($detectedMember.issues.Count)",
            "First issues: $firstIssues",
            "Mandatory instructions:",
            "1. Read $($detectedMember.profileFile) before planning or editing code.",
            "2. Stay strictly inside $($detectedMember.firstName)'s owned paths.",
            "3. Never commit directly to 'main' or 'develop'; always work on the issue's dedicated branch."
        )
        if ($warnings.Count -gt 0) {
            $msgLines += "Warnings: $($warnings -join ' | ')"
        }
        $msg = $msgLines -join "`n"
    } else {
        $msg = "[Team Identity Not Auto-Detected]`nCould not match local Git/GitHub config to Yassine (@YassineGuermazi), Mahdi (@mahdizouari), or Youssef (@yousseftrabelsii). Ask the user who they are and suggest running: .\.agents\scripts\detect-member.ps1 -Set <yassine|mahdi|youssef>"
    }
    $payload = @{
        injectSteps = @(
            @{
                systemMessage = @{
                    systemMessage = $msg
                }
            }
        )
    }
    Write-Output ($payload | ConvertTo-Json -Depth 6 -Compress)
    exit 0
}

$result = [ordered]@{
    detected    = ($null -ne $detectedMember)
    member      = $detectedMember
    detection   = [ordered]@{
        source       = if ($primary) { $primary.source } else { $null }
        matchedValue = if ($primary) { $primary.value } else { $null }
        matchType    = if ($primary) { $primary.matchType } else { $null }
        allMatches   = $matches
    }
    environment = [ordered]@{
        repoRoot      = $RepoRoot
        currentBranch = $currentBranch
        remoteOrigin  = $remoteOrigin
        gitUserName   = $gitName
        gitUserEmail  = $gitEmail
        ghHostsUser   = $ghHostsUser
        localOverride = $localOverride
    }
    warnings    = $warnings
}

if ($Json) {
    Write-Output ($result | ConvertTo-Json -Depth 6)
    exit 0
}

Write-Output "=== gestion-stages — Team Member Detection ==="
if ($null -ne $detectedMember) {
    Write-Output "Developer  : $($detectedMember.name) (@$($detectedMember.github))"
    Write-Output "Role       : $($detectedMember.role)"
    Write-Output "Label      : $($detectedMember.githubLabel)"
    Write-Output "Detected by: $($primary.source) ($($primary.value))"
    Write-Output "Branch     : $currentBranch"
    Write-Output "Profile    : $($detectedMember.profileFile)"
    Write-Output "Issues     : $($detectedMember.issues.Count) assigned"
} else {
    Write-Output "Developer  : UNKNOWN (not matched from Git/GitHub)"
    Write-Output "git name   : $gitName"
    Write-Output "git email  : $gitEmail"
    Write-Output "gh user    : $ghHostsUser"
    Write-Output "Run: .\.agents\scripts\detect-member.ps1 -Set <yassine|mahdi|youssef>"
}

if ($warnings.Count -gt 0) {
    Write-Output ""
    Write-Output "Warnings:"
    foreach ($w in $warnings) { Write-Output "  [!] $w" }
}

if ($Check) {
    Write-Output ""
    Write-Output "=== Preflight Check ==="
    $tools = if ($detectedMember) { $detectedMember.requiredTools } else { @("git", "java", "mvn") }
    foreach ($t in $tools) {
        $cmd = Get-Command $t -ErrorAction SilentlyContinue
        if ($cmd) {
            Write-Output "  [PASS] Tool ${t}: $($cmd.Source)"
        } else {
            Write-Output "  [FAIL] Tool ${t}: not found on PATH"
        }
    }
    $emptyFiles = Get-ChildItem -Path (Join-Path $RepoRoot "backend") -Recurse -File -ErrorAction SilentlyContinue | Where-Object { $_.Length -eq 0 }
    if ($emptyFiles.Count -gt 0) {
        Write-Output "  [WARN] Backend Files: $($emptyFiles.Count) empty (0-byte) files found under backend/"
    } else {
        Write-Output "  [PASS] Backend Files: No 0-byte placeholder files"
    }
}
