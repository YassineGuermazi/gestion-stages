package tn.iit.stages.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {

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
}
