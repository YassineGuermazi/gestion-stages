# Plan Projet Git & Agile — Gestion des stages et du suivi des étudiants

> Ce découpage respecte strictement la répartition à **3 étudiants** imposée dans le sujet IIT (page 3), les fonctionnalités des **3 acteurs** (page 2), les exigences **UML / Rapport 15–20 pages / Docker / GitHub** (pages 3–4), et équilibre exactement la charge à **14 tâches par membre** sur **4 sprints par couches (Approche 1)** avec **PostgreSQL + Angular + Spring Security 6 (JWT + CSRF + RBAC)** (**42 issues GitHub** au total) : **Métier & Sécurité Core → API REST, JWT & CSR Angular → SSR Thymeleaf & CSRF → Docker Final, UML & Rapport**.

---

## 1. Équipe, rôles et périmètres de code

Pour éviter les conflits Git permanents tout en travaillant en parallèle dès le Sprint 1, chaque membre est propriétaire de **ses propres packages** et **ses propres dossiers**.

| Membre | Compte GitHub | Domaine principal | Packages / Dossiers propriétaires |
| :--- | :--- | :--- | :--- |
| **Mahdi Zouari** | `@mahdizouari` | **SSR & Interface Web** (Thymeleaf, MVC, formulaires, Login/403, CSRF & `sec:authorize`) | `backend/.../controller/mvc/`, `backend/.../resources/templates/`, `backend/.../resources/static/` |
| **Youssef Trabelsi** | `@yousseftrabelsii` | **API REST, JWT & CSR** (REST, DTO, Mappers, JWT REST, Angular CSR & Guards/Interceptor) | `backend/.../controller/api/`, `backend/.../dto/`, `backend/.../mapper/`, `backend/.../security/jwt/`, `backend/.../config/CorsConfig.java`, `frontend-csr/` |
| **Yassine Guermazi** | `@YassineGuermazi` | **Métier, Persistance, Sécurité Core & Docker** (Entités JPA, Repositories, Services, RBAC/BCrypt, Docker & tests) | `backend/.../entity/`, `backend/.../repository/`, `backend/.../service/`, `backend/.../exception/`, `backend/.../security/`, `Dockerfile`, `docker-compose.yml`, `backend/.../test/.../repository/` |

**Ordre de réalisation (Approche — par couches)** : le projet est structuré en 4 sprints séquentiels par couche technique afin d'éliminer toute dépendance bloquante et tout retravail de contrat :
1. **Sprint 1 (`@YassineGuermazi`)** : socle Spring Boot, **PostgreSQL** Docker, 8+1 entités JPA (`Utilisateur` inclus), repositories, tous les services métier, **socle Spring Security 6 (RBAC, BCrypt, double `SecurityFilterChain`)**, `DataInitializer` et tests persistance/unitaires.
2. **Sprint 2 (`@yousseftrabelsii`)** : **API REST** complète (CORS, Swagger, DTO, Mappers), **authentification JWT REST + Guards/Interceptor Angular**, interface **CSR Angular** et tests REST + Postman.
3. **Sprint 3 (`@mahdizouari`)** : interface **SSR** complète (Spring MVC + Thymeleaf + Bootstrap 5, gestion d'erreurs, **Login/403 SSR, protection CSRF & `sec:authorize`**) et tests MVC.
4. **Sprint 4 (Équipe)** : Docker production (multi-stage Spring Boot + Nginx Angular), polish CSR sous Docker, diagrammes UML commentés, rapport 15–20 pages, release `v1.0.0` et vidéo.

### Structure cible du dépôt Git

```text
gestion-stages/
├── .agents/                          # Détection auto membre (GitHub/Git), profils, rules, skills & hooks
├── .github/
│   ├── CODEOWNERS
│   ├── ISSUE_TEMPLATE/task.md
│   └── pull_request_template.md
├── AGENTS.md                         # Règles d'entrée universelles pour les agents IA
├── backend/                          # Projet Spring Boot (Maven)
│   ├── src/main/java/tn/iit/stages/
│   │   ├── config/                   # Config globale, CORS/Swagger (Youssef), DataInit (Yassine)
│   │   ├── controller/
│   │   │   ├── api/                  # @RestController (Youssef Trabelsi)
│   │   │   └── mvc/                  # @Controller Thymeleaf (Mahdi Zouari)
│   │   ├── dto/                      # Request/Response DTO (Youssef Trabelsi)
│   │   ├── entity/                   # @Entity + Enums JPA (Yassine Guermazi)
│   │   ├── exception/                # Exceptions métier (Yassine) + Advice MVC (Mahdi) & REST (Youssef)
│   │   ├── mapper/                   # Entity <-> DTO (Youssef Trabelsi)
│   │   ├── repository/               # JpaRepository (Yassine Guermazi)
│   │   ├── security/                 # SecurityConfig double chaîne + RBAC (Yassine) & jwt/ (Youssef)
│   │   └── service/                  # Interfaces + Implémentations (Yassine Guermazi)
│   ├── src/main/resources/
│   │   ├── templates/                # Vues Thymeleaf + fragments (Mahdi Zouari)
│   │   ├── static/                   # CSS/JS/images SSR (Mahdi Zouari)
│   │   └── application.yml           # Config profils dev / docker (Yassine Guermazi)
│   ├── src/test/java/tn/iit/stages/  # Tests JPA/Service (Yassine), REST (Youssef), MVC (Mahdi)
│   ├── Dockerfile                    # Build multi-stage Spring Boot (Yassine Guermazi)
│   └── pom.xml
├── frontend-csr/                     # Interface CSR Angular (Youssef Trabelsi)
│   └── Dockerfile                    # Nginx + build Angular CSR (Youssef / Yassine)
├── docs/
│   ├── PLAN_PROJET_4_SPRINTS.md
│   ├── uml/                          # Diagrammes UML (.puml / .png)
│   └── rapport/                      # Chapitres du rapport 15-20 pages
├── scripts/
│   └── create_github_project.ps1     # Script création automatique Labels + Milestones + 42 Issues
├── docker-compose.yml                # Orchestration DB + Backend SSR/API + Frontend CSR (Yassine)
└── README.md
```

### Modèle de données cible (Entités JPA)

```mermaid
erDiagram
    ETUDIANT ||--o| STAGE : "effectue"
    ENSEIGNANT ||--o{ STAGE : "encadre"
    ENTREPRISE ||--o{ STAGE : "accueille"
    STAGE ||--o{ ETAPE_PROGRESSION : "contient"
    STAGE ||--o{ REUNION_SUIVI : "planifie"
    STAGE ||--o{ OBSERVATION : "recoit"
    STAGE ||--o{ LIVRABLE : "produit"
    ENSEIGNANT ||--o{ REUNION_SUIVI : "anime"
    ENSEIGNANT ||--o{ OBSERVATION : "redige"

    ETUDIANT {
        Long id PK
        String matricule UK
        String nom
        String prenom
        String email UK
        String filiere
        String niveau
    }
    ENSEIGNANT {
        Long id PK
        String nom
        String prenom
        String email UK
        String departement
        String specialite
    }
    ENTREPRISE {
        Long id PK
        String nom
        String secteur
        String adresse
        String emailContact
        String telephone
        String tuteurEntreprise
    }
    STAGE {
        Long id PK
        String titre
        String description
        LocalDate dateDebut
        LocalDate dateFin
        String statut
        Integer progressionGlobale
    }
    ETAPE_PROGRESSION {
        Long id PK
        String titre
        String description
        Integer ordre
        Integer pourcentageAvancement
        String statut
        LocalDate dateEcheance
        LocalDate dateValidation
    }
    REUNION_SUIVI {
        Long id PK
        LocalDateTime dateHeure
        String lieuOuLien
        String ordreDuJour
        String compteRendu
        String statut
    }
    OBSERVATION {
        Long id PK
        String contenu
        String type
        LocalDateTime dateCreation
    }
    LIVRABLE {
        Long id PK
        String titre
        String type
        String urlOuReference
        String description
        LocalDateTime dateDepot
    }
    UTILISATEUR {
        Long id PK
        String email UK
        String motDePasse
        String role
        Boolean actif
    }
```

---

## 2. Stratégie Git & GitHub (Collaboration à 3)

### Modèle de branches (Gitflow simplifié)

```mermaid
flowchart LR
    main["main (Stable / Releases par sprint)"]
    dev["develop (Intégration continue)"]
    f1["feature/s1-service-admin-crud (Yassine)"]
    f2["feature/s2-rest-admin-crud (Youssef)"]
    f3["feature/s3-ssr-entreprises (Mahdi)"]
    fix["fix/s2-validation-email"]

    main -->|"Init"| dev
    dev --> f1
    dev --> f2
    dev --> f3
    f3 -->|"PR + 1 Review"| dev
    f1 -->|"PR + 1 Review"| dev
    f2 -->|"PR + 1 Review"| dev
    dev --> fix
    fix -->|"PR + 1 Review"| dev
    dev -->|"PR fin de Sprint + Tag v0.X / v1.0"| main
```

### Règles de gouvernance GitHub (à documenter au Chapitre 5 du rapport)

1. **Protection des branches** (`Settings → Branches`) :
   - `main` et `develop` : interdiction du `git push` direct, **Pull Request obligatoire** avec au moins **1 approbation (Code Review)** d'un autre membre.
2. **Convention de nommage des branches** :
   - `setup/<description>` : initialisation technique.
   - `feature/s<num>-<module>-<action>` : nouvelle fonctionnalité (ex: `feature/s3-ssr-entreprises`).
   - `fix/s<num>-<description>` : correction de bug.
   - `docs/s<num>-<section>` : documentation, UML, rapport.
3. **Convention de commits (Conventional Commits)** :
   - `feat(ssr): ajouter formulaire creation entreprise (#14)`
   - `feat(api): exposer endpoints CRUD etudiants (#16)`
   - `feat(core): implementer service statistiques stages (#12)`
   - `fix(api): corriger statut HTTP 404 sur stage inexistant`
   - `test(jpa): ajouter tests DataJpaTest pour StageRepository (#31)`
   - `docs(uml): ajouter diagramme de sequence SSR (#38)`
4. **Cycle de travail quotidien** :
   - Avant de commencer une tâche : `git checkout develop && git pull origin develop && git checkout -b feature/...`
   - Avant d'ouvrir la PR : `git fetch origin && git rebase origin/develop` (résolution locale des conflits éventuels).
   - Dans la description de PR : écrire `Closes #<id>` pour fermer automatiquement l'issue au merge.
   - En fin de chaque Sprint : PR `develop` → `main` + tag Git (`v0.1.0-sprint1`, `v0.2.0-sprint2`, `v0.3.0-sprint3`, `v1.0.0`).

### Labels GitHub & Tableau Kanban (GitHub Projects)

- **Colonnes du Board GitHub Projects (`Tâches`)** : `Backlog` → `À faire` → `En cours` → `En Review (PR)` → `Terminé` (plus vue `Sprints` par sprint/milestone).
- **Labels par membre** :
  - `mahdi-zouari-ssr` (bleu) — **Mahdi Zouari**
  - `youssef-trabelsi-rest-csr` (violet) — **Youssef Trabelsi**
  - `yassine-guermazi-core-docker` (vert) — **Yassine Guermazi**
- **Labels par catégorie** : `setup`, `feature`, `security`, `test`, `docker`, `uml-docs`, `bug`.
- **Labels par priorité** : `priority:high`, `priority:medium`.

---

## 3. Feuille de route des 4 Sprints (Approche 1 — par couches)

```mermaid
flowchart LR
    S1["Sprint 1 : Socle, PostgreSQL, Métier & Sécurité Core (12 issues)"]
    S2["Sprint 2 : API REST, JWT & CSR Angular (11 issues)"]
    S3["Sprint 3 : Interface Web SSR Thymeleaf & CSRF (11 issues)"]
    S4["Sprint 4 : Docker Prod, UML, Rapport & Vidéo (8 issues)"]

    S1 -->|"Tag v0.1.0"| S2
    S2 -->|"Tag v0.2.0"| S3
    S3 -->|"Tag v0.3.0"| S4
```

---

## 4. Détail des tâches (42 Issues GitHub — 14 par membre)

### Sprint 1 — Socle, PostgreSQL, Couche Métier & Sécurité Core (`Milestone: Sprint 1` — 12 issues)

**Objectif du Sprint** : Le projet Spring Boot (Java 21 / Maven) démarre avec sa base **PostgreSQL** Dockerisée, les 9 entités JPA (8 métier + `Utilisateur`), repositories, tous les services métier (Admin, Affectations, Statistiques, Suivi Enseignant & Étudiant), le **socle Spring Security 6** (RBAC, BCrypt, double `SecurityFilterChain`), le jeu de données `DataInitializer` et les tests `@DataJpaTest` + unitaires passent à 100 %.

| ID | Tâche (Titre Issue) | Assigné | Labels | Branche Git | Dépend. | Critères d'acceptation (DoD) |
| :-: | :--- | :--- | :--- | :--- | :-: | :--- |
| **#1** | Initialiser le dépôt GitHub, le projet Spring Boot (Maven) et l'arborescence des packages | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `setup`, `priority:high` | `setup/s1-init-project` | — | Projet Spring Boot compile (`mvn clean compile`), branches `main` + `develop` créées, `.gitignore`, templates PR/Issue, packages par couche (dont `security/` et `security/jwt/`), dépendances Web/JPA/Security/Thymeleaf (`thymeleaf-extras-springsecurity6`)/Validation/OpenAPI/H2/PostgreSQL ajoutées. |
| **#2** | Configurer Docker Compose de dev (PostgreSQL) et les profils Spring (`dev` / `docker`) | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `docker`, `priority:high` | `feature/s1-docker-db-config` | `#1` | `docker-compose.yml` démarre **PostgreSQL** avec volume persistant, Spring Boot se connecte sans erreur via `application.yml`. |
| **#3** | Modéliser les entités JPA, relations, repositories et interfaces de services squelettes | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `feature`, `priority:high` | `feature/s1-jpa-entities-repos` | `#2` | Les 8 entités JPA + enums + `JpaRepository` créés, schéma généré automatiquement en BDD, interfaces `*Service` créées, données de démo minimales via `DataInitializer`. |
| **#10** | Implémenter les services métier CRUD (Étudiants, Enseignants, Entreprises) et validations | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `feature`, `priority:high` | `feature/s1-service-admin-crud` | `#3` | CRUD complet + vérifications métier (email/matricule unique, exceptions dédiées `ResourceNotFoundException`, `DuplicateResourceException`), protection contre suppression si lié à un stage actif. |
| **#11** | Implémenter le service métier de gestion des stages et d'affectation Enseignant–Étudiant | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `feature`, `priority:high` | `feature/s1-service-affectation` | `#10` | Création de stage (liant étudiant, entreprise, dates, sujet), affectation/réaffectation d'un enseignant encadrant, génération optionnelle d'étapes initiales, contrôle qu'un étudiant n'a pas 2 stages actifs simultanés. |
| **#12** | Implémenter les requêtes JPA et le service de statistiques des stages | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `feature`, `priority:medium` | `feature/s1-service-statistiques` | `#11` | Requêtes agrégées fonctionnelles : nb total étudiants/enseignants/entreprises/stages, stages par statut, stages par entreprise, nb étudiants par enseignant, taux moyen de progression. |
| **#19** | Implémenter le service métier Enseignant : étudiants affectés et réunions de suivi | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `feature`, `priority:high` | `feature/s1-service-reunions` | `#11` | Récupération des stages/étudiants par enseignant ; CRUD réunions de suivi (planifier, modifier, ajouter compte-rendu, changer statut `PLANIFIEE`/`REALISEE`/`ANNULEE`). |
| **#20** | Implémenter le service métier : observations, recommandations et validation des étapes | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `feature`, `priority:high` | `feature/s1-service-observations-validation` | `#19` | Ajout/liste d'observations & recommandations ; création et validation/refus d'une `EtapeProgression` (`VALIDEE` / `A_CORRIGER`) avec recalcul automatique de `stage.progressionGlobale`. |
| **#21** | Implémenter le service métier Étudiant : consultation stage, avancement et livrables | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `feature`, `priority:high` | `feature/s1-service-etudiant-suivi` | `#20` | Consultation complète du stage d'un étudiant, déclaration d'avancement sur une étape (`pourcentageAvancement` 0–100 + passage à `EN_COURS`/`SOUMISE`), dépôt/suppression des liens & infos de livrables. |
| **#22** | Enrichir le jeu de données réaliste (`DataInitializer`) et vérifier les règles d'intégrité | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `feature`, `priority:medium` | `feature/s1-data-integrity` | `#21` | Démarrage pré-rempli avec plusieurs étudiants, enseignants, entreprises, stages à différents statuts, réunions, étapes, livrables et observations pour faciliter tests et démonstration ; idempotence vérifiée. |
| **#31** | Écrire les tests de persistance (`@DataJpaTest`) et les tests unitaires des services | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `test`, `priority:high` | `feature/s1-tests-persistence-services` | `#22` | Tests `@DataJpaTest` couvrant les relations JPA et requêtes statistiques + tests unitaires Mockito des règles métier clés & sécurité ; `mvn test` passe à 100 %. |
| **#40** | Implémenter le socle Spring Security : utilisateurs, rôles RBAC, BCrypt et double `SecurityFilterChain` | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `security`, `priority:high` | `feature/s1-security-core-rbac` | `#3` | Entité `Utilisateur` + `Role` (`ADMIN`/`ENSEIGNANT`/`ETUDIANT`), `BCryptPasswordEncoder`, double `SecurityFilterChain` (`@Order(1)` stateless `/api/**` sans CSRF + `@Order(2)` stateful SSR avec CSRF activé) et comptes de démo dans `DataInitializer`. |

---

### Sprint 2 — API REST, JWT & Interface CSR Angular (`Milestone: Sprint 2` — 11 issues)

**Objectif du Sprint** : L'intégralité de l'**API REST** (CORS, gestion d'erreurs JSON, Swagger/OpenAPI, DTO, Mappers, endpoints Admin/Enseignant/Étudiant), l'authentification **JWT** + Guards/Interceptor Angular et l'interface **CSR Angular** (tous les écrans des 3 acteurs) sont opérationnelles et validées par des tests `MockMvc` + collection Postman.

| ID | Tâche (Titre Issue) | Assigné | Labels | Branche Git | Dépend. | Critères d'acceptation (DoD) |
| :-: | :--- | :--- | :--- | :--- | :-: | :--- |
| **#7** | Configurer l'API REST : CORS, gestion globale des erreurs JSON, Swagger/OpenAPI et DTO socles | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `setup`, `priority:high` | `feature/s2-rest-contracts-swagger` | `#3` | `@RestControllerAdvice` retournant un objet `ApiError` standardisé (erreurs validation + 404 + 409 + 500), CORS configuré pour Angular, Swagger UI accessible sur `/swagger-ui.html`. |
| **#8** | Initialiser le projet frontend CSR Angular, le routage et le service client HTTP | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `setup`, `priority:high` | `feature/s2-csr-angular-setup` | `#1`, `#7` | Projet **Angular** initialisé dans `frontend-csr/`, navigation vers les 3 espaces (Admin, Enseignant, Étudiant), client HTTP configuré (`baseURL`, intercepteur erreurs), appel test vers `/api/health` réussi. |
| **#16** | Développer les endpoints REST, DTO et Mappers CRUD (Étudiants, Enseignants, Entreprises) | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `feature`, `priority:high` | `feature/s2-rest-admin-crud` | `#7`, `#10` | Endpoints `/api/etudiants`, `/api/enseignants`, `/api/entreprises` (GET, GET/{id}, POST, PUT, DELETE), DTO séparés des entités, annotations `@Valid`, codes HTTP conformes, documentés dans Swagger. |
| **#17** | Développer les endpoints REST & DTO pour les stages, affectations et statistiques | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `feature`, `priority:high` | `feature/s2-rest-stages-stats` | `#7`, `#11`, `#12` | Endpoints `/api/stages`, `PATCH/PUT /api/stages/{id}/affecter`, `GET /api/statistiques` retournant un `StatistiquesDTO` structuré. |
| **#18** | Développer les pages CSR Angular du module Administrateur pédagogique | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `feature`, `priority:high` | `feature/s2-csr-admin-module` | `#8`, `#16`, `#17` | Interfaces Angular complètes pour gérer étudiants, enseignants, entreprises, affectations et afficher le dashboard statistiques (cartes KPI + graphiques) via appels HTTP. |
| **#27** | Développer les endpoints REST & DTO Enseignant (étudiants affectés, réunions, observations, validations) | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `feature`, `priority:high` | `feature/s2-rest-enseignant` | `#7`, `#19`, `#20` | Endpoints `/api/enseignants/{id}/stages`, `/api/stages/{id}/reunions`, `/api/stages/{id}/observations`, `/api/etapes/{id}/valider` testés sur Swagger. |
| **#28** | Développer les endpoints REST & DTO Étudiant (mon stage, avancement, livrables, observations) | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `feature`, `priority:high` | `feature/s2-rest-etudiant` | `#7`, `#21` | Endpoints `/api/etudiants/{id}/stage`, `/api/etapes/{id}/avancement`, `/api/stages/{id}/livrables` validés et documentés. |
| **#29** | Développer l'interface CSR Angular Enseignant (suivi, réunions, observations, validation) | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `feature`, `priority:high` | `feature/s2-csr-enseignant` | `#8`, `#27` | Espace Enseignant Angular interactif avec mise à jour temps réel sans rechargement de page lors d'une validation d'étape ou ajout d'observation. |
| **#30** | Développer l'interface CSR Angular Étudiant (infos stage, avancement, livrables, observations) | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `feature`, `priority:high` | `feature/s2-csr-etudiant` | `#8`, `#28` | Espace Étudiant Angular complet permettant de suivre sa progression, déclarer l'avancement, ajouter un livrable et lire les observations. |
| **#34** | Écrire les tests d'intégration API REST (`MockMvc`) et exporter la collection Postman | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `test`, `priority:high` | `feature/s2-tests-rest-api` | `#16`, `#17`, `#27`, `#28`, `#41` | Tests `MockMvc` vérifiant succès (200/201), JWT (401/403) et erreurs (400/404) sur les contrôleurs REST + `docs/postman_collection.json` avec Bearer auth. |
| **#41** | Implémenter l'authentification JWT (API REST) et les Guards/Interceptor Angular | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `security`, `priority:high` | `feature/s2-security-jwt-angular` | `#7`, `#8`, `#40` | `JwtService` (HMAC-SHA256), `JwtAuthenticationFilter`, `/api/auth/login` + `/api/auth/me`, Swagger BearerAuth, Angular `AuthService` + `jwtInterceptor` + `authGuard`/`roleGuard` + `LoginComponent`. |

---

### Sprint 3 — Interface Web SSR (Spring MVC, Thymeleaf & CSRF) (`Milestone: Sprint 3` — 11 issues)

**Objectif du Sprint** : L'intégralité de l'interface **SSR (Spring MVC + Thymeleaf + Bootstrap 5)** couvrant les 3 acteurs (Administrateur, Enseignant, Étudiant), la sécurité SSR (pages Login/403, protection **CSRF**, `sec:authorize` & anti-IDOR), la gestion d'erreurs MVC et les tests `MockMvc` est complète et harmonisée.

| ID | Tâche (Titre Issue) | Assigné | Labels | Branche Git | Dépend. | Critères d'acceptation (DoD) |
| :-: | :--- | :--- | :--- | :--- | :-: | :--- |
| **#4** | Créer le layout Thymeleaf global, les fragments réutilisables et la navigation par acteur | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `feature`, `priority:high` | `feature/s3-thymeleaf-layout` | `#1` | Fragments `header`, `navbar`, `sidebar`, `footer`, `alerts` opérationnels avec CSS/Bootstrap 5, page d'accueil `/` affichant les 3 espaces (Admin, Enseignant, Étudiant). |
| **#5** | Mettre en place la gestion globale des erreurs SSR et les pages d'erreur personnalisées | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `feature`, `priority:medium` | `feature/s3-ssr-error-handling` | `#4` | `@ControllerAdvice` MVC créé, vues `404.html`, `400.html`, `500.html` rendues proprement, gestion des messages flash (`RedirectAttributes`). |
| **#13** | Développer les vues Thymeleaf et contrôleurs MVC pour le CRUD Étudiants et Enseignants | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `feature`, `priority:high` | `feature/s3-ssr-etudiants-enseignants` | `#4`, `#5`, `#10` | Pages liste (avec recherche), ajout, édition, suppression pour `/admin/etudiants` et `/admin/enseignants` ; validation `@Valid` + affichage des erreurs de champs dans le formulaire. |
| **#14** | Développer les vues Thymeleaf et contrôleur MVC pour le CRUD Entreprises d'accueil | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `feature`, `priority:high` | `feature/s3-ssr-entreprises` | `#4`, `#5`, `#10` | Pages liste, détail, création, édition, suppression pour `/admin/entreprises` avec validation et messages de confirmation flash. |
| **#15** | Développer les vues Thymeleaf et contrôleur MVC d'affectation et du dashboard Statistiques | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `feature`, `priority:high` | `feature/s3-ssr-affectation-stats` | `#4`, `#11`, `#12` | Formulaire d'affectation enseignant ↔ étudiant/stage sur `/admin/stages`, tableau récapitulatif filtrable par statut, page `/admin/statistiques` affichant les KPI et tableaux de répartition. |
| **#23** | Développer les vues Thymeleaf & MVC Enseignant : étudiants affectés et détail de suivi | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `feature`, `priority:high` | `feature/s3-ssr-enseignant-etudiants` | `#4`, `#19` | Page `/enseignant/{id}/etudiants` listant les stagiaires affectés avec barre de progression et accès à la fiche complète du suivi de stage. |
| **#24** | Développer les vues Thymeleaf & MVC Enseignant : réunions, observations et validation d'étapes | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `feature`, `priority:high` | `feature/s3-ssr-enseignant-actions` | `#20`, `#23` | Formulaires SSR pour créer/éditer une réunion + compte-rendu, ajouter une observation/recommandation, et boutons Valider / Demander correction sur chaque étape. |
| **#25** | Développer les vues Thymeleaf & MVC Étudiant : consultation du stage et observations | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `feature`, `priority:high` | `feature/s3-ssr-etudiant-stage` | `#4`, `#21` | Page `/etudiant/{id}/stage` affichant infos entreprise, encadrant, dates, progression globale, réunions planifiées et historique des observations de l'encadrant. |
| **#26** | Développer les vues Thymeleaf & MVC Étudiant : déclaration d'avancement et dépôt de livrables | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `feature`, `priority:high` | `feature/s3-ssr-etudiant-avancement-livrables` | `#21`, `#25` | Formulaires SSR permettant à l'étudiant de déclarer son avancement (description + %) et de déposer un livrable (titre, type, URL/lien) avec validation URL/champs. |
| **#37** | Écrire les tests contrôleurs MVC (`MockMvc`) et polir l'interface SSR Thymeleaf | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `test`, `priority:high` | `feature/s3-tests-polish-ssr` | `#13`, `#14`, `#15`, `#24`, `#26`, `#42` | Tests `MockMvc` (`@WithMockUser`, `csrf()`) sur les routes MVC clés (statut 200, nom de vue, modèle, rejet 403 sans CSRF) + cohérence visuelle Thymeleaf. |
| **#42** | Implémenter la sécurité SSR : pages Login/403, protection CSRF Thymeleaf et affichage par rôle | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `security`, `priority:high` | `feature/s3-security-ssr-csrf-login` | `#4`, `#5`, `#40` | Vues `auth/login.html` et `error/403.html`, protection **CSRF** active sur tous les formulaires POST (dont `/logout`), menus dynamiques `sec:authorize` et anti-IDOR par utilisateur connecté. |

---

### Sprint 4 — Docker Production, UML, Rapport (15–20p) & Vidéo (`Milestone: Sprint 4` — 8 issues)

**Objectif du Sprint** : L'application entière se déploie en une commande `docker compose up --build` (PostgreSQL + Backend Spring Boot + Frontend Angular/Nginx), le rapport complet (15–20 pages) avec tous les diagrammes UML commentés est assemblé, la release `v1.0.0` est publiée et la vidéo est enregistrée.

| ID | Tâche (Titre Issue) | Assigné | Labels | Branche Git | Dépend. | Critères d'acceptation (DoD) |
| :-: | :--- | :--- | :--- | :--- | :-: | :--- |
| **#32** | Finaliser la conteneurisation Docker (`Dockerfile` multi-stage Spring Boot + Nginx Angular + `docker-compose.yml` complet) | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `docker`, `priority:high` | `feature/s4-docker-final` | `#30`, `#31`, `#37` | `docker compose up --build` lance PostgreSQL (avec healthcheck) + Backend Spring Boot (SSR + API) + Frontend Angular (Nginx) sur un réseau dédié ; README documente l'installation pas à pas. |
| **#36** | Finaliser l'ergonomie CSR Angular, la compatibilité Docker/Nginx et les scénarios de démo CSR | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `feature`, `priority:medium` | `feature/s4-polish-csr-demo` | `#32` | Zéro erreur console navigateur, appels API fonctionnels via Docker/Nginx, UI Angular propre et responsive prête pour les captures rapport & la vidéo. |
| **#6** | Rédiger le Chapitre 1 du rapport (Cahier des charges) et le diagramme de cas d'utilisation | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `uml-docs`, `priority:medium` | `docs/s4-rapport-ch1-usecase` | — | Contexte, objectifs, 3 acteurs, exigences fonctionnelles/non fonctionnelles rédigés + diagramme Use Case exporté et commenté dans `docs/`. |
| **#9** | Rédiger le Chapitre 2 du rapport (Architecture logicielle) et le diagramme de paquetages UML | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `uml-docs`, `priority:medium` | `docs/s4-rapport-ch2-packages` | `#1` | Style architectural en couches + hybride SSR/CSR justifié, découpage logique & physique décrits, diagramme de paquetages UML produit et commenté. |
| **#33** | Produire les diagrammes UML Persistance/Métier & Déploiement + rédiger le Chapitre 6 | **Yassine Guermazi** (`@YassineGuermazi`) | `yassine-guermazi-core-docker`, `uml-docs`, `priority:high` | `docs/s4-uml-rapport-ch6` | `#31`, `#32` | Diagramme de classes (Entity/Repository/Service) + Diagramme de déploiement Docker commentés ; Chapitre 6 (stratégie de tests, captures résultats, config Docker, procédure d'installation) rédigé. |
| **#35** | Produire les diagrammes UML couche REST/DTO & Séquence CSR + rédiger Chapitre 4 (REST/CSR) | **Youssef Trabelsi** (`@yousseftrabelsii`) | `youssef-trabelsi-rest-csr`, `uml-docs`, `priority:high` | `docs/s4-uml-rapport-ch4-rest` | `#30`, `#34` | Diagramme de classes couche API/DTO + Diagramme de séquence d'un scénario CSR Angular (ex: validation d'étape via API) commentés ; tableau complet des endpoints REST + validation/erreurs dans le Chapitre 4. |
| **#38** | Produire les diagrammes UML couche MVC & Séquence SSR + rédiger Chapitres 4 (SSR) et 5 (GitHub) | **Mahdi Zouari** (`@mahdizouari`) | `mahdi-zouari-ssr`, `uml-docs`, `priority:high` | `docs/s4-uml-rapport-ch4-ch5` | `#26`, `#37` | Diagramme de classes couche MVC + Diagramme de séquence d'un scénario SSR (ex: dépôt de livrable) commentés ; Chapitre 4 (SSR) et Chapitre 5 (captures branches, PR, reviews, résolution d'un conflit Git) rédigés. |
| **#39** | Assembler le rapport final (15–20 pages), créer la release `v1.0.0` et enregistrer la vidéo | **Mahdi Zouari** (+ Youssef & Yassine) | `mahdi-zouari-ssr`, `uml-docs`, `priority:high` | `docs/s4-final-delivery` | `#6`, `#9`, `#33`, `#35`, `#36`, `#38` | Rapport PDF relu et homogène (15–20 pages hors annexes, chaque diagramme commenté), PR finale `develop` → `main`, tag `v1.0.0`, vidéo de présentation (6–8 min) exportée et vérifiée. |

---

## 5. Répartition du Rapport (15–20 pages) et des Diagrammes UML

> **Exigence critique du sujet (page 4)** : *« Chaque diagramme devra être accompagné d'un commentaire expliquant ce qu'il représente et pourquoi la conception a été retenue. »*

| Chapitre du rapport (Plan PDF p. 3–4) | Pages cibles | Responsable | Diagrammes UML & Preuves à inclure |
| :--- | :---: | :--- | :--- |
| **1. Introduction et cahier des charges** | 2–3 p. | **Mahdi Zouari** (`@mahdizouari`) | Diagramme de cas d'utilisation (3 acteurs) + tableau des exigences |
| **2. Architecture logicielle** | 2–3 p. | **Youssef Trabelsi** (`@yousseftrabelsii`) | Schéma architecture en couches + comparaison SSR vs CSR |
| **3. Conception UML** | 4–5 p. | **Équipe (3)** | **Paquetages** (Youssef), **Classes Persistance/Métier** (Yassine), **Classes REST/DTO** (Youssef), **Classes MVC** (Mahdi), **Déploiement Docker** (Yassine), **Séquence SSR** (Mahdi), **Séquence CSR** (Youssef) |
| **4. Réalisation technique** | 3–4 p. | **Équipe (3)** | Stack technique, tableau des endpoints REST (Youssef), persistance JPA (Yassine), validation & gestion des erreurs SSR/REST (Mahdi/Youssef), captures écrans |
| **5. Collaboration et intégration** | 2 p. | **Mahdi Zouari** (+ Youssef & Yassine) | Workflow Git, captures GitHub : milestones 4 sprints, issues, Pull Requests avec code review, exemple concret de résolution de conflit |
| **6. Tests et déploiement** | 2–3 p. | **Yassine Guermazi** (+ tests Mahdi/Youssef) | Résultats `mvn test` (`@DataJpaTest`, `MockMvc`), extrait `Dockerfile`/`docker-compose.yml`, captures conteneurs actifs et procédure d'installation |

---

## 6. Plan de la Vidéo de présentation (6 à 8 minutes)

1. **0:00 – 1:30 — Yassine Guermazi (`@YassineGuermazi`) : Architecture, Persistance & Docker** : présentation du sujet, architecture en couches, lancement complet via `docker compose up` et démonstration des conteneurs/données initiales.
2. **1:30 – 3:30 — Mahdi Zouari (`@mahdizouari`) : Démonstration SSR (Thymeleaf)** : parcours Administrateur (CRUD + affectation + statistiques) et aperçu du suivi Enseignant/Étudiant en SSR, en montrant la validation des formulaires.
3. **3:30 – 5:45 — Youssef Trabelsi (`@yousseftrabelsii`) : Démonstration API REST (Swagger) & Interface CSR** : aperçu Swagger + parcours interactif Enseignant (réunion, observation, validation d'étape) et Étudiant (avancement, dépôt livrable) sur l'interface CSR.
4. **5:45 – 7:00 — Équipe complète : Collaboration GitHub & Tests** : tour rapide du dépôt GitHub (4 milestones, issues fermées, Pull Requests revues), exécution rapide de `mvn test` et conclusion.
