# Backend Spring Boot (`gestion-stages`)

Ce dossier accueille le projet Spring Boot (Maven, Java 21, PostgreSQL) initialisé dans l'issue **#1** par **Yassine Guermazi** (`@YassineGuermazi`).

## Répartition des packages (`tn.iit.stages`)
- `entity/`, `repository/`, `service/`, `exception/`, `security/` (socle RBAC, BCrypt, `SecurityFilterChain`) → **Yassine Guermazi** (`@YassineGuermazi`)
- `controller/mvc/`, `resources/templates/`, `resources/static/` (Login/403 SSR, CSRF, `sec:authorize`) → **Mahdi Zouari** (`@mahdizouari`)
- `controller/api/`, `dto/`, `mapper/`, `config/CorsConfig.java`, `security/jwt/` (`JwtService`, `JwtAuthenticationFilter`) → **Youssef Trabelsi** (`@yousseftrabelsii`)
