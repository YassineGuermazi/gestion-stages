package tn.iit.stages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.stages.entity.enums.TypeLivrable;

public record LivrableRequestDTO(
        @NotBlank(message = "Le titre du livrable est obligatoire")
        @Size(max = 200)
        String titre,

        TypeLivrable type,

        @NotBlank(message = "L'URL ou la référence est obligatoire")
        @Size(max = 500)
        String urlOuReference,

        String description
) {
}
