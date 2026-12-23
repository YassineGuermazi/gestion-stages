package tn.iit.stages.controller.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.exception.ResourceNotFoundException;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:mvc_error_test;DB_CLOSE_DELAY=-1")
@Import(GlobalMvcExceptionHandlerTest.TestMvcErrorController.class)
class GlobalMvcExceptionHandlerTest {

    @Autowired private MockMvc mockMvc;

    @Controller
    @RequestMapping("/error/test")
    static class TestMvcErrorController {

        @GetMapping("/not-found")
        public String notFound() {
            throw new ResourceNotFoundException("Stage", "id", 99L);
        }

        @GetMapping("/business-rule")
        public String businessRule() {
            throw new BusinessRuleException("Un étudiant ne peut pas avoir deux stages actifs");
        }

        @GetMapping("/duplicate")
        public String duplicate() {
            throw new DuplicateResourceException("Étudiant", "email", "dup@iit.ens.tn");
        }

        @GetMapping("/server-error")
        public String serverError() {
            throw new RuntimeException("secret-db-internal-detail");
        }

        @GetMapping("/flash-redirect")
        public String flashRedirect(RedirectAttributes redirectAttributes) {
            FlashMessages.addSuccess(redirectAttributes, "Opération réussie");
            FlashMessages.addWarning(redirectAttributes, "Vérification requise");
            return "redirect:/";
        }
    }

    @Test
    void resourceNotFoundRenders404Page() throws Exception {
        mockMvc.perform(get("/error/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"))
                .andExpect(content().string(containsString("Stage introuvable")))
                .andExpect(content().string(containsString("href=\"/\"")));
    }

    @Test
    void businessRuleRenders400Page() throws Exception {
        mockMvc.perform(get("/error/test/business-rule"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error/400"))
                .andExpect(content().string(containsString("deux stages actifs")))
                .andExpect(content().string(containsString("400")));
    }

    @Test
    void duplicateResourceRenders409On400Page() throws Exception {
        mockMvc.perform(get("/error/test/duplicate"))
                .andExpect(status().isConflict())
                .andExpect(view().name("error/400"))
                .andExpect(content().string(containsString("existe déjà")))
                .andExpect(content().string(containsString("409")));
    }

    @Test
    void unexpectedExceptionRenders500PageWithoutLeakingDetails() throws Exception {
        mockMvc.perform(get("/error/test/server-error"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error/500"))
                .andExpect(content().string(containsString("erreur inattendue")))
                .andExpect(content().string(not(containsString("secret-db-internal-detail"))));
    }

    @Test
    void flashMessagesSurvivePrgRedirectAndRenderInAlertsFragment() throws Exception {
        mockMvc.perform(get("/error/test/flash-redirect"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute(FlashMessages.SUCCESS, "Opération réussie"))
                .andExpect(flash().attribute(FlashMessages.WARNING, "Vérification requise"));

        mockMvc.perform(get("/")
                        .flashAttr(FlashMessages.SUCCESS, "Opération réussie")
                        .flashAttr(FlashMessages.WARNING, "Vérification requise"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("alert-success")))
                .andExpect(content().string(containsString("Opération réussie")))
                .andExpect(content().string(containsString("alert-warning")))
                .andExpect(content().string(containsString("Vérification requise")));
    }

    @Test
    void restApiErrorsRemainJsonAndAreNotInterceptedByMvcAdvice() throws Exception {
        mockMvc.perform(get("/api/statistiques"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }
}
