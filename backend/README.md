# Backend Spring Boot (`gestion-stages`)

Ce dossier accueille le projet Spring Boot 3.4 (Maven, Java 21, MySQL) initialisé dans les issues **#1** et **#2** par **Yassine Guermazi** (`@YassineGuermazi`).

## Démarrage rapide (développement local avec XAMPP / phpMyAdmin)

1. Lancer **MySQL** (et **Apache** pour phpMyAdmin) dans **XAMPP Control Panel** (`localhost:3306`, phpMyAdmin sur `http://localhost:8081/phpmyadmin` ou `http://localhost/phpmyadmin` selon votre port Apache XAMPP).
   - Par défaut, le profil `dev` utilise `root` (mot de passe vide) et `createDatabaseIfNotExist=true`, donc la base `gestion_stages` est créée automatiquement au démarrage.
   - Si votre MySQL XAMPP a un mot de passe différent, définissez `MYSQL_DEV_USER` / `MYSQL_DEV_PASSWORD` (voir `.env.example`).
2. Lancer le backend (profil `dev` actif par défaut) :
   ```bash
   mvn -f backend/pom.xml spring-boot:run
   ```
3. Vérifier l'état de l'application :
   - API Health : `http://localhost:8080/api/health`
   - Actuator Health (avec état MySQL en `dev`) : `http://localhost:8080/actuator/health`
   - Swagger UI : `http://localhost:8080/swagger-ui.html`
   - phpMyAdmin (XAMPP) : `http://localhost:8081/phpmyadmin` (ou `http://localhost/phpmyadmin`)

## Alternative Docker Compose (MySQL 8.4 + phpMyAdmin — profil `docker`)

Pour le déploiement conteneurisé (Sprint 4) ou sans XAMPP :
```bash
docker compose up -d mysql phpmyadmin
```
- MySQL Docker est exposé sur `localhost:3307` (aucun conflit avec XAMPP sur `3306`), et `mysql:3306` sur le réseau interne `stages-network`.
- phpMyAdmin Docker est accessible sur `http://localhost:8082` (évite tout conflit avec Spring Boot sur `8080` et XAMPP Apache sur `8081`).

## Profils Spring

| Profil | Fichier | Base de données | Usage |
| :--- | :--- | :--- | :--- |
| `dev` *(défaut)* | `src/main/resources/application-dev.yml` | MySQL XAMPP `localhost:3306/gestion_stages` (`root` / vide) | Développement local avec SQL lisible et phpMyAdmin |
| `docker` | `src/main/resources/application-docker.yml` | MySQL Docker `mysql:3306/gestion_stages` | Exécution conteneurisée sur le réseau Docker `stages-network` |
| `test` | `src/test/resources/application-test.yml` | H2 en mémoire (`MODE=MySQL`) | Tests automatisés (`mvn clean test`) |

## Répartition des packages (`tn.iit.stages`)
- `entity/`, `repository/`, `service/`, `exception/`, `security/` (socle RBAC, BCrypt, `SecurityFilterChain`) → **Yassine Guermazi** (`@YassineGuermazi`)
- `controller/mvc/`, `resources/templates/`, `resources/static/` (Login/403 SSR, CSRF, `sec:authorize`) → **Mahdi Zouari** (`@mahdizouari`)
- `controller/api/`, `dto/`, `mapper/`, `config/CorsConfig.java`, `security/jwt/` (`JwtService`, `JwtAuthenticationFilter`) → **Youssef Trabelsi** (`@yousseftrabelsii`)
