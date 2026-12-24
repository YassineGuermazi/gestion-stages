package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.iit.stages.entity.enums.TypeObservation;

public record ObservationRequestDTO(
        @NotBlank(message = "Le contenu est obligatoire")
        String contenu,

        TypeObservation type,

        @NotNull(message = "L'identifiant de l'enseignant est obligatoire")
        Long enseignantId
) {
}
