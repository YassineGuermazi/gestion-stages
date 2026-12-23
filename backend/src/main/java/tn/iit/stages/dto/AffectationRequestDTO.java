package tn.iit.stages.dto;

import jakarta.validation.constraints.NotNull;

public record AffectationRequestDTO(
        @NotNull(message = "L'identifiant de l'enseignant est obligatoire")
        Long enseignantId
) {
}
