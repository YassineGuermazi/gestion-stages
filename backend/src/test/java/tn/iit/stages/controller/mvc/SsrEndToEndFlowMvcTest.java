package tn.iit.stages.controller.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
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
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.security.CustomUserDetails;
import tn.iit.stages.security.CustomUserDetailsService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.model.StageSuiviComplet;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.seed.enabled=true")
@Transactional
class SsrEndToEndFlowMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private StageService stageService;

    @Test
    void publicRoutesReturnExpectedViewsAndModelAttributes() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("activePage", "home"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void allAdminAndSelectorRoutesReturnExpectedViewsAndModelAttributes() throws Exception {
        mockMvc.perform(get("/admin/etudiants"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/etudiants/list"))
                .andExpect(model().attributeExists("etudiants", "activePage"));

        mockMvc.perform(get("/admin/enseignants"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/enseignants/list"))
                .andExpect(model().attributeExists("enseignants", "activePage"));

        mockMvc.perform(get("/admin/entreprises"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/entreprises/list"))
                .andExpect(model().attributeExists("entreprises", "activePage"));

        mockMvc.perform(get("/admin/stages"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/stages/list"))
                .andExpect(model().attributeExists("stages", "enseignants", "statuts"));

        mockMvc.perform(get("/admin/statistiques"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/statistiques"))
                .andExpect(model().attributeExists("stats"));

        mockMvc.perform(get("/enseignant"))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/select"))
                .andExpect(model().attributeExists("enseignants"));

        mockMvc.perform(get("/etudiant"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/select"))
                .andExpect(model().attributeExists("etudiants"));
    }

    @Test
    void rbacAndCsrfMatrixEnforces403AcrossAllActors() throws Exception {
        mockMvc.perform(get("/admin/etudiants").with(user("etu").roles("ETUDIANT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/stages").with(user("etu").roles("ETUDIANT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/statistiques").with(user("etu").roles("ETUDIANT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/enseignant").with(user("etu").roles("ETUDIANT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/etudiants").with(user("ens").roles("ENSEIGNANT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/stages").with(user("ens").roles("ENSEIGNANT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/statistiques").with(user("ens").roles("ENSEIGNANT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/etudiant").with(user("ens").roles("ENSEIGNANT")))
                .andExpect(status().isForbidden());

        // Missing CSRF rejected on all mutating POST endpoints
        mockMvc.perform(post("/admin/etudiants").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/entreprises").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/stages").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void completeMultiActorSsrLifecycleUpdatesProgressAndStats() throws Exception {
        CustomUserDetails etu =
                (CustomUserDetails) userDetailsService.loadUserByUsername(DataInitializer.DEMO_ETUDIANT_EMAIL);
        Long etuId = etu.getEtudiantId();
        StageSuiviComplet suivi = stageService.getSuiviCompletByEtudiantId(etuId);
        Long stageId = suivi.stage().getId();

        CustomUserDetails ens = (CustomUserDetails) userDetailsService.loadUserByUsername(
                suivi.stage().getEnseignant().getEmail());
        Long ensId = ens.getEnseignantId();

        EtapeProgression step = suivi.etapes().stream()
                .filter(e -> e.getStatut() != StatutEtape.VALIDEE)
                .findFirst()
                .orElseThrow();

        // Student declares progress and submits step
        mockMvc.perform(post("/etudiant/" + etuId + "/etapes/" + step.getId() + "/avancement")
                        .with(user(etu))
                        .with(csrf())
                        .param("pourcentageAvancement", "100")
                        .param("description", "Implémentation terminée")
                        .param("soumettre", "true"))
                .andExpect(status().is3xxRedirection());

        // Student submits deliverable
        mockMvc.perform(post("/etudiant/" + etuId + "/stages/" + stageId + "/livrables")
                        .with(user(etu))
                        .with(csrf())
                        .param("titre", "Livraison Sprint 3")
                        .param("type", "CODE_SOURCE")
                        .param("urlOuReference", "https://github.com/YassineGuermazi/gestion-stages"))
                .andExpect(status().is3xxRedirection());

        // Teacher validates step and adds observation
        mockMvc.perform(post("/enseignant/" + ensId + "/stages/" + stageId + "/etapes/" + step.getId() + "/valider")
                        .with(user(ens))
                        .with(csrf())
                        .param("validee", "true")
                        .param("commentaire", "Excellent travail"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/enseignant/" + ensId + "/stages/" + stageId + "/observations")
                        .with(user(ens))
                        .with(csrf())
                        .param("type", "VALIDATION")
                        .param("contenu", "Cycle complet validé"))
                .andExpect(status().is3xxRedirection());

        // Student sees semantic badge & teacher observation
        mockMvc.perform(get("/etudiant/" + etuId + "/stage").with(user(etu)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Validée")))
                .andExpect(content().string(containsString("Cycle complet validé")))
                .andExpect(content().string(containsString("Livraison Sprint 3")));

        // Admin statistics dashboard renders cleanly with semantic badges
        mockMvc.perform(get("/admin/statistiques").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/statistiques"))
                .andExpect(content().string(containsString("En cours")));
    }
}
