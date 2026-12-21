package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutReunion;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.ReunionSuiviRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.impl.ReunionSuiviServiceImpl;

@ExtendWith(MockitoExtension.class)
class ReunionSuiviServiceTest {

    @Mock private ReunionSuiviRepository reunionSuiviRepository;
    @Mock private StageRepository stageRepository;
    @Mock private EnseignantRepository enseignantRepository;

    @InjectMocks private ReunionSuiviServiceImpl reunionService;

    @Test
    void planifierSucceedsForAssignedSupervisorAndRejectsOtherTeacher() {
        Enseignant assigned = new Enseignant("Zayani", "Mohamed", "mz@iit.tn", "Info", "Spring");
        assigned.setId(3L);
        Enseignant other = new Enseignant("Autre", "Prof", "autre@iit.tn", "Info", "Web");
        other.setId(4L);

        Stage stage = new Stage();
        stage.setId(10L);
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEnseignant(assigned);

        ReunionSuivi input = new ReunionSuivi();
        input.setDateHeure(LocalDateTime.of(2026, 3, 20, 10, 0));
        input.setLieuOuLien("  Google Meet  ");
        input.setOrdreDuJour("Revue Sprint 1");

        when(stageRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(stage));
        when(enseignantRepository.findById(3L)).thenReturn(Optional.of(assigned));
        when(reunionSuiviRepository.save(any(ReunionSuivi.class))).thenAnswer(inv -> inv.getArgument(0));

        ReunionSuivi saved = reunionService.planifier(10L, 3L, input);
        assertThat(saved.getStatut()).isEqualTo(StatutReunion.PLANIFIEE);
        assertThat(saved.getLieuOuLien()).isEqualTo("Google Meet");
        assertThat(saved.getEnseignant()).isEqualTo(assigned);

        when(enseignantRepository.findById(4L)).thenReturn(Optional.of(other));
        assertThatThrownBy(() -> reunionService.planifier(10L, 4L, input))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void changerStatutUpdatesReportAndBlocksCancelledToCompleted() {
        ReunionSuivi reunion = new ReunionSuivi();
        reunion.setId(1L);
        reunion.setStatut(StatutReunion.PLANIFIEE);

        when(reunionSuiviRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(reunion));
        when(reunionSuiviRepository.save(any(ReunionSuivi.class))).thenAnswer(inv -> inv.getArgument(0));

        ReunionSuivi done = reunionService.changerStatut(1L, StatutReunion.REALISEE, "  Bon avancement  ");
        assertThat(done.getStatut()).isEqualTo(StatutReunion.REALISEE);
        assertThat(done.getCompteRendu()).isEqualTo("Bon avancement");

        reunion.setStatut(StatutReunion.ANNULEE);
        assertThatThrownBy(() -> reunionService.changerStatut(1L, StatutReunion.REALISEE, "CR"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void deleteRemovesExistingReunion() {
        ReunionSuivi reunion = new ReunionSuivi();
        reunion.setId(7L);
        when(reunionSuiviRepository.findByIdWithDetails(7L)).thenReturn(Optional.of(reunion));

        reunionService.delete(7L);
        verify(reunionSuiviRepository).delete(reunion);
    }
}
