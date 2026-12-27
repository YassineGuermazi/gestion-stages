package tn.iit.stages.service;

import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.entity.enums.Role;

/**
 * Self-registration service for students and academic supervisors.
 * Strictly forbids creating {@link Role#ADMIN} accounts via public registration.
 */
public interface RegistrationService {

    Utilisateur register(
            String email,
            String rawPassword,
            Role role,
            String nom,
            String prenom,
            String matricule,
            String filiere,
            String niveau,
            String departement,
            String specialite);
}
