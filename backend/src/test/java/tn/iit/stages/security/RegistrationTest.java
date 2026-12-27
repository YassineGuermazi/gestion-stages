package tn.iit.stages.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.entity.enums.Role;
import tn.iit.stages.repository.UtilisateurRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RegistrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void restRegisterEtudiantCreatesLinkedAccountAndReturnsJwt() throws Exception {
        String body = """
                {
                  "email": "new.student@iit.ens.tn",
                  "password": "Password123",
                  "role": "ETUDIANT",
                  "nom": "Test",
                  "prenom": "Sara",
                  "matricule": "IIT-REG-001",
                  "filiere": "Génie Logiciel",
                  "niveau": "3ème année"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("new.student@iit.ens.tn"))
                .andExpect(jsonPath("$.user.role").value("ETUDIANT"))
                .andExpect(jsonPath("$.user.etudiantId").isNumber());

        Utilisateur saved = utilisateurRepository.findByEmail("new.student@iit.ens.tn").orElseThrow();
        assertThat(saved.getRole()).isEqualTo(Role.ETUDIANT);
        assertThat(saved.getEtudiant()).isNotNull();
        assertThat(passwordEncoder.matches("Password123", saved.getMotDePasse())).isTrue();
    }

    @Test
    void restRegisterEnseignantCreatesLinkedAccountAndReturnsJwt() throws Exception {
        String body = """
                {
                  "email": "new.prof@iit.ens.tn",
                  "password": "Password123",
                  "role": "ENSEIGNANT",
                  "nom": "Prof",
                  "prenom": "Ali",
                  "departement": "Informatique",
                  "specialite": "Spring Boot"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("ENSEIGNANT"))
                .andExpect(jsonPath("$.user.enseignantId").isNumber());
    }

    @Test
    void restRegisterAdminIsStrictlyForbidden() throws Exception {
        String body = """
                {
                  "email": "hacker@iit.ens.tn",
                  "password": "Password123",
                  "role": "ADMIN",
                  "nom": "Evil",
                  "prenom": "Admin"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());

        assertThat(utilisateurRepository.existsByEmail("hacker@iit.ens.tn")).isFalse();
    }

    @Test
    void restRegisterDuplicateEmailReturns409() throws Exception {
        String body = """
                {
                  "email": "dup.user@iit.ens.tn",
                  "password": "Password123",
                  "role": "ETUDIANT",
                  "nom": "Dup",
                  "prenom": "One",
                  "matricule": "IIT-DUP-REG-1",
                  "filiere": "GL",
                  "niveau": "3A"
                }
                """;
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void ssrRegisterFlowWorksWithCsrfAndBlocksAdminRole() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));

        // Missing CSRF must return 403
        mockMvc.perform(post("/register")
                        .param("role", "ETUDIANT")
                        .param("email", "nocsrf@iit.ens.tn")
                        .param("password", "Password123")
                        .param("nom", "No")
                        .param("prenom", "Csrf"))
                .andExpect(status().isForbidden());

        // Attempting ADMIN must stay on register page with error
        mockMvc.perform(post("/register").with(csrf())
                        .param("role", "ADMIN")
                        .param("email", "admin.try@iit.ens.tn")
                        .param("password", "Password123")
                        .param("nom", "Try")
                        .param("prenom", "Admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("errorMessage"));

        // Valid student registration redirects to login
        mockMvc.perform(post("/register").with(csrf())
                        .param("role", "ETUDIANT")
                        .param("email", "ssr.student@iit.ens.tn")
                        .param("password", "Password123")
                        .param("nom", "SSR")
                        .param("prenom", "Student")
                        .param("matricule", "IIT-SSR-REG-1")
                        .param("filiere", "GL")
                        .param("niveau", "3A"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        assertThat(utilisateurRepository.existsByEmail("ssr.student@iit.ens.tn")).isTrue();
    }
}
