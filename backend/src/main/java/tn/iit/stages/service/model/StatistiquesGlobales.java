package tn.iit.stages.service.model;

import java.util.Map;
import tn.iit.stages.entity.enums.StatutStage;

/**
 * Immutable aggregate statistics snapshot computed from the database
 * for both SSR Thymeleaf dashboards and REST/Angular KPI views.
 */
public record StatistiquesGlobales(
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
