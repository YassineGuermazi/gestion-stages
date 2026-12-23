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
import tn.iit.stages.service.EntrepriseService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminEntrepriseMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private EntrepriseService entrepriseService;

    @Test
    @WithMockUser(username = "etudiant@iit.ens.tn", roles = "ETUDIANT")
    void nonAdminCannotAccessEntreprises() throws Exception {
        mockMvc.perform(get("/admin/entreprises")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void entrepriseCrudSearchDetailValidationAndCsrfWork() throws Exception {
        mockMvc.perform(get("/admin/entreprises"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/entreprises/list"));

        mockMvc.perform(get("/admin/entreprises/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/entreprises/form"))
                .andExpect(content().string(containsString("name=\"_csrf\"")));

        mockMvc.perform(post("/admin/entreprises")
                        .with(csrf())
                        .param("nom", "")
                        .param("secteur", "")
                        .param("adresse", "")
                        .param("emailContact", "bad-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/entreprises/form"))
                .andExpect(model().attributeHasFieldErrors("entreprise", "nom", "secteur", "adresse", "emailContact"));

        mockMvc.perform(post("/admin/entreprises")
                        .with(csrf())
                        .param("nom", "NovaPay Labs")
                        .param("secteur", "FinTech")
                        .param("adresse", "Technopôle Sfax")
                        .param("emailContact", "stages@novapay.tn")
                        .param("telephone", "+216 74 123 456")
                        .param("tuteurEntreprise", "Karim Trabelsi"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/entreprises"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        mockMvc.perform(get("/admin/entreprises").param("q", "FinTech"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("NovaPay Labs")))
                .andExpect(content().string(containsString("stages@novapay.tn")));

        Long id = entrepriseService.search("FinTech").get(0).getId();

        mockMvc.perform(get("/admin/entreprises/" + id))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/entreprises/detail"))
                .andExpect(content().string(containsString("Technopôle Sfax")))
                .andExpect(content().string(containsString("Karim Trabelsi")))
                .andExpect(content().string(containsString("Stages accueillis")));

        mockMvc.perform(get("/admin/entreprises/" + id + "/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/entreprises/form"))
                .andExpect(content().string(containsString("NovaPay Labs")));

        mockMvc.perform(post("/admin/entreprises/" + id)
                        .with(csrf())
                        .param("nom", "NovaPay Labs SA")
                        .param("secteur", "FinTech")
                        .param("adresse", "Technopôle Sfax")
                        .param("emailContact", "stages@novapay.tn")
                        .param("telephone", "+216 74 123 456")
                        .param("tuteurEntreprise", "Karim Trabelsi"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/entreprises"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        mockMvc.perform(post("/admin/entreprises/" + id + "/delete"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/entreprises/" + id + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/entreprises"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));
    }
}
