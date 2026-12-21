package tn.iit.stages.service;

import java.util.List;
import tn.iit.stages.entity.EtapeProgression;

public interface EtapeProgressionService {

    List<EtapeProgression> findByStageId(Long stageId);

    EtapeProgression findById(Long id);

    EtapeProgression creer(Long stageId, EtapeProgression etape);

    EtapeProgression declarerAvancement(
            Long etapeId, Integer pourcentageAvancement, String description, boolean soumettre);

    EtapeProgression validerOuRefuser(Long etapeId, boolean validee, Long enseignantId, String commentaire);

    void delete(Long id);
}
