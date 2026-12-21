---
description: Core team conventions, Gitflow rules, package boundaries, and security architecture for gestion-stages.
---

# Team Conventions — `gestion-stages`

## Ownership Matrix (aligned with `.github/CODEOWNERS`)

| Member | GitHub | Owned Code | Primary Sprints |
| :--- | :--- | :--- | :--- |
| **Yassine Guermazi** | `@YassineGuermazi` | `entity/`, `repository/`, `service/`, `exception/` (business), `security/` (core, excluding `jwt/`), `application*.yml`, `backend/Dockerfile`, `docker-compose.yml` | Sprint 1, Sprint 4 |
| **Youssef Trabelsi** | `@yousseftrabelsii` | `controller/api/`, `dto/`, `mapper/`, `security/jwt/`, `config/CorsConfig.java`, `config/OpenApiConfig.java`, `GlobalRestExceptionHandler`, `frontend-csr/` | Sprint 2, Sprint 4 |
| **Mahdi Zouari** | `@mahdizouari` | `controller/mvc/`, `templates/`, `static/`, `GlobalMvcExceptionHandler` | Sprint 3, Sprint 4 |

## Git & Pull Request Rules

- Protected branches: `main` (sprint releases only) and `develop` (integration). Never commit feature work directly on either branch.
- Branch naming:
  - `setup/s<n>-...`
  - `feature/s<n>-...`
  - `fix/s<n>-...`
  - `docs/s<n>-...`
- Before starting a task: `git checkout develop && git pull origin develop && git checkout -b <branch-from-team-json>`.
- Before opening a PR: `git fetch origin && git rebase origin/develop`.
- PR body must include `Closes #<issue-id>` and follow `.github/pull_request_template.md`.
- Every PR requires at least 1 review approval from another team member.

## Architecture & Security Standards

- **Java 21 / Spring Boot 3 / MySQL (XAMPP/phpMyAdmin dev & MySQL 8 Docker) / H2 (tests) / Angular (CSR) / Thymeleaf + Bootstrap 5 (SSR)**.
- **Strict layering**: `Controller` → `Service` → `Repository` → `Entity`.
- **API REST (`/api/**`)**:
  - Always expose DTOs via mappers (never `@Entity` directly).
  - Stateless JWT (`Authorization: Bearer <token>`), CSRF disabled only on `/api/**`.
  - Errors handled exclusively by `GlobalRestExceptionHandler` (`@RestControllerAdvice(basePackages = "tn.iit.stages.controller.api")`) returning standardized JSON `ApiError`.
- **SSR (`/**`)**:
  - Session authentication + CSRF enabled on all `POST` forms (including `POST /logout`).
  - Errors handled exclusively by `GlobalMvcExceptionHandler` (`@ControllerAdvice(basePackages = "tn.iit.stages.controller.mvc")`) rendering `error/400`, `403`, `404`, `500`.
  - Anti-IDOR checks verify that an authenticated `ETUDIANT` or `ENSEIGNANT` can only access their own resources.
- **UML & Report (IIT requirement)**: Every UML diagram in `docs/uml/` must include an explicit commentary explaining what it shows and why the design was chosen.
