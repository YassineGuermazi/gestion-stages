package tn.iit.stages.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.entity.enums.Role;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.entity.enums.StatutStage;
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
    void seedsRealisticDatasetAndBcryptDemoAccountsIdempotently() {
        assertThat(etudiantRepository.count()).isEqualTo(6);
        assertThat(enseignantRepository.count()).isEqualTo(3);
        assertThat(entrepriseRepository.count()).isEqualTo(4);
        assertThat(stageRepository.count()).isEqualTo(5);
        assertThat(stageRepository.countByEnseignantIsNull()).isEqualTo(1);
        assertThat(stageRepository.countByStatut(StatutStage.EN_COURS)).isEqualTo(3);
        assertThat(stageRepository.countByStatut(StatutStage.TERMINE)).isEqualTo(1);
        assertThat(stageRepository.countByStatut(StatutStage.EN_ATTENTE)).isEqualTo(1);

        // All 5 step statuses are represented in the demo data
        List<EtapeProgression> allEtapes = etapeProgressionRepository.findAll();
        assertThat(allEtapes).extracting(EtapeProgression::getStatut).contains(
                StatutEtape.A_FAIRE,
                StatutEtape.EN_COURS,
                StatutEtape.SOUMISE,
                StatutEtape.VALIDEE,
                StatutEtape.A_CORRIGER);

        assertThat(reunionSuiviRepository.count()).isGreaterThanOrEqualTo(5);
        assertThat(observationRepository.count()).isGreaterThanOrEqualTo(6);
        assertThat(livrableRepository.count()).isGreaterThanOrEqualTo(5);

        // Every stage's progressionGlobale matches the exact average of its steps
        for (Stage stage : stageRepository.findAll()) {
            List<EtapeProgression> steps = etapeProgressionRepository.findByStageIdOrderByOrdreAsc(stage.getId());
            int expected = (int) Math.round(steps.stream()
                    .mapToInt(EtapeProgression::getPourcentageAvancement)
                    .average()
                    .orElse(0.0));
            assertThat(stage.getProgressionGlobale()).isEqualTo(expected);
        }

        // 1 admin + 3 supervisors + 6 students = 10 BCrypt users
        assertThat(utilisateurRepository.count()).isEqualTo(10);
        Utilisateur admin = utilisateurRepository.findByEmail(DataInitializer.DEMO_ADMIN_EMAIL).orElseThrow();
        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.getMotDePasse()).startsWith("$2");
        assertThat(passwordEncoder.matches(DataInitializer.DEMO_ADMIN_PASSWORD, admin.getMotDePasse())).isTrue();

        // Idempotence across repeated runs
        dataInitializer.run();
        dataInitializer.run();
        assertThat(etudiantRepository.count()).isEqualTo(6);
        assertThat(stageRepository.count()).isEqualTo(5);
        assertThat(utilisateurRepository.count()).isEqualTo(10);
    }
}
