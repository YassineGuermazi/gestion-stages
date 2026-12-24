package tn.iit.stages.dto;

import java.time.LocalDate;
import tn.iit.stages.entity.enums.StatutEtape;

public record EtapeResponseDTO(
        Long id,
        String titre,
        String description,
        Integer ordre,
        Integer pourcentageAvancement,
        StatutEtape statut,
        LocalDate dateEcheance,
        LocalDate dateValidation,
        String commentaireValidation,
        Long stageId
) {
}
