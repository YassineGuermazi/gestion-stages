package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;
import tn.iit.stages.dto.EnseignantRequestDTO;
import tn.iit.stages.dto.EnseignantResponseDTO;
import tn.iit.stages.entity.Enseignant;

@Component
public class EnseignantMapper {

    public EnseignantResponseDTO toDto(Enseignant entity) {
        if (entity == null) {
            return null;
        }
        return new EnseignantResponseDTO(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getEmail(),
                entity.getDepartement(),
                entity.getSpecialite());
    }

    public Enseignant toEntity(EnseignantRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Enseignant(
                dto.nom(),
                dto.prenom(),
                dto.email(),
                dto.departement(),
                dto.specialite());
    }
}
