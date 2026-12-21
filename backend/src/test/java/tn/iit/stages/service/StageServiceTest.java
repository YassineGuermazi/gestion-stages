package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtapeProgressionRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.impl.StageServiceImpl;

@ExtendWith(MockitoExtension.class)
class StageServiceTest {

    @Mock private StageRepository stageRepository;
    @Mock private EtudiantRepository etudiantRepository;
    @Mock private EntrepriseRepository entrepriseRepository;
    @Mock private EnseignantRepository enseignantRepository;
    @Mock private EtapeProgressionRepository etapeProgressionRepository;

    @InjectMocks private StageServiceImpl stageService;

    @Test
    void createWithInitialMilestonesGeneratesFourOrderedSteps() {
        Etudiant etudiant = new Etudiant("IIT-10", "Ben", "Ali", "ali@iit.tn", "GL", "3A");
        etudiant.setId(1L);
        Entreprise entreprise = new Entreprise("SfaxTech", "IT", "Sfax", "c@sfaxtech.tn", "74000", "Karim");
        entreprise.setId(2L);

        Stage input = new Stage();
        input.setTitre("Plateforme Stages");
        input.setDateDebut(LocalDate.of(2026, 2, 1));
        input.setDateFin(LocalDate.of(2026, 6, 1));
        input.setStatut(null);

        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(stageRepository.existsByEtudiantIdAndStatutIn(1L, StatutStage.ACTIFS)).thenReturn(false);
        when(stageRepository.save(any(Stage.class))).thenAnswer(inv -> {
            Stage s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });
        when(etapeProgressionRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        Stage created = stageService.create(input, 1L, 2L, null, true);
        assertThat(created.getStatut()).isEqualTo(StatutStage.EN_ATTENTE);
        assertThat(created.getProgressionGlobale()).isZero();
        assertThat(created.getEtapes()).hasSize(4);
        assertThat(created.getEtapes()).extracting(EtapeProgression::getOrdre).containsExactly(1, 2, 3, 4);
        verify(etapeProgressionRepository).saveAll(anyList());
    }

    @Test
    void createRejectsInvalidDateRange() {
        Stage invalid = new Stage();
        invalid.setTitre("Bad dates");
        invalid.setDateDebut(LocalDate.of(2026, 6, 1));
        invalid.setDateFin(LocalDate.of(2026, 5, 1));

        assertThatThrownBy(() -> stageService.create(invalid, 1L, 2L, null, false))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void createRejectsSecondConcurrentActiveStageForSameStudent() {
        Etudiant etudiant = new Etudiant("IIT-10", "Ben", "Ali", "ali@iit.tn", "GL", "3A");
        etudiant.setId(1L);
        Entreprise entreprise = new Entreprise("SfaxTech", "IT", "Sfax", "c@sfaxtech.tn", "74000", "Karim");
        entreprise.setId(2L);

        Stage input = new Stage();
        input.setTitre("Second stage");
        input.setDateDebut(LocalDate.of(2026, 2, 1));
        input.setDateFin(LocalDate.of(2026, 6, 1));

        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(stageRepository.existsByEtudiantIdAndStatutIn(1L, StatutStage.ACTIFS)).thenReturn(true);

        assertThatThrownBy(() -> stageService.create(input, 1L, 2L, null, false))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void affecterEnseignantActivatesWaitingStageAndRejectsClosedStage() {
        Enseignant ens = new Enseignant("Zayani", "Mohamed", "zayani@iit.tn", "Info", "Spring");
        ens.setId(3L);
        Stage waiting = new Stage();
        waiting.setId(10L);
        waiting.setStatut(StatutStage.EN_ATTENTE);

        when(stageRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(waiting));
        when(enseignantRepository.findById(3L)).thenReturn(Optional.of(ens));
        when(stageRepository.save(any(Stage.class))).thenAnswer(inv -> inv.getArgument(0));

        Stage assigned = stageService.affecterEnseignant(10L, 3L);
        assertThat(assigned.getEnseignant()).isEqualTo(ens);
        assertThat(assigned.getStatut()).isEqualTo(StatutStage.EN_COURS);

        Stage finished = new Stage();
        finished.setId(11L);
        finished.setStatut(StatutStage.TERMINE);
        when(stageRepository.findByIdWithDetails(11L)).thenReturn(Optional.of(finished));

        assertThatThrownBy(() -> stageService.affecterEnseignant(11L, 3L))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void recalculerProgressionGlobaleComputesRoundedAverage() {
        Stage stage = new Stage();
        stage.setId(20L);
        EtapeProgression e1 = new EtapeProgression("E1", null, 1, 100, StatutEtape.VALIDEE, null, stage);
        EtapeProgression e2 = new EtapeProgression("E2", null, 2, 50, StatutEtape.EN_COURS, null, stage);
        EtapeProgression e3 = new EtapeProgression("E3", null, 3, 0, StatutEtape.A_FAIRE, null, stage);

        when(stageRepository.findByIdWithDetails(20L)).thenReturn(Optional.of(stage));
        when(etapeProgressionRepository.findByStageIdOrderByOrdreAsc(20L)).thenReturn(List.of(e1, e2, e3));
        when(stageRepository.save(any(Stage.class))).thenAnswer(inv -> inv.getArgument(0));

        Stage updated = stageService.recalculerProgressionGlobale(20L);
        assertThat(updated.getProgressionGlobale()).isEqualTo(50);
    }
}
