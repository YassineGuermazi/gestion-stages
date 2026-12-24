# Gestion des Stages et du Suivi des Étudiants

Mini-projet **Architectures logicielles évoluées : Framework Spring** — **Institut International Technologie (IIT)** (A.U. 2026–2027).

Application web modulaire combinant une couche **métier/persistance Spring Data JPA (PostgreSQL)**, **Spring Security 6** (authentification **JWT stateless** sur l'API REST + **session & protection CSRF** sur SSR, rôles RBAC & BCrypt), une **API REST** consommée par une interface **CSR Angular**, une interface **SSR (Spring MVC + Thymeleaf)**, et un déploiement conteneurisé avec **Docker & Docker Compose**.

---

## Équipe & Répartition des Rôles

| Membre | Rôle | Périmètre technique | Dossiers / Packages principaux |
| :--- | :--- | :--- | :--- |
| **Mahdi Zouari** (`@mahdizouari`) | **SSR & Interface Web** | Pages Thymeleaf, contrôleurs MVC, formulaires, validation SSR, **Login/403 SSR, CSRF & `sec:authorize`** | `backend/.../controller/mvc/`, `templates/`, `static/` |
| **Youssef Trabelsi** (`@yousseftrabelsii`) | **API REST & CSR** | Contrôleurs REST, DTO, Mappers, Swagger/CORS, **JWT REST (`JwtService`/Filter) & Guards/Interceptor Angular** | `backend/.../controller/api/`, `dto/`, `mapper/`, `security/jwt/`, `frontend-csr/` |
| **Yassine Guermazi** (`@YassineGuermazi`) | **Métier, Persistance & Intégration** | Entités JPA, Repositories, Services métier, **socle Spring Security (RBAC, BCrypt, double `SecurityFilterChain`)**, Docker & tests | `backend/.../entity/`, `repository/`, `service/`, `security/`, `docker-compose.yml` |

---

## Planification (4 Sprints, 42 Tâches — 14 par membre)

Le découpage complet par sprint (**Métier & Sécurité Core → API REST, JWT & CSR Angular → SSR Thymeleaf & CSRF → Docker Prod, UML & Rapport**), les 42 issues détaillées, le modèle de données, le plan du rapport (15–20 pages) et le script de la vidéo sont disponibles dans :
- [`docs/PLAN_PROJET_4_SPRINTS.md`](./docs/PLAN_PROJET_4_SPRINTS.md)

| Sprint | Objectif (Approche 1 — par couches) | Issues |
| :--- | :--- | :---: |
| **Sprint 1** | Socle Spring Boot, **PostgreSQL** Docker, Entités JPA, tous les Services Métier, **socle Spring Security (RBAC, BCrypt, double `SecurityFilterChain`)**, `DataInitializer` & Tests | `#1`–`#3`, `#10`–`#12`, `#19`–`#22`, `#31`, `#40` *(12)* |
| **Sprint 2** | **API REST** complète (CORS, Swagger, DTO, Mappers), **JWT REST + Guards/Interceptor Angular**, interface **CSR Angular** & Tests REST (`MockMvc` + Postman) | `#7`–`#8`, `#16`–`#18`, `#27`–`#30`, `#34`, `#41` *(11)* |
| **Sprint 3** | Interface Web **SSR** complète (Spring MVC, Thymeleaf, Bootstrap 5, **Login/403, protection CSRF & `sec:authorize`**) & Tests MVC (`MockMvc`) | `#4`–`#5`, `#13`–`#15`, `#23`–`#26`, `#37`, `#42` *(11)* |
| **Sprint 4** | Docker Compose production (Spring Boot + Angular Nginx), Polish CSR Docker, Diagrammes UML commentés, Rapport 15–20p, Release `v1.0.0` & Vidéo | `#32`, `#36`, `#6`, `#9`, `#33`, `#35`, `#38`, `#39` *(8)* |

---

## Workflow Git & Collaboration

- **`main`** : branche stable contenant uniquement les releases validées en fin de sprint (`v0.1.0-sprint1` → `v1.0.0`).
- **`develop`** : branche d'intégration continue où convergent toutes les Pull Requests.
- **Branches de travail** : `setup/...`, `feature/s<n>-...`, `fix/s<n>-...`, `docs/s<n>-...`.
- **Règle d'équipe** : aucune écriture directe sur `main` ou `develop`. Chaque tâche fait l'objet d'une **Pull Request** liée à son issue (`Closes #XX`) et relue par au moins un autre membre.
- **Détection automatique de membre (`.agents/`)** : après `git clone`, lancez `node .agents/scripts/detect-member.js --check` (ou `.\.agents\scripts\detect-member.ps1 -Check`) pour vérifier votre identité GitHub/Git, votre périmètre et vos outils. Voir [`.agents/README.md`](./.agents/README.md).

```bash
# Démarrer une nouvelle tâche
git checkout develop
git pull origin develop
git checkout -b feature/s1-ma-tache

# Avant d'ouvrir la PR
git fetch origin
git rebase origin/develop
git push -u origin feature/s1-ma-tache
```

---

## Création automatique des Labels, Milestones et 42 Issues sur GitHub

Le script [`scripts/create_github_project.ps1`](./scripts/create_github_project.ps1) crée automatiquement sur votre dépôt GitHub :
- **11 labels** (par membre, catégorie dont `security` et priorité)
- **4 milestones** (Sprint 1 à Sprint 4)
- **42 issues** avec critères d'acceptation, branche Git et dépendances (14 issues par membre)

### Option A — Avec GitHub CLI (`gh`)
```powershell
winget install --id GitHub.cli
gh auth login
.\scripts\create_github_project.ps1 -Repo "YassineGuermazi/gestion-stages" -Mahdi "mahdizouari" -Youssef "yousseftrabelsii" -Yassine "YassineGuermazi"
```

### Option B — Sans installer `gh` (avec un GitHub Personal Access Token)
```powershell
.\scripts\create_github_project.ps1 -Repo "YassineGuermazi/gestion-stages" -Token "ghp_VOTRE_TOKEN" -Mahdi "mahdizouari" -Youssef "yousseftrabelsii" -Yassine "YassineGuermazi"
```

---

## Déploiement Docker (recommandé — une seule commande)

Prérequis : **Docker Desktop** (ou Docker Engine + Docker Compose v2).

```bash
# Optionnel : copier .env.example en .env pour personnaliser les mots de passe / JWT_SECRET
cp .env.example .env

# Construire et démarrer toute la pile (MySQL + phpMyAdmin + Spring Boot SSR/API + Angular/Nginx)
docker compose up --build -d

# Vérifier que tous les conteneurs sont healthy
docker compose ps
```

### URLs d'accès (pile Docker)

| Service | URL | Notes |
| :--- | :--- | :--- |
| **Interface SSR (Thymeleaf)** | `http://localhost:8080` | Login sur `/login`, CSRF actif |
| **Interface CSR (Angular 19 + Nginx)** | `http://localhost:4200` | Reverse-proxy `/api/` → `backend:8080/api/` |
| **API REST** | `http://localhost:8080/api` | Authentification JWT Bearer |
| **Swagger / OpenAPI** | `http://localhost:8080/swagger-ui.html` | Bouton `Authorize` (Bearer JWT) |
| **Actuator Health** | `http://localhost:8080/actuator/health` | Healthcheck Docker |
| **phpMyAdmin (Docker)** | `http://localhost:8082` | Serveur `mysql`, port hôte MySQL `3307` |

```bash
# Consulter les logs backend
docker compose logs -f backend

# Arrêter la pile (conserve le volume MySQL)
docker compose down

# Arrêter et réinitialiser complètement la base
docker compose down -v
```

### Développement local sans conteneuriser le backend (XAMPP / phpMyAdmin)

1. Démarrer **MySQL** dans XAMPP (`localhost:3306`, `root` / mot de passe vide — base `gestion_stages` créée automatiquement).
2. Backend : `mvn -f backend/pom.xml spring-boot:run` (profil `dev` par défaut).
3. Frontend CSR : `cd frontend-csr && npm install && npm start` (`http://localhost:4200`).
4. Tests automatisés backend : `mvn -f backend/pom.xml test` (H2 `MODE=MySQL`, aucune base externe requise).

---

## Livrables attendus (IIT)

1. **Code source** sur GitHub (historique propre, branches, PR, reviews).
2. **Rapport d'architecture** de 15 à 20 pages hors annexes (`docs/rapport/`) avec tous les diagrammes UML (`docs/uml/`) obligatoirement commentés.
3. **Vidéo de présentation** de la réalisation (6 à 8 minutes, présentée par les 3 membres).

---

## Comptes de démonstration (`DataInitializer` — BCrypt)

Créés automatiquement de façon idempotente au démarrage lorsque `app.seed.enabled=true` (actif par défaut en profils `dev` et `docker`) :

| Rôle | Email | Mot de passe (dev/démo) | Périmètre |
| :--- | :--- | :--- | :--- |
| `ROLE_ADMIN` | `admin@iit.ens.tn` | `Admin@2026` | Administration complète (`/admin/**`, `/api/statistiques/**`, CRUD & affectations) |
| `ROLE_ENSEIGNANT` | `mohamed.zayani@iit.ens.tn` | `Enseignant@2026` | Suivi encadrant (`/enseignant/**`, réunions, observations, validation d'étapes) |
| `ROLE_ETUDIANT` | `amine.benali@iit.ens.tn` | `Etudiant@2026` | Espace stagiaire (`/etudiant/**`, avancement, dépôt de livrables) |
