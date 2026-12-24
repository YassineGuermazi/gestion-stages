package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import tn.iit.stages.entity.enums.StatutStage;

public record StageRequestDTO(
        @NotBlank(message = "Le titre du stage est obligatoire")
        @Size(max = 200)
        String titre,

        String description,

        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,

        StatutStage statut,

        @NotNull(message = "L'identifiant de l'étudiant est obligatoire")
        Long etudiantId,

        @NotNull(message = "L'identifiant de l'entreprise est obligatoire")
        Long entrepriseId,

        Long enseignantId,

        boolean genererEtapesInitiales
) {
}
