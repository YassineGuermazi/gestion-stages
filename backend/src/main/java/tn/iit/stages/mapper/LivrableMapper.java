package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;
import tn.iit.stages.dto.LivrableRequestDTO;
import tn.iit.stages.dto.LivrableResponseDTO;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.enums.TypeLivrable;

@Component
public class LivrableMapper {

    public LivrableResponseDTO toDto(Livrable entity) {
        if (entity == null) {
            return null;
        }
        return new LivrableResponseDTO(
                entity.getId(),
                entity.getTitre(),
                entity.getType(),
                entity.getUrlOuReference(),
                entity.getDescription(),
                entity.getDateDepot(),
                entity.getStage() != null ? entity.getStage().getId() : null);
    }

    public Livrable toEntity(LivrableRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Livrable livrable = new Livrable();
        livrable.setTitre(dto.titre());
        livrable.setType(dto.type() != null ? dto.type() : TypeLivrable.RAPPORT);
        livrable.setUrlOuReference(dto.urlOuReference());
        livrable.setDescription(dto.description());
        return livrable;
    }
}
