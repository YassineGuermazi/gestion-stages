package tn.iit.stages.controller.mvc;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Contrôleur Spring MVC pour l'authentification SSR ({@code /login}),
 * la page d'accès refusé ({@code /error/403}, {@code /access-denied})
 * et les redirections anti-IDOR vers l'espace personnel de l'utilisateur connecté.
 */
@Controller
public class AuthMvcController {

    private final MvcSecuritySupport securitySupport;

    public AuthMvcController(MvcSecuritySupport securitySupport) {
        this.securitySupport = securitySupport;
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "auth/login";
    }

    @GetMapping({"/error/403", "/access-denied"})
    public String accessDenied(HttpServletRequest request, HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("activePage", "");
        model.addAttribute("statusCode", HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("errorTitle", "Accès refusé");
        model.addAttribute("errorDetail", "Vous ne disposez pas des autorisations nécessaires pour accéder à cette ressource.");
        model.addAttribute("requestPath", request.getRequestURI());
        return "error/403";
    }

    @GetMapping("/enseignant/mes-etudiants")
    public String mesEtudiants(Authentication authentication) {
        Long enseignantId = securitySupport.extractEnseignantId(authentication);
        if (enseignantId != null) {
            return "redirect:/enseignant/" + enseignantId + "/etudiants";
        }
        if (securitySupport.isAdmin(authentication)) {
            return "redirect:/admin/enseignants";
        }
        throw new AccessDeniedException("Aucun profil enseignant associé à ce compte.");
    }

    @GetMapping("/etudiant/mon-stage")
    public String monStage(Authentication authentication) {
        Long etudiantId = securitySupport.extractEtudiantId(authentication);
        if (etudiantId != null) {
            return "redirect:/etudiant/" + etudiantId + "/stage";
        }
        if (securitySupport.isAdmin(authentication)) {
            return "redirect:/admin/stages";
        }
        throw new AccessDeniedException("Aucun profil étudiant associé à ce compte.");
    }
}
