package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByEmail(String email);

    Optional<Etudiant> findByMatricule(String matricule);

    boolean existsByEmail(String email);

    boolean existsByMatricule(String matricule);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByMatriculeAndIdNot(String matricule, Long id);

    List<Etudiant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrMatriculeContainingIgnoreCaseOrFiliereContainingIgnoreCase(
            String nom, String prenom, String matricule, String filiere);
}
