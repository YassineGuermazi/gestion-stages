package tn.iit.stages.controller.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.stages.config.DataInitializer;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.security.CustomUserDetails;
import tn.iit.stages.security.CustomUserDetailsService;
import tn.iit.stages.service.StageService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.seed.enabled=true")
class EnseignantMvcControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private StageService stageService;

    @Test
    @WithMockUser(username = "etudiant@iit.ens.tn", roles = "ETUDIANT")
    void etudiantCannotAccessEnseignantSpace() throws Exception {
        mockMvc.perform(get("/enseignant")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void adminCanSelectTeacherAndViewStudentsAndStageDetail() throws Exception {
        mockMvc.perform(get("/enseignant"))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/select"))
                .andExpect(content().string(containsString("Espace Enseignant")));

        CustomUserDetails ensDetails =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ENSEIGNANT_EMAIL);
        Long ensId = ensDetails.getEnseignantId();

        mockMvc.perform(get("/enseignant/" + ensId + "/etudiants"))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/etudiants"))
                .andExpect(content().string(containsString("Étudiants encadrés")));

        List<Stage> stages = stageService.findByEnseignantId(ensId);
        Long stageId = stages.get(0).getId();

        mockMvc.perform(get("/enseignant/" + ensId + "/stages/" + stageId))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/stage-detail"))
                .andExpect(content().string(containsString("Étapes de progression")))
                .andExpect(content().string(containsString("Réunions de suivi")))
                .andExpect(content().string(containsString("Livrables déposés")))
                .andExpect(content().string(containsString("Observations")));
    }

    @Test
    void teacherRedirectsToOwnListAndAntiIdorBlocksOtherTeacher() throws Exception {
        CustomUserDetails ensDetails =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ENSEIGNANT_EMAIL);
        Long ensId = ensDetails.getEnseignantId();

        mockMvc.perform(get("/enseignant").with(user(ensDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/enseignant/" + ensId + "/etudiants"));

        mockMvc.perform(get("/enseignant/" + ensId + "/etudiants").with(user(ensDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/etudiants"));

        mockMvc.perform(get("/enseignant/" + (ensId + 999L) + "/etudiants").with(user(ensDetails)))
                .andExpect(status().isForbidden());
    }
}
