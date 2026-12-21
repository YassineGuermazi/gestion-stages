package tn.iit.stages.service;

import java.util.List;
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.enums.StatutReunion;

public interface ReunionSuiviService {

    List<ReunionSuivi> findByStageId(Long stageId);

    List<ReunionSuivi> findByEnseignantId(Long enseignantId);

    ReunionSuivi findById(Long id);

    ReunionSuivi planifier(Long stageId, Long enseignantId, ReunionSuivi reunion);

    ReunionSuivi update(Long id, ReunionSuivi reunion);

    ReunionSuivi changerStatut(Long id, StatutReunion statut, String compteRendu);

    void delete(Long id);
}
