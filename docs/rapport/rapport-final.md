# Rapport Final — Plateforme de Gestion des Stages et du Suivi des Étudiants

**Institut International de Technologie (IIT — Sfax)**
**3ème Année Génie Logiciel — Projet d'Architecture Logicielle**
**Année universitaire : 2025–2026**

- **Équipe projet :**
  - **Yassine Guermazi** (`@YassineGuermazi`) — Core Métier, Persistance JPA, Sécurité Core & Docker
  - **Mahdi Zouari** (`@mahdizouari`) — Interface Web SSR (Spring MVC, Thymeleaf, CSRF), UML & Assemblage du Rapport
  - **Youssef Trabelsi** (`@yousseftrabelsii`) — API REST, DTO/Mappers, JWT & Interface CSR (Angular 19)
- **Dépôt GitHub :** `https://github.com/YassineGuermazi/gestion-stages`
- **Version cible :** `v1.0.0` (Spring Boot 3.4.5 · Java 21 · Spring Security 6 · Angular 19 · MySQL 8.4 · Docker Compose)

---

## Table des matières

1. **Chapitre 1 — Introduction et Cahier des Charges**
   - 1.1 Contexte universitaire et problématique
   - 1.2 Objectifs du projet
   - 1.3 Présentation des acteurs du système
   - 1.4 Exigences fonctionnelles (EF-01 à EF-18)
   - 1.5 Exigences non fonctionnelles (ENF-01 à ENF-08)
2. **Chapitre 2 — Architecture Logicielle**
   - 2.1 Vue d'ensemble et justification du style hybride SSR + CSR
   - 2.2 Découpage logique en couches (`tn.iit.stages`)
   - 2.3 Découpage physique et isolation des flux de sécurité
   - 2.4 Bonnes pratiques transverses (JPA, Exceptions, Configuration)
3. **Chapitre 3 — Conception UML (Diagrammes commentés)**
   - 3.1 Diagramme de cas d'utilisation
   - 3.2 Diagramme de paquetages multi-couches
   - 3.3 Diagramme de classes (Modèle d'entités JPA)
   - 3.4 Diagramme de séquence SSR (Thymeleaf, Session, CSRF & PRG)
   - 3.5 Diagramme de séquence CSR (Angular 19, API REST & JWT)
   - 3.6 Diagramme de déploiement Docker Compose
4. **Chapitre 4 — Réalisation Technique**
   - 4.1 Interface Web SSR (Spring MVC, Thymeleaf & Bootstrap 5)
   - 4.2 API REST, Sécurité JWT & Documentation OpenAPI
   - 4.3 Interface CSR Angular 19 (`frontend-csr/`)
5. **Chapitre 5 — Collaboration et Intégration GitHub**
   - 5.1 Stratégie de branches Gitflow et Conventional Commits
   - 5.2 Répartition des responsabilités (`CODEOWNERS` & 42 issues)
   - 5.3 Pilotage Agile (GitHub Projects & 4 Milestones)
   - 5.4 Historique réel des Pull Requests et livraisons
   - 5.5 Prévention et résolution des problèmes d'intégration
6. **Chapitre 6 — Tests Automatisés, Conteneurisation Docker et Déploiement**
   - 6.1 Stratégie de tests et résultats vérifiés (`mvn test`)
   - 6.2 Conteneurisation multi-stage Docker (Backend & Frontend Nginx)
   - 6.3 Orchestration Docker Compose et procédure d'installation
7. **Conclusion Générale et Perspectives**

---

<div class="page-break"></div>

# Chapitre 1 — Introduction et Cahier des Charges

## 1.1 Contexte universitaire et problématique

Dans le cadre de la formation en **3ème année Génie Logiciel à l'Institut International de Technologie (IIT — Sfax)**, les stages académiques et professionnels constituent une étape déterminante de professionnalisation des étudiants. Ils impliquent une coordination étroite entre trois catégories d'acteurs : l'administration pédagogique, les enseignants encadrants et les étudiants stagiaires accueillis en entreprise.

Jusqu'à présent, le suivi des stages repose fréquemment sur des outils dispersés (courriels, feuilles de calcul bureautiques, comptes-rendus non centralisés), ce qui engendre plusieurs difficultés :

- **Absence de vision consolidée** de l'avancement réel des étudiants et des stages non encore affectés à un encadrant.
- **Traçabilité limitée** des réunions de suivi, des observations pédagogiques et des livrables déposés.
- **Risque d'incohérences ou d'erreurs** (doublons d'e-mail ou de matricule, étudiant affecté à plusieurs stages actifs, modification d'étapes déjà validées).
- **Manque de contrôle d'accès fin** garantissant que chaque acteur ne consulte et ne modifie que les données relevant de son périmètre.

Le présent projet conçoit, développe, sécurise et conteneurise une **plateforme web complète de gestion des stages et du suivi des étudiants**, reposant sur une architecture en couches moderne autour de **Spring Boot 3.4**, **Spring Security 6**, **MySQL 8.4**, **Thymeleaf (SSR)** et **Angular 19 (CSR)**.

## 1.2 Objectifs du projet

1. **Centraliser le référentiel pédagogique** : gérer de manière cohérente les étudiants, les enseignants encadrants, les entreprises d'accueil et les stages.
2. **Structurer le cycle de vie d'un stage** : décomposer chaque stage en étapes de progression (`A_FAIRE`, `EN_COURS`, `SOUMISE`, `VALIDEE`, `A_CORRIGER`) avec recalcul automatique de la progression globale.
3. **Fluidifier l'accompagnement pédagogique** : permettre aux enseignants de planifier et clôturer des réunions avec compte-rendu, de formuler des observations/recommandations et de valider ou renvoyer les étapes soumises.
4. **Responsabiliser l'étudiant stagiaire** : offrir un tableau de bord clair pour consulter son stage, déclarer son avancement (`0–100 %`) et déposer ses livrables (rapport, code source, slides, PDF).
5. **Démontrer une architecture hybride SSR + REST/CSR** : exposer un même socle métier unique à travers une interface **Server-Side Rendering (Spring MVC + Thymeleaf + Bootstrap 5)** et une **API REST documentée (OpenAPI/Swagger)** consommée par un client **Angular 19 (CSR)**.
6. **Garantir un haut niveau de sécurité et de qualité** : authentification BCrypt, double `SecurityFilterChain` (JWT stateless pour `/api/**`, Session HTTP + CSRF pour le SSR), autorisation RBAC, protection anti-IDOR et couverture de tests automatisés.

## 1.3 Présentation des acteurs du système

La plateforme distingue **trois rôles métier** gérés par Spring Security :

| Acteur | Rôle Spring Security | Responsabilités principales |
| :--- | :--- | :--- |
| **Administrateur pédagogique** | `ROLE_ADMIN` | Gère le référentiel (étudiants, enseignants, entreprises), crée les stages, affecte ou réaffecte les enseignants encadrants et suit les indicateurs globaux via le tableau de bord statistique. |
| **Enseignant encadrant** | `ROLE_ENSEIGNANT` | Consulte exclusivement les étudiants qui lui sont affectés, planifie et clôture les réunions de suivi avec compte-rendu, rédige des observations/recommandations et valide ou renvoie à correction les étapes de progression. |
| **Étudiant stagiaire** | `ROLE_ETUDIANT` | Consulte uniquement la fiche de son propre stage (entreprise, tuteur, encadrant, réunions, observations), déclare son avancement par étape (`0–100 %`), soumet ses étapes pour validation et gère ses livrables. |

> **Principe du moindre privilège :** l'administrateur dispose d'une vue de supervision complète sur les trois espaces, tandis que chaque enseignant et chaque étudiant est strictement restreint à ses propres ressources grâce aux contrôles **anti-IDOR** adossés à `CustomUserDetails`.

## 1.4 Exigences fonctionnelles

| ID | Acteur | Description de l'exigence fonctionnelle |
| :--- | :--- | :--- |
| **EF-01** | Tous | S'authentifier par e-mail et mot de passe (haché BCrypt) via session HTTP (SSR) ou jeton JWT Bearer (API REST). |
| **EF-02** | Tous | Se déconnecter de manière sécurisée (`POST /logout` protégé CSRF en SSR ; suppression du jeton côté client en CSR). |
| **EF-03** | Admin | Créer, lister, rechercher, modifier et supprimer les **étudiants** (matricule et e-mail uniques). |
| **EF-04** | Admin | Créer, lister, rechercher, modifier et supprimer les **enseignants encadrants** (e-mail unique). |
| **EF-05** | Admin | Créer, lister, rechercher, consulter en détail (avec stages accueillis), modifier et supprimer les **entreprises d'accueil**. |
| **EF-06** | Admin | Créer et modifier un **stage** (titre, description, dates cohérentes, statut, étudiant, entreprise) avec génération automatique des étapes initiales. |
| **EF-07** | Admin | Affecter ou réaffecter un **enseignant encadrant** à un stage et filtrer la liste des stages par statut. |
| **EF-08** | Admin | Consulter un **tableau de bord statistique** (KPI globaux, stages sans encadrant, répartitions par statut, entreprise et enseignant). |
| **EF-09** | Enseignant | Consulter la liste des **étudiants affectés** avec entreprise et statut du stage. |
| **EF-10** | Enseignant | Ouvrir la **fiche de suivi complète** d'un stage (étapes, réunions, livrables, observations). |
| **EF-11** | Enseignant | Planifier, modifier et clôturer une **réunion de suivi** en y consignant le compte-rendu. |
| **EF-12** | Enseignant | Ajouter des **observations et recommandations** typées (`OBSERVATION`, `RECOMMANDATION`, `VALIDATION`, `ALERTE`). |
| **EF-13** | Enseignant | Ajouter de nouvelles étapes de progression et **valider** ou **renvoyer à correction** une étape avec commentaire. |
| **EF-14** | Étudiant | Consulter la fiche de son **stage** (entreprise, tuteur, encadrant, dates, statut, réunions planifiées et observations). |
| **EF-15** | Étudiant | Visualiser un écran informatif propre (sans erreur 500) lorsqu'aucun stage n'est encore affecté. |
| **EF-16** | Étudiant | Déclarer son **avancement (`0–100 %`)** et sa description sur toute étape non validée, et la soumettre pour validation. |
| **EF-17** | Étudiant | Déposer et supprimer des **livrables** (titre, type, URL ou référence validée, description). |
| **EF-18** | Système | Verrouiller automatiquement toute étape déjà `VALIDEE` et bloquer les suppressions violant l'intégrité référentielle. |

## 1.5 Exigences non fonctionnelles

| ID | Catégorie | Description |
| :--- | :--- | :--- |
| **ENF-01** | Architecture | Architecture en couches stricte : les contrôleurs (MVC et REST) appellent exclusivement les interfaces `*Service`, jamais les `Repository` JPA directement. |
| **ENF-02** | Sécurité | Double `SecurityFilterChain` Spring Security 6 : `@Order(1)` `/api/**` stateless JWT sans CSRF, `@Order(2)` `/**` session HTTP avec CSRF actif. |
| **ENF-03** | Sécurité | Protection **anti-IDOR** côté serveur (`MvcSecuritySupport` en SSR, contrôles d'identité en REST) et handlers d'exceptions strictement isolés par couche. |
| **ENF-04** | Performance | Désactivation de `open-in-view` (`open-in-view: false`) avec requêtes `JOIN FETCH` explicites pour éliminer les `LazyInitializationException` et requêtes N+1. |
| **ENF-05** | Ergonomie | Interfaces responsives alignées sur une charte académique IIT (Bootstrap 5 en SSR, thème harmonisé dans Angular 19 CSR), messages flash PRG. |
| **ENF-06** | Validation | Validation serveur (`@Valid` + `BindingResult` en SSR, `MethodArgumentNotValidException` en REST) avec restitution claire des erreurs. |
| **ENF-07** | Qualité | Tests automatisés couvrant persistance (`@DataJpaTest`), services métier, sécurité RBAC/CSRF/JWT, contrôleurs MVC (`MockMvc`) et API REST. |
| **ENF-08** | Déploiement | Portabilité locale (XAMPP MySQL en `dev`, H2 en `test`) et déploiement conteneurisé via **Docker Compose** (profil `docker`). |

---

<div class="page-break"></div>

# Chapitre 2 — Architecture Logicielle

## 2.1 Vue d'ensemble et justification du style hybride SSR + CSR

L'application repose sur un **style architectural en couches strictement découplées** exposé via une **présentation hybride SSR + CSR** au-dessus d'un backend unique **Spring Boot 3.4.5 (Java 21)** :

- **Pourquoi une architecture en couches ?** Elle isole la logique métier (`service`), la persistance (`repository`, `entity`), les contrats d'API (`dto`, `mapper`) et la présentation (`controller.mvc`, `controller.api`, `frontend-csr`). Chaque couche peut être testée unitairement et modifiée sans effet de bord sur les autres.
- **Pourquoi une approche hybride SSR (Thymeleaf) + CSR (Angular 19) ?**
  - Le canal **SSR** offre un rendu HTML immédiat côté serveur, une excellente simplicité de déploiement, une protection **CSRF** native et une intégration directe avec `thymeleaf-extras-springsecurity6`.
  - Le canal **CSR** offre une expérience Single Page Application réactive sans rechargement complet de page, consommant une **API REST stateless** réutilisable par d'autres clients (application mobile, outils externes, tests Postman/Swagger).
  - Les deux canaux **partagent 100 % des règles métier** grâce au socle `*Service` commun, évitant toute duplication de logique.

## 2.2 Découpage logique en couches (`tn.iit.stages`)

| Couche | Paquetages | Rôle principal | Dépendances autorisées |
| :--- | :--- | :--- | :--- |
| **Présentation (CSR)** | `frontend-csr/src/app/{core,features}` | Application Angular 19 SPA : routage client, guards, `JwtInterceptor`, 3 dashboards métiers. | API REST `/api/**` via HTTP/JSON |
| **Présentation (SSR)** | `templates/`, `static/`, `controller.mvc` | Vues Thymeleaf + Bootstrap 5 et 9 contrôleurs Spring MVC (`Auth`, `Home`, `Admin*`, `Enseignant`, `Etudiant`). | `service`, `security`, `exception` |
| **Présentation (REST)** | `controller.api` | 9 contrôleurs `@RestController` exposés sous `/api/**` et documentés par OpenAPI 3 / Swagger UI. | `service`, `dto`, `mapper` |
| **Contrat & Mapping** | `dto`, `mapper` | Objets de transfert JSON (`*RequestDTO`, `*ResponseDTO`, `ApiError`) et convertisseurs Entity ↔ DTO. | `entity` (côté `mapper` uniquement) |
| **Métier** | `service`, `service.impl`, `service.model` | Interfaces et implémentations `@Service` / `@Transactional` portant les règles métier et agrégats. | `repository`, `entity`, `exception` |
| **Persistance** | `repository`, `entity`, `entity.enums` | 9 entités JPA, 6 énumérations métier et interfaces Spring Data JPA (`JpaRepository`). | MySQL 8.4 / H2 |
| **Transverses** | `security`, `security.jwt`, `config`, `exception` | Double `SecurityFilterChain`, JWT HMAC-SHA256, BCrypt, CORS, OpenAPI, `DataInitializer`, handlers isolés. | transverse |

## 2.3 Découpage physique et isolation des flux de sécurité

L'architecture physique en production repose sur **4 conteneurs Docker** orchestrés sur un réseau bridge dédié (`stages-network`) :

1. **Client Web (`Navigateur`)** : accède soit au port `:4200` (SPA Angular 19 servie par Nginx), soit directement au port `:8080` (SSR Thymeleaf & Swagger UI), soit au port `:8082` (phpMyAdmin).
2. **Reverse-proxy Nginx (`gestion-stages-frontend`)** : sert les bundles statiques Angular compressés (gzip) et redirige de manière transparente `/api/`, `/swagger-ui/` et `/v3/api-docs` vers `http://backend:8080`.
3. **Backend Spring Boot (`gestion-stages-backend`)** : exécute les deux chaînes de sécurité étanches :
   - **`@Order(1)` — `/api/**` (REST / JWT)** : session `STATELESS`, CSRF désactivé, `JwtAuthenticationFilter` validant les jetons HMAC-SHA256, CORS activé, réponses JSON `ApiError` (`401`/`403`).
   - **`@Order(2)` — `/**` (SSR / Session)** : session HTTP (`JSESSIONID`), protection **CSRF** active sur tous les formulaires `POST`, page `/login` personnalisée, page `/error/403`.
4. **Base de données (`gestion-stages-mysql`)** : instance `mysql:8.4` (InnoDB, UTF-8, `TZ=Africa/Tunis`) adossée au volume nommé persistant `mysql_data`.

## 2.4 Bonnes pratiques transverses

- **`open-in-view: false`** : la session Hibernate est strictement fermée à la sortie du service `@Transactional`. Toutes les associations nécessaires aux vues SSR ou mappers REST sont chargées explicitement via `JOIN FETCH`.
- **Handlers d'exceptions isolés par couche** : `GlobalRestExceptionHandler` est scopé sur `tn.iit.stages.controller.api` (JSON `ApiError`), tandis que `GlobalMvcExceptionHandler` est scopé sur `tn.iit.stages.controller.mvc` (pages HTML `400`, `404`, `500`).
- **Exposition sécurisée des données** : les contrôleurs REST ne renvoient **jamais** d'entités JPA brutes afin d'empêcher les fuites de champs sensibles (tels que `motDePasse`) et les erreurs de sérialisation Jackson.
- **Seed idempotent piloté par profil** : `DataInitializer` initialise par défaut le compte administrateur sécurisé et protège les fixtures de démonstration derrière la propriété `APP_SEED_ENABLED`.

---

<div class="page-break"></div>

# Chapitre 3 — Conception UML (Diagrammes commentés)

Conformément aux exigences du projet, l'ensemble des diagrammes UML ci-dessous adopte une **notation académique monochrome unifiée** (traits noirs orthogonaux, compartiments stricts, sans ombres ni lignes croisées) et chaque diagramme est accompagné d'une analyse précisant **ce qu'il représente** et **pourquoi cette conception a été retenue**.

## 3.1 Diagramme de cas d'utilisation

<figure class="uml-figure">
  <img src="../uml/UseCase.svg" alt="Diagramme de cas d'utilisation" />
  <figcaption><strong>Figure 3.1</strong> — Diagramme de cas d'utilisation global (3 acteurs : Étudiant, Administrateur, Enseignant).</figcaption>
</figure>

- **Ce qu'il représente :** le périmètre fonctionnel complet de la plateforme découpé en trois espaces distincts (*Espace Étudiant — Suivi Stagiaire*, *Espace Administrateur — Gestion & Pilotage*, *Espace Enseignant — Encadrement & Suivi*) et un noyau commun `S'authentifier (Session SSR / JWT REST)` placé dans un couloir central ouvert.
- **Pourquoi cette conception a été retenue :** regrouper chaque rôle dans son propre package reflète fidèlement le découpage RBAC (`ROLE_ETUDIANT`, `ROLE_ADMIN`, `ROLE_ENSEIGNANT`) de `SecurityConfig` et des contrôleurs. La mutualisation de l'authentification évite la duplication par canal (SSR vs REST), tandis que la relation locale `«extend»` entre `Soumettre une étape pour validation` et `Déclarer l'avancement d'une étape` modélise la possibilité d'enregistrer un brouillon (`EN_COURS`) avant la soumission définitive (`SOUMISE`).

---

## 3.2 Diagramme de paquetages multi-couches

<figure class="uml-figure">
  <img src="../uml/packages-multicouche.svg" alt="Diagramme de paquetages multi-couches" />
  <figcaption><strong>Figure 3.2</strong> — Architecture logique en paquetages multi-couches et couches transverses.</figcaption>
</figure>

- **Ce qu'il représente :** l'organisation réelle des paquetages du dépôt (`frontend-csr`, `templates/`, `controller.api`, `controller.mvc`, `dto`, `mapper`, `service`, `service.impl`, `repository`, `entity`) ainsi que la colonne transverse (`security` & `security.jwt`, `config`, `exception`).
- **Pourquoi cette conception a été retenue :** les flèches de dépendance `«use»` rendent visible et vérifiable la règle architecturale centrale : les contrôleurs MVC et REST dépendent **exclusivement** des interfaces `*Service` (jamais des `*Repository`), et les contrôleurs REST passent systématiquement par `dto` et `mapper`. Cette séparation a permis à 3 développeurs de travailler en parallèle sur `controller.mvc/`, `controller.api/`/`frontend-csr/` et `service/`/`entity/` avec un minimum de conflits Git.

---

<div class="page-break"></div>

## 3.3 Diagramme de classes (Modèle d'entités JPA)

<figure class="uml-figure">
  <img src="../uml/classes-mvc-ssr.svg" alt="Diagramme de classes entités JPA" />
  <figcaption><strong>Figure 3.3</strong> — Diagramme de classes du modèle de domaine JPA (entités, profil Administrateur et 6 énumérations).</figcaption>
</figure>

- **Ce qu'il représente :** les **8 entités métier persistées** (`Utilisateur`, `Etudiant`, `Enseignant`, `Entreprise`, `Stage`, `EtapeProgression`, `ReunionSuivi`, `Livrable`, `Observation`), le profil `Administrateur «role profile»` rattaché à `ROLE_ADMIN`, ainsi que les **6 énumérations** métier disposées en bandeau inférieur (`StatutStage`, `StatutEtape`, `StatutReunion`, `TypeLivrable`, `TypeObservation` et `Role`).
- **Pourquoi cette conception a été retenue :** la hiérarchie d'héritage `JOINED` autour de `Utilisateur` factorise les identifiants d'authentification (`email`, `motDePasse`, `role`) tout en conservant des tables spécialisées propres pour `Etudiant` et `Enseignant`. Les relations de composition depuis `Stage` vers les 4 entités de suivi (`EtapeProgression`, `ReunionSuivi`, `Livrable`, `Observation`) garantissent l'intégrité du cycle de vie d'un stage (suppression en cascade maîtrisée et recalcul déterministe de la progression globale).

---

## 3.4 Diagramme de séquence SSR (Thymeleaf, Session, CSRF & PRG)

<figure class="uml-figure">
  <img src="../uml/sequence-ssr.svg" alt="Diagramme de séquence SSR" />
  <figcaption><strong>Figure 3.4</strong> — Scénario SSR : déclaration d'avancement d'une étape (POST/Redirect/Get, CSRF et Anti-IDOR).</figcaption>
</figure>

- **Ce qu'il représente :** le cycle complet d'une requête **SSR** initiée par un étudiant lorsqu'il soumet son avancement à `100 %` (`POST /etudiant/{id}/etapes/{etapeId}/avancement`), suivi du rechargement HTML (`GET /etudiant/{id}/stage`) avec bannière de confirmation flash.
- **Pourquoi cette conception a été retenue :** ce flux démontre trois garde-fous complémentaires : (1) la validation préalable par la `SecurityFilterChain @Order(2)` (session `JSESSIONID`, `ROLE_ETUDIANT` et jeton `_csrf`, rejet `403` en cas d'anomalie), (2) le contrôle **anti-IDOR** dans `MvcSecuritySupport` avant toute écriture en base, et (3) le pattern **PRG (`302 Found` → `GET`)** avec `JOIN FETCH` sous `open-in-view: false`, empêchant toute double soumission et toute `LazyInitializationException`.

---

<div class="page-break"></div>

## 3.5 Diagramme de séquence CSR (Angular 19, API REST & JWT)

<figure class="uml-figure">
  <img src="../uml/sequence-csr.svg" alt="Diagramme de séquence CSR Angular et JWT" />
  <figcaption><strong>Figure 3.5</strong> — Scénario CSR : authentification JWT stateless et validation d'étape via API REST.</figcaption>
</figure>

- **Ce qu'il représente :** en deux séquences distinctes, l'obtention du jeton JWT via `POST /api/auth/login` puis la validation d'une étape par un enseignant (`PATCH /api/etapes/{etapeId}/valider`) avec injection automatique de l'en-tête `Authorization: Bearer <JWT>` par `JwtInterceptor`.
- **Pourquoi cette conception a été retenue :** contrairement au SSR, l'API REST est totalement **stateless** (zéro session HTTP, zéro CSRF) et protégée par la chaîne `@Order(1)` et `JwtAuthenticationFilter`. La réponse traverse `SuiviMapper` afin de ne retourner qu'un `EtapeResponseDTO` strict, permettant à Angular 19 de mettre à jour réactivement le DOM sans recharger la page.

---

## 3.6 Diagramme de déploiement Docker Compose

<figure class="uml-figure">
  <img src="../uml/deploiement-docker.svg" alt="Diagramme de déploiement Docker Compose" />
  <figcaption><strong>Figure 3.6</strong> — Topologie physique de déploiement conteneurisé via Docker Compose (`stages-network`).</figcaption>
</figure>

- **Ce qu'il représente :** le nœud client (`Navigateur Web`) communiquant avec les 4 conteneurs hébergés sur le moteur Docker (`gestion-stages-frontend` Nginx `4200:80`, `gestion-stages-backend` Spring Boot `8080:8080`, `gestion-stages-phpmyadmin` `8082:80` et `gestion-stages-mysql` `mysql:8.4` `3307:3306`) isolés dans le réseau bridge `stages-network`, avec persistance des données sur le volume `mysql_data`.
- **Pourquoi cette conception a été retenue :** cette topologie reproduit un environnement de production réaliste en une seule commande (`docker compose up --build -d`). Le reverse-proxy Nginx supprime les problèmes de CORS en production en relayant `/api/**` vers `backend:8080`, tandis que les `healthcheck` combinés à `depends_on: condition: service_healthy` garantissent un démarrage ordonné et fiable (`mysql` → `backend`/`phpmyadmin` → `frontend`).

---

<div class="page-break"></div>

# Chapitre 4 — Réalisation Technique

## 4.1 Interface Web SSR (Spring MVC, Thymeleaf & Bootstrap 5)

L'interface **Server-Side Rendering** est construite autour d'une architecture de templates modulaire garantissant l'homogénéité visuelle entre les trois espaces métiers :

- **Layout global (`templates/layout/base.html`)** : coque HTML5 réutilisable (`layout(title, activePage, content)`) assemblant `head.html`, `navbar.html`, `sidebar.html` (desktop + offcanvas mobile), `alerts.html`, `badges.html` et `footer.html`.
- **Charte graphique (`static/css/app.css`)** : identité visuelle IIT (`--iit-primary: #0d3b66`, `--iit-secondary: #1d5fa7`), cartes d'acteurs interactives et badges sémantiques en français pour `StatutStage`, `StatutEtape` et `StatutReunion`.
- **9 contrôleurs MVC (`tn.iit.stages.controller.mvc`)** :

| Contrôleur MVC | Préfixe URL | Responsabilités clés |
| :--- | :--- | :--- |
| `HomeMvcController` | `/` | Page d'accueil avec cartes d'accès aux 3 espaces métiers. |
| `AuthMvcController` | `/login`, `/register`, `/error/403` | Connexion SSR, inscription étudiant/enseignant, redirections anti-IDOR. |
| `AdminEtudiantMvcController` | `/admin/etudiants` | CRUD complet et recherche `?q=...` des étudiants. |
| `AdminEnseignantMvcController` | `/admin/enseignants` | CRUD complet et recherche `?q=...` des enseignants. |
| `AdminEntrepriseMvcController` | `/admin/entreprises` | CRUD complet, recherche et fiche détail avec stages accueillis. |
| `AdminStageMvcController` | `/admin/stages` | CRUD stages, filtre par `StatutStage`, affectation inline d'encadrant. |
| `AdminStatistiquesMvcController` | `/admin/statistiques` | KPI globaux (`StatistiquesGlobales`) et répartitions. |
| `EnseignantMvcController` | `/enseignant` | Sélecteur Admin, étudiants affectés, réunions, observations, étapes & validations. |
| `EtudiantMvcController` | `/etudiant` | Sélecteur Admin, fiche stage, état vide propre, avancement `0–100 %`, livrables. |

**Sécurité & robustesse SSR :** tous les formulaires `POST` utilisent `th:action` afin que Thymeleaf injecte le jeton `_csrf`. `MvcSecuritySupport` bloque toute tentative IDOR (`403`), `FlashMessages` met en œuvre le pattern PRG (`302 Redirect`), et `GlobalMvcExceptionHandler` (scopé sur `controller.mvc`) retourne les vues dédiées `400.html`, `404.html` et `500.html` sans jamais interférer avec `/api/**`.

## 4.2 API REST, Sécurité JWT & Documentation OpenAPI

L'API REST exposée sous `/api/**` adopte une architecture **stateless** orientée contrats stricts (`dto` + `mapper`) :

- **Documentation interactive OpenAPI 3 / Swagger UI** : configurée dans `OpenApiConfig` avec groupes (`admin`, `enseignant`, `etudiant`, `all`) et schéma de sécurité `bearerAuth` (JWT), accessible sur `/swagger-ui.html`.
- **Gestion unifiée des erreurs JSON** : `GlobalRestExceptionHandler` (scopé sur `controller.api`) renvoie un objet `ApiError` homogène (`timestamp`, `status`, `error`, `message`, `path`, `validationErrors`) pour les codes `400`, `401`, `403`, `404`, `409` et `500`.
- **Principaux endpoints REST exposés :**

| Domaine | Méthode & URI | Accès / Rôle | Description |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST /api/auth/login` · `POST /api/auth/register` | Public | Authentification JWT (`AuthResponse`) et inscription. |
| **Auth** | `GET /api/auth/me` | Authentifié | Profil de l'utilisateur courant (`UserInfoDTO`). |
| **Admin** | `GET/POST/PUT/DELETE /api/etudiants[/{id}]` | `ROLE_ADMIN` | CRUD complet et recherche des étudiants. |
| **Admin** | `GET/POST/PUT/DELETE /api/enseignants[/{id}]` | `ROLE_ADMIN` | CRUD complet et recherche des enseignants. |
| **Admin** | `GET/POST/PUT/DELETE /api/entreprises[/{id}]` | `ROLE_ADMIN` | CRUD complet et recherche des entreprises. |
| **Admin** | `GET/POST/PUT/DELETE /api/stages[/{id}]` | `ROLE_ADMIN` | CRUD des stages et filtrage par statut. |
| **Admin** | `PATCH /api/stages/{id}/affecter` | `ROLE_ADMIN` | Affectation / réaffectation d'un enseignant encadrant. |
| **Admin** | `GET /api/statistiques` | `ROLE_ADMIN` | KPI globaux et répartitions (`StatistiquesDTO`). |
| **Enseignant** | `GET /api/enseignants/{id}/stages` | `ENSEIGNANT` / `ADMIN` | Liste des stages encadrés. |
| **Enseignant** | `GET/POST /api/stages/{id}/reunions` | `ENSEIGNANT` / `ADMIN` | Consultation et planification des réunions. |
| **Enseignant** | `GET/POST /api/stages/{id}/observations` | `ENSEIGNANT` / `ADMIN` | Consultation et ajout d'observations. |
| **Enseignant** | `PATCH/PUT /api/etapes/{id}/valider` | `ENSEIGNANT` / `ADMIN` | Validation ou renvoi à correction d'une étape. |
| **Étudiant** | `GET /api/etudiants/{id}/stage` | `ETUDIANT` / `ADMIN` | Fiche complète de suivi du stage. |
| **Étudiant** | `PATCH /api/etapes/{id}/avancement` | `ETUDIANT` / `ADMIN` | Déclaration d'avancement (`0–100 %`) et soumission. |
| **Étudiant** | `POST/DELETE /api/stages/{id}/livrables[/{lid}]` | `ETUDIANT` / `ADMIN` | Dépôt et suppression des livrables. |

**Authentification JWT stateless (`security/jwt/`) :** `JwtService` signe les jetons en **HMAC-SHA256** avec durée de vie configurable (`APP_JWT_EXPIRATION_MS`, 24 h par défaut) et secret externalisé (`APP_JWT_SECRET`). `JwtAuthenticationFilter` extrait et valide l'en-tête `Authorization: Bearer <token>` et alimente le `SecurityContextHolder` à chaque requête.

## 4.3 Interface CSR Angular 19 (`frontend-csr/`)

Le frontend **Angular 19** (composants *standalone*, build reproductible via `package-lock.json`) offre une parité fonctionnelle et visuelle complète avec l'interface Thymeleaf SSR :

- **Noyau (`core/`) :**
  - `ApiService` : client HTTP centralisé basé sur `environment.apiUrl` (`/api` derrière Nginx en Docker, `http://localhost:8080/api` en développement).
  - `AuthService` : gestion du cycle de vie JWT (connexion, inscription, profil `/api/auth/me`, déconnexion).
  - `jwtInterceptor` : injecte automatiquement `Authorization: Bearer <JWT>` sur chaque appel API sortant.
  - `authGuard` & `roleGuard` : protègent les routes `/admin`, `/enseignant` et `/etudiant` contre tout accès non autorisé.
- **Modules fonctionnels (`features/`) :** `HomeComponent`, `LoginComponent`, `RegisterComponent`, `AdminDashboardComponent` (CRUD complet incluant création/édition de stages), `EnseignantDashboardComponent` et `EtudiantDashboardComponent`.
- **Thème unifié :** alignment des couleurs, cartes, tableaux, en-têtes et formulaires Angular sur la charte Bootstrap 5 de l'application SSR (PR `#83` et `#87`).

---

<div class="page-break"></div>

# Chapitre 5 — Collaboration et Intégration GitHub

## 5.1 Stratégie de branches Gitflow et Conventional Commits

L'équipe a appliqué une stratégie **Gitflow adaptée** afin de paralléliser efficacement les trois couches techniques tout en maintenant la branche `main` stable :

- **`main`** : branche de production et de release (`v0.1.0-sprint1` puis `v1.0.0`).
- **`develop`** : branche d'intégration continue regroupant les PR validées.
- **Branches de travail** créées depuis `develop` : `setup/s1-...`, `feature/s<n>-...`, `fix/s<n>-...`, `chore/s<n>-...`, `docs/s4-...`.
- **Conventional Commits** : chaque commit respecte la nomenclature `type(scope): description (#XX)`, reliant directement l'historique Git aux issues GitHub.

## 5.2 Répartition des responsabilités (`CODEOWNERS` & 42 issues)

Le dépôt exploite `.github/CODEOWNERS` et répartit **42 issues (14 par membre)** de manière parfaitement équilibrée :

| Membre | Handle GitHub | Périmètre propriétaire | Issues | Sprints clés |
| :--- | :--- | :--- | :---: | :--- |
| **Yassine Guermazi** | `@YassineGuermazi` | `entity/`, `repository/`, `service/`, `security/`, Docker & config | 14 | Sprints 1 & 4 |
| **Youssef Trabelsi** | `@yousseftrabelsii` | `controller/api/`, `dto/`, `mapper/`, `security/jwt/`, `frontend-csr/` | 14 | Sprints 2 & 4 |
| **Mahdi Zouari** | `@mahdizouari` | `controller/mvc/`, `templates/`, `static/`, `GlobalMvcExceptionHandler`, UML & Rapport | 14 | Sprints 3 & 4 |

## 5.3 Pilotage Agile (GitHub Projects & 4 Milestones)

Le suivi de projet s'appuie sur le tableau Kanban **GitHub Projects** (*Gestion des Stages — IIT (4 Sprints)*) structuré autour de **4 milestones** :

1. **Sprint 1** : Socle Spring Boot 3.4, MySQL (XAMPP / Docker), entités JPA, services métier et sécurité core (`v0.1.0-sprint1`).
2. **Sprint 2** : API REST, DTO/Mappers, Swagger/OpenAPI, authentification JWT et interface CSR Angular 19.
3. **Sprint 3** : Interface Web SSR Spring MVC + Thymeleaf + Bootstrap 5, session/CSRF/anti-IDOR et tests `MockMvc`.
4. **Sprint 4** : Docker Production multi-stage, parité CSR/SSR, diagrammes UML monochromes commentés, rapport final et release `v1.0.0`.

## 5.4 Historique réel des Pull Requests et livraisons

| Membre | PRs notables fusionnées dans `develop` | Contenu livré |
| :--- | :--- | :--- |
| **Yassine Guermazi** | `#43`–`#55` | Init Spring Boot, 8 entités JPA, Security Core & double `SecurityFilterChain`, tests `@DataJpaTest`/services, release `v0.1.0-sprint1`. |
| **Mahdi Zouari** | `#56`–`#64`, `#69`, `#71`, `#79`, `#80`, `#88` | Layout Thymeleaf, erreurs MVC, login/403/CSRF/anti-IDOR, Admin/Enseignant/Étudiant SSR, tests `MockMvc` end-to-end, Ch. 1/4/5, suite complète des **6 diagrammes UML monochromes**. |
| **Youssef Trabelsi** | `#65`–`#68`, `#70`, `#72`–`#78`, `#83`–`#87` | API REST complète, Swagger, JWT & guards Angular 19, `package-lock.json`, thème CSR aligné SSR, seed admin-only, correction warning `NG8102`, création/édition stages CSR. |

> *Traçabilité :* GitHub ne fermant automatiquement `Closes #N` que lors d'une fusion vers la branche par défaut (`main`), les issues terminées vers `develop` ont été fermées explicitement via `gh issue close` avec référence au numéro de PR.

## 5.5 Prévention et résolution des problèmes d'intégration

1. **Isolation des contextes H2 (PR `#58`)** : `GlobalMvcExceptionHandlerTest` (`@Import` d'un contrôleur dédié) partageait la même base H2 en mémoire que `SecurityCoreTest`. L'isolation sur `jdbc:h2:mem:mvc_error_test;DB_CLOSE_DELAY=-1` a résolu l'interférence définitivement.
2. **Harmonisation d'attribut JPA (PR `#61`)** : correction de `stage.sujet` → `stage.titre` dans `admin/entreprises/detail.html`, vérifiée par `AdminStageStatistiquesMvcTest`.
3. **Alignement des tests après évolution fonctionnelle (branche `docs/s4-final-delivery`)** : la PR `#87` ayant retiré le bloc *« Progression moyenne globale »* de `admin/statistiques.html`, l'exécution live de `mvn test` avant assemblage du rapport final a immédiatement détecté une assertion obsolète dans `AdminStageStatistiquesMvcTest` (97/98). La mise à jour de l'assertion vers le KPI actif (`"Sans encadrant"`) a rétabli la suite verte à **98/98 (`BUILD SUCCESS`)**.
4. **Casse des fichiers UML sous Linux/GitHub (PR `#79` & `#88`)** : alignement strict des liens Markdown sur la casse exacte (`UseCase.svg`, `packages-multicouche.svg`, `deploiement-docker.svg`, `sequence-ssr.svg`, `sequence-csr.svg`).

---

<div class="page-break"></div>

# Chapitre 6 — Tests Automatisés, Conteneurisation Docker et Déploiement

## 6.1 Stratégie de tests et résultats vérifiés (`mvn test`)

La stratégie de qualité repose sur une pyramide de tests automatisés exécutée sur base **H2 en mémoire** (`application-test.yml`), garantissant des exécutions rapides, reproductibles et indépendantes de MySQL :

| Couche testée | Outils / Annotations | Périmètre couvert |
| :--- | :--- | :--- |
| **Persistance JPA** | `@DataJpaTest` | Contraintes d'unicité, relations, `JOIN FETCH`, requêtes dérivées. |
| **Services métier** | JUnit 5 + Spring Boot Test | Règles métier (progression globale, verrouillage `VALIDEE`, doublons, affectations). |
| **Sécurité Core & Inscription** | `SecurityCoreTest`, `RegistrationTest` | Double `SecurityFilterChain`, BCrypt, RBAC, flux d'inscription. |
| **API REST & JWT** | `RestApiSecurityAndCrudTest` (`MockMvc`) | Authentification JWT, erreurs `401`/`403`, CRUD JSON DTO. |
| **Interface SSR Thymeleaf** | 11 classes `MockMvc` (`controller/mvc/`) | Pages `200`/`400`/`403`/`404`/`500`, PRG, CSRF, anti-IDOR et parcours end-to-end. |

**Résultat global exécuté en local sur `docs/s4-final-delivery` (`JAVA_HOME=/usr/lib/jvm/java-21-temurin-jdk mvn test`) :**

```text
[INFO] Tests run: 98, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## 6.2 Conteneurisation multi-stage Docker

Afin de produire des images **légères, reproductibles et sécurisées**, les deux applications utilisent des `Dockerfile` multi-stage :

- **Backend Spring Boot (`backend/Dockerfile`)** :
  - *Stage `build`* : `maven:3.9.9-eclipse-temurin-21-alpine` — mise en cache hors-ligne des dépendances (`mvn dependency:go-offline`) puis packaging du JAR (`mvn clean package -DskipTests`).
  - *Stage `runtime`* : `eclipse-temurin:21-jre-alpine` — création et exécution sous un utilisateur **non-root** (`appuser:appgroup`), flags mémoire conteneur (`-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0`), exposition du port `8080` et `HEALTHCHECK` interrogeant `/actuator/health`.
- **Frontend Angular 19 (`frontend-csr/Dockerfile` + `nginx.conf`)** :
  - *Stage `build`* : `node:22-alpine` — installation des dépendances et compilation de production (`npm run build:prod`).
  - *Stage `runtime`* : `nginx:1.27-alpine` — service des fichiers statiques compressés (`gzip`), en-têtes de sécurité (`X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`), fallback SPA (`try_files $uri $uri/ /index.html`), **reverse-proxy `/api/` → `http://backend:8080/api/`** et endpoint léger `/nginx-health`.

## 6.3 Orchestration Docker Compose et procédure d'installation

Le fichier `docker-compose.yml` orchestre l'intégralité de la pile applicative sur le réseau privé `stages-network` :

| Service | Conteneur | Image / Build | Ports (Hôte:Conteneur) | Dépendance & Healthcheck |
| :--- | :--- | :--- | :--- | :--- |
| **`mysql`** | `gestion-stages-mysql` | `mysql:8.4` | `3307:3306` | `mysqladmin ping` (volume `mysql_data`) |
| **`phpmyadmin`** | `gestion-stages-phpmyadmin` | `phpmyadmin:5` | `8082:80` | `depends_on: mysql (healthy)` |
| **`backend`** | `gestion-stages-backend` | `./backend/Dockerfile` | `8080:8080` | `depends_on: mysql (healthy)` · `/actuator/health` |
| **`frontend`** | `gestion-stages-frontend` | `./frontend-csr/Dockerfile` | `4200:80` | `depends_on: backend (healthy)` · `/nginx-health` |

### Procédure d'installation et de lancement (en 2 étapes)

```bash
# 1. Cloner le dépôt et (optionnel) personnaliser les variables d'environnement
git clone https://github.com/YassineGuermazi/gestion-stages.git
cd gestion-stages
cp .env.example .env

# 2. Construire et démarrer l'ensemble de la stack en arrière-plan
docker compose up --build -d
docker compose ps
```

### Points d'accès une fois la stack démarrée

| Interface | URL locale |
| :--- | :--- |
| **Application CSR (Angular 19 via Nginx)** | `http://localhost:4200` |
| **Application SSR (Spring MVC / Thymeleaf)** | `http://localhost:8080` |
| **Documentation API REST (Swagger UI)** | `http://localhost:8080/swagger-ui.html` |
| **Administration Base de données (phpMyAdmin)** | `http://localhost:8082` |

---

<div class="page-break"></div>

# Conclusion Générale et Perspectives

## Bilan du projet

Ce projet a permis de concevoir, implémenter, tester et conteneuriser une **plateforme complète de gestion des stages et du suivi des étudiants** répondant intégralement au cahier des charges de la 3ème année Génie Logiciel à l'IIT Sfax :

- **Architecture propre et maintenable** : séparation stricte en couches (`controller` → `service` → `repository` → `entity`), réutilisation intégrale du socle métier entre **Thymeleaf (SSR)** et **Angular 19 (CSR)**, et documentation UML exhaustive (6 diagrammes monochromes commentés).
- **Sécurité de bout en bout** : double `SecurityFilterChain` Spring Security 6 étanche (JWT stateless HMAC-SHA256 sur `/api/**`, Session HTTP + CSRF sur `/**`), hachage **BCrypt**, RBAC à 3 rôles et protection **anti-IDOR** côté serveur.
- **Qualité logicielle et DevOps** : suite de **98 tests automatisés au vert (`BUILD SUCCESS`)**, workflow Gitflow structuré sur **42 issues / 4 sprints** avec Pull Requests documentées, et déploiement reproductible en une commande via **Docker Compose** (images multi-stage Alpine, utilisateur non-root, `healthchecks` et volume persistant MySQL 8.4).

## Perspectives d'évolution

Plusieurs évolutions fonctionnelles et techniques peuvent prolonger cette version `v1.0.0` :

1. **Stockage objet des livrables** : remplacer le dépôt par URL/référence par un téléversement binaire sécurisé vers un serveur compatible S3 (**MinIO** ou **AWS S3**) avec contrôle de type MIME et antivirus.
2. **Notifications automatisées** : intégrer l'envoi d'e-mails (`Spring Mail` / file asynchrone) lors de la planification d'une réunion, d'une soumission d'étape ou d'un renvoi à correction.
3. **Export PDF de la fiche de suivi et de l'attestation de stage** : génération dynamique côté serveur pour l'administration et le jury de soutenance.
4. **Intégration continue & observabilité avancée** : pipeline GitHub Actions exécutant `mvn test`, `ng build` et l'analyse statique (Checkstyle / SonarQube) sur chaque PR, complété par des métriques Prometheus / Grafana.
5. **Refresh tokens JWT et révocation** : ajouter un mécanisme de *refresh token* stocké côté serveur ou en cookie `HttpOnly` pour renforcer encore la sécurité de la SPA Angular.
