# Chapitre 4 — Réalisation Technique : Interface Web SSR (Spring MVC & Thymeleaf)

## 4.1 Architecture visuelle modulaire (Thymeleaf & Bootstrap 5)

L'interface web **Server-Side Rendering (SSR)** a été construite autour d'une architecture de templates modulaire garantissant l'homogénéité visuelle et la réutilisabilité entre les trois espaces métiers (*Administrateur*, *Enseignant*, *Étudiant*).

- **Layout global (`templates/layout/base.html`)** : définit la coque HTML5 commune (`layout(title, activePage, content)`) intégrant automatiquement la barre de navigation supérieure, la barre latérale responsive, la zone d'alertes flash, le contenu principal et le pied de page.
- **Fragments réutilisables (`templates/fragments/`)** :
  - `head.html` : métadonnées UTF-8/viewport, titre dynamique, Bootstrap 5.3.3 CSS, Bootstrap Icons 1.11.3 et feuille de style personnalisée `/css/app.css`.
  - `navbar.html` : barre de navigation collante, bouton offcanvas mobile, lien de connexion (anonyme) ou badge d'identité + rôle et formulaire `POST /logout` protégé CSRF (authentifié).
  - `sidebar.html` : menu latéral desktop et menu offcanvas mobile partageant le même fragment `sidebarContent`, avec surbrillance de la page active (`activePage`).
  - `alerts.html` : affichage des bannières Bootstrap dismissibles pour les attributs flash (`successMessage`, `errorMessage`, `warningMessage`, `infoMessage`).
  - `badges.html` : badges sémantiques en français pour `StatutStage`, `StatutEtape` et `StatutReunion`.
  - `footer.html` : pied de page IIT, lien vers Swagger UI et bundle JavaScript Bootstrap 5.3.3.
- **Charte graphique (`static/css/app.css`)** : palette académique IIT (`--iit-primary: #0d3b66`, `--iit-secondary: #1d5fa7`), cartes d'acteurs interactives, en-têtes de tableaux harmonisés et barres de progression arrondies.

---

## 4.2 Contrôleurs Spring MVC, formulaires PRG et validation serveur

Les **9 contrôleurs MVC** du package `tn.iit.stages.controller.mvc` respectent strictement la séparation des couches en n'appelant que les interfaces `*Service` :

| Contrôleur | Préfixe URL | Responsabilités |
| :--- | :--- | :--- |
| `HomeMvcController` | `/` | Page d'accueil avec cartes d'accès rapide aux 3 espaces métiers. |
| `AuthMvcController` | `/login`, `/error/403`, `/access-denied`, `/enseignant/mes-etudiants`, `/etudiant/mon-stage` | Authentification SSR, page d'accès refusé et redirections anti-IDOR. |
| `AdminEtudiantMvcController` | `/admin/etudiants` | CRUD complet et recherche `?q=...` des étudiants. |
| `AdminEnseignantMvcController` | `/admin/enseignants` | CRUD complet et recherche `?q=...` des enseignants. |
| `AdminEntrepriseMvcController` | `/admin/entreprises` | CRUD complet, recherche et fiche détail avec stages accueillis. |
| `AdminStageMvcController` | `/admin/stages` | CRUD stages, filtre par `StatutStage`, affectation/réaffectation inline d'encadrant. |
| `AdminStatistiquesMvcController` | `/admin/statistiques` | Tableau de bord KPI (`StatistiquesGlobales`). |
| `EnseignantMvcController` | `/enseignant` | Sélecteur (Admin), étudiants affectés, fiche de suivi complète, réunions, observations, étapes & validations. |
| `EtudiantMvcController` | `/etudiant` | Sélecteur (Admin), fiche stage & état vide propre, déclaration d'avancement (`0–100 %`), dépôt/suppression de livrables. |

**Validation & pattern Post/Redirect/Get (PRG)** :

- Tous les formulaires métier exploitent `@Valid` associé à `BindingResult`. En cas d'erreur de saisie, le formulaire est réaffiché (`200 OK`) avec les classes Bootstrap `is-invalid` / `invalid-feedback` sans perte des valeurs déjà saisies.
- Après chaque écriture réussie, l'application suit le pattern **PRG** : elle enregistre un message dans `RedirectAttributes` via la classe utilitaire `FlashMessages`, puis renvoie un `302 Redirect` afin d'éviter toute double soumission au rafraîchissement du navigateur.

---

## 4.3 Gestion centralisée et isolée des erreurs SSR

La classe `GlobalMvcExceptionHandler` (`tn.iit.stages.exception`) est annotée :

```java
@ControllerAdvice(basePackages = "tn.iit.stages.controller.mvc")
```

Ce ciblage explicite garantit qu'elle **n'interfère jamais** avec le `GlobalRestExceptionHandler` (réponses JSON sur `/api/**`). Elle traduit chaque type d'exception en page HTML stylisée réutilisant `layout/base.html` :

- `ResourceNotFoundException` → HTTP `404` (`templates/error/404.html`).
- `BusinessRuleException`, `IllegalArgumentException`, erreurs de paramètres → HTTP `400` (`templates/error/400.html`).
- `DuplicateResourceException` → HTTP `409` (`templates/error/400.html`).
- Exception inattendue (`Exception`) → HTTP `500` (`templates/error/500.html`) avec message générique sans fuite de stack trace (les exceptions Spring Security `AccessDeniedException` et `AuthenticationException` sont explicitement relancées).

L'attribut de modèle `errorDetail` est volontairement distinct de `errorMessage` (réservé à `fragments/alerts.html`) afin d'éviter l'affichage en double du message d'erreur sur les pages d'erreur.

---

## 4.4 Sécurité SSR : Session, CSRF, RBAC (`sec:authorize`) et anti-IDOR

La chaîne de sécurité `@Order(2)` (`SecurityConfig`) protège l'ensemble de l'interface SSR :

1. **Authentification par session HTTP** : page personnalisée `templates/auth/login.html` (`POST /login`) affichant des alertes claires sur `?error=true` et `?logout=true`. La déconnexion est exclusivement réalisée par un `<form method="post" th:action="@{/logout}">` invalidant la session et supprimant le cookie `JSESSIONID`.
2. **Protection CSRF active** : tous les formulaires `POST` (CRUD, affectations, réunions, observations, validations, avancement, livrables, login, logout) utilisent `th:action="@{...}"`, permettant à Thymeleaf d'injecter automatiquement le champ caché `_csrf`. Toute requête `POST` dépourvue de jeton valide est rejetée par HTTP `403`.
3. **Affichage dynamique par rôle (`sec:authorize`)** : grâce à `thymeleaf-extras-springsecurity6`, `navbar.html`, `sidebar.html` et `index.html` adaptent dynamiquement les menus, badges et cartes selon les rôles (`ROLE_ADMIN`, `ROLE_ENSEIGNANT`, `ROLE_ETUDIANT`).
4. **Contrôle anti-IDOR** : le composant `MvcSecuritySupport` vérifie que l'identifiant demandé dans l'URL (`/enseignant/{id}/...` ou `/etudiant/{id}/...`) correspond bien à l'utilisateur connecté via `CustomUserDetails.getEnseignantId()` / `getEtudiantId()` (sauf `ROLE_ADMIN`), et bloque tout accès croisé par `AccessDeniedException` (`403`). `MvcUserContextAdvice` injecte automatiquement ces identifiants dans toutes les vues MVC.

---

## 4.5 Diagrammes UML de la couche MVC / SSR

### Diagramme de classes — Couche MVC / SSR

![Diagramme de classes — Couche MVC / SSR](../uml/classes-mvc-ssr.svg)

*Source éditable : [`docs/uml/classes-mvc-ssr.puml`](../uml/classes-mvc-ssr.puml).*

**Commentaire justificatif** : ce diagramme met en évidence la discipline architecturale retenue pour la couche SSR. Tous les contrôleurs dépendent **exclusivement des interfaces de service** (`*Service`) et ne référencent jamais les `Repository` JPA directement, ce qui garantit un découplage total et la réutilisation de la même logique métier entre SSR et API REST. La séparation des préoccupations transverses (`MvcSecuritySupport` pour l'anti-IDOR, `MvcUserContextAdvice` pour le contexte de navigation, `FlashMessages` pour le PRG et `GlobalMvcExceptionHandler` scopé pour les erreurs HTML) garde les contrôleurs concis et faciles à tester.

### Diagramme de séquence — Scénario SSR (Déclaration d'avancement PRG)

![Diagramme de séquence — Scénario SSR](../uml/sequence-ssr.svg)

*Source éditable : [`docs/uml/sequence-ssr.puml`](../uml/sequence-ssr.puml).*

**Commentaire justificatif** : ce diagramme retrace un cycle complet SSR lors de la déclaration d'avancement d'une étape par un étudiant. Il illustre trois décisions majeures de conception : (1) le filtrage systématique en amont par la `SecurityFilterChain` `@Order(2)` (session, rôle et jeton `_csrf`), (2) la vérification anti-IDOR dans `MvcSecuritySupport` avant toute écriture métier, et (3) le pattern **Post/Redirect/Get** (`302 Found` suivi d'un `GET` chargeant `StageSuiviComplet` via `JOIN FETCH` avec `open-in-view: false`), qui prévient les doubles soumissions tout en assurant un rendu Thymeleaf sans `LazyInitializationException`.

---

## 4.6 Tests automatisés `MockMvc`

La couche SSR est couverte par **11 classes de tests `MockMvc`** au sein de `backend/src/test/java/tn/iit/stages/controller/mvc/` :

| Classe de test | Périmètre vérifié |
| :--- | :--- |
| `HomeMvcControllerTest` | Page `/` anonyme, service statique `/css/app.css`, formulaire `/logout` + `_csrf`. |
| `GlobalMvcExceptionHandlerTest` | Pages `404`, `400`, `409`, `500` (sans fuite), flash PRG et isolation JSON `/api/**`. |
| `AuthMvcSecurityTest` | Page `/login`, alertes `?error`/`?logout`, CSRF `403`, auth BCrypt, `403`, `sec:authorize`, anti-IDOR. |
| `AdminEtudiantEnseignantMvcTest` | CRUD, recherche `?q`, `@Valid`, doublons, RBAC `403` et CSRF `403` (Étudiants & Enseignants). |
| `AdminEntrepriseMvcTest` | CRUD, recherche, fiche détail, validation `@Valid`, RBAC `403` et CSRF `403`. |
| `AdminStageStatistiquesMvcTest` | CRUD stages, filtre statut, dates invalides, affectation enseignant, `stage.titre` et KPIs. |
| `EnseignantMvcControllerTest` | Garde de rôle `403`, sélecteur Admin, redirection enseignant et anti-IDOR `403`. |
| `EnseignantActionsMvcTest` | Planification/édition/clôture de réunions, observations, création & validation/renvoi d'étapes. |
| `EtudiantMvcControllerTest` | Garde de rôle `403`, sélecteur Admin, redirection étudiant, anti-IDOR et état vide sans `500`. |
| `EtudiantActionsMvcTest` | Avancement `0–100 %`, soumission, verrouillage `VALIDEE`, dépôt/suppression de livrables. |
| `SsrEndToEndFlowMvcTest` | Vérification des routes/modèles, matrice RBAC/CSRF et scénario complet Étudiant → Enseignant → Admin. |

**Résultat global vérifié en local (`mvn clean test`)** : **88 tests exécutés, 0 échec, 0 erreur (`BUILD SUCCESS`)** couvrant l'ensemble du backend (persistance `@DataJpaTest`, services métier, sécurité et contrôleurs MVC).
