package tn.iit.stages.dto;

import java.time.LocalDateTime;
import tn.iit.stages.entity.enums.TypeObservation;

public record ObservationResponseDTO(
        Long id,
        String contenu,
        TypeObservation type,
        LocalDateTime dateCreation,
        Long stageId,
        Long enseignantId
) {
}
