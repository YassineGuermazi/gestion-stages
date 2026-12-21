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
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.entity.enums.StatutReunion;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.entity.enums.TypeLivrable;
import tn.iit.stages.entity.enums.TypeObservation;

@DataJpaTest
@ActiveProfiles("test")
class DomainPersistenceTest {

    @Autowired private EtudiantRepository etudiantRepository;
    @Autowired private EnseignantRepository enseignantRepository;
    @Autowired private EntrepriseRepository entrepriseRepository;
    @Autowired private StageRepository stageRepository;
    @Autowired private EtapeProgressionRepository etapeProgressionRepository;
    @Autowired private ReunionSuiviRepository reunionSuiviRepository;
    @Autowired private ObservationRepository observationRepository;
    @Autowired private LivrableRepository livrableRepository;

    @Test
    void persistsFullInternshipGraphAndQueriesRelations() {
        Etudiant etudiant = etudiantRepository.save(new Etudiant(
                "IIT-2026-100", "Trabelsi", "Sami", "sami.trabelsi@iit.ens.tn", "GL", "3ème année"));
        Enseignant enseignant = enseignantRepository.save(new Enseignant(
                "Kammoun", "Nadia", "nadia.kammoun@iit.ens.tn", "Informatique", "Spring & Cloud"));
        Entreprise entreprise = entrepriseRepository.save(new Entreprise(
                "TunisiaCloud", "IT", "Sfax", "rh@tunisiacloud.tn", "+216 74 111 222", "Ali Mansour"));

        Stage stage = stageRepository.save(new Stage(
                "API REST & Suivi",
                "Développement d'un module de suivi",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 6, 1),
                StatutStage.EN_COURS,
                etudiant,
                enseignant,
                entreprise));

        etapeProgressionRepository.save(new EtapeProgression(
                "Étape 2", "Implémentation", 2, 30, StatutEtape.EN_COURS, LocalDate.of(2026, 4, 1), stage));
        etapeProgressionRepository.save(new EtapeProgression(
                "Étape 1", "Conception", 1, 100, StatutEtape.VALIDEE, LocalDate.of(2026, 3, 1), stage));

        reunionSuiviRepository.save(new ReunionSuivi(
                LocalDateTime.of(2026, 3, 10, 14, 0),
                "Meet",
                "Point d'avancement",
                null,
                StatutReunion.PLANIFIEE,
                stage,
                enseignant));

        Observation obs = observationRepository.save(new Observation(
                "Bon début", TypeObservation.OBSERVATION, stage, enseignant));
        Livrable liv = livrableRepository.save(new Livrable(
                "Dépôt Git", TypeLivrable.CODE_SOURCE, "https://github.com/example/repo", "Code source", stage));

        assertThat(stageRepository.findByEtudiantId(etudiant.getId())).hasSize(1);
        assertThat(stageRepository.findByEnseignantId(enseignant.getId())).hasSize(1);
        assertThat(stageRepository.existsByEtudiantIdAndStatutIn(
                etudiant.getId(), List.of(StatutStage.EN_ATTENTE, StatutStage.EN_COURS))).isTrue();

        List<EtapeProgression> orderedEtapes = etapeProgressionRepository.findByStageIdOrderByOrdreAsc(stage.getId());
        assertThat(orderedEtapes).extracting(EtapeProgression::getOrdre).containsExactly(1, 2);

        assertThat(reunionSuiviRepository.findByStageIdOrderByDateHeureDesc(stage.getId())).hasSize(1);
        assertThat(observationRepository.findByStageIdOrderByDateCreationDesc(stage.getId())).hasSize(1);
        assertThat(obs.getDateCreation()).isNotNull();
        assertThat(livrableRepository.findByStageIdOrderByDateDepotDesc(stage.getId())).hasSize(1);
        assertThat(liv.getDateDepot()).isNotNull();
    }

    @Test
    void enforcesUniqueMatriculeOnEtudiant() {
        etudiantRepository.saveAndFlush(new Etudiant(
                "IIT-DUP-01", "Ben Salah", "Omar", "omar1@iit.ens.tn", "GL", "3ème année"));

        Etudiant duplicate = new Etudiant(
                "IIT-DUP-01", "Ben Salah", "Youssef", "youssef2@iit.ens.tn", "GL", "3ème année");

        assertThatThrownBy(() -> etudiantRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
