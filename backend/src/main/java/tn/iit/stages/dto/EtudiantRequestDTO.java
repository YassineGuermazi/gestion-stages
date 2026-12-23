package tn.iit.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EtudiantRequestDTO(
        @NotBlank(message = "Le matricule est obligatoire")
        @Size(max = 50)
        String matricule,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100)
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100)
        String prenom,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        @Size(max = 150)
        String email,

        @NotBlank(message = "La filière est obligatoire")
        @Size(max = 100)
        String filiere,

        @NotBlank(message = "Le niveau est obligatoire")
        @Size(max = 50)
        String niveau
) {
}
