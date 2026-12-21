package tn.iit.stages.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.entity.enums.Role;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtapeProgressionRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionSuiviRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.UtilisateurRepository;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "app.seed.enabled=true")
class DataInitializerTest {

    @Autowired private DataInitializer dataInitializer;
    @Autowired private EtudiantRepository etudiantRepository;
    @Autowired private EnseignantRepository enseignantRepository;
    @Autowired private EntrepriseRepository entrepriseRepository;
    @Autowired private StageRepository stageRepository;
    @Autowired private EtapeProgressionRepository etapeProgressionRepository;
    @Autowired private ReunionSuiviRepository reunionSuiviRepository;
    @Autowired private ObservationRepository observationRepository;
    @Autowired private LivrableRepository livrableRepository;
    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void seedsMinimalDatasetAndBcryptDemoAccountsIdempotently() {
        assertThat(etudiantRepository.count()).isEqualTo(1);
        assertThat(enseignantRepository.count()).isEqualTo(1);
        assertThat(entrepriseRepository.count()).isEqualTo(1);
        assertThat(stageRepository.count()).isEqualTo(1);
        assertThat(etapeProgressionRepository.count()).isEqualTo(2);
        assertThat(reunionSuiviRepository.count()).isEqualTo(1);
        assertThat(observationRepository.count()).isEqualTo(1);
        assertThat(livrableRepository.count()).isEqualTo(1);
        assertThat(utilisateurRepository.count()).isEqualTo(3);

        Utilisateur admin = utilisateurRepository.findByEmail(DataInitializer.DEMO_ADMIN_EMAIL).orElseThrow();
        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.getMotDePasse()).isNotEqualTo(DataInitializer.DEMO_ADMIN_PASSWORD);
        assertThat(admin.getMotDePasse()).startsWith("$2");
        assertThat(passwordEncoder.matches(DataInitializer.DEMO_ADMIN_PASSWORD, admin.getMotDePasse())).isTrue();

        Utilisateur etudiantUser = utilisateurRepository.findByEmail(DataInitializer.DEMO_ETUDIANT_EMAIL).orElseThrow();
        assertThat(etudiantUser.getRole()).isEqualTo(Role.ETUDIANT);
        assertThat(etudiantUser.getEtudiant()).isNotNull();

        Utilisateur enseignantUser = utilisateurRepository.findByEmail(DataInitializer.DEMO_ENSEIGNANT_EMAIL).orElseThrow();
        assertThat(enseignantUser.getRole()).isEqualTo(Role.ENSEIGNANT);
        assertThat(enseignantUser.getEnseignant()).isNotNull();

        // Re-running should be a safe no-op (idempotence check)
        dataInitializer.run();
        assertThat(etudiantRepository.count()).isEqualTo(1);
        assertThat(stageRepository.count()).isEqualTo(1);
        assertThat(utilisateurRepository.count()).isEqualTo(3);
    }
}
