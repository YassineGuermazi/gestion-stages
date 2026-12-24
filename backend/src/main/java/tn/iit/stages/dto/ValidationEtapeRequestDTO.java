package tn.iit.stages.dto;

import jakarta.validation.constraints.NotNull;

public record ValidationEtapeRequestDTO(
        @NotNull(message = "Le statut de validation est obligatoire")
        Boolean validee,

        @NotNull(message = "L'identifiant de l'enseignant est obligatoire")
        Long enseignantId,

        String commentaire
) {
}
