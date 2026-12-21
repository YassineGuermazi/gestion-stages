# Profil Agent — Youssef Trabelsi (`@yousseftrabelsii`)

- **Identité** : Youssef Trabelsi (`@yousseftrabelsii`)
- **Rôle** : **API REST, JWT & Interface CSR Angular**
- **Label GitHub** : `youssef-trabelsi-rest-csr`
- **Sprints principaux** : **Sprint 2** (11 issues REST/JWT/Angular) + **Sprint 4** (3 issues Polish Docker & UML/Rapport — dont `#9` faisable dès `#1` !)

---

## Périmètre propriétaire (fichiers autorisés)

- `backend/src/main/java/tn/iit/stages/controller/api/` — Contrôleurs REST (`@RestController`, préfixe `/api/...`)
- `backend/src/main/java/tn/iit/stages/dto/` — Request & Response DTO + `ApiError` + `StatistiquesDTO` + `AuthRequest`/`AuthResponse`
- `backend/src/main/java/tn/iit/stages/mapper/` — Mappers Entity ↔ DTO (aucune entité JPA exposée directement en JSON !)
- `backend/src/main/java/tn/iit/stages/security/jwt/` — `JwtService` (HMAC-SHA256), `JwtAuthenticationFilter`, endpoints `/api/auth/login` et `/api/auth/me`
- `backend/src/main/java/tn/iit/stages/config/CorsConfig.java` et `OpenApiConfig.java` (Swagger/BearerAuth)
- `backend/src/main/java/tn/iit/stages/exception/GlobalRestExceptionHandler.java` (`@RestControllerAdvice` scopé uniquement sur `controller.api` !)
- `backend/src/test/java/tn/iit/stages/controller/api/` — Tests `MockMvc` REST
- `frontend-csr/` — Projet complet **Angular** (services HTTP, `jwtInterceptor`, `authGuard`, `roleGuard`, écrans Admin/Enseignant/Étudiant, config Nginx)
- `docs/postman_collection.json`, `docs/uml/` (Paquetages, Classes REST/DTO, Séquence CSR) et `docs/rapport/` (Chapitre 2, Chapitre 4 REST/CSR)

## Hors périmètre (NE PAS modifier sans accord explicite)

- **Yassine (`@YassineGuermazi`)** : `entity/`, `repository/`, `service/`, `security/` (hors `security/jwt/`), `docker-compose.yml`
- **Mahdi (`@mahdizouari`)** : `controller/mvc/`, `templates/`, `static/`, `GlobalMvcExceptionHandler`

---

## Ordre d'exécution recommandé — 14 Issues

### Travail démarrable tôt (dès que `#1` / `#3` sont mergées)
- **`#9`** (`docs/s4-rapport-ch2-packages`, dép. `#1`) — Chapitre 2 (Architecture logicielle) + Diagramme de paquetages UML commenté.
- **`#7`** (`feature/s2-rest-contracts-swagger`, dép. `#3`) — `GlobalRestExceptionHandler` (`ApiError` unifié 400/401/403/404/409/500), `CorsConfig` pour Angular, `OpenApiConfig` (`/swagger-ui.html`).
- **`#8`** (`feature/s2-csr-angular-setup`, dép. `#1`, `#7`) — Init projet **Angular** dans `frontend-csr/`, routage des 3 espaces, client HTTP centralisé + test `/api/health`.

### Sprint 2 — Authentification JWT, API REST & Interface CSR Angular
- **`#41`** (`feature/s2-security-jwt-angular`, dép. `#7`, `#8`, `#40`) — `JwtService` (HMAC-SHA256), `JwtAuthenticationFilter`, `/api/auth/login`, `/api/auth/me`, Swagger `BearerAuth`, Angular `AuthService` + `jwtInterceptor` + `authGuard`/`roleGuard` + `LoginComponent`.
- **`#16`** (`feature/s2-rest-admin-crud`, dép. `#7`, `#10`) — Endpoints `/api/etudiants`, `/api/enseignants`, `/api/entreprises` (CRUD complet, DTO, `@Valid`, Swagger).
- **`#17`** (`feature/s2-rest-stages-stats`, dép. `#7`, `#11`, `#12`) — Endpoints `/api/stages`, `PATCH/PUT /api/stages/{id}/affecter`, `GET /api/statistiques` (`StatistiquesDTO`).
- **`#18`** (`feature/s2-csr-admin-module`, dép. `#8`, `#16`, `#17`) — Pages Angular Administrateur (CRUD + Affectations + Dashboard KPI/graphiques).
- **`#27`** (`feature/s2-rest-enseignant`, dép. `#7`, `#19`, `#20`) — Endpoints `/api/enseignants/{id}/stages`, `/api/stages/{id}/reunions`, `/api/stages/{id}/observations`, `/api/etapes/{id}/valider`.
- **`#28`** (`feature/s2-rest-etudiant`, dép. `#7`, `#21`) — Endpoints `/api/etudiants/{id}/stage`, `/api/etapes/{id}/avancement`, `/api/stages/{id}/livrables`.
- **`#29`** (`feature/s2-csr-enseignant`, dép. `#8`, `#27`) — Espace Angular Enseignant (mise à jour dynamique sans rechargement).
- **`#30`** (`feature/s2-csr-etudiant`, dép. `#8`, `#28`) — Espace Angular Étudiant (suivi progression, avancement, livrables, observations).
- **`#34`** (`feature/s2-tests-rest-api`, dép. `#16`, `#17`, `#27`, `#28`, `#41`) — Tests `MockMvc` (200/201/204/400/401/403/404) + `docs/postman_collection.json` avec Bearer auth.

### Sprint 4 — Polish Docker & UML/Rapport
- **`#36`** (`feature/s4-polish-csr-demo`, dép. `#32`) — Polish UI Angular, compatibilité Docker/Nginx (zéro erreur console/CORS), scénarios démo.
- **`#35`** (`docs/s4-uml-rapport-ch4-rest`, dép. `#30`, `#34`) — UML Classes REST/DTO & Séquence CSR (commentés) + Chapitre 4 (REST/CSR).

---

## Règles techniques spécifiques REST / CSR

- **Jamais d'entités JPA dans les contrôleurs REST** : Toujours passer par des DTO (`dto/`) et des mappers (`mapper/`).
- **Scope `@RestControllerAdvice`** : Restreindre `GlobalRestExceptionHandler` à `basePackages = "tn.iit.stages.controller.api"` pour ne pas interférer avec les vues Thymeleaf de Mahdi.
- **Stateless `/api/**`** : Authentification uniquement par header `Authorization: Bearer <token>`, jamais de session HTTP sur l'API REST.
- **Validation avant PR** : `mvn clean test` dans `backend/` + `npm run build` (et tests Angular si présents) dans `frontend-csr/`.

---

## Contrats Sprint 1 prêts à consommer (livrés par Yassine — tag `v0.1.0-sprint1`)

- **Branchement JWT sans conflit (`#41`)** : Faire implémenter `tn.iit.stages.security.ApiJwtFilter` à `JwtAuthenticationFilter` (dans `security/jwt/`). `SecurityConfig` l'injecte et l'enregistre automatiquement avant `UsernamePasswordAuthenticationFilter` via `ObjectProvider<ApiJwtFilter>` — **aucune modification de `SecurityConfig.java` requise**.
- **Principal & `/api/auth/me`** : `CustomUserDetails` expose `getId()`, `getEmail()`, `getRole()`, `getEtudiantId()` et `getEnseignantId()` ; `AuthenticationManager` et `PasswordEncoder` (BCrypt) sont déjà exposés comme beans Spring.
- **Services & Modèles prêts** : `EtudiantService`, `EnseignantService`, `EntrepriseService`, `StageService` (avec `getSuiviCompletByStageId` / `getSuiviCompletByEtudiantId` → `service.model.StageSuiviComplet`), `StatistiquesService` (→ `service.model.StatistiquesGlobales`), `ReunionSuiviService`, `ObservationService`, `EtapeProgressionService`, `LivrableService`.
- **Base locale & comptes démo** : Profil `dev` branché sur MySQL XAMPP (`localhost:3306/gestion_stages`, auto-créé). Comptes BCrypt pré-chargés : `admin@iit.ens.tn` / `Admin@2026`, `mohamed.zayani@iit.ens.tn` / `Enseignant@2026`, `amine.benali@iit.ens.tn` / `Etudiant@2026`.
