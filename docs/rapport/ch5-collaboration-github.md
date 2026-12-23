# Chapitre 5 — Collaboration et Intégration GitHub

## 5.1 Stratégie de branches Gitflow et conventions

L'équipe a adopté une stratégie **Gitflow adaptée** afin de paralléliser le développement des trois couches techniques (Core/JPA, REST/CSR Angular, SSR Thymeleaf) tout en préservant la stabilité de la branche principale :

- **`main`** : branche de release stable et protégée (tag `v0.1.0-sprint1` livré en fin de Sprint 1).
- **`develop`** : branche d'intégration continue regroupant les fonctionnalités validées de chaque sprint.
- **Branches de tâches** créées systématiquement à partir de `develop` selon une nomenclature stricte :
  - `setup/s1-...` pour l'initialisation technique ;
  - `feature/s<n>-...` pour les nouvelles fonctionnalités et tests ;
  - `docs/s4-...` pour les diagrammes UML et chapitres du rapport.

Chaque commit suit la convention **Conventional Commits** en référençant explicitement le numéro d'issue GitHub (`feat(scope): ... (#XX)`, `test(scope): ... (#XX)`, `docs(scope): ... (#XX)`), assurant une traçabilité directe entre le code et le backlog.

---

## 5.2 Répartition des responsabilités et `CODEOWNERS`

Pour limiter les conflits Git et responsabiliser chaque développeur, le dépôt s'appuie sur un fichier `.github/CODEOWNERS` et une répartition équilibrée des **42 issues (14 par membre)** sur **4 milestones** :

| Membre | Handle GitHub | Périmètre technique propriétaire | Issues | Sprints principaux |
| :--- | :--- | :--- | :---: | :--- |
| **Yassine Guermazi** | `@YassineGuermazi` | `entity/`, `repository/`, `service/`, `security/` (core), Docker & config | 14 | Sprints 1 & 4 |
| **Youssef Trabelsi** | `@yousseftrabelsii` | `controller/api/`, `dto/`, `mapper/`, `security/jwt/`, `frontend-csr/` (Angular) | 14 | Sprints 2 & 4 |
| **Mahdi Zouari** | `@mahdizouari` | `controller/mvc/`, `templates/`, `static/`, `GlobalMvcExceptionHandler`, UML/Rapport | 14 | Sprints 3 & 4 |

---

## 5.3 Pilotage Agile via GitHub Projects & Milestones

Le projet est organisé sur un tableau Kanban **GitHub Projects** (*Gestion des Stages — IIT (4 Sprints)*) structuré autour de **4 milestones** :

1. **Sprint 1** : Socle Spring Boot 3.4, MySQL (XAMPP / Docker), 8 entités JPA, services métier et sécurité core (`v0.1.0-sprint1`).
2. **Sprint 2** : API REST, DTO/Mappers, Swagger/OpenAPI, authentification JWT et interface CSR Angular.
3. **Sprint 3** : Interface Web SSR Spring MVC + Thymeleaf + Bootstrap 5, sécurité par session/CSRF/anti-IDOR et tests `MockMvc`.
4. **Sprint 4** : Docker Production, diagrammes UML commentés, rapport final (15–20 p.), release `v1.0.0` et vidéo de démonstration.

Chaque issue comporte ses dépendances explicites, le nom exact de sa branche Git, son périmètre technique et sa **Definition of Done (DoD)**. Un template de Pull Request (`.github/pull_request_template.md`) impose la validation de la checklist avant fusion et la référence `Closes #<N>`.

---

## 5.4 Preuves réelles d'intégration : Pull Requests et livraisons

Toutes les fonctionnalités ont été intégrées via des **Pull Requests** documentées avec preuve d'exécution locale (`mvn clean test`). Extrait représentatif des PR fusionnées sur le dépôt `YassineGuermazi/gestion-stages` :

| Membre | PRs fusionnées | Exemples clés |
| :--- | :--- | :--- |
| **Yassine Guermazi** (`@YassineGuermazi`) | `#43`–`#55` | `#43` init Spring Boot (`#1`), `#45` 8 entités JPA (`#3`), `#46` Security Core & double `SecurityFilterChain` (`#40`), `#54` tests `@DataJpaTest`/services (`#31`), `#55` release `v0.1.0-sprint1`. |
| **Mahdi Zouari** (`@mahdizouari`) | `#56`–`#64`, `#69`, `#71`, `#79` | `#56` layout Thymeleaf (`#4`), `#57` gestion erreurs MVC (`#5`), `#58` login/403/CSRF/anti-IDOR (`#42`), `#59`–`#61` Admin CRUD/stats (`#13`–`#15`), `#62`–`#63` espace Enseignant (`#23`–`#24`), `#64`/`#69` espace Étudiant (`#25`–`#26`), `#71` tests `MockMvc` end-to-end & polish (`#37`), `#79` Chapitre 1 & Use Case (`#6`). |
| **Youssef Trabelsi** (`@yousseftrabelsii`) | `#65`–`#68`, `#70`, `#72`–`#78` | `#65` CORS/Swagger/REST errors, `#66` Angular 19 setup (`#8`), `#67`–`#68` REST Admin/Stages/Stats, `#70` JWT & guards Angular, `#72`–`#75` REST/CSR Enseignant & Étudiant + tests Postman, `#76`–`#78` Chapitre 2, Chapitre 4 REST/CSR et exports SVG UML. |

> *Remarque de gouvernance* : les PR fusionnées vers `develop` n'étant pas auto-fermées par GitHub (l'auto-fermeture ne s'applique qu'à la branche par défaut `main`), chaque issue du Sprint 3 et du Sprint 4 (`#4`, `#5`, `#6`, `#13`, `#14`, `#15`, `#23`, `#24`, `#25`, `#26`, `#37`, `#42`) a été explicitement fermée via `gh issue close` avec un commentaire traçant le numéro de PR et le résultat des tests (`88/88`).

---

## 5.5 Prévention et résolution des problèmes d'intégration

Grâce au découpage strict des packages et à l'usage de `git pull origin develop` avant chaque nouvelle branche, **les conflits de code applicatif ont été quasi inexistants**. Deux situations concrètes d'intégration ont été traitées proprement :

1. **Isolation des contextes de test H2 (Sprint 3, PR `#58`)** : l'ajout de `GlobalMvcExceptionHandlerTest` avec un `@Import` de contrôleur de test a créé un second `ApplicationContext` Spring utilisant la même URL H2 en mémoire (`jdbc:h2:mem:gestion_stages_test`), provoquant un `UsernameNotFound` dans `SecurityCoreTest` (qui réutilise le premier contexte). La résolution a consisté à isoler la base de test du handler sur sa propre URL dédiée (`jdbc:h2:mem:mvc_error_test;DB_CLOSE_DELAY=-1`) sans toucher aux tests de Yassine.
2. **Harmonisation des contrats entre couches (PR `#61`)** : lors de l'implémentation de `AdminStageMvcController`, la vérification des attributs réels de l'entité `Stage` a permis de détecter et corriger une référence `stage.sujet` → `stage.titre` dans `admin/entreprises/detail.html`, validée immédiatement par un test `MockMvc` dédié.
3. **Gestion de la casse des fichiers UML sur Linux/GitHub (PR `#79`)** : suite à l'ajout manuel de `docs/uml/UseCase.svg`, les références Markdown dans `ch1-introduction-cahier-des-charges.md` et `docs/uml/README.md` ont été alignées sur la casse exacte afin de garantir le rendu correct des images sur GitHub.
