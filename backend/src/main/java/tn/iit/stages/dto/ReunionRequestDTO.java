package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import tn.iit.stages.entity.enums.StatutReunion;

public record ReunionRequestDTO(
        @NotNull(message = "La date et l'heure sont obligatoires")
        LocalDateTime dateHeure,

        @NotBlank(message = "Le lieu ou lien est obligatoire")
        @Size(max = 255)
        String lieuOuLien,

        @NotBlank(message = "L'ordre du jour est obligatoire")
        String ordreDuJour,

        String compteRendu,

        StatutReunion statut,

        @NotNull(message = "L'identifiant de l'enseignant est obligatoire")
        Long enseignantId
) {
}
