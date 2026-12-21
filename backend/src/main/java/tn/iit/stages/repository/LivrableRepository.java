package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.stages.entity.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    @Query("SELECT l FROM Livrable l JOIN FETCH l.stage WHERE l.id = :id")
    Optional<Livrable> findByIdWithStage(@Param("id") Long id);

    @Query("SELECT l FROM Livrable l JOIN FETCH l.stage WHERE l.stage.id = :stageId ORDER BY l.dateDepot DESC")
    List<Livrable> findByStageIdWithStage(@Param("stageId") Long stageId);

    List<Livrable> findByStageIdOrderByDateDepotDesc(Long stageId);
}
