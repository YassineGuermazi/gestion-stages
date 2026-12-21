package tn.iit.stages.service;

import java.util.List;
import java.util.Optional;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.service.model.StageSuiviComplet;

public interface StageService {

    List<Stage> findAll();

    List<Stage> findByStatut(StatutStage statut);

    Stage findById(Long id);

    List<Stage> findByEnseignantId(Long enseignantId);

    List<Stage> findByEtudiantId(Long etudiantId);

    List<Stage> findByEntrepriseId(Long entrepriseId);

    Optional<Stage> findActiveStageByEtudiantId(Long etudiantId);

    StageSuiviComplet getSuiviCompletByStageId(Long stageId);

    StageSuiviComplet getSuiviCompletByEtudiantId(Long etudiantId);

    Stage create(Stage stage, Long etudiantId, Long entrepriseId, Long enseignantId, boolean genererEtapesInitiales);

    Stage update(Long id, Stage stage);

    Stage affecterEnseignant(Long stageId, Long enseignantId);

    Stage changerStatut(Long stageId, StatutStage statut);

    Stage recalculerProgressionGlobale(Long stageId);

    void delete(Long id);
}
