package tn.iit.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntrepriseRequestDTO(
        @NotBlank(message = "Le nom de l'entreprise est obligatoire")
        @Size(max = 150)
        String nom,

        @NotBlank(message = "Le secteur d'activité est obligatoire")
        @Size(max = 100)
        String secteur,

        @NotBlank(message = "L'adresse est obligatoire")
        @Size(max = 255)
        String adresse,

        @NotBlank(message = "L'email de contact est obligatoire")
        @Email(message = "Format d'email invalide")
        @Size(max = 150)
        String emailContact,

        @Size(max = 30)
        String telephone,

        @Size(max = 150)
        String tuteurEntreprise
) {
}
