package tn.iit.stages.dto;

import java.time.LocalDateTime;
import tn.iit.stages.entity.enums.StatutReunion;

public record ReunionResponseDTO(
        Long id,
        LocalDateTime dateHeure,
        String lieuOuLien,
        String ordreDuJour,
        String compteRendu,
        StatutReunion statut,
        Long stageId,
        Long enseignantId
) {
}
