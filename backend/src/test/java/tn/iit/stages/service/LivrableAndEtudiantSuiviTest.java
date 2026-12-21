package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.entity.enums.TypeLivrable;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtapeProgressionRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionSuiviRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.impl.LivrableServiceImpl;
import tn.iit.stages.service.impl.StageServiceImpl;
import tn.iit.stages.service.model.StageSuiviComplet;

@ExtendWith(MockitoExtension.class)
class LivrableAndEtudiantSuiviTest {

    @Mock private LivrableRepository livrableRepository;
    @Mock private StageRepository stageRepository;
    @Mock private EtudiantRepository etudiantRepository;
    @Mock private EntrepriseRepository entrepriseRepository;
    @Mock private EnseignantRepository enseignantRepository;
    @Mock private EtapeProgressionRepository etapeProgressionRepository;
    @Mock private ReunionSuiviRepository reunionSuiviRepository;
    @Mock private ObservationRepository observationRepository;

    @InjectMocks private LivrableServiceImpl livrableService;
    @InjectMocks private StageServiceImpl stageService;

    @Test
    void deposerAcceptsValidHttpsUrlAndReferenceAndRejectsInvalidUrls() {
        Stage stage = new Stage();
        stage.setId(10L);
        stage.setStatut(StatutStage.EN_COURS);

        when(stageRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(stage));
        when(livrableRepository.save(any(Livrable.class))).thenAnswer(inv -> inv.getArgument(0));

        Livrable valid = new Livrable(
                "  Rapport v1  ", TypeLivrable.RAPPORT, "https://github.com/org/repo/blob/main/rapport.pdf", "v1", null);
        Livrable saved = livrableService.deposer(10L, valid);
        assertThat(saved.getTitre()).isEqualTo("Rapport v1");
        assertThat(saved.getStage()).isEqualTo(stage);

        Livrable xssUrl = new Livrable("Bad", TypeLivrable.AUTRE, "javascript:alert(1)", null, null);
        assertThatThrownBy(() -> livrableService.deposer(10L, xssUrl))
                .isInstanceOf(BusinessRuleException.class);

        Livrable brokenUrl = new Livrable("Broken", TypeLivrable.CODE_SOURCE, "ftp://invalid.host/file", null, null);
        assertThatThrownBy(() -> livrableService.deposer(10L, brokenUrl))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void deposerBlockedOnCancelledStageAndDeleteRemovesExisting() {
        Stage cancelled = new Stage();
        cancelled.setId(11L);
        cancelled.setStatut(StatutStage.ANNULE);
        when(stageRepository.findByIdWithDetails(11L)).thenReturn(Optional.of(cancelled));

        Livrable liv = new Livrable("Doc", TypeLivrable.RAPPORT, "https://example.com/doc.pdf", null, null);
        assertThatThrownBy(() -> livrableService.deposer(11L, liv))
                .isInstanceOf(BusinessRuleException.class);

        Livrable existing = new Livrable("Doc", TypeLivrable.RAPPORT, "https://example.com/doc.pdf", null, cancelled);
        existing.setId(4L);
        when(livrableRepository.findByIdWithStage(4L)).thenReturn(Optional.of(existing));

        livrableService.delete(4L);
        verify(livrableRepository).delete(existing);
    }

    @Test
    void getSuiviCompletByEtudiantIdAggregatesStageAndAllFollowUpLists() {
        Stage stage = new Stage();
        stage.setId(10L);
        stage.setStatut(StatutStage.EN_COURS);

        when(etudiantRepository.existsById(1L)).thenReturn(true);
        when(stageRepository.findByEtudiantIdAndStatutInWithDetails(1L, StatutStage.ACTIFS))
                .thenReturn(List.of(stage));
        when(stageRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(stage));
        when(etapeProgressionRepository.findByStageIdOrderByOrdreAsc(10L)).thenReturn(List.of(new EtapeProgression()));
        when(reunionSuiviRepository.findByStageIdWithDetails(10L)).thenReturn(List.of(new ReunionSuivi()));
        when(observationRepository.findByStageIdWithDetails(10L)).thenReturn(List.of(new Observation()));
        when(livrableRepository.findByStageIdWithStage(10L)).thenReturn(List.of(new Livrable()));

        StageSuiviComplet suivi = stageService.getSuiviCompletByEtudiantId(1L);
        assertThat(suivi.stage()).isEqualTo(stage);
        assertThat(suivi.etapes()).hasSize(1);
        assertThat(suivi.reunions()).hasSize(1);
        assertThat(suivi.observations()).hasSize(1);
        assertThat(suivi.livrables()).hasSize(1);
    }
}
