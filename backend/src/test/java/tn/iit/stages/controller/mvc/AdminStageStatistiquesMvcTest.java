package tn.iit.stages.controller.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminStageStatistiquesMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private EtudiantService etudiantService;
    @Autowired private EnseignantService enseignantService;
    @Autowired private EntrepriseService entrepriseService;
    @Autowired private StageService stageService;

    @Test
    @WithMockUser(username = "etudiant@iit.ens.tn", roles = "ETUDIANT")
    void nonAdminCannotAccessStagesOrStatistiques() throws Exception {
        mockMvc.perform(get("/admin/stages")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/statistiques")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void stageCrudFilterAssignmentValidationAndCsrfWork() throws Exception {
        Etudiant etudiant = etudiantService.create(new Etudiant(
                "IIT-STG-1", "Ayadi", "Rami", "rami.ayadi.stg@iit.ens.tn", "GL", "3ème"));
        Entreprise entreprise = entrepriseService.create(new Entreprise(
                "CloudCorp", "Cloud", "Sfax", "contact@cloudcorp.tn", "74000000", "Sami"));
        Enseignant ens1 = enseignantService.create(new Enseignant(
                "Ben Salem", "Hedi", "hedi.bensalem.stg@iit.ens.tn", "Info", "Java"));
        Enseignant ens2 = enseignantService.create(new Enseignant(
                "Triki", "Leila", "leila.triki.stg@iit.ens.tn", "Info", "Cloud"));

        mockMvc.perform(get("/admin/stages"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/stages/list"));

        // Invalid dates trigger BusinessRuleException shown on form
        mockMvc.perform(post("/admin/stages")
                        .with(csrf())
                        .param("titre", "Plateforme DevOps")
                        .param("description", "CI/CD")
                        .param("dateDebut", "2026-06-30")
                        .param("dateFin", "2026-01-01")
                        .param("statut", "EN_COURS")
                        .param("etudiantId", etudiant.getId().toString())
                        .param("entrepriseId", entreprise.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/stages/form"))
                .andExpect(model().attributeExists(FlashMessages.ERROR));

        // Valid stage creation
        mockMvc.perform(post("/admin/stages")
                        .with(csrf())
                        .param("titre", "Plateforme DevOps")
                        .param("description", "CI/CD et Kubernetes")
                        .param("dateDebut", "2026-02-01")
                        .param("dateFin", "2026-06-30")
                        .param("statut", "EN_COURS")
                        .param("etudiantId", etudiant.getId().toString())
                        .param("entrepriseId", entreprise.getId().toString())
                        .param("enseignantId", ens1.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/stages"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        // Status filter
        mockMvc.perform(get("/admin/stages").param("statut", "EN_COURS"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Plateforme DevOps")));

        // Verify entreprise detail renders stage.titre cleanly
        mockMvc.perform(get("/admin/entreprises/" + entreprise.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/entreprises/detail"))
                .andExpect(content().string(containsString("Plateforme DevOps")));

        Long stageId = stageService.findByEtudiantId(etudiant.getId()).get(0).getId();

        // Reassign teacher requires CSRF
        mockMvc.perform(post("/admin/stages/" + stageId + "/affecter")
                        .param("enseignantId", ens2.getId().toString()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/stages/" + stageId + "/affecter")
                        .with(csrf())
                        .param("enseignantId", ens2.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/stages"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        // Edit & update
        mockMvc.perform(get("/admin/stages/" + stageId + "/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/stages/form"));

        mockMvc.perform(post("/admin/stages/" + stageId)
                        .with(csrf())
                        .param("titre", "Plateforme DevOps V2")
                        .param("description", "CI/CD avancé")
                        .param("dateDebut", "2026-02-01")
                        .param("dateFin", "2026-06-30")
                        .param("statut", "EN_COURS"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/stages"));

        // Delete
        mockMvc.perform(post("/admin/stages/" + stageId + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/stages"));
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void statistiquesDashboardRendersKpisAndDistributions() throws Exception {
        mockMvc.perform(get("/admin/statistiques"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/statistiques"))
                .andExpect(content().string(containsString("Statistiques Globales")))
                .andExpect(content().string(containsString("Progression moyenne globale")))
                .andExpect(content().string(containsString("Par statut")))
                .andExpect(content().string(containsString("Par entreprise")))
                .andExpect(content().string(containsString("Par enseignant")));
    }
}
