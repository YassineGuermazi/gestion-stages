# Profil Agent — Yassine Guermazi (`@YassineGuermazi`)

- **Identité** : Yassine Guermazi (`@YassineGuermazi`)
- **Rôle** : **Métier, Persistance, Sécurité Core & Intégration Docker**
- **Label GitHub** : `yassine-guermazi-core-docker`
- **Sprints principaux** : **Sprint 1** (12 issues — chemin critique qui débloque Youssef & Mahdi) + **Sprint 4** (2 issues)

---

## Périmètre propriétaire (fichiers autorisés)

- `backend/pom.xml`, `backend/Dockerfile`, `docker-compose.yml`
- `backend/src/main/resources/application.yml` (profils `dev` / `docker`) et `backend/src/test/resources/application-test.yml` (H2)
- `backend/src/main/java/tn/iit/stages/entity/` — 8 entités métier + `Utilisateur` + Enums
- `backend/src/main/java/tn/iit/stages/repository/` — `JpaRepository` + requêtes agrégées stats
- `backend/src/main/java/tn/iit/stages/service/` — Interfaces `*Service` et implémentations
- `backend/src/main/java/tn/iit/stages/exception/` — Exceptions métier (`ResourceNotFoundException`, `DuplicateResourceException`, `BusinessRuleException`)
- `backend/src/main/java/tn/iit/stages/security/` — Socle Spring Security 6 (`SecurityConfig` double `SecurityFilterChain`, `CustomUserDetailsService`, `BCryptPasswordEncoder`, RBAC) — **sans toucher à `security/jwt/`**
- `backend/src/main/java/tn/iit/stages/config/DataInitializer.java`
- `backend/src/test/java/tn/iit/stages/` — Tests `@DataJpaTest` et unitaires Mockito
- `docs/uml/` (Diagramme de classes Persistance/Métier + Diagramme de déploiement Docker) et `docs/rapport/` (Chapitre 6)

## Hors périmètre (NE PAS modifier sans accord explicite)

- **Mahdi (`@mahdizouari`)** : `controller/mvc/`, `templates/`, `static/`, `GlobalMvcExceptionHandler`
- **Youssef (`@yousseftrabelsii`)** : `controller/api/`, `dto/`, `mapper/`, `security/jwt/`, `CorsConfig.java`, `GlobalRestExceptionHandler`, `frontend-csr/`

---

## Ordre d'exécution recommandé — 14 Issues

### Sprint 1 — Socle, PostgreSQL, Métier & Sécurité Core
1. **`#1`** (`setup/s1-init-project`) — Init Spring Boot 3 (Java 21 / Maven), dépendances (Web, JPA, Security, Thymeleaf + `thymeleaf-extras-springsecurity6`, Validation, OpenAPI/Swagger, PostgreSQL, H2) et arborescence des packages.
2. **`#2`** (`feature/s1-docker-db-config`, dép. `#1`) — `docker-compose.yml` dev (PostgreSQL + volume persistant) et `application.yml` (`dev` / `docker`).
3. **`#3`** (`feature/s1-jpa-entities-repos`, dép. `#2`) — 8 entités JPA métier + Enums + `JpaRepository` + interfaces `*Service` squelettes + `DataInitializer` minimal *(débloque Youssef `#7` et Yassine `#10`, `#40`)*.
4. **`#40`** (`feature/s1-security-core-rbac`, dép. `#3`) — `Utilisateur` + `Role` (`ADMIN`/`ENSEIGNANT`/`ETUDIANT`), `BCryptPasswordEncoder`, double `SecurityFilterChain` (`@Order(1)` `/api/**` stateless sans CSRF + `@Order(2)` `/**` session + CSRF activé), RBAC + comptes de démo *(débloque `#41` Youssef et `#42` Mahdi)*.
5. **`#10`** (`feature/s1-service-admin-crud`, dép. `#3`) — Services CRUD Étudiants, Enseignants, Entreprises + unicité + protection suppression si stage actif.
6. **`#11`** (`feature/s1-service-affectation`, dép. `#10`) — Service Stages & Affectation Enseignant–Étudiant (pas 2 stages actifs simultanés pour un même étudiant).
7. **`#12`** (`feature/s1-service-statistiques`, dép. `#11`) — Requêtes JPA agrégées & service de statistiques.
8. **`#19`** (`feature/s1-service-reunions`, dép. `#11`) — Service Enseignant : étudiants affectés & CRUD réunions de suivi.
9. **`#20`** (`feature/s1-service-observations-validation`, dép. `#19`) — Observations/recommandations + validation/refus `EtapeProgression` avec recalcul auto de `stage.progressionGlobale`.
10. **`#21`** (`feature/s1-service-etudiant-suivi`, dép. `#20`) — Service Étudiant : consultation stage, déclaration avancement (0–100 %), livrables.
11. **`#22`** (`feature/s1-data-integrity`, dép. `#21`) — Enrichissement idempotent de `DataInitializer` + règles d'intégrité.
12. **`#31`** (`feature/s1-tests-persistence-services`, dép. `#22`, `#40`) — Tests `@DataJpaTest` + tests unitaires Mockito (`mvn test` à 100 %).

### Sprint 4 — Docker Production & Rapport
13. **`#32`** (`feature/s4-docker-final`, dép. `#30`, `#31`, `#37`) — `Dockerfile` multi-stage Spring Boot + intégration Nginx Angular + `docker-compose.yml` complet avec healthcheck PostgreSQL.
14. **`#33`** (`docs/s4-uml-rapport-ch6`, dép. `#31`, `#32`) — UML Classes (Persistance/Métier) & Déploiement Docker (commentés) + Chapitre 6 du rapport.

---

## Contrats d'interface critiques avec l'équipe

- **Vers Youssef (`#41`)** : Prévoir dans `SecurityConfig` (`@Order(1)` pour `/api/**`) un point d'extension propre pour brancher le `JwtAuthenticationFilter` de Youssef (ex: injection optionnelle `ObjectProvider<OncePerRequestFilter>` ou bean dédié dans `security/jwt/`) afin que Sprint 1 compile sans attendre `#41` !
- **Vers Mahdi (`#42`)** : Configurer `SecurityFilterChain` `@Order(2)` pour SSR avec `formLogin`, `logout`, `exceptionHandling().accessDeniedPage("/error/403")`, CSRF activé, et lier `Utilisateur` (via `email` ou relation) à `Etudiant` / `Enseignant` pour permettre le contrôle anti-IDOR.
- **Validation avant PR** : `mvn clean test` dans `backend/` doit passer à 100 %.
