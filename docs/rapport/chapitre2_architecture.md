# Chapitre 2 — Architecture Logicielle

## 1. Vue d'ensemble de l'architecture

L'application **Gestion des Stages et du Suivi des Étudiants (IIT)** repose sur une architecture modulaire en couches combinant deux modes de rendu complémentaires autour d'un backend unique **Spring Boot 3 (Java 21)** :

- **Backend Core** : Spring Data JPA / Hibernate avec **MySQL** (développement XAMPP et production Docker) et **H2** pour les tests automatisés.
- **Double `SecurityFilterChain` (Spring Security 6)** :
  - `@Order(1)` sur `/api/**` : API REST **stateless** sécurisée par **JWT (HMAC-SHA256)**, CSRF désactivé, CORS configuré pour Angular.
  - `@Order(2)` sur `/**` : Interface **SSR Thymeleaf** avec session HTTP et protection **CSRF** active.
- **Frontend CSR** : Application **Angular 19** (`frontend-csr/`) consommant exclusivement les endpoints REST `/api/**`.

## 2. Organisation des paquetages (`tn.iit.stages`)

- `config` : Configuration transversale (`CorsConfig`, `OpenApiConfig`, `DataInitializer`).
- `entity` & `entity.enums` : Modèle de domaine JPA (`Etudiant`, `Enseignant`, `Entreprise`, `Stage`, `EtapeProgression`, `ReunionSuivi`, `Observation`, `Livrable`, `Utilisateur`).
- `repository` : Interfaces Spring Data JPA.
- `service`, `service.impl`, `service.model` : Logique métier et agrégats (`StageSuiviComplet`, `StatistiquesGlobales`).
- `dto` & `mapper` : Objets de transfert JSON (`*RequestDTO`, `*ResponseDTO`, `ApiError`, `StatistiquesDTO`) et convertisseurs Entity ↔ DTO.
- `controller.api` : Contrôleurs `@RestController` exposant `/api/**`.
- `controller.mvc` : Contrôleurs Spring MVC pour les vues Thymeleaf.
- `exception` : Exceptions métier et handlers scopés (`GlobalRestExceptionHandler` sur `controller.api`, `GlobalMvcExceptionHandler` sur `controller.mvc`).
- `security` & `security.jwt` : RBAC, BCrypt, `CustomUserDetails`, `JwtService`, `JwtAuthenticationFilter`.

Voir le diagramme de paquetages associé : [`docs/uml/diagramme_paquetages.md`](../uml/diagramme_paquetages.md).
