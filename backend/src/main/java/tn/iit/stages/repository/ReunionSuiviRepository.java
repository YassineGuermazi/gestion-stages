package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.stages.entity.ReunionSuivi;

public interface ReunionSuiviRepository extends JpaRepository<ReunionSuivi, Long> {

    @Query("""
            SELECT r FROM ReunionSuivi r
            JOIN FETCH r.stage s
            JOIN FETCH s.etudiant
            JOIN FETCH r.enseignant
            WHERE r.id = :id
            """)
    Optional<ReunionSuivi> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT r FROM ReunionSuivi r
            JOIN FETCH r.stage s
            JOIN FETCH s.etudiant
            JOIN FETCH r.enseignant
            WHERE s.id = :stageId
            ORDER BY r.dateHeure DESC
            """)
    List<ReunionSuivi> findByStageIdWithDetails(@Param("stageId") Long stageId);

    @Query("""
            SELECT r FROM ReunionSuivi r
            JOIN FETCH r.stage s
            JOIN FETCH s.etudiant
            JOIN FETCH r.enseignant
            WHERE r.enseignant.id = :enseignantId
            ORDER BY r.dateHeure DESC
            """)
    List<ReunionSuivi> findByEnseignantIdWithDetails(@Param("enseignantId") Long enseignantId);

    List<ReunionSuivi> findByStageIdOrderByDateHeureDesc(Long stageId);

    List<ReunionSuivi> findByEnseignantIdOrderByDateHeureDesc(Long enseignantId);
}
