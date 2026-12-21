package tn.iit.stages.security;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.entity.enums.Role;

/**
 * Spring Security {@link UserDetails} principal carrying role and linked actor IDs
 * ({@code etudiantId} / {@code enseignantId}) for RBAC, anti-IDOR checks (#42), and JWT {@code /api/auth/me} (#41).
 */
public class CustomUserDetails implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final Role role;
    private final boolean active;
    private final Long etudiantId;
    private final Long enseignantId;

    public CustomUserDetails(
            Long id,
            String email,
            String password,
            Role role,
            boolean active,
            Long etudiantId,
            Long enseignantId) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.role = role;
        this.active = active;
        this.etudiantId = etudiantId;
        this.enseignantId = enseignantId;
    }

    public static CustomUserDetails from(Utilisateur utilisateur) {
        Long linkedEtudiantId = utilisateur.getEtudiant() != null ? utilisateur.getEtudiant().getId() : null;
        Long linkedEnseignantId = utilisateur.getEnseignant() != null ? utilisateur.getEnseignant().getId() : null;
        return new CustomUserDetails(
                utilisateur.getId(),
                utilisateur.getEmail(),
                utilisateur.getMotDePasse(),
                utilisateur.getRole(),
                utilisateur.isActif(),
                linkedEtudiantId,
                linkedEnseignantId);
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public Long getEnseignantId() {
        return enseignantId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.getAuthority()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
