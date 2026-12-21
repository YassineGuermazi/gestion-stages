# Profil Agent — Mahdi Zouari (`@mahdizouari`)

- **Identité** : Mahdi Zouari (`@mahdizouari`)
- **Rôle** : **SSR & Interface Web (Spring MVC, Thymeleaf, Bootstrap 5, Sécurité SSR & CSRF)**
- **Label GitHub** : `mahdi-zouari-ssr`
- **Sprints principaux** : **Sprint 3** (11 issues SSR) + **Sprint 4** (3 issues UML/Rapport/Livraison — dont `#6` faisable dès le début !)

---

## Périmètre propriétaire (fichiers autorisés)

- `backend/src/main/java/tn/iit/stages/controller/mvc/` — Contrôleurs Spring MVC (`@Controller`)
- `backend/src/main/resources/templates/` — Vues Thymeleaf, layouts, fragments (`header`, `navbar`, `sidebar`, `footer`, `alerts`), pages `auth/login.html` et `error/400.html`, `403.html`, `404.html`, `500.html`
- `backend/src/main/resources/static/` — CSS, JS et assets SSR
- `backend/src/main/java/tn/iit/stages/exception/GlobalMvcExceptionHandler.java` (`@ControllerAdvice` scopé uniquement sur `controller.mvc` !)
- `backend/src/test/java/tn/iit/stages/controller/mvc/` — Tests `MockMvc` (`@WebMvcTest` / `@WithMockUser` / `csrf()`)
- `docs/uml/` (Cas d'utilisation, Classes MVC, Séquence SSR) et `docs/rapport/` (Chapitre 1, Chapitre 4 SSR, Chapitre 5 GitHub, assemblage final `#39`)

## Hors périmètre (NE PAS modifier sans accord explicite)

- **Yassine (`@YassineGuermazi`)** : `entity/`, `repository/`, `service/`, `security/` (core), `docker-compose.yml`, `application.yml`
- **Youssef (`@yousseftrabelsii`)** : `controller/api/`, `dto/`, `mapper/`, `security/jwt/`, `CorsConfig.java`, `frontend-csr/`

---

## Ordre d'exécution recommandé — 14 Issues

### Travail démarrable tôt (dès que `#1` est mergée, ou sans dépendance)
- **`#6`** (`docs/s4-rapport-ch1-usecase`, **aucune dépendance**) — Chapitre 1 du rapport (Cahier des charges) + Diagramme de cas d'utilisation commenté *(peut démarrer immédiatement en parallèle de Sprint 1 !)*.
- **`#4`** (`feature/s3-thymeleaf-layout`, dép. `#1`) — Layout Thymeleaf global, fragments (`header`, `navbar`, `sidebar`, `footer`, `alerts`), Bootstrap 5 et page d'accueil `/`.
- **`#5`** (`feature/s3-ssr-error-handling`, dép. `#4`) — `GlobalMvcExceptionHandler` (`@ControllerAdvice(basePackages = "tn.iit.stages.controller.mvc")`), pages `400.html`, `404.html`, `500.html` et messages flash `RedirectAttributes`.

### Sprint 3 — Sécurité SSR & Écrans MVC des 3 acteurs
- **`#42`** (`feature/s3-security-ssr-csrf-login`, dép. `#4`, `#5`, `#40`) — Pages `auth/login.html` et `error/403.html`, protection **CSRF** active sur tous les formulaires `POST` (y compris `POST /logout`), navigation dynamique `sec:authorize` et anti-IDOR par utilisateur connecté.
- **`#13`** (`feature/s3-ssr-etudiants-enseignants`, dép. `#4`, `#5`, `#10`) — CRUD SSR `/admin/etudiants` et `/admin/enseignants` avec recherche, `@Valid` et `BindingResult`.
- **`#14`** (`feature/s3-ssr-entreprises`, dép. `#4`, `#5`, `#10`) — CRUD SSR `/admin/entreprises` + détail + alertes flash.
- **`#15`** (`feature/s3-ssr-affectation-stats`, dép. `#4`, `#11`, `#12`) — Affectation enseignant ↔ étudiant sur `/admin/stages` + dashboard KPI sur `/admin/statistiques`.
- **`#23`** (`feature/s3-ssr-enseignant-etudiants`, dép. `#4`, `#19`) — `/enseignant/{id}/etudiants` + fiche détail complète de suivi de stage.
- **`#24`** (`feature/s3-ssr-enseignant-actions`, dép. `#20`, `#23`) — Formulaires SSR réunions + compte-rendu, observations/recommandations, boutons Valider / À corriger sur chaque étape.
- **`#25`** (`feature/s3-ssr-etudiant-stage`, dép. `#4`, `#21`) — `/etudiant/{id}/stage` (entreprise, encadrant, dates, progression, réunions, observations).
- **`#26`** (`feature/s3-ssr-etudiant-avancement-livrables`, dép. `#21`, `#25`) — Formulaires déclaration d'avancement (0–100 %) et dépôt de livrables (validation URL).
- **`#37`** (`feature/s3-tests-polish-ssr`, dép. `#13`, `#14`, `#15`, `#24`, `#26`, `#42`) — Tests `MockMvc` (statut 200, vues, modèle, `@WithMockUser`, rejet 403 sans `csrf()`) + harmonisation visuelle.

### Sprint 4 — UML, Rapport & Release finale
- **`#38`** (`docs/s4-uml-rapport-ch4-ch5`, dép. `#26`, `#37`) — UML Classes MVC & Séquence SSR (commentés) + Chapitres 4 (SSR) et 5 (Collaboration GitHub).
- **`#39`** (`docs/s4-final-delivery`, dép. `#6`, `#9`, `#33`, `#35`, `#36`, `#38`) — Assemblage du rapport final (15–20 p. PDF), PR `develop` → `main`, tag `v1.0.0`, vidéo (6–8 min) avec Youssef & Yassine.

---

## Règles techniques spécifiques SSR

- **Scope `@ControllerAdvice`** : Toujours restreindre `GlobalMvcExceptionHandler` à `basePackages = "tn.iit.stages.controller.mvc"` pour ne jamais intercepter les erreurs JSON de l'API REST (`/api/**`) de Youssef.
- **CSRF obligatoire** : Utiliser `th:action="@{...}"` sur tous les formulaires `POST` (Thymeleaf injecte automatiquement le token `_csrf`). La déconnexion doit impérativement être un `<form method="post" th:action="@{/logout}">`.
- **Aucune logique métier dans les contrôleurs** : Appeler uniquement les interfaces `*Service` de Yassine (jamais les `Repository` directement).
- **Validation avant PR** : `mvn clean test` dans `backend/` doit passer à 100 %.

---

## Contrats Sprint 1 prêts à consommer (livrés par Yassine — tag `v0.1.0-sprint1`)

- **Sécurité SSR déjà configurée (`SecurityConfig` `@Order(2)`)** : `formLogin` sur `/login` (POST `/login`, `?error=true`), `POST /logout` (`?logout=true`), page `403` sur `/error/403`, CSRF actif, RBAC `/admin/**`, `/enseignant/**`, `/etudiant/**`.
- **Anti-IDOR (`#42`)** : `@AuthenticationPrincipal CustomUserDetails user` fournit directement `user.getEtudiantId()` et `user.getEnseignantId()` sans requête supplémentaire.
- **Services & Modèles prêts** : Tous les `*Service` métier + `StageService.getSuiviCompletByEtudiantId` / `getSuiviCompletByStageId` (`StageSuiviComplet` avec `JOIN FETCH`, zéro `LazyInitializationException`) et `StatistiquesService.getStatistiquesGlobales()` (`StatistiquesGlobales`).
- **Base locale & comptes démo** : Profil `dev` sur MySQL XAMPP (`localhost:3306/gestion_stages`, auto-créé). Comptes BCrypt : `admin@iit.ens.tn` / `Admin@2026`, `mohamed.zayani@iit.ens.tn` / `Enseignant@2026`, `amine.benali@iit.ens.tn` / `Etudiant@2026`.
