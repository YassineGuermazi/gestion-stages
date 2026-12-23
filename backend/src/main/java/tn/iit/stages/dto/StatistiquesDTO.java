package tn.iit.stages.dto;

import java.util.Map;
import tn.iit.stages.entity.enums.StatutStage;

public record StatistiquesDTO(
        long totalEtudiants,
        long totalEnseignants,
        long totalEntreprises,
        long totalStages,
        long stagesSansEncadrant,
        Map<StatutStage, Long> stagesParStatut,
        Map<String, Long> stagesParEntreprise,
        Map<String, Long> stagesParEnseignant,
        double progressionMoyenneGlobale
) {
}
