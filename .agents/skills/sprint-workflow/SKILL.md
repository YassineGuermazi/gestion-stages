---
name: sprint-workflow
description: >-
  Use this skill when a team member (Yassine, Mahdi, or Youssef) asks to start,
  implement, verify, or prepare a Pull Request for one of the 42 sprint issues in gestion-stages.
---

# Sprint Issue Execution Workflow

## Steps

1. **Confirm Identity & Scope**
   - Verify the active developer from the `SessionStart` context or run `node .agents/scripts/detect-member.js --json`.
   - Read `.agents/members/<id>.md` and look up the requested issue in `.agents/team.json`.
   - If the requested issue belongs to a different teammate, warn the user and ask for explicit confirmation before proceeding.
   - Check the issue's `deps` in `.agents/team.json` and verify prerequisite code exists on `develop`.

2. **Prepare the Dedicated Branch**
   - Never commit work directly on `main` or `develop`.
   - Use the exact branch name defined in `.agents/team.json` (e.g. `setup/s1-init-project`, `feature/s2-rest-admin-crud`, `feature/s3-thymeleaf-layout`).
   - Verify clean status and branch from updated `develop`:
     - `git checkout develop`
     - `git pull origin develop`
     - `git checkout -b <branch>`

3. **Implement Within Ownership Boundaries**
   - Edit only paths owned by the active developer (see `.agents/team.json` and `.github/CODEOWNERS`).
   - Respect the project's technical rules in `.agents/rules/team-conventions.md` (DTOs for REST, `*Service` calls from controllers, dual `SecurityFilterChain`, scoped exception handlers, CSRF on SSR forms).

4. **Verify Before Commit / PR**
   - Backend changes: run `mvn test` inside `backend/`.
   - Frontend Angular changes: run `npm run build` (and tests) inside `frontend-csr/`.
   - Run `git status` and `git diff --stat` to confirm no accidental edits in another teammate's packages.
   - Format commits using Conventional Commits referencing the issue number (e.g. `feat(core): ... (#10)`).
   - Provide the PR summary matching `.github/pull_request_template.md` with `Closes #<id>`.
