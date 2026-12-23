package tn.iit.stages.controller.mvc;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.iit.stages.security.CustomUserDetails;

/**
 * Contrôleur Spring MVC de la page d'accueil SSR ({@code /}).
 */
@Controller
public class HomeMvcController {

    @GetMapping("/")
    public String index(Authentication authentication, Model model) {
        model.addAttribute("activePage", "home");
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails user) {
            model.addAttribute("enseignantId", user.getEnseignantId());
            model.addAttribute("etudiantId", user.getEtudiantId());
        }
        return "index";
    }
}
