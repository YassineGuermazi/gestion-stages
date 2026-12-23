# Chapitre 4 — API REST, Sécurité JWT & Interface CSR Angular

## 1. Contrats REST & Documentation OpenAPI

L'API REST exposée par Spring Boot sous `/api/**` respecte les principes suivants :
- **DTOs stricts** : aucune entité JPA n'est exposée directement en JSON (`EtudiantResponseDTO`, `EnseignantResponseDTO`, `EntrepriseResponseDTO`, `StageResponseDTO`, `StatistiquesDTO`, `ReunionResponseDTO`, `ObservationResponseDTO`, `EtapeResponseDTO`, `LivrableResponseDTO`).
- **Gestion d'erreurs unifiée (`ApiError`)** : `GlobalRestExceptionHandler` (scopé sur `tn.iit.stages.controller.api`) retourne un objet JSON homogène pour les codes `400`, `404`, `409` et `500`.
- **CORS** : `CorsConfig` autorise les origines Angular (`http://localhost:4200` et l'origine Nginx Docker) pour les méthodes `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`.
- **Swagger UI** : accessible sur `/swagger-ui.html` avec groupes `admin`, `enseignant`, `etudiant` et `all`, ainsi que le schéma de sécurité `bearerAuth` (JWT).

## 2. Authentification JWT stateless

- `POST /api/auth/login` : valide les identifiants via `AuthenticationManager` + BCrypt, génère un JWT HMAC-SHA256 (`JwtService`) et retourne `AuthResponse` (`token`, `tokenType`, `expiresIn`, `user`).
- `GET /api/auth/me` : retourne `UserInfoDTO` (`id`, `email`, `role`, `etudiantId`, `enseignantId`) pour le client Angular.
- `JwtAuthenticationFilter` implémente `ApiJwtFilter` et s'injecte automatiquement dans la chaîne `@Order(1)` de `SecurityConfig`.

## 3. Interface CSR Angular 19 (`frontend-csr/`)

- `ApiService` : client HTTP centralisé pointant sur `environment.apiUrl`.
- `AuthService` + `jwtInterceptor` : stockage du token JWT et ajout automatique de l'en-tête `Authorization: Bearer <token>`.
- `authGuard` & `roleGuard` : protection des routes `/admin`, `/enseignant` et `/etudiant`.
- Trois modules métier autonomes : `AdminDashboardComponent`, `EnseignantDashboardComponent`, `EtudiantDashboardComponent`.

Voir les diagrammes associés :
- [`docs/uml/diagramme_classes_rest_dto.md`](../uml/diagramme_classes_rest_dto.md)
- [`docs/uml/diagramme_sequence_csr_jwt.md`](../uml/diagramme_sequence_csr_jwt.md)
