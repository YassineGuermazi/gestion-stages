package tn.iit.stages.dto;

import java.time.LocalDateTime;
import tn.iit.stages.entity.enums.TypeLivrable;

public record LivrableResponseDTO(
        Long id,
        String titre,
        TypeLivrable type,
        String urlOuReference,
        String description,
        LocalDateTime dateDepot,
        Long stageId
) {
}
