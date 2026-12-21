package tn.iit.stages.service.model;

import java.util.List;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.Stage;

/**
 * Aggregated read-only view of an internship with all its follow-up items
 * (steps, meetings, observations, and deliverables) loaded safely in one transaction.
 */
public record StageSuiviComplet(
        Stage stage,
        List<EtapeProgression> etapes,
        List<ReunionSuivi> reunions,
        List<Observation> observations,
        List<Livrable> livrables
) {
}
