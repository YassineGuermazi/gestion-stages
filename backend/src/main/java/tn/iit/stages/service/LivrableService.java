package tn.iit.stages.service;

import java.util.List;
import tn.iit.stages.entity.Livrable;

public interface LivrableService {

    List<Livrable> findByStageId(Long stageId);

    Livrable findById(Long id);

    Livrable deposer(Long stageId, Livrable livrable);

    void delete(Long id);
}
