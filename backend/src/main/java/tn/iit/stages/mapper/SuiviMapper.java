package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;
import tn.iit.stages.dto.EtapeResponseDTO;
import tn.iit.stages.dto.ObservationRequestDTO;
import tn.iit.stages.dto.ObservationResponseDTO;
import tn.iit.stages.dto.ReunionRequestDTO;
import tn.iit.stages.dto.ReunionResponseDTO;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.enums.StatutReunion;
import tn.iit.stages.entity.enums.TypeObservation;

@Component
public class SuiviMapper {

    public ReunionResponseDTO toDto(ReunionSuivi entity) {
        if (entity == null) {
            return null;
        }
        return new ReunionResponseDTO(
                entity.getId(),
                entity.getDateHeure(),
                entity.getLieuOuLien(),
                entity.getOrdreDuJour(),
                entity.getCompteRendu(),
                entity.getStatut(),
                entity.getStage() != null ? entity.getStage().getId() : null,
                entity.getEnseignant() != null ? entity.getEnseignant().getId() : null);
    }

    public ReunionSuivi toEntity(ReunionRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        ReunionSuivi reunion = new ReunionSuivi();
        reunion.setDateHeure(dto.dateHeure());
        reunion.setLieuOuLien(dto.lieuOuLien());
        reunion.setOrdreDuJour(dto.ordreDuJour());
        reunion.setCompteRendu(dto.compteRendu());
        reunion.setStatut(dto.statut() != null ? dto.statut() : StatutReunion.PLANIFIEE);
        return reunion;
    }

    public ObservationResponseDTO toDto(Observation entity) {
        if (entity == null) {
            return null;
        }
        return new ObservationResponseDTO(
                entity.getId(),
                entity.getContenu(),
                entity.getType(),
                entity.getDateCreation(),
                entity.getStage() != null ? entity.getStage().getId() : null,
                entity.getEnseignant() != null ? entity.getEnseignant().getId() : null);
    }

    public Observation toEntity(ObservationRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Observation observation = new Observation();
        observation.setContenu(dto.contenu());
        observation.setType(dto.type() != null ? dto.type() : TypeObservation.OBSERVATION);
        return observation;
    }

    public EtapeResponseDTO toDto(EtapeProgression entity) {
        if (entity == null) {
            return null;
        }
        return new EtapeResponseDTO(
                entity.getId(),
                entity.getTitre(),
                entity.getDescription(),
                entity.getOrdre(),
                entity.getPourcentageAvancement(),
                entity.getStatut(),
                entity.getDateEcheance(),
                entity.getDateValidation(),
                entity.getCommentaireValidation(),
                entity.getStage() != null ? entity.getStage().getId() : null);
    }
}
