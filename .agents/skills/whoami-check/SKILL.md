---
name: whoami-check
description: >-
  Use this skill when starting a session, onboarding a teammate after git clone,
  checking which team member (Yassine, Mahdi, or Youssef) is active via GitHub/Git,
  or verifying that the local Git, GitHub, toolchain, and repository state are ready to start.
---

# Team Identity & Environment Preflight Check

## Purpose

Identify which of the 3 developers (**Yassine Guermazi**, **Mahdi Zouari**, or **Youssef Trabelsi**) is working in this clone via GitHub/Git, verify their local tools and Git hygiene, and surface their next actionable sprint issues.

## Steps

1. Run the cross-platform detection and preflight check script from the repository root:
   - Node.js (preferred): `node .agents/scripts/detect-member.js --check`
   - Windows PowerShell fallback: `.\.agents\scripts\detect-member.ps1 -Check`
   - macOS / Linux / Git Bash fallback: `sh .agents/scripts/detect-member.sh --check`
2. Inspect the result:
   - If a member was detected (`yassine`, `mahdi`, or `youssef`), read their profile file (`.agents/members/<id>.md`).
   - If `UNKNOWN`, ask the user which team member they are and guide them to configure Git/GitHub:
     - `git config user.name "<GitHubHandle>"` (`YassineGuermazi`, `mahdizouari`, or `yousseftrabelsii`)
     - `git config user.email "<github-email>"`
     - Optional quick pin: `node .agents/scripts/detect-member.js --set <yassine|mahdi|youssef>`
3. Report concisely:
   - Detected identity, GitHub handle, role, and detection source
   - Any `[WARN]` or `[FAIL]` items (protected branch, missing Java 21 / Maven / Docker / Node, identity mismatch, empty placeholder files)
   - The member's next ready issue(s) with exact branch names from `.agents/team.json`
