package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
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
import tn.iit.stages.service.model.StageSuiviComplet;
import tn.iit.stages.service.model.StatistiquesGlobales;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StageLifecycleIntegrationTest {

    @Autowired private EtudiantService etudiantService;
    @Autowired private EnseignantService enseignantService;
    @Autowired private EntrepriseService entrepriseService;
    @Autowired private StageService stageService;
    @Autowired private EtapeProgressionService etapeService;
    @Autowired private ReunionSuiviService reunionService;
    @Autowired private ObservationService observationService;
    @Autowired private LivrableService livrableService;
    @Autowired private StatistiquesService statistiquesService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void fullInternshipLifecycleTransitionsFromWaitingToCompleted() {
        Etudiant etudiant = etudiantService.create(
                new Etudiant("IIT-LIFE-1", "Gharbi", "Yasmine", "yasmine.gharbi@iit.tn", "GL", "3ème année"));
        Enseignant enseignant = enseignantService.create(
                new Enseignant("Zayani", "Mohamed", "zayani.life@iit.tn", "Info", "Spring"));
        Entreprise entreprise = entrepriseService.create(
                new Entreprise("LifeTech", "IT", "Sfax", "contact@lifetech.tn", "74111222", "Tuteur"));

        Stage draft = new Stage();
        draft.setTitre("Application Suivi Stages");
        draft.setDescription("Cycle complet de test");
        draft.setDateDebut(LocalDate.of(2026, 2, 1));
        draft.setDateFin(LocalDate.of(2026, 6, 1));
        draft.setStatut(null);

        Stage created = stageService.create(draft, etudiant.getId(), entreprise.getId(), null, true);
        assertThat(created.getStatut()).isEqualTo(StatutStage.EN_ATTENTE);
        assertThat(created.getProgressionGlobale()).isZero();

        Stage assigned = stageService.affecterEnseignant(created.getId(), enseignant.getId());
        assertThat(assigned.getStatut()).isEqualTo(StatutStage.EN_COURS);
        assertThat(assigned.getEnseignant().getId()).isEqualTo(enseignant.getId());

        List<EtapeProgression> etapes = etapeService.findByStageId(created.getId());
        assertThat(etapes).hasSize(4);

        // Student submits step 1 and uploads deliverable
        EtapeProgression step1 = etapeService.declarerAvancement(etapes.get(0).getId(), 100, "Cadrage terminé", true);
        assertThat(step1.getStatut()).isEqualTo(StatutEtape.SOUMISE);
        assertThat(stageService.findById(created.getId()).getProgressionGlobale()).isEqualTo(25);

        livrableService.deposer(created.getId(), new Livrable(
                "Rapport Cadrage", TypeLivrable.CAHIER_CHARGES, "https://github.com/org/repo/docs", "v1", null));

        // Supervisor schedules meeting, adds observation, rejects step 2 then validates all 4 steps
        ReunionSuivi meeting = reunionService.planifier(created.getId(), enseignant.getId(), new ReunionSuivi(
                LocalDateTime.of(2026, 3, 1, 10, 0), "Google Meet", "Revue cadrage", null, null, null, null));
        reunionService.changerStatut(meeting.getId(), StatutReunion.REALISEE, "Validé");
        observationService.ajouter(created.getId(), enseignant.getId(),
                new Observation("Bon rythme", TypeObservation.FELICITATION, null, null));

        etapeService.validerOuRefuser(etapes.get(1).getId(), false, enseignant.getId(), "Compléter UML");
        assertThat(etapeService.findById(etapes.get(1).getId()).getStatut()).isEqualTo(StatutEtape.A_CORRIGER);

        for (EtapeProgression etape : etapes) {
            etapeService.validerOuRefuser(etape.getId(), true, enseignant.getId(), "Validé");
        }

        Stage completed = stageService.findById(created.getId());
        assertThat(completed.getProgressionGlobale()).isEqualTo(100);
        assertThat(completed.getStatut()).isEqualTo(StatutStage.TERMINE);

        StageSuiviComplet suivi = stageService.getSuiviCompletByEtudiantId(etudiant.getId());
        assertThat(suivi.etapes()).hasSize(4);
        assertThat(suivi.reunions()).hasSize(1);
        assertThat(suivi.livrables()).hasSize(1);
        assertThat(suivi.observations()).hasSizeGreaterThanOrEqualTo(5);

        StatistiquesGlobales stats = statistiquesService.getStatistiquesGlobales();
        assertThat(stats.totalStages()).isEqualTo(1);
        assertThat(stats.stagesParStatut()).containsEntry(StatutStage.TERMINE, 1L);
        assertThat(stats.progressionMoyenneGlobale()).isEqualTo(100.0);
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void preAuthorizeBlocksEtudiantFromAdminAndSupervisorMutations() {
        Etudiant input = new Etudiant("M-SEC", "Test", "User", "sec@iit.tn", "GL", "3A");
        assertThatThrownBy(() -> etudiantService.create(input))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> etapeService.validerOuRefuser(1L, true, 1L, "Nope"))
                .isInstanceOf(AccessDeniedException.class);
    }
}
