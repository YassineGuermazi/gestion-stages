package tn.iit.stages.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Utilisateur> findByEtudiantId(Long etudiantId);

    Optional<Utilisateur> findByEnseignantId(Long enseignantId);
}
