package tn.iit.stages.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {

    @Query("""
            SELECT s FROM Stage s
            JOIN FETCH s.etudiant
            JOIN FETCH s.entreprise
            LEFT JOIN FETCH s.enseignant
            ORDER BY s.dateDebut DESC, s.id DESC
            """)
    List<Stage> findAllWithDetails();

    @Query("""
            SELECT s FROM Stage s
            JOIN FETCH s.etudiant
            JOIN FETCH s.entreprise
            LEFT JOIN FETCH s.enseignant
            WHERE s.id = :id
            """)
    Optional<Stage> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT s FROM Stage s
            JOIN FETCH s.etudiant
            JOIN FETCH s.entreprise
            LEFT JOIN FETCH s.enseignant
            WHERE s.statut = :statut
            ORDER BY s.dateDebut DESC, s.id DESC
            """)
    List<Stage> findByStatutWithDetails(@Param("statut") StatutStage statut);

    @Query("""
            SELECT s FROM Stage s
            JOIN FETCH s.etudiant
            JOIN FETCH s.entreprise
            LEFT JOIN FETCH s.enseignant
            WHERE s.enseignant.id = :enseignantId
            ORDER BY s.dateDebut DESC, s.id DESC
            """)
    List<Stage> findByEnseignantIdWithDetails(@Param("enseignantId") Long enseignantId);

    @Query("""
            SELECT s FROM Stage s
            JOIN FETCH s.etudiant
            JOIN FETCH s.entreprise
            LEFT JOIN FETCH s.enseignant
            WHERE s.etudiant.id = :etudiantId
            ORDER BY s.dateDebut DESC, s.id DESC
            """)
    List<Stage> findByEtudiantIdWithDetails(@Param("etudiantId") Long etudiantId);

    @Query("""
            SELECT s FROM Stage s
            JOIN FETCH s.etudiant
            JOIN FETCH s.entreprise
            LEFT JOIN FETCH s.enseignant
            WHERE s.entreprise.id = :entrepriseId
            ORDER BY s.dateDebut DESC, s.id DESC
            """)
    List<Stage> findByEntrepriseIdWithDetails(@Param("entrepriseId") Long entrepriseId);

    @Query("""
            SELECT s FROM Stage s
            JOIN FETCH s.etudiant
            JOIN FETCH s.entreprise
            LEFT JOIN FETCH s.enseignant
            WHERE s.etudiant.id = :etudiantId AND s.statut IN :statuts
            ORDER BY s.dateDebut DESC, s.id DESC
            """)
    List<Stage> findByEtudiantIdAndStatutInWithDetails(
            @Param("etudiantId") Long etudiantId, @Param("statuts") Collection<StatutStage> statuts);

    List<Stage> findByEtudiantId(Long etudiantId);

    Optional<Stage> findFirstByEtudiantIdAndStatutIn(Long etudiantId, Collection<StatutStage> statuts);

    List<Stage> findByEnseignantId(Long enseignantId);

    List<Stage> findByEntrepriseId(Long entrepriseId);

    List<Stage> findByStatut(StatutStage statut);

    boolean existsByEtudiantIdAndStatutIn(Long etudiantId, Collection<StatutStage> statuts);

    boolean existsByEtudiantIdAndStatutInAndIdNot(Long etudiantId, Collection<StatutStage> statuts, Long id);

    boolean existsByEnseignantIdAndStatutIn(Long enseignantId, Collection<StatutStage> statuts);

    boolean existsByEntrepriseIdAndStatutIn(Long entrepriseId, Collection<StatutStage> statuts);

    long countByStatut(StatutStage statut);

    long countByEnseignantIsNull();

    @Query("SELECT s.statut, COUNT(s) FROM Stage s GROUP BY s.statut")
    List<Object[]> countStagesGroupByStatut();

    @Query("""
            SELECT s.entreprise.nom, COUNT(s)
            FROM Stage s
            GROUP BY s.entreprise.nom
            ORDER BY COUNT(s) DESC, s.entreprise.nom ASC
            """)
    List<Object[]> countStagesGroupByEntreprise();

    @Query("""
            SELECT CONCAT(s.enseignant.prenom, ' ', s.enseignant.nom), COUNT(s)
            FROM Stage s
            WHERE s.enseignant IS NOT NULL
            GROUP BY s.enseignant.id, s.enseignant.prenom, s.enseignant.nom
            ORDER BY COUNT(s) DESC, s.enseignant.nom ASC
            """)
    List<Object[]> countStagesGroupByEnseignant();

    @Query("SELECT AVG(s.progressionGlobale) FROM Stage s")
    Double findAverageProgressionGlobale();
}
