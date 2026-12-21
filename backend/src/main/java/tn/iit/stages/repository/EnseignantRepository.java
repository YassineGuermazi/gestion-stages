package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.stages.entity.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    Optional<Enseignant> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    List<Enseignant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrDepartementContainingIgnoreCaseOrSpecialiteContainingIgnoreCase(
            String nom, String prenom, String departement, String specialite);
}
