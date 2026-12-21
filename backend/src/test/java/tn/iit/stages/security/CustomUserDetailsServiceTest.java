package tn.iit.stages.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.entity.enums.Role;
import tn.iit.stages.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock private UtilisateurRepository utilisateurRepository;

    @InjectMocks private CustomUserDetailsService userDetailsService;

    @Test
    void loadsActiveSupervisorWithLinkedIdAndRoleAuthority() {
        Enseignant ens = new Enseignant("Zayani", "Mohamed", "mz@iit.tn", "Info", "Spring");
        ens.setId(42L);
        Utilisateur user = new Utilisateur("mz@iit.tn", "$2a$10$hashed", Role.ENSEIGNANT, true);
        user.setId(1L);
        user.setEnseignant(ens);

        when(utilisateurRepository.findByEmail("mz@iit.tn")).thenReturn(Optional.of(user));

        CustomUserDetails details = (CustomUserDetails) userDetailsService.loadUserByUsername("mz@iit.tn");
        assertThat(details.getUsername()).isEqualTo("mz@iit.tn");
        assertThat(details.getRole()).isEqualTo(Role.ENSEIGNANT);
        assertThat(details.getEnseignantId()).isEqualTo(42L);
        assertThat(details.getEtudiantId()).isNull();
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.getAuthorities()).extracting("authority").containsExactly("ROLE_ENSEIGNANT");
    }

    @Test
    void reflectsDisabledAccountAndThrowsOnUnknownEmail() {
        Etudiant etu = new Etudiant("M-1", "Ali", "Sami", "sami@iit.tn", "GL", "3A");
        etu.setId(7L);
        Utilisateur inactive = new Utilisateur("sami@iit.tn", "$2a$10$hashed", Role.ETUDIANT, false);
        inactive.setId(2L);
        inactive.setEtudiant(etu);

        when(utilisateurRepository.findByEmail("sami@iit.tn")).thenReturn(Optional.of(inactive));
        CustomUserDetails details = (CustomUserDetails) userDetailsService.loadUserByUsername("sami@iit.tn");
        assertThat(details.isEnabled()).isFalse();
        assertThat(details.isAccountNonLocked()).isFalse();
        assertThat(details.getEtudiantId()).isEqualTo(7L);

        when(utilisateurRepository.findByEmail("missing@iit.tn")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("missing@iit.tn"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void bcryptEncoderGeneratesSaltedUniqueHashesAndVerifiesCorrectly() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash1 = encoder.encode("Secret@2026");
        String hash2 = encoder.encode("Secret@2026");

        assertThat(hash1).startsWith("$2a$");
        assertThat(hash1).isNotEqualTo(hash2);
        assertThat(encoder.matches("Secret@2026", hash1)).isTrue();
        assertThat(encoder.matches("Secret@2026", hash2)).isTrue();
        assertThat(encoder.matches("WrongPassword", hash1)).isFalse();
    }
}
