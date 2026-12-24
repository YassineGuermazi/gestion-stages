# Diagramme de Séquence — Authentification JWT & Appel CSR Angular

```mermaid
sequenceDiagram
  actor User as Utilisateur
  participant NG as Angular CSR (Login / Dashboard)
  participant INT as jwtInterceptor
  participant API as Spring Boot (/api/**)
  participant JWT as JwtAuthenticationFilter / JwtService
  participant DB as MySQL / H2

  User->>NG: Saisit email & mot de passe
  NG->>API: POST /api/auth/login
  API->>DB: Vérifie utilisateur (BCrypt)
  DB-->>API: CustomUserDetails
  API-->>NG: 200 OK (AuthResponse + JWT)
  NG->>NG: Stocke le token dans localStorage

  User->>NG: Ouvre /admin ou /enseignant ou /etudiant
  NG->>INT: Requête HTTP (ex: GET /api/stages)
  INT->>API: GET /api/stages + Authorization: Bearer <token>
  API->>JWT: Valide signature & expiration
  JWT-->>API: SecurityContext rempli
  API->>DB: Charge les données via Service
  DB-->>API: Entités JPA
  API-->>NG: 200 OK (JSON DTO)
```
