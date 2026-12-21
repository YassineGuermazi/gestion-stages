package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.stages.entity.EtapeProgression;

public interface EtapeProgressionRepository extends JpaRepository<EtapeProgression, Long> {

    @Query("""
            SELECT e FROM EtapeProgression e
            JOIN FETCH e.stage s
            LEFT JOIN FETCH s.enseignant
            WHERE e.id = :id
            """)
    Optional<EtapeProgression> findByIdWithStage(@Param("id") Long id);

    List<EtapeProgression> findByStageIdOrderByOrdreAsc(Long stageId);
}
