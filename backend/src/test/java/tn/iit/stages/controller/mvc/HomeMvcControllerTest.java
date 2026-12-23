package tn.iit.stages.controller.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HomeMvcControllerTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void homePageAccessibleAnonymouslyAndRendersThreeActorSpaces() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Administrateur pédagogique")))
                .andExpect(content().string(containsString("Enseignant encadrant")))
                .andExpect(content().string(containsString("Étudiant stagiaire")))
                .andExpect(content().string(containsString("/css/app.css")))
                .andExpect(content().string(containsString("iit-navbar")))
                .andExpect(content().string(containsString("iit-sidebar")))
                .andExpect(content().string(containsString("iit-footer")));
    }

    @Test
    void staticAppCssIsServedWithoutAuth() throws Exception {
        mockMvc.perform(get("/css/app.css"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/css"))
                .andExpect(content().string(containsString("--iit-primary")));
    }

    @Test
    @WithMockUser(username = "admin@iit.ens.tn", roles = "ADMIN")
    void homePageForAuthenticatedUserShowsLogoutFormWithCsrf() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("action=\"/logout\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("admin@iit.ens.tn")));
    }
}
