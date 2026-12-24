package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;
import tn.iit.stages.dto.EntrepriseRequestDTO;
import tn.iit.stages.dto.EntrepriseResponseDTO;
import tn.iit.stages.entity.Entreprise;

@Component
public class EntrepriseMapper {

    public EntrepriseResponseDTO toDto(Entreprise entity) {
        if (entity == null) {
            return null;
        }
        return new EntrepriseResponseDTO(
                entity.getId(),
                entity.getNom(),
                entity.getSecteur(),
                entity.getAdresse(),
                entity.getEmailContact(),
                entity.getTelephone(),
                entity.getTuteurEntreprise());
    }

    public Entreprise toEntity(EntrepriseRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Entreprise(
                dto.nom(),
                dto.secteur(),
                dto.adresse(),
                dto.emailContact(),
                dto.telephone(),
                dto.tuteurEntreprise());
    }
}
