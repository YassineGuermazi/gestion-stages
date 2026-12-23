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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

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
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.security.CustomUserDetails;
import tn.iit.stages.security.CustomUserDetailsService;
import tn.iit.stages.service.EtapeProgressionService;
import tn.iit.stages.service.ReunionSuiviService;
import tn.iit.stages.service.StageService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.seed.enabled=true")
@Transactional
class EnseignantActionsMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private StageService stageService;
    @Autowired private ReunionSuiviService reunionSuiviService;
    @Autowired private EtapeProgressionService etapeProgressionService;

    @Test
    void teacherCanPlanEditAndCloseMeetingWithMinutes() throws Exception {
        CustomUserDetails ens =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ENSEIGNANT_EMAIL);
        Long ensId = ens.getEnseignantId();
        Long stageId = stageService.findByEnseignantId(ensId).get(0).getId();
        String baseUrl = "/enseignant/" + ensId + "/stages/" + stageId;

        mockMvc.perform(get(baseUrl + "/reunions/new").with(user(ens)))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/reunion-form"))
                .andExpect(content().string(containsString("name=\"_csrf\"")));

        // CSRF required
        mockMvc.perform(post(baseUrl + "/reunions")
                        .with(user(ens))
                        .param("dateHeure", "2026-04-15T10:30")
                        .param("lieuOuLien", "Salle B12")
                        .param("ordreDuJour", "Point d'avancement sprint 1"))
                .andExpect(status().isForbidden());

        // Plan meeting
        mockMvc.perform(post(baseUrl + "/reunions")
                        .with(user(ens))
                        .with(csrf())
                        .param("dateHeure", "2026-04-15T10:30")
                        .param("lieuOuLien", "Salle B12")
                        .param("ordreDuJour", "Point d'avancement sprint 1")
                        .param("statut", "PLANIFIEE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(baseUrl))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        ReunionSuivi created = reunionSuiviService.findByStageId(stageId).stream()
                .filter(r -> "Salle B12".equals(r.getLieuOuLien()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(get(baseUrl + "/reunions/" + created.getId() + "/edit").with(user(ens)))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/reunion-form"));

        mockMvc.perform(post(baseUrl + "/reunions/" + created.getId())
                        .with(user(ens))
                        .with(csrf())
                        .param("dateHeure", "2026-04-15T11:00")
                        .param("lieuOuLien", "Salle B14")
                        .param("ordreDuJour", "Point d'avancement mis à jour")
                        .param("statut", "PLANIFIEE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(baseUrl));

        mockMvc.perform(post(baseUrl + "/reunions/" + created.getId() + "/cloturer")
                        .with(user(ens))
                        .with(csrf())
                        .param("statut", "REALISEE")
                        .param("compteRendu", "CR validé en séance"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(baseUrl))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        mockMvc.perform(get(baseUrl).with(user(ens)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CR validé en séance")));
    }

    @Test
    void teacherCanAddObservationAndCreateAndValidateStep() throws Exception {
        CustomUserDetails ens =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ENSEIGNANT_EMAIL);
        Long ensId = ens.getEnseignantId();
        Long stageId = stageService.findByEnseignantId(ensId).get(0).getId();
        String baseUrl = "/enseignant/" + ensId + "/stages/" + stageId;

        mockMvc.perform(post(baseUrl + "/observations")
                        .with(user(ens))
                        .with(csrf())
                        .param("type", "RECOMMANDATION")
                        .param("contenu", "Ajouter des tests d'intégration complets"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(baseUrl))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        mockMvc.perform(get(baseUrl).with(user(ens)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ajouter des tests")));

        mockMvc.perform(post(baseUrl + "/etapes")
                        .with(user(ens))
                        .with(csrf())
                        .param("ordre", "99")
                        .param("titre", "Soutenance blanche"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(baseUrl))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        EtapeProgression created = etapeProgressionService.findByStageId(stageId).stream()
                .filter(e -> "Soutenance blanche".equals(e.getTitre()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(post(baseUrl + "/etapes/" + created.getId() + "/valider")
                        .with(user(ens))
                        .with(csrf())
                        .param("validee", "true")
                        .param("commentaire", "Très bien"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(baseUrl))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        EtapeProgression validated = etapeProgressionService.findById(created.getId());
        assertThat(validated.getStatut()).isEqualTo(StatutEtape.VALIDEE);
        assertThat(validated.getCommentaireValidation()).isEqualTo("Très bien");

        mockMvc.perform(post(baseUrl + "/etapes/" + created.getId() + "/valider")
                        .with(user(ens))
                        .with(csrf())
                        .param("validee", "false")
                        .param("commentaire", "Compléter le schéma"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(baseUrl));

        assertThat(etapeProgressionService.findById(created.getId()).getStatut()).isEqualTo(StatutEtape.A_CORRIGER);
    }

    @Test
    void antiIdorBlocksTeacherFromPostingActionsOnOtherTeacher() throws Exception {
        CustomUserDetails ens =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ENSEIGNANT_EMAIL);
        Long ensId = ens.getEnseignantId();
        Long stageId = stageService.findByEnseignantId(ensId).get(0).getId();

        mockMvc.perform(post("/enseignant/" + (ensId + 999L) + "/stages/" + stageId + "/observations")
                        .with(user(ens))
                        .with(csrf())
                        .param("type", "OBSERVATION")
                        .param("contenu", "Tentative non autorisée"))
                .andExpect(status().isForbidden());
    }
}
