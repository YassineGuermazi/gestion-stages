package tn.iit.stages.dto;

import java.time.LocalDate;
import tn.iit.stages.entity.enums.StatutStage;

public record StageResponseDTO(
        Long id,
        String titre,
        String description,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutStage statut,
        Integer progressionGlobale,
        Long etudiantId,
        String etudiantNomComplet,
        Long enseignantId,
        String enseignantNomComplet,
        Long entrepriseId,
        String entrepriseNom
) {
}
