package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.model.StatistiquesGlobales;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StatistiquesServiceTest {

    @Autowired private StatistiquesService statistiquesService;
    @Autowired private EtudiantRepository etudiantRepository;
    @Autowired private EnseignantRepository enseignantRepository;
    @Autowired private EntrepriseRepository entrepriseRepository;
    @Autowired private StageRepository stageRepository;

    @Test
    @WithMockUser(roles = "ADMIN")
    void emptyDatabaseReturnsZerosWithoutNullPointerException() {
        StatistiquesGlobales stats = statistiquesService.getStatistiquesGlobales();

        assertThat(stats.totalEtudiants()).isZero();
        assertThat(stats.totalEnseignants()).isZero();
        assertThat(stats.totalEntreprises()).isZero();
        assertThat(stats.totalStages()).isZero();
        assertThat(stats.stagesSansEncadrant()).isZero();
        assertThat(stats.progressionMoyenneGlobale()).isEqualTo(0.0);
        assertThat(stats.stagesParStatut()).containsEntry(StatutStage.EN_COURS, 0L);
        assertThat(stats.stagesParEntreprise()).isEmpty();
        assertThat(stats.stagesParEnseignant()).isEmpty();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void computesTotalsDistributionsAndAverageProgression() {
        Etudiant e1 = etudiantRepository.save(new Etudiant("M-1", "Ali", "Sami", "s1@iit.tn", "GL", "3A"));
        Etudiant e2 = etudiantRepository.save(new Etudiant("M-2", "Ben", "Nour", "s2@iit.tn", "GL", "3A"));
        Etudiant e3 = etudiantRepository.save(new Etudiant("M-3", "Khelil", "Ines", "s3@iit.tn", "GL", "3A"));

        Enseignant ens = enseignantRepository.save(new Enseignant("Zayani", "Mohamed", "mz@iit.tn", "Info", "Spring"));
        Entreprise ent1 = entrepriseRepository.save(new Entreprise("SfaxTech", "IT", "Sfax", "c@st.tn", "74", "K"));
        Entreprise ent2 = entrepriseRepository.save(new Entreprise("TunCloud", "Cloud", "Tunis", "c@tc.tn", "71", "A"));

        Stage s1 = new Stage("Stage 1", "Desc", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 5, 1),
                StatutStage.EN_COURS, e1, ens, ent1);
        s1.setProgressionGlobale(60);
        stageRepository.save(s1);

        Stage s2 = new Stage("Stage 2", "Desc", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 5, 1),
                StatutStage.TERMINE, e2, ens, ent1);
        s2.setProgressionGlobale(100);
        stageRepository.save(s2);

        Stage s3 = new Stage("Stage 3", "Desc", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 6, 1),
                StatutStage.EN_ATTENTE, e3, null, ent2);
        s3.setProgressionGlobale(0);
        stageRepository.save(s3);

        StatistiquesGlobales stats = statistiquesService.getStatistiquesGlobales();

        assertThat(stats.totalEtudiants()).isEqualTo(3);
        assertThat(stats.totalEnseignants()).isEqualTo(1);
        assertThat(stats.totalEntreprises()).isEqualTo(2);
        assertThat(stats.totalStages()).isEqualTo(3);
        assertThat(stats.stagesSansEncadrant()).isEqualTo(1);
        assertThat(stats.stagesParStatut())
                .containsEntry(StatutStage.EN_COURS, 1L)
                .containsEntry(StatutStage.TERMINE, 1L)
                .containsEntry(StatutStage.EN_ATTENTE, 1L)
                .containsEntry(StatutStage.ANNULE, 0L);
        assertThat(stats.stagesParEntreprise())
                .containsEntry("SfaxTech", 2L)
                .containsEntry("TunCloud", 1L);
        assertThat(stats.stagesParEnseignant())
                .containsEntry("Mohamed Zayani", 2L);
        assertThat(stats.progressionMoyenneGlobale()).isEqualTo(53.33);
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void deniesAccessToNonAdminRoleViaPreAuthorize() {
        assertThatThrownBy(() -> statistiquesService.getStatistiquesGlobales())
                .isInstanceOf(AccessDeniedException.class);
    }
}
