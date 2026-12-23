package tn.iit.stages.controller.mvc;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.stages.config.DataInitializer;
import tn.iit.stages.security.CustomUserDetails;
import tn.iit.stages.security.CustomUserDetailsService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.seed.enabled=true")
class AuthMvcSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private MvcSecuritySupport securitySupport;

    @Test
    void loginPageRendersWithCsrfAndStatusAlerts() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("name=\"username\"")))
                .andExpect(content().string(containsString("name=\"password\"")));

        mockMvc.perform(get("/login").param("error", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Identifiants incorrects")));

        mockMvc.perform(get("/login").param("logout", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("déconnecté avec succès")));
    }

    @Test
    void formLoginEnforcesCsrfAndAuthenticatesSeededUsers() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", DataInitializer.DEMO_ADMIN_EMAIL)
                        .param("password", DataInitializer.DEMO_ADMIN_PASSWORD))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", DataInitializer.DEMO_ADMIN_EMAIL)
                        .param("password", "WrongPassword"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", DataInitializer.DEMO_ADMIN_EMAIL)
                        .param("password", DataInitializer.DEMO_ADMIN_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername(DataInitializer.DEMO_ADMIN_EMAIL));
    }

    @Test
    void accessDeniedPagesReturn403View() throws Exception {
        mockMvc.perform(get("/error/403"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"))
                .andExpect(content().string(containsString("Accès refusé")))
                .andExpect(content().string(containsString("403")));

        mockMvc.perform(get("/access-denied").with(user("amine.benali@iit.ens.tn").roles("ETUDIANT")))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));
    }

    @Test
    @WithMockUser(username = "amine.benali@iit.ens.tn", roles = "ETUDIANT")
    void navigationAdaptsForEtudiantRole() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Espace Étudiant")))
                .andExpect(content().string(not(containsString("Administrateur pédagogique"))))
                .andExpect(content().string(not(containsString("/admin/etudiants"))));
    }

    @Test
    @WithMockUser(username = "mohamed.zayani@iit.ens.tn", roles = "ENSEIGNANT")
    void navigationAdaptsForEnseignantRole() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Espace Enseignant")))
                .andExpect(content().string(not(containsString("Administrateur pédagogique"))))
                .andExpect(content().string(not(containsString("/admin/etudiants"))));
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void navigationAdaptsForAdminRole() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Espace Administrateur")))
                .andExpect(content().string(containsString("Espace Enseignant")))
                .andExpect(content().string(containsString("Espace Étudiant")));
    }

    @Test
    void antiIdorRedirectsAndAccessAssertionsWork() throws Exception {
        CustomUserDetails etudiantDetails =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ETUDIANT_EMAIL);
        CustomUserDetails enseignantDetails =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ENSEIGNANT_EMAIL);

        mockMvc.perform(get("/etudiant/mon-stage").with(user(etudiantDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/" + etudiantDetails.getEtudiantId() + "/stage"));

        mockMvc.perform(get("/enseignant/mes-etudiants").with(user(enseignantDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/enseignant/" + enseignantDetails.getEnseignantId() + "/etudiants"));

        Authentication etudiantAuth = new UsernamePasswordAuthenticationToken(
                etudiantDetails, null, etudiantDetails.getAuthorities());
        Authentication enseignantAuth = new UsernamePasswordAuthenticationToken(
                enseignantDetails, null, enseignantDetails.getAuthorities());
        Authentication adminAuth = new UsernamePasswordAuthenticationToken(
                "admin@iit.ens.tn", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        assertThatCode(() -> securitySupport.assertEtudiantAccess(etudiantAuth, etudiantDetails.getEtudiantId()))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> securitySupport.assertEtudiantAccess(etudiantAuth, etudiantDetails.getEtudiantId() + 999L))
                .isInstanceOf(AccessDeniedException.class);
        assertThatCode(() -> securitySupport.assertEtudiantAccess(adminAuth, 999L))
                .doesNotThrowAnyException();

        assertThatCode(() -> securitySupport.assertEnseignantAccess(enseignantAuth, enseignantDetails.getEnseignantId()))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> securitySupport.assertEnseignantAccess(enseignantAuth, enseignantDetails.getEnseignantId() + 999L))
                .isInstanceOf(AccessDeniedException.class);
        assertThatCode(() -> securitySupport.assertEnseignantAccess(adminAuth, 999L))
                .doesNotThrowAnyException();
    }
}
