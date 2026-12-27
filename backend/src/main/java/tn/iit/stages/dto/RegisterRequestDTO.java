package tn.iit.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.stages.entity.enums.Role;

public record RegisterRequestDTO(
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        @Size(max = 150)
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 6, max = 100, message = "Le mot de passe doit contenir au moins 6 caractères")
        String password,

        @NotNull(message = "Le rôle est obligatoire (ETUDIANT ou ENSEIGNANT)")
        Role role,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100)
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100)
        String prenom,

        // Champs Étudiant
        @Size(max = 50)
        String matricule,
        @Size(max = 100)
        String filiere,
        @Size(max = 50)
        String niveau,

        // Champs Enseignant
        @Size(max = 100)
        String departement,
        @Size(max = 150)
        String specialite
) {
}
