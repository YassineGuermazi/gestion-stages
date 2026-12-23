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
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtudiantService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminEtudiantEnseignantMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private EtudiantService etudiantService;
    @Autowired private EnseignantService enseignantService;

    @Test
    @WithMockUser(username = "etudiant@iit.ens.tn", roles = "ETUDIANT")
    void nonAdminCannotAccessAdminCrudPages() throws Exception {
        mockMvc.perform(get("/admin/etudiants")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/enseignants")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void etudiantCrudSearchValidationDuplicateAndCsrfWork() throws Exception {
        mockMvc.perform(get("/admin/etudiants"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/etudiants/list"));

        mockMvc.perform(get("/admin/etudiants/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/etudiants/form"))
                .andExpect(content().string(containsString("name=\"_csrf\"")));

        // Validation errors keep user on form
        mockMvc.perform(post("/admin/etudiants")
                        .with(csrf())
                        .param("matricule", "")
                        .param("nom", "")
                        .param("prenom", "Ali")
                        .param("email", "bad-email")
                        .param("filiere", "GL")
                        .param("niveau", "3ème"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/etudiants/form"))
                .andExpect(model().attributeHasFieldErrors("etudiant", "matricule", "nom", "email"));

        // Valid creation
        mockMvc.perform(post("/admin/etudiants")
                        .with(csrf())
                        .param("matricule", "IIT-TEST-101")
                        .param("nom", "Kammoun")
                        .param("prenom", "Sami")
                        .param("email", "sami.kammoun.mvc@iit.ens.tn")
                        .param("filiere", "Génie Logiciel")
                        .param("niveau", "3ème année"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/etudiants"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        // Duplicate email shows readable error on form
        mockMvc.perform(post("/admin/etudiants")
                        .with(csrf())
                        .param("matricule", "IIT-TEST-102")
                        .param("nom", "Kammoun")
                        .param("prenom", "Sami2")
                        .param("email", "sami.kammoun.mvc@iit.ens.tn")
                        .param("filiere", "Génie Logiciel")
                        .param("niveau", "3ème année"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/etudiants/form"))
                .andExpect(model().attributeExists(FlashMessages.ERROR));

        // Search
        mockMvc.perform(get("/admin/etudiants").param("q", "Kammoun"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("IIT-TEST-101")))
                .andExpect(content().string(containsString("sami.kammoun.mvc@iit.ens.tn")));

        Long id = etudiantService.findByEmail("sami.kammoun.mvc@iit.ens.tn").getId();

        // Edit & update
        mockMvc.perform(get("/admin/etudiants/" + id + "/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/etudiants/form"))
                .andExpect(content().string(containsString("IIT-TEST-101")));

        mockMvc.perform(post("/admin/etudiants/" + id)
                        .with(csrf())
                        .param("matricule", "IIT-TEST-101")
                        .param("nom", "Kammoun-Updated")
                        .param("prenom", "Sami")
                        .param("email", "sami.kammoun.mvc@iit.ens.tn")
                        .param("filiere", "Génie Logiciel")
                        .param("niveau", "3ème année"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/etudiants"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        // Delete requires CSRF
        mockMvc.perform(post("/admin/etudiants/" + id + "/delete"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/etudiants/" + id + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/etudiants"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void enseignantCrudSearchValidationDuplicateAndCsrfWork() throws Exception {
        mockMvc.perform(get("/admin/enseignants"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/enseignants/list"));

        mockMvc.perform(post("/admin/enseignants")
                        .with(csrf())
                        .param("nom", "")
                        .param("prenom", "Nadia")
                        .param("email", "invalid")
                        .param("departement", "Info")
                        .param("specialite", "IA"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/enseignants/form"))
                .andExpect(model().attributeHasFieldErrors("enseignant", "nom", "email"));

        mockMvc.perform(post("/admin/enseignants")
                        .with(csrf())
                        .param("nom", "Masmoudi")
                        .param("prenom", "Nadia")
                        .param("email", "nadia.masmoudi.mvc@iit.ens.tn")
                        .param("departement", "Informatique")
                        .param("specialite", "Systèmes distribués"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/enseignants"))
                .andExpect(flash().attributeExists(FlashMessages.SUCCESS));

        mockMvc.perform(post("/admin/enseignants")
                        .with(csrf())
                        .param("nom", "Masmoudi")
                        .param("prenom", "Nadia")
                        .param("email", "nadia.masmoudi.mvc@iit.ens.tn")
                        .param("departement", "Informatique")
                        .param("specialite", "Systèmes distribués"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/enseignants/form"))
                .andExpect(model().attributeExists(FlashMessages.ERROR));

        mockMvc.perform(get("/admin/enseignants").param("q", "Masmoudi"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("nadia.masmoudi.mvc@iit.ens.tn")));

        Long id = enseignantService.findByEmail("nadia.masmoudi.mvc@iit.ens.tn").getId();

        mockMvc.perform(post("/admin/enseignants/" + id)
                        .with(csrf())
                        .param("nom", "Masmoudi-Updated")
                        .param("prenom", "Nadia")
                        .param("email", "nadia.masmoudi.mvc@iit.ens.tn")
                        .param("departement", "Informatique")
                        .param("specialite", "Cloud"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/enseignants"));

        mockMvc.perform(post("/admin/enseignants/" + id + "/delete"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/enseignants/" + id + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/enseignants"));
    }
}
