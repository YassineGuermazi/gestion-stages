package tn.iit.stages.service;

import java.util.Map;
import tn.iit.stages.entity.enums.StatutStage;

/**
 * Aggregate statistics snapshot returned by {@link StatistiquesService}
 * (consumed directly by SSR MVC views and mapped to REST DTOs in {@code mapper/}).
 */
public record StageStatistiques(
        long totalEtudiants,
        long totalEnseignants,
        long totalEntreprises,
        long totalStages,
        Map<StatutStage, Long> stagesParStatut,
        Map<String, Long> stagesParEntreprise,
        Map<String, Long> etudiantsParEnseignant,
        double progressionMoyenneGlobale
) {
}
