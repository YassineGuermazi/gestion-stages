package tn.iit.stages.service.impl;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.TypeObservation;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.ObservationService;

@Service
@Transactional(readOnly = true)
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;
    private final StageRepository stageRepository;
    private final EnseignantRepository enseignantRepository;

    public ObservationServiceImpl(
            ObservationRepository observationRepository,
            StageRepository stageRepository,
            EnseignantRepository enseignantRepository) {
        this.observationRepository = observationRepository;
        this.stageRepository = stageRepository;
        this.enseignantRepository = enseignantRepository;
    }

    @Override
    public List<Observation> findByStageId(Long stageId) {
        if (!stageRepository.existsById(stageId)) {
            throw new ResourceNotFoundException("Stage", "id", stageId);
        }
        return observationRepository.findByStageIdWithDetails(stageId);
    }

    @Override
    public Observation findById(Long id) {
        return observationRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", "id", id));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    public Observation ajouter(Long stageId, Long enseignantId, Observation observation) {
        Stage stage = stageRepository.findByIdWithDetails(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", "id", stageId));
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", "id", enseignantId));

        if (stage.getEnseignant() != null && !stage.getEnseignant().getId().equals(enseignantId)) {
            throw new BusinessRuleException(
                    "Seul l'enseignant encadrant affecté à ce stage peut publier une observation.");
        }
        if (observation.getContenu() == null || observation.getContenu().isBlank()) {
            throw new BusinessRuleException("Le contenu de l'observation est obligatoire.");
        }

        observation.setId(null);
        observation.setStage(stage);
        observation.setEnseignant(enseignant);
        observation.setContenu(observation.getContenu().trim());
        observation.setType(observation.getType() != null ? observation.getType() : TypeObservation.OBSERVATION);

        return observationRepository.save(observation);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    public void delete(Long id) {
        Observation existing = findById(id);
        observationRepository.delete(existing);
    }
}
