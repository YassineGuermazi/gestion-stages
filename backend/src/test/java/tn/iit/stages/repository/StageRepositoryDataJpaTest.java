package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.entity.enums.Role;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.entity.enums.StatutReunion;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.entity.enums.TypeLivrable;
import tn.iit.stages.entity.enums.TypeObservation;

@DataJpaTest
@ActiveProfiles("test")
class StageRepositoryDataJpaTest {

    @Autowired private EtudiantRepository etudiantRepository;
    @Autowired private EnseignantRepository enseignantRepository;
    @Autowired private EntrepriseRepository entrepriseRepository;
    @Autowired private StageRepository stageRepository;
    @Autowired private EtapeProgressionRepository etapeProgressionRepository;
    @Autowired private ReunionSuiviRepository reunionSuiviRepository;
    @Autowired private ObservationRepository observationRepository;
    @Autowired private LivrableRepository livrableRepository;
    @Autowired private UtilisateurRepository utilisateurRepository;

    @Test
    void aggregateStatisticsQueriesAndJoinFetchWorkAccurately() {
        assertThat(stageRepository.findAverageProgressionGlobale()).isNull();

        Etudiant e1 = etudiantRepository.save(new Etudiant("MAT-1", "Ben Ali", "Amine", "e1@iit.tn", "GL", "3A"));
        Etudiant e2 = etudiantRepository.save(new Etudiant("MAT-2", "Kammoun", "Nour", "e2@iit.tn", "IA", "3A"));
        Enseignant ens = enseignantRepository.save(new Enseignant("Zayani", "Mohamed", "mz@iit.tn", "Info", "Spring"));
        Entreprise ent1 = entrepriseRepository.save(new Entreprise("SfaxTech", "IT", "Sfax", "c@st.tn", "74", "K"));
        Entreprise ent2 = entrepriseRepository.save(new Entreprise("CloudTN", "Cloud", "Tunis", "c@ct.tn", "71", "S"));

        Stage s1 = new Stage("S1", "D1", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 5, 1),
                StatutStage.EN_COURS, e1, ens, ent1);
        s1.setProgressionGlobale(80);
        stageRepository.save(s1);

        Stage s2 = new Stage("S2", "D2", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 6, 1),
                StatutStage.EN_ATTENTE, e2, null, ent2);
        s2.setProgressionGlobale(20);
        stageRepository.save(s2);

        assertThat(stageRepository.findAllWithDetails()).hasSize(2);
        assertThat(stageRepository.findByStatutWithDetails(StatutStage.EN_COURS)).hasSize(1);
        assertThat(stageRepository.findByEnseignantIdWithDetails(ens.getId())).hasSize(1);
        assertThat(stageRepository.findByEntrepriseIdWithDetails(ent1.getId())).hasSize(1);
        assertThat(stageRepository.countByEnseignantIsNull()).isEqualTo(1);
        assertThat(stageRepository.findAverageProgressionGlobale()).isEqualTo(50.0);
        assertThat(stageRepository.countStagesGroupByStatut()).hasSize(2);
        assertThat(stageRepository.countStagesGroupByEntreprise()).hasSize(2);
        assertThat(stageRepository.countStagesGroupByEnseignant()).hasSize(1);
    }

    @Test
    void deletingStageCascadesToDependentFollowUpEntities() {
        Etudiant e = etudiantRepository.save(new Etudiant("MAT-C", "Triki", "Ines", "ines@iit.tn", "GL", "3A"));
        Enseignant ens = enseignantRepository.save(new Enseignant("Frikha", "Nadia", "nf@iit.tn", "Info", "Data"));
        Entreprise ent = entrepriseRepository.save(new Entreprise("MedData", "Data", "Tunis", "c@md.tn", "71", "W"));

        Stage stage = new Stage("Stage Cascade", "Desc", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 5, 1),
                StatutStage.EN_COURS, e, ens, ent);
        stage.getEtapes().add(new EtapeProgression("E1", "D", 1, 50, StatutEtape.EN_COURS, LocalDate.of(2026, 3, 1), stage));
        stage.getReunions().add(new ReunionSuivi(LocalDateTime.of(2026, 3, 1, 10, 0), "Meet", "ODJ", null, StatutReunion.PLANIFIEE, stage, ens));
        stage.getObservations().add(new Observation("Obs", TypeObservation.OBSERVATION, stage, ens));
        stage.getLivrables().add(new Livrable("Liv", TypeLivrable.RAPPORT, "https://example.com/r.pdf", null, stage));

        Stage saved = stageRepository.saveAndFlush(stage);
        assertThat(etapeProgressionRepository.findByStageIdOrderByOrdreAsc(saved.getId())).hasSize(1);
        assertThat(reunionSuiviRepository.findByStageIdOrderByDateHeureDesc(saved.getId())).hasSize(1);
        assertThat(observationRepository.findByStageIdOrderByDateCreationDesc(saved.getId())).hasSize(1);
        assertThat(livrableRepository.findByStageIdOrderByDateDepotDesc(saved.getId())).hasSize(1);

        stageRepository.delete(saved);
        stageRepository.flush();

        assertThat(etapeProgressionRepository.count()).isZero();
        assertThat(reunionSuiviRepository.count()).isZero();
        assertThat(observationRepository.count()).isZero();
        assertThat(livrableRepository.count()).isZero();
    }

    @Test
    void enforcesUniqueEmailOnEtudiant() {
        etudiantRepository.saveAndFlush(new Etudiant("M-10", "Sellami", "Mariem", "unique@iit.tn", "Embarqué", "2A"));
        assertThatThrownBy(() -> etudiantRepository.saveAndFlush(
                new Etudiant("M-11", "Autre", "Nom", "unique@iit.tn", "GL", "3A")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesUniqueEmailOnEnseignant() {
        enseignantRepository.saveAndFlush(new Enseignant("Bouaziz", "Hichem", "hb@iit.tn", "GL", "DevOps"));
        assertThatThrownBy(() -> enseignantRepository.saveAndFlush(
                new Enseignant("Autre", "Prof", "hb@iit.tn", "Info", "Web")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesUniqueEmailOnUtilisateur() {
        utilisateurRepository.saveAndFlush(new Utilisateur("u1@iit.tn", "$2a$10$hash1", Role.ADMIN, true));
        assertThatThrownBy(() -> utilisateurRepository.saveAndFlush(
                new Utilisateur("u1@iit.tn", "$2a$10$hash2", Role.ETUDIANT, true)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void multiFieldSearchFindsStudentByFiliere() {
        etudiantRepository.saveAndFlush(new Etudiant("M-12", "Sellami", "Mariem", "mariem@iit.tn", "Embarqué", "2A"));
        List<Etudiant> foundByFiliere = etudiantRepository
                .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrMatriculeContainingIgnoreCaseOrFiliereContainingIgnoreCase(
                        "embarq", "embarq", "embarq", "embarq");
        assertThat(foundByFiliere).hasSize(1);
    }
}
