package tn.iit.stages.controller.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.config.DataInitializer;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.security.CustomUserDetails;
import tn.iit.stages.security.CustomUserDetailsService;
import tn.iit.stages.service.EtudiantService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.seed.enabled=true")
@Transactional
class EtudiantMvcControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private EtudiantService etudiantService;

    @Test
    @WithMockUser(username = "enseignant@iit.ens.tn", roles = "ENSEIGNANT")
    void enseignantCannotAccessEtudiantSpace() throws Exception {
        mockMvc.perform(get("/etudiant")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void adminCanSelectStudentAndViewStage() throws Exception {
        mockMvc.perform(get("/etudiant"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/select"))
                .andExpect(content().string(containsString("Espace Étudiant")));

        CustomUserDetails etuDetails =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ETUDIANT_EMAIL);
        Long etuId = etuDetails.getEtudiantId();

        mockMvc.perform(get("/etudiant/" + etuId + "/stage"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/stage"))
                .andExpect(content().string(containsString("Entreprise")))
                .andExpect(content().string(containsString("Enseignant encadrant")))
                .andExpect(content().string(containsString("Réunions de suivi")))
                .andExpect(content().string(containsString("Observations")));
    }

    @Test
    void studentRedirectsToOwnStageAndAntiIdorBlocksOtherStudent() throws Exception {
        CustomUserDetails etuDetails =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ETUDIANT_EMAIL);
        Long etuId = etuDetails.getEtudiantId();

        mockMvc.perform(get("/etudiant").with(user(etuDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/" + etuId + "/stage"));

        mockMvc.perform(get("/etudiant/" + etuId + "/stage").with(user(etuDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/stage"));

        mockMvc.perform(get("/etudiant/" + (etuId + 999L) + "/stage").with(user(etuDetails)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void studentWithoutStageSeesCleanEmptyStateWithout500() throws Exception {
        Etudiant created = etudiantService.create(new Etudiant(
                "IIT-EMPTY-01", "SansStage", "Yasmine", "yasmine.nostage@iit.ens.tn", "GL", "3ème"));

        mockMvc.perform(get("/etudiant/" + created.getId() + "/stage"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/stage"))
                .andExpect(content().string(containsString("Aucun stage affecté pour le moment")));
    }
}
