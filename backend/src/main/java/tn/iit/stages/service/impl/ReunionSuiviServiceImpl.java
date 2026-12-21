package tn.iit.stages.service.impl;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutReunion;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.ReunionSuiviRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.ReunionSuiviService;

@Service
@Transactional(readOnly = true)
public class ReunionSuiviServiceImpl implements ReunionSuiviService {

    private final ReunionSuiviRepository reunionSuiviRepository;
    private final StageRepository stageRepository;
    private final EnseignantRepository enseignantRepository;

    public ReunionSuiviServiceImpl(
            ReunionSuiviRepository reunionSuiviRepository,
            StageRepository stageRepository,
            EnseignantRepository enseignantRepository) {
        this.reunionSuiviRepository = reunionSuiviRepository;
        this.stageRepository = stageRepository;
        this.enseignantRepository = enseignantRepository;
    }

    @Override
    public List<ReunionSuivi> findByStageId(Long stageId) {
        if (!stageRepository.existsById(stageId)) {
            throw new ResourceNotFoundException("Stage", "id", stageId);
        }
        return reunionSuiviRepository.findByStageIdWithDetails(stageId);
    }

    @Override
    public List<ReunionSuivi> findByEnseignantId(Long enseignantId) {
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new ResourceNotFoundException("Enseignant", "id", enseignantId);
        }
        return reunionSuiviRepository.findByEnseignantIdWithDetails(enseignantId);
    }

    @Override
    public ReunionSuivi findById(Long id) {
        return reunionSuiviRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réunion de suivi", "id", id));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    public ReunionSuivi planifier(Long stageId, Long enseignantId, ReunionSuivi reunion) {
        Stage stage = stageRepository.findByIdWithDetails(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", "id", stageId));
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", "id", enseignantId));

        if (!stage.getStatut().isActif()) {
            throw new BusinessRuleException("Impossible de planifier une réunion sur un stage clôturé ou annulé.");
        }
        if (stage.getEnseignant() == null || !stage.getEnseignant().getId().equals(enseignantId)) {
            throw new BusinessRuleException(
                    "Seul l'enseignant encadrant affecté à ce stage peut planifier une réunion de suivi.");
        }
        if (reunion.getDateHeure() == null) {
            throw new BusinessRuleException("La date et l'heure de la réunion sont obligatoires.");
        }

        reunion.setId(null);
        reunion.setStage(stage);
        reunion.setEnseignant(enseignant);
        reunion.setLieuOuLien(reunion.getLieuOuLien() != null ? reunion.getLieuOuLien().trim() : null);
        reunion.setOrdreDuJour(reunion.getOrdreDuJour() != null ? reunion.getOrdreDuJour().trim() : null);
        reunion.setStatut(reunion.getStatut() != null ? reunion.getStatut() : StatutReunion.PLANIFIEE);

        return reunionSuiviRepository.save(reunion);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    public ReunionSuivi update(Long id, ReunionSuivi reunion) {
        ReunionSuivi existing = findById(id);
        if (reunion.getStatut() != null) {
            validateTransition(existing.getStatut(), reunion.getStatut());
            existing.setStatut(reunion.getStatut());
        }
        if (reunion.getDateHeure() != null) {
            existing.setDateHeure(reunion.getDateHeure());
        }
        if (reunion.getLieuOuLien() != null) {
            existing.setLieuOuLien(reunion.getLieuOuLien().trim());
        }
        if (reunion.getOrdreDuJour() != null) {
            existing.setOrdreDuJour(reunion.getOrdreDuJour().trim());
        }
        if (reunion.getCompteRendu() != null) {
            existing.setCompteRendu(reunion.getCompteRendu().trim());
        }
        return reunionSuiviRepository.save(existing);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    public ReunionSuivi changerStatut(Long id, StatutReunion statut, String compteRendu) {
        if (statut == null) {
            throw new BusinessRuleException("Le statut de la réunion est obligatoire.");
        }
        ReunionSuivi existing = findById(id);
        validateTransition(existing.getStatut(), statut);
        existing.setStatut(statut);
        if (compteRendu != null) {
            existing.setCompteRendu(compteRendu.trim());
        }
        return reunionSuiviRepository.save(existing);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ENSEIGNANT', 'ADMIN')")
    public void delete(Long id) {
        ReunionSuivi existing = findById(id);
        reunionSuiviRepository.delete(existing);
    }

    private void validateTransition(StatutReunion current, StatutReunion target) {
        if (current == StatutReunion.ANNULEE && target == StatutReunion.REALISEE) {
            throw new BusinessRuleException(
                    "Une réunion annulée ne peut pas passer directement à l'état REALISEE ; replanifiez-la d'abord.");
        }
    }
}
