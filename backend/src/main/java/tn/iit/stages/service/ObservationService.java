package tn.iit.stages.service;

import java.util.List;
import tn.iit.stages.entity.Observation;

public interface ObservationService {

    List<Observation> findByStageId(Long stageId);

    Observation findById(Long id);

    Observation ajouter(Long stageId, Long enseignantId, Observation observation);

    void delete(Long id);
}
