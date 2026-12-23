package tn.iit.stages.controller.mvc;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import tn.iit.stages.security.CustomUserDetails;

/**
 * Helper de sécurité SSR pour les contrôles anti-IDOR et l'extraction
 * des identifiants métier ({@code enseignantId} / {@code etudiantId})
 * depuis le principal {@link CustomUserDetails}.
 */
@Component
public class MvcSecuritySupport {

    public boolean isAdmin(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    public Long extractEnseignantId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails user) {
            return user.getEnseignantId();
        }
        return null;
    }

    public Long extractEtudiantId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails user) {
            return user.getEtudiantId();
        }
        return null;
    }

    public void assertEnseignantAccess(Authentication authentication, Long requestedEnseignantId) {
        if (isAdmin(authentication)) {
            return;
        }
        Long connectedId = extractEnseignantId(authentication);
        if (connectedId != null && connectedId.equals(requestedEnseignantId)) {
            return;
        }
        throw new AccessDeniedException("Accès refusé : vous ne pouvez consulter que vos propres étudiants.");
    }

    public void assertEtudiantAccess(Authentication authentication, Long requestedEtudiantId) {
        if (isAdmin(authentication)) {
            return;
        }
        Long connectedId = extractEtudiantId(authentication);
        if (connectedId != null && connectedId.equals(requestedEtudiantId)) {
            return;
        }
        throw new AccessDeniedException("Accès refusé : vous ne pouvez consulter que votre propre stage.");
    }
}
