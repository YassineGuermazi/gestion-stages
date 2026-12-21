package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.EtapeProgression;

public interface EtapeProgressionRepository extends JpaRepository<EtapeProgression, Long> {

    List<EtapeProgression> findByStageIdOrderByOrdreAsc(Long stageId);
}
