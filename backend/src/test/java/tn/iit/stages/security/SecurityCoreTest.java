package tn.iit.stages.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tn.iit.stages.config.DataInitializer;
import tn.iit.stages.entity.enums.Role;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.seed.enabled=true")
class SecurityCoreTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private AuthenticationManager authenticationManager;

    @Test
    void apiHealthIsPublicAndIncludesSecurityHeaders() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(jsonPath("$.status").value("UP"))
                .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    void apiProtectedEndpointReturns401JsonStatelesslyWhenUnauthenticated() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/statistiques"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.path").value("/api/statistiques"))
                .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @WithMockUser(username = "amine.benali@iit.ens.tn", roles = "ETUDIANT")
    void apiAdminEndpointReturns403JsonForEtudiantRole() throws Exception {
        mockMvc.perform(get("/api/statistiques"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.path").value("/api/statistiques"));
    }

    @Test
    void ssrAdminRouteRedirectsToLoginWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/admin/etudiants"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "amine.benali@iit.ens.tn", roles = "ETUDIANT")
    void ssrAdminRouteReturns403ForEtudiantRole() throws Exception {
        mockMvc.perform(get("/admin/etudiants"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void ssrLogoutRequiresCsrfToken() throws Exception {
        mockMvc.perform(post("/logout"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }

    @Test
    void customUserDetailsServiceAndBcryptAuthenticationWork() {
        CustomUserDetails etudiantDetails =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ETUDIANT_EMAIL);
        assertThat(etudiantDetails.getRole()).isEqualTo(Role.ETUDIANT);
        assertThat(etudiantDetails.getEtudiantId()).isNotNull();
        assertThat(etudiantDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ETUDIANT");

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        DataInitializer.DEMO_ADMIN_EMAIL, DataInitializer.DEMO_ADMIN_PASSWORD));
        assertThat(auth.isAuthenticated()).isTrue();
        assertThat(auth.getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");

        assertThatThrownBy(() -> authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(DataInitializer.DEMO_ADMIN_EMAIL, "WrongPassword")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
