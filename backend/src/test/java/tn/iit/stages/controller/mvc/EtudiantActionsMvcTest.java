package tn.iit.stages.controller.mvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.config.DataInitializer;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.security.CustomUserDetails;
import tn.iit.stages.security.CustomUserDetailsService;
import tn.iit.stages.service.EtapeProgressionService;
import tn.iit.stages.service.LivrableService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.model.StageSuiviComplet;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.seed.enabled=true")
@Transactional
class EtudiantActionsMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private StageService stageService;
    @Autowired private EtapeProgressionService etapeProgressionService;
    @Autowired private LivrableService livrableService;

    @Test
    void studentCanDeclareProgressAndSubmitNonValidatedStep() throws Exception {
        CustomUserDetails etu =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ETUDIANT_EMAIL);
        Long etuId = etu.getEtudiantId();
        StageSuiviComplet suivi = stageService.getSuiviCompletByEtudiantId(etuId);
        EtapeProgression step = suivi.etapes().stream()
                .filter(e -> e.getStatut() != StatutEtape.VALIDEE)
                .findFirst()
                .orElseThrow();

        String url = "/etudiant/" + etuId + "/etapes/" + step.getId() + "/avancement";

        // Invalid percentage rejected
        mockMvc.perform(post(url)
                        .with(user(etu))
                        .with(csrf())
                        .param("pourcentageAvancement", "150")
                        .param("description", "Trop élevé"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/" + etuId + "/stage"))
                .andExpect(flash().attributeExists(FlashMessages.ERROR));

        // Valid progress submission
        mockMvc.perform(post(url)
                        .with(user(etu))
                        .with(csrf())
                        .param("pourcentageAvancement", "85")
                        .param("description", "API implémentée et testée")
                        .param("soumettre", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/" + etuId + "/stage"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        EtapeProgression updated = etapeProgressionService.findById(step.getId());
        assertThat(updated.getPourcentageAvancement()).isEqualTo(85);
        assertThat(updated.getStatut()).isEqualTo(StatutEtape.SOUMISE);
    }

    @Test
    void validatedStepIsLockedAndCannotBeModified() throws Exception {
        CustomUserDetails etu =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ETUDIANT_EMAIL);
        CustomUserDetails ens =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ENSEIGNANT_EMAIL);
        Long etuId = etu.getEtudiantId();
        StageSuiviComplet suivi = stageService.getSuiviCompletByEtudiantId(etuId);
        EtapeProgression step = suivi.etapes().stream()
                .filter(e -> e.getStatut() == StatutEtape.VALIDEE)
                .findFirst()
                .orElseGet(() -> etapeProgressionService.validerOuRefuser(
                        suivi.etapes().get(0).getId(), true, ens.getEnseignantId(), "Validée"));

        mockMvc.perform(get("/etudiant/" + etuId + "/stage").with(user(etu)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("bi-lock-fill")))
                .andExpect(content().string(containsString("Validée")));

        mockMvc.perform(post("/etudiant/" + etuId + "/etapes/" + step.getId() + "/avancement")
                        .with(user(etu))
                        .with(csrf())
                        .param("pourcentageAvancement", "50")
                        .param("description", "Tentative de modification"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/" + etuId + "/stage"))
                .andExpect(flash().attributeExists(FlashMessages.ERROR));
    }

    @Test
    void studentCanSubmitAndDeleteDeliverableWithCsrf() throws Exception {
        CustomUserDetails etu =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ETUDIANT_EMAIL);
        Long etuId = etu.getEtudiantId();
        Long stageId = stageService.getSuiviCompletByEtudiantId(etuId).stage().getId();
        String baseUrl = "/etudiant/" + etuId + "/stages/" + stageId + "/livrables";

        // CSRF required
        mockMvc.perform(post(baseUrl)
                        .with(user(etu))
                        .param("titre", "Rapport V1")
                        .param("type", "RAPPORT")
                        .param("urlOuReference", "https://github.com/iit/rapport"))
                .andExpect(status().isForbidden());

        // Validation error for blank URL
        mockMvc.perform(post(baseUrl)
                        .with(user(etu))
                        .with(csrf())
                        .param("titre", "Rapport V1")
                        .param("type", "RAPPORT")
                        .param("urlOuReference", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/" + etuId + "/stage"))
                .andExpect(flash().attributeExists(FlashMessages.ERROR));

        // Valid deliverable submission
        mockMvc.perform(post(baseUrl)
                        .with(user(etu))
                        .with(csrf())
                        .param("titre", "Rapport intermédiaire SSR")
                        .param("type", "RAPPORT")
                        .param("urlOuReference", "https://github.com/iit/rapport-ssr")
                        .param("description", "Version PDF draft"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/" + etuId + "/stage"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        mockMvc.perform(get("/etudiant/" + etuId + "/stage").with(user(etu)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rapport intermédiaire SSR")));

        Livrable created = livrableService.findByStageId(stageId).stream()
                .filter(l -> "Rapport intermédiaire SSR".equals(l.getTitre()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(post(baseUrl + "/" + created.getId() + "/delete")
                        .with(user(etu))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/" + etuId + "/stage"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));
    }

    @Test
    void antiIdorBlocksStudentFromPostingOnAnotherStudent() throws Exception {
        CustomUserDetails etu =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ETUDIANT_EMAIL);
        Long etuId = etu.getEtudiantId();
        Long stageId = stageService.getSuiviCompletByEtudiantId(etuId).stage().getId();

        mockMvc.perform(post("/etudiant/" + (etuId + 999L) + "/stages/" + stageId + "/livrables")
                        .with(user(etu))
                        .with(csrf())
                        .param("titre", "Pirate")
                        .param("type", "RAPPORT")
                        .param("urlOuReference", "https://example.com"))
                .andExpect(status().isForbidden());
    }
}
