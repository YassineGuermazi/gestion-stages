package tn.iit.stages.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 3 / Swagger UI configuration for the Gestion des Stages (IIT) REST API.
 */
@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI gestionStagesOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Gestion des Stages — IIT")
                        .version("v1")
                        .description("API REST pour la gestion des stages et du suivi des étudiants (Admin, Enseignant, Étudiant).")
                        .contact(new Contact()
                                .name("Équipe Gestion des Stages IIT")))
                .tags(List.of(
                        new Tag().name("Admin").description("Gestion des étudiants, enseignants, entreprises, stages et statistiques"),
                        new Tag().name("Enseignant").description("Suivi des stages encadrés, réunions, observations et validation des étapes"),
                        new Tag().name("Étudiant").description("Consultation du stage, avancement des étapes et dépôt des livrables"),
                        new Tag().name("Auth").description("Authentification JWT et profil courant"),
                        new Tag().name("Health").description("Vérification de disponibilité de l'API")))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT obtenu via /api/auth/login")));
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("admin")
                .displayName("Admin")
                .pathsToMatch(
                        "/api/etudiants/**",
                        "/api/enseignants/**",
                        "/api/entreprises/**",
                        "/api/stages/**",
                        "/api/statistiques/**")
                .build();
    }

    @Bean
    public GroupedOpenApi enseignantApi() {
        return GroupedOpenApi.builder()
                .group("enseignant")
                .displayName("Enseignant")
                .pathsToMatch(
                        "/api/enseignants/*/stages/**",
                        "/api/stages/*/reunions/**",
                        "/api/stages/*/observations/**",
                        "/api/etapes/*/valider/**")
                .build();
    }

    @Bean
    public GroupedOpenApi etudiantApi() {
        return GroupedOpenApi.builder()
                .group("etudiant")
                .displayName("Étudiant")
                .pathsToMatch(
                        "/api/etudiants/*/stage/**",
                        "/api/etapes/*/avancement/**",
                        "/api/stages/*/livrables/**")
                .build();
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("all")
                .displayName("Toutes les API")
                .pathsToMatch("/api/**")
                .build();
    }
}
