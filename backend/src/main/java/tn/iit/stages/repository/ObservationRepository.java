package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.stages.entity.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    @Query("""
            SELECT o FROM Observation o
            JOIN FETCH o.stage s
            JOIN FETCH o.enseignant
            WHERE o.id = :id
            """)
    Optional<Observation> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT o FROM Observation o
            JOIN FETCH o.stage s
            JOIN FETCH o.enseignant
            WHERE s.id = :stageId
            ORDER BY o.dateCreation DESC
            """)
    List<Observation> findByStageIdWithDetails(@Param("stageId") Long stageId);

    List<Observation> findByStageIdOrderByDateCreationDesc(Long stageId);

    List<Observation> findByEnseignantIdOrderByDateCreationDesc(Long enseignantId);
}
