package tn.iit.stages.controller.mvc;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Injecte automatiquement les identifiants métier de l'utilisateur connecté
 * ({@code enseignantId} et {@code etudiantId}) dans le modèle de toutes les vues MVC
 * afin d'alimenter les liens dynamiques de la navigation latérale.
 */
@ControllerAdvice(basePackages = "tn.iit.stages.controller.mvc")
public class MvcUserContextAdvice {

    private final MvcSecuritySupport securitySupport;

    public MvcUserContextAdvice(MvcSecuritySupport securitySupport) {
        this.securitySupport = securitySupport;
    }

    @ModelAttribute("enseignantId")
    public Long enseignantId(Authentication authentication) {
        return securitySupport.extractEnseignantId(authentication);
    }

    @ModelAttribute("etudiantId")
    public Long etudiantId(Authentication authentication) {
        return securitySupport.extractEtudiantId(authentication);
    }
}
