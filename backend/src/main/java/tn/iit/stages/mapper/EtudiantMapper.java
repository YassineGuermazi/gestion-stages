package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;
import tn.iit.stages.dto.EtudiantRequestDTO;
import tn.iit.stages.dto.EtudiantResponseDTO;
import tn.iit.stages.entity.Etudiant;

@Component
public class EtudiantMapper {

    public EtudiantResponseDTO toDto(Etudiant entity) {
        if (entity == null) {
            return null;
        }
        return new EtudiantResponseDTO(
                entity.getId(),
                entity.getMatricule(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getEmail(),
                entity.getFiliere(),
                entity.getNiveau());
    }

    public Etudiant toEntity(EtudiantRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Etudiant(
                dto.matricule(),
                dto.nom(),
                dto.prenom(),
                dto.email(),
                dto.filiere(),
                dto.niveau());
    }
}
