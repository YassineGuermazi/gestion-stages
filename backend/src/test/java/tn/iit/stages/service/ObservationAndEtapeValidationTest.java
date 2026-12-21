package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.entity.enums.TypeObservation;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EtapeProgressionRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.impl.EtapeProgressionServiceImpl;
import tn.iit.stages.service.impl.ObservationServiceImpl;

@ExtendWith(MockitoExtension.class)
class ObservationAndEtapeValidationTest {

    @Mock private ObservationRepository observationRepository;
    @Mock private EtapeProgressionRepository etapeProgressionRepository;
    @Mock private StageRepository stageRepository;
    @Mock private EnseignantRepository enseignantRepository;
    @Mock private StageService stageService;

    @InjectMocks private ObservationServiceImpl observationService;
    @InjectMocks private EtapeProgressionServiceImpl etapeService;

    @Test
    void observationAjouterValidatesSupervisorAndSaves() {
        Enseignant ens = new Enseignant("Zayani", "Mohamed", "mz@iit.tn", "Info", "Spring");
        ens.setId(3L);
        Stage stage = new Stage();
        stage.setId(10L);
        stage.setEnseignant(ens);

        Observation input = new Observation("  Excellent travail UML  ", TypeObservation.FELICITATION, null, null);
        when(stageRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(stage));
        when(enseignantRepository.findById(3L)).thenReturn(Optional.of(ens));
        when(observationRepository.save(any(Observation.class))).thenAnswer(inv -> inv.getArgument(0));

        Observation saved = observationService.ajouter(10L, 3L, input);
        assertThat(saved.getContenu()).isEqualTo("Excellent travail UML");
        assertThat(saved.getType()).isEqualTo(TypeObservation.FELICITATION);
        assertThat(saved.getStage()).isEqualTo(stage);
        assertThat(saved.getEnseignant()).isEqualTo(ens);
    }

    @Test
    void validerEtapeSetsValidated100PercentDateAndRecalculatesStage() {
        Enseignant ens = new Enseignant("Zayani", "Mohamed", "mz@iit.tn", "Info", "Spring");
        ens.setId(3L);
        Stage stage = new Stage();
        stage.setId(10L);
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEnseignant(ens);

        EtapeProgression etape = new EtapeProgression("Conception", "UML", 1, 80, StatutEtape.SOUMISE, null, stage);
        etape.setId(50L);

        when(etapeProgressionRepository.findByIdWithStage(50L)).thenReturn(Optional.of(etape));
        when(enseignantRepository.findById(3L)).thenReturn(Optional.of(ens));
        when(etapeProgressionRepository.save(any(EtapeProgression.class))).thenAnswer(inv -> inv.getArgument(0));
        when(observationRepository.save(any(Observation.class))).thenAnswer(inv -> inv.getArgument(0));

        EtapeProgression validated = etapeService.validerOuRefuser(50L, true, 3L, "Très propre");

        assertThat(validated.getStatut()).isEqualTo(StatutEtape.VALIDEE);
        assertThat(validated.getPourcentageAvancement()).isEqualTo(100);
        assertThat(validated.getDateValidation()).isEqualTo(LocalDate.now());
        assertThat(validated.getCommentaireValidation()).isEqualTo("Très propre");
        verify(observationRepository).save(any(Observation.class));
        verify(stageService).recalculerProgressionGlobale(10L);
    }

    @Test
    void refuserEtapeSetsACorrigerClearsValidationDateAndRecalculates() {
        Enseignant ens = new Enseignant("Zayani", "Mohamed", "mz@iit.tn", "Info", "Spring");
        ens.setId(3L);
        Stage stage = new Stage();
        stage.setId(10L);
        stage.setEnseignant(ens);

        EtapeProgression etape = new EtapeProgression("Tests", "JUnit", 2, 100, StatutEtape.SOUMISE, null, stage);
        etape.setId(51L);
        etape.setDateValidation(LocalDate.now());

        when(etapeProgressionRepository.findByIdWithStage(51L)).thenReturn(Optional.of(etape));
        when(enseignantRepository.findById(3L)).thenReturn(Optional.of(ens));
        when(etapeProgressionRepository.save(any(EtapeProgression.class))).thenAnswer(inv -> inv.getArgument(0));

        EtapeProgression rejected = etapeService.validerOuRefuser(51L, false, 3L, "Ajouter les tests d'erreur 404");

        assertThat(rejected.getStatut()).isEqualTo(StatutEtape.A_CORRIGER);
        assertThat(rejected.getDateValidation()).isNull();
        assertThat(rejected.getPourcentageAvancement()).isEqualTo(80);
        assertThat(rejected.getCommentaireValidation()).isEqualTo("Ajouter les tests d'erreur 404");
        verify(stageService).recalculerProgressionGlobale(10L);
    }

    @Test
    void declarerAvancementUpdatesProgressAndBlocksAlreadyValidatedStep() {
        Stage stage = new Stage();
        stage.setId(10L);
        EtapeProgression etape = new EtapeProgression("Dev", "Backend", 2, 20, StatutEtape.EN_COURS, null, stage);
        etape.setId(52L);

        when(etapeProgressionRepository.findByIdWithStage(52L)).thenReturn(Optional.of(etape));
        when(etapeProgressionRepository.save(any(EtapeProgression.class))).thenAnswer(inv -> inv.getArgument(0));

        EtapeProgression submitted = etapeService.declarerAvancement(52L, 90, "Prêt pour revue", true);
        assertThat(submitted.getStatut()).isEqualTo(StatutEtape.SOUMISE);
        assertThat(submitted.getPourcentageAvancement()).isEqualTo(90);
        verify(stageService).recalculerProgressionGlobale(10L);

        etape.setStatut(StatutEtape.VALIDEE);
        assertThatThrownBy(() -> etapeService.declarerAvancement(52L, 50, "Edit", false))
                .isInstanceOf(BusinessRuleException.class);
    }
}
