package tn.iit.stages.service.impl;

import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.entity.enums.TypeObservation;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EtapeProgressionRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.EtapeProgressionService;
import tn.iit.stages.service.StageService;

@Service
@Transactional(readOnly = true)
public class EtapeProgressionServiceImpl implements EtapeProgressionService {

    private final EtapeProgressionRepository etapeProgressionRepository;
    private final StageRepository stageRepository;
    private final EnseignantRepository enseignantRepository;
    private final ObservationRepository observationRepository;
    private final StageService stageService;

    public EtapeProgressionServiceImpl(
            EtapeProgressionRepository etapeProgressionRepository,
            StageRepository stageRepository,
            EnseignantRepository enseignantRepository,
            ObservationRepository observationRepository,
            StageService stageService) {
        this.etapeProgressionRepository = etapeProgressionRepository;
        this.stageRepository = stageRepository;
        this.enseignantRepository = enseignantRepository;
        this.observationRepository = observationRepository;
        this.stageService = stageService;
    }

    @Override
    public List<EtapeProgression> findByStageId(Long stageId) {
        if (!stageRepository.existsById(stageId)) {
            throw new ResourceNotFoundException("Stage", "id", stageId);
        }
        return etapeProgressionRepository.findByStageIdOrderByOrdreAsc(stageId);
    }

    @Override
    public EtapeProgression findById(Long id) {
        return etapeProgressionRepository.findByIdWithStage(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étape de progression", "id", id));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    public EtapeProgression creer(Long stageId, EtapeProgression etape) {
        Stage stage = stageRepository.findByIdWithDetails(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", "id", stageId));

        if (etape.getTitre() == null || etape.getTitre().isBlank()) {
            throw new BusinessRuleException("Le titre de l'étape est obligatoire.");
        }

        List<EtapeProgression> existingSteps = etapeProgressionRepository.findByStageIdOrderByOrdreAsc(stageId);
        int nextOrdre = existingSteps.stream().mapToInt(EtapeProgression::getOrdre).max().orElse(0) + 1;

        int pct = etape.getPourcentageAvancement() != null ? etape.getPourcentageAvancement() : 0;
        validatePercentage(pct);

        etape.setId(null);
        etape.setStage(stage);
        etape.setTitre(etape.getTitre().trim());
        etape.setOrdre(etape.getOrdre() != null && etape.getOrdre() >= 1 ? etape.getOrdre() : nextOrdre);
        etape.setPourcentageAvancement(pct);
        etape.setStatut(etape.getStatut() != null ? etape.getStatut() : StatutEtape.A_FAIRE);

        EtapeProgression saved = etapeProgressionRepository.save(etape);
        stageService.recalculerProgressionGlobale(stageId);
        return saved;
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ADMIN')")
    public EtapeProgression declarerAvancement(
            Long etapeId, Integer pourcentageAvancement, String description, boolean soumettre) {
        validatePercentage(pourcentageAvancement);
        EtapeProgression etape = findById(etapeId);
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new BusinessRuleException("Une étape déjà validée ne peut plus être modifiée par l'étudiant.");
        }

        etape.setPourcentageAvancement(pourcentageAvancement);
        if (description != null) {
            etape.setDescription(description.trim());
        }
        if (soumettre) {
            etape.setStatut(StatutEtape.SOUMISE);
        } else {
            etape.setStatut(pourcentageAvancement == 0 ? StatutEtape.A_FAIRE : StatutEtape.EN_COURS);
        }

        EtapeProgression saved = etapeProgressionRepository.save(etape);
        stageService.recalculerProgressionGlobale(etape.getStage().getId());
        return saved;
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    public EtapeProgression validerOuRefuser(
            Long etapeId, boolean validee, Long enseignantId, String commentaire) {
        EtapeProgression etape = findById(etapeId);
        Stage stage = etape.getStage();

        Enseignant enseignant = null;
        if (enseignantId != null) {
            enseignant = enseignantRepository.findById(enseignantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant", "id", enseignantId));
            if (stage.getEnseignant() != null && !stage.getEnseignant().getId().equals(enseignantId)) {
                throw new BusinessRuleException(
                        "Seul l'enseignant encadrant affecté à ce stage peut valider ou refuser cette étape.");
            }
        }

        String trimmedComment = commentaire != null ? commentaire.trim() : null;
        etape.setCommentaireValidation(trimmedComment);

        if (validee) {
            etape.setStatut(StatutEtape.VALIDEE);
            etape.setPourcentageAvancement(100);
            etape.setDateValidation(LocalDate.now());
        } else {
            etape.setStatut(StatutEtape.A_CORRIGER);
            etape.setDateValidation(null);
            if (etape.getPourcentageAvancement() != null && etape.getPourcentageAvancement() >= 100) {
                etape.setPourcentageAvancement(80);
            }
        }

        EtapeProgression saved = etapeProgressionRepository.save(etape);

        if (enseignant != null && trimmedComment != null && !trimmedComment.isBlank()) {
            TypeObservation obsType = validee ? TypeObservation.VALIDATION : TypeObservation.AVERTISSEMENT;
            String prefix = validee ? "[Étape validée : " : "[Correction demandée : ";
            observationRepository.save(new Observation(
                    prefix + etape.getTitre() + "] " + trimmedComment,
                    obsType,
                    stage,
                    enseignant));
        }

        stageService.recalculerProgressionGlobale(stage.getId());
        return saved;
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    public void delete(Long id) {
        EtapeProgression etape = findById(id);
        Long stageId = etape.getStage().getId();
        etapeProgressionRepository.delete(etape);
        stageService.recalculerProgressionGlobale(stageId);
    }

    private void validatePercentage(Integer value) {
        if (value == null || value < 0 || value > 100) {
            throw new BusinessRuleException("Le pourcentage d'avancement doit être compris entre 0 et 100.");
        }
    }
}
