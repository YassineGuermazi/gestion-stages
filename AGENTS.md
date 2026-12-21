# AGENTS.md — Gestion des Stages (IIT)

This repository is a 3-developer Spring Boot + MySQL (XAMPP/phpMyAdmin dev & Docker) + Thymeleaf (SSR) + Angular (CSR) + Spring Security 6 + Docker team project.

## 1. Mandatory Team Member Detection

Before planning, branching, or editing files, **know which teammate is working in this clone**:

- **Antigravity**: `.agents/hooks.json` automatically runs at `SessionStart` and injects `[Team Identity Auto-Detected]`.
- **Any other agent (or if not injected yet)**: run:
  - Cross-platform (Node.js): `node .agents/scripts/detect-member.js --json`
  - Windows (PowerShell): `.\.agents\scripts\detect-member.ps1 -Json`
  - macOS / Linux / Git Bash: `sh .agents/scripts/detect-member.sh --json`

Once detected, read the matching profile before taking action:
- **Yassine Guermazi (`@YassineGuermazi`)** → [`.agents/members/yassine.md`](.agents/members/yassine.md) — Core, JPA, Services, Security Core (RBAC/BCrypt), Docker (Sprints 1 & 4)
- **Mahdi Zouari (`@mahdizouari`)** → [`.agents/members/mahdi.md`](.agents/members/mahdi.md) — SSR Spring MVC, Thymeleaf, Bootstrap 5, CSRF/Login SSR (Sprints 3 & 4)
- **Youssef Trabelsi (`@yousseftrabelsii`)** → [`.agents/members/youssef.md`](.agents/members/youssef.md) — API REST, DTO, Mappers, JWT, Angular CSR (Sprints 2 & 4)

If detection returns `UNKNOWN`, ask the user which of the 3 teammates they are and offer:
`node .agents/scripts/detect-member.js --set <yassine|mahdi|youssef>` (or setting `git config user.name` to their GitHub handle).

## 2. Non-Negotiable Rules

1. **Package Ownership**: Respect `.github/CODEOWNERS` and the active member's `ownedPaths` in `.agents/team.json`. Do not edit another teammate's packages unless the user explicitly approves.
2. **Gitflow**: Never commit or push directly to `main` or `develop`. Always branch from `develop` using the exact branch name listed for the issue in `.agents/team.json` / `docs/PLAN_PROJET_4_SPRINTS.md` (`setup/...`, `feature/s<n>-...`, `fix/s<n>-...`, `docs/s<n>-...`).
3. **Conventional Commits**: Use `feat(scope): ... (#XX)`, `fix(scope): ...`, `test(scope): ...`, `docs(scope): ...`, `chore(scope): ...`.
4. **Architecture & Security Boundaries**:
   - Controllers (MVC and REST) call `*Service` interfaces only, never `Repository` directly.
   - REST controllers return DTOs only (never raw JPA entities).
   - Dual `SecurityFilterChain`: `@Order(1)` `/api/**` is stateless JWT without CSRF; `@Order(2)` `/**` is session-based SSR with CSRF enabled.
   - Exception handlers must be scoped: `GlobalRestExceptionHandler` → `controller.api`, `GlobalMvcExceptionHandler` → `controller.mvc`.
5. **Verification**: Run `mvn test` in `backend/` (and `npm run build` in `frontend-csr/` for Angular work) before opening a PR referencing `Closes #XX`.

## 3. Source of Truth

- Roster, paths, and all 42 issues: [`.agents/team.json`](.agents/team.json)
- Full 4-sprint plan & data model: [`docs/PLAN_PROJET_4_SPRINTS.md`](docs/PLAN_PROJET_4_SPRINTS.md)
- Detailed team conventions: [`.agents/rules/team-conventions.md`](.agents/rules/team-conventions.md)
