# Chapitre 1 — Introduction et Cahier des Charges

## 1.1 Contexte universitaire et problématique

Dans le cadre de la formation en **3ème année Génie Logiciel à l'Institut International de Technologie (IIT — Sfax)**, les stages académiques et professionnels constituent une étape déterminante de professionnalisation des étudiants. Ils impliquent une coordination étroite entre trois catégories d'acteurs : l'administration pédagogique, les enseignants encadrants et les étudiants stagiaires accueillis en entreprise.

Jusqu'à présent, le suivi des stages repose fréquemment sur des outils dispersés (courriels, feuilles de calcul bureautiques, comptes-rendus non centralisés), ce qui engendre plusieurs difficultés :

- **Absence de vision consolidée** de l'avancement réel des étudiants et des stages non encore affectés à un encadrant.
- **Traçabilité limitée** des réunions de suivi, des observations pédagogiques et des livrables déposés.
- **Risque d'incohérences ou d'erreurs** (doublons d'e-mail ou de matricule, étudiant affecté à plusieurs stages actifs, modification d'étapes déjà validées).
- **Manque de contrôle d'accès fin** garantissant que chaque acteur ne consulte et ne modifie que les données relevant de son périmètre.

Le présent projet vise à concevoir, développer, sécuriser et conteneuriser une **plateforme web complète de gestion des stages et du suivi des étudiants**, reposant sur une architecture en couches moderne autour de **Spring Boot 3.4**, **Spring Security 6**, **MySQL 8**, **Thymeleaf (SSR)** et **Angular (CSR)**.

---

## 1.2 Objectifs du projet

Les objectifs principaux de la plateforme sont :

1. **Centraliser le référentiel pédagogique** : gérer de manière cohérente les étudiants, les enseignants encadrants, les entreprises d'accueil et les stages.
2. **Structurer le cycle de vie d'un stage** : décomposer chaque stage en étapes de progression (`A_FAIRE`, `EN_COURS`, `SOUMISE`, `VALIDEE`, `A_CORRIGER`) avec recalcul automatique de la progression globale.
3. **Fluidifier l'accompagnement pédagogique** : permettre aux enseignants de planifier et clôturer des réunions avec compte-rendu, de formuler des observations/recommandations et de valider ou renvoyer les étapes soumises.
4. **Responsabiliser l'étudiant stagiaire** : offrir un tableau de bord clair pour consulter son stage, déclarer son avancement (`0–100 %`) et déposer ses livrables (rapport, code source, slides, PDF).
5. **Démontrer une architecture hybride SSR + REST/CSR** : exposer un même socle métier unique à travers une interface web **Server-Side Rendering (Spring MVC + Thymeleaf + Bootstrap 5)** et une **API REST documentée (OpenAPI/Swagger)** consommée par un client **Angular (CSR)**.
6. **Garantir un haut niveau de sécurité et de qualité** : authentification BCrypt, double `SecurityFilterChain` (JWT stateless pour `/api/**`, Session HTTP + CSRF pour le SSR), autorisation RBAC, protection anti-IDOR et couverture de tests automatisés.

---

## 1.3 Présentation des acteurs du système

La plateforme distingue **trois rôles métier** gérés par Spring Security :

| Acteur | Rôle Spring Security | Responsabilités principales |
| :--- | :--- | :--- |
| **Administrateur pédagogique** | `ROLE_ADMIN` | Gère le référentiel (étudiants, enseignants, entreprises), crée les stages, affecte ou réaffecte les enseignants encadrants et suit les indicateurs globaux via le tableau de bord statistique. |
| **Enseignant encadrant** | `ROLE_ENSEIGNANT` | Consulte exclusivement les étudiants qui lui sont affectés, planifie et clôture les réunions de suivi avec compte-rendu, rédige des observations/recommandations et valide ou renvoie à correction les étapes de progression. |
| **Étudiant stagiaire** | `ROLE_ETUDIANT` | Consulte uniquement la fiche de son propre stage (entreprise, tuteur, encadrant, réunions, observations), déclare son avancement par étape (`0–100 %`), soumet ses étapes pour validation et gère ses livrables. |

> **Remarque de sécurité (Principe du moindre privilège)** : l'administrateur dispose d'une vue de supervision complète sur les trois espaces, tandis que chaque enseignant et chaque étudiant est strictement restreint à ses propres ressources grâce aux contrôles **anti-IDOR** adossés à `CustomUserDetails`.

---

## 1.4 Exigences fonctionnelles

| ID | Acteur | Description de l'exigence fonctionnelle |
| :--- | :--- | :--- |
| **EF-01** | Tous | S'authentifier par e-mail et mot de passe (haché BCrypt) via session HTTP (SSR) ou jeton JWT Bearer (API REST). |
| **EF-02** | Tous | Se déconnecter de manière sécurisée (`POST /logout` protégé CSRF en SSR ; invalidation côté client en CSR). |
| **EF-03** | Admin | Créer, lister, rechercher, modifier et supprimer les **étudiants** (matricule et e-mail uniques). |
| **EF-04** | Admin | Créer, lister, rechercher, modifier et supprimer les **enseignants encadrants** (e-mail unique). |
| **EF-05** | Admin | Créer, lister, rechercher, consulter en détail (avec stages accueillis), modifier et supprimer les **entreprises d'accueil**. |
| **EF-06** | Admin | Créer et modifier un **stage** (titre, description, dates cohérentes, statut, étudiant, entreprise) avec génération automatique des étapes initiales. |
| **EF-07** | Admin | Affecter ou réaffecter un **enseignant encadrant** à un stage et filtrer la liste des stages par statut. |
| **EF-08** | Admin | Consulter un **tableau de bord statistique** (KPI globaux, nombre de stages sans encadrant, progression moyenne, répartitions par statut, entreprise et enseignant). |
| **EF-09** | Enseignant | Consulter la liste des **étudiants affectés** avec entreprise, statut et barre de progression. |
| **EF-10** | Enseignant | Ouvrir la **fiche de suivi complète** d'un stage (étapes, réunions, livrables, observations). |
| **EF-11** | Enseignant | Planifier, modifier et clôturer une **réunion de suivi** en y consignant le compte-rendu. |
| **EF-12** | Enseignant | Ajouter des **observations et recommandations** typées (`OBSERVATION`, `RECOMMANDATION`, `VALIDATION`, `ALERTE`). |
| **EF-13** | Enseignant | Ajouter de nouvelles étapes de progression et **valider** ou **renvoyer à correction** une étape avec commentaire, déclenchant le recalcul de la progression globale. |
| **EF-14** | Étudiant | Consulter la fiche de son **stage** (entreprise, tuteur, encadrant, dates, statut, progression globale, réunions planifiées et observations). |
| **EF-15** | Étudiant | Visualiser un écran informatif propre (sans erreur 500) lorsqu'aucun stage n'est encore affecté. |
| **EF-16** | Étudiant | Déclarer son **avancement (`0–100 %`)** et sa description sur toute étape non validée, et la soumettre pour validation. |
| **EF-17** | Étudiant | Déposer et supprimer des **livrables** (titre, type, URL ou référence validée, description). |
| **EF-18** | Système | Verrouiller automatiquement toute étape déjà `VALIDEE` (non modifiable par l'étudiant) et bloquer les suppressions violant l'intégrité référentielle. |

---

## 1.5 Exigences non fonctionnelles

| ID | Catégorie | Description |
| :--- | :--- | :--- |
| **ENF-01** | Architecture | Architecture en couches stricte : les contrôleurs (MVC et REST) appellent exclusivement les interfaces `*Service`, jamais les `Repository` JPA directement. |
| **ENF-02** | Sécurité | Double `SecurityFilterChain` Spring Security 6 : `@Order(1)` `/api/**` stateless JWT sans CSRF, `@Order(2)` `/**` session HTTP avec CSRF actif. Mots de passe encodés en **BCrypt**. |
| **ENF-03** | Sécurité | Protection **anti-IDOR** côté serveur (`MvcSecuritySupport` en SSR, contrôles d'identité en REST) et gestionnaire d'exceptions MVC strictement scopé sur `controller.mvc`. |
| **ENF-04** | Performance & JPA | Désactivation de l'anti-pattern `open-in-view` (`open-in-view: false`) avec requêtes `JOIN FETCH` explicites pour éliminer les `LazyInitializationException` et requêtes N+1. |
| **ENF-05** | Ergonomie | Interface web responsive construite avec **Bootstrap 5** et **Bootstrap Icons**, badges sémantiques en français, états vides clairs et messages flash PRG (Post/Redirect/Get). |
| **ENF-06** | Validation | Double validation serveur (`@Valid` + `BindingResult` en SSR, `MethodArgumentNotValidException` en REST) avec restitution claire des erreurs sans perte de saisie. |
| **ENF-07** | Qualité logicielle | Tests automatisés couvrant persistance (`@DataJpaTest`), services métier, sécurité RBAC/CSRF et contrôleurs MVC (`MockMvc`) / REST. |
| **ENF-08** | Déploiement | Portabilité locale (XAMPP MySQL en profil `dev`, H2 en mémoire en profil `test`) et déploiement conteneurisé via **Docker Compose** (profil `docker`). |

---

## 1.6 Diagramme de cas d'utilisation et analyse de conception

![Diagramme de cas d'utilisation — Plateforme de Gestion des Stages](../uml/UseCase.svg)

*Source éditable : [`docs/uml/usecase.puml`](../uml/usecase.puml).*

### Commentaire analytique (justification des choix de conception)

Ce diagramme de cas d'utilisation modélise l'ensemble du périmètre fonctionnel de la plateforme de gestion des stages autour de **trois acteurs principaux** (`Administrateur pédagogique`, `Enseignant encadrant`, `Étudiant stagiaire`) et d'un **noyau d'authentification transverse**.

1. **Séparation claire par responsabilité métier (3 packages distincts)** :
   Le regroupement des cas d'utilisation en trois sous-ensembles (*Gestion & Pilotage*, *Encadrement & Suivi*, *Suivi Stagiaire*) reflète exactement la séparation des droits RBAC (`ROLE_ADMIN`, `ROLE_ENSEIGNANT`, `ROLE_ETUDIANT`) implémentée dans `SecurityConfig`. Cette structuration évite toute ambiguïté sur « qui peut exécuter quoi » et se traduit directement dans l'organisation des contrôleurs (`/admin/**`, `/enseignant/**`, `/etudiant/**`) et de la navigation dynamique (`sec:authorize`).

2. **Centralisation de l'authentification avec double mécanisme** :
   Plutôt que de dupliquer des cas de connexion par canal, le cas d'utilisation `S'authentifier (Session SSR / JWT REST)` est mutualisé. Les actions sensibles (*création/affectation de stage*, *validation d'étape*, *dépôt de livrable*) s'appuient sur cette exigence (`<<include>>`) afin de garantir qu'aucune opération critique n'est accessible anonymement. Ce choix justifie la double `SecurityFilterChain` : une session sécurisée par CSRF pour l'interface Thymeleaf et un flux JWT stateless pour l'API REST consommée par Angular.

3. **Modélisation explicite de l'extension « Soumettre une étape »** :
   La relation `<<extend>>` entre `Soumettre une étape pour validation` et `Déclarer l'avancement d'une étape (0–100 %)` traduit une règle métier clé : l'étudiant peut enregistrer progressivement son avancement en brouillon (`EN_COURS`) sans forcément soumettre l'étape à l'enseignant (`SOUMISE`) à chaque sauvegarde.

4. **Cohérence SSR / CSR sur un même modèle fonctionnel** :
   Bien que le projet expose deux interfaces utilisateur (Thymeleaf SSR et Angular CSR), le diagramme reste volontairement centré sur le **métier** plutôt que sur la technologie de rendu. Les deux canaux offrent ainsi le même contrat fonctionnel et les mêmes garanties de sécurité anti-IDOR sur un socle métier Spring Boot unique.
