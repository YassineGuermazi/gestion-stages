package tn.iit.stages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AvancementEtapeRequestDTO(
        @NotNull(message = "Le pourcentage d'avancement est obligatoire")
        @Min(value = 0, message = "Le pourcentage doit être >= 0")
        @Max(value = 100, message = "Le pourcentage doit être <= 100")
        Integer pourcentageAvancement,

        String description,

        boolean soumettre
) {
}
