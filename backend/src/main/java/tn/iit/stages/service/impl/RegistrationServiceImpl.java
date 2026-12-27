package tn.iit.stages.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.entity.enums.Role;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.UtilisateurRepository;
import tn.iit.stages.service.RegistrationService;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final UtilisateurRepository utilisateurRepository;
    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationServiceImpl(
            UtilisateurRepository utilisateurRepository,
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Utilisateur register(
            String email,
            String rawPassword,
            Role role,
            String nom,
            String prenom,
            String matricule,
            String filiere,
            String niveau,
            String departement,
            String specialite) {

        if (role == null || role == Role.ADMIN) {
            throw new BusinessRuleException(
                    "Rôle invalide : l'inscription publique est uniquement autorisée pour ETUDIANT ou ENSEIGNANT.");
        }

        String normalizedEmail = requireNonBlank(email, "L'email est obligatoire.").toLowerCase();
        String password = requireNonBlank(rawPassword, "Le mot de passe est obligatoire.");
        if (password.length() < 6) {
            throw new BusinessRuleException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        String cleanNom = requireNonBlank(nom, "Le nom est obligatoire.");
        String cleanPrenom = requireNonBlank(prenom, "Le prénom est obligatoire.");

        if (utilisateurRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Un compte existe déjà avec l'email : " + normalizedEmail);
        }

        Utilisateur user = new Utilisateur(
                normalizedEmail,
                passwordEncoder.encode(password),
                role,
                true);

        if (role == Role.ETUDIANT) {
            String cleanMatricule = requireNonBlank(matricule, "Le matricule est obligatoire pour un étudiant.");
            String cleanFiliere = requireNonBlank(filiere, "La filière est obligatoire pour un étudiant.");
            String cleanNiveau = requireNonBlank(niveau, "Le niveau est obligatoire pour un étudiant.");

            if (etudiantRepository.existsByMatricule(cleanMatricule)) {
                throw new DuplicateResourceException("Étudiant", "matricule", cleanMatricule);
            }
            if (etudiantRepository.existsByEmail(normalizedEmail)) {
                throw new DuplicateResourceException("Étudiant", "email", normalizedEmail);
            }

            Etudiant etudiant = etudiantRepository.save(new Etudiant(
                    cleanMatricule, cleanNom, cleanPrenom, normalizedEmail, cleanFiliere, cleanNiveau));
            user.setEtudiant(etudiant);
        } else {
            String cleanDepartement = requireNonBlank(departement, "Le département est obligatoire pour un enseignant.");
            String cleanSpecialite = requireNonBlank(specialite, "La spécialité est obligatoire pour un enseignant.");

            if (enseignantRepository.existsByEmail(normalizedEmail)) {
                throw new DuplicateResourceException("Enseignant", "email", normalizedEmail);
            }

            Enseignant enseignant = enseignantRepository.save(new Enseignant(
                    cleanNom, cleanPrenom, normalizedEmail, cleanDepartement, cleanSpecialite));
            user.setEnseignant(enseignant);
        }

        return utilisateurRepository.save(user);
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(message);
        }
        return value.trim();
    }
}
