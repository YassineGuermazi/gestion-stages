package tn.iit.stages.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.ReunionSuivi;

public interface ReunionSuiviRepository extends JpaRepository<ReunionSuivi, Long> {

    List<ReunionSuivi> findByStageIdOrderByDateHeureDesc(Long stageId);

    List<ReunionSuivi> findByEnseignantIdOrderByDateHeureDesc(Long enseignantId);
}
