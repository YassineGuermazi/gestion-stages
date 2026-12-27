package tn.iit.stages.controller.mvc;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tn.iit.stages.entity.enums.Role;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.service.RegistrationService;

/**
 * Contrôleur Spring MVC pour l'authentification SSR ({@code /login}),
 * la page d'accès refusé ({@code /error/403}, {@code /access-denied})
 * et les redirections anti-IDOR vers l'espace personnel de l'utilisateur connecté.
 */
@Controller
public class AuthMvcController {

    private final MvcSecuritySupport securitySupport;
    private final RegistrationService registrationService;

    public AuthMvcController(MvcSecuritySupport securitySupport, RegistrationService registrationService) {
        this.securitySupport = securitySupport;
        this.registrationService = registrationService;
    }

    @GetMapping("/register")
    public String showRegister(Authentication authentication, Model model) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        model.addAttribute("selectedRole", Role.ETUDIANT.name());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String role,
            @RequestParam String nom,
            @RequestParam String prenom,
            @RequestParam(required = false) String matricule,
            @RequestParam(required = false) String filiere,
            @RequestParam(required = false) String niveau,
            @RequestParam(required = false) String departement,
            @RequestParam(required = false) String specialite,
            Model model) {
        try {
            Role parsedRole;
            try {
                parsedRole = Role.valueOf(role.trim().toUpperCase());
            } catch (Exception ex) {
                throw new BusinessRuleException("Rôle invalide : choisissez Étudiant ou Enseignant.");
            }
            registrationService.register(
                    email, password, parsedRole, nom, prenom,
                    matricule, filiere, niveau, departement, specialite);
            return "redirect:/login?registered=true";
        } catch (BusinessRuleException | DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("email", email);
            model.addAttribute("selectedRole", role);
            model.addAttribute("nom", nom);
            model.addAttribute("prenom", prenom);
            model.addAttribute("matricule", matricule);
            model.addAttribute("filiere", filiere);
            model.addAttribute("niveau", niveau);
            model.addAttribute("departement", departement);
            model.addAttribute("specialite", specialite);
            return "auth/register";
        }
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
