package tn.iit.stages.service.impl;

import java.net.URI;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.entity.enums.TypeLivrable;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.LivrableService;

@Service
@Transactional(readOnly = true)
public class LivrableServiceImpl implements LivrableService {

    private final LivrableRepository livrableRepository;
    private final StageRepository stageRepository;

    public LivrableServiceImpl(
            LivrableRepository livrableRepository,
            StageRepository stageRepository) {
        this.livrableRepository = livrableRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    public List<Livrable> findByStageId(Long stageId) {
        if (!stageRepository.existsById(stageId)) {
            throw new ResourceNotFoundException("Stage", "id", stageId);
        }
        return livrableRepository.findByStageIdWithStage(stageId);
    }

    @Override
    public Livrable findById(Long id) {
        return livrableRepository.findByIdWithStage(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", "id", id));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ADMIN')")
    public Livrable deposer(Long stageId, Livrable livrable) {
        Stage stage = stageRepository.findByIdWithDetails(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", "id", stageId));

        if (stage.getStatut() == StatutStage.ANNULE) {
            throw new BusinessRuleException("Impossible de déposer un livrable pour un stage annulé.");
        }
        if (livrable.getTitre() == null || livrable.getTitre().isBlank()) {
            throw new BusinessRuleException("Le titre du livrable est obligatoire.");
        }

        String ref = livrable.getUrlOuReference() != null ? livrable.getUrlOuReference().trim() : "";
        validateUrlOrReference(ref);

        livrable.setId(null);
        livrable.setStage(stage);
        livrable.setTitre(livrable.getTitre().trim());
        livrable.setUrlOuReference(ref);
        livrable.setDescription(livrable.getDescription() != null ? livrable.getDescription().trim() : null);
        livrable.setType(livrable.getType() != null ? livrable.getType() : TypeLivrable.RAPPORT);

        return livrableRepository.save(livrable);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ADMIN')")
    public void delete(Long id) {
        Livrable existing = findById(id);
        livrableRepository.delete(existing);
    }

    private void validateUrlOrReference(String ref) {
        if (ref.isBlank() || ref.length() < 3) {
            throw new BusinessRuleException("L'URL ou la référence du livrable est obligatoire (min. 3 caractères).");
        }
        String lower = ref.toLowerCase();
        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("vbscript:")) {
            throw new BusinessRuleException("Protocole non autorisé dans l'URL du livrable.");
        }
        if (lower.contains("://")) {
            try {
                URI uri = URI.create(ref);
                String scheme = uri.getScheme();
                if ((!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))
                        || uri.getHost() == null || uri.getHost().isBlank()) {
                    throw new BusinessRuleException(
                            "L'URL du livrable doit utiliser http:// ou https:// avec un nom d'hôte valide.");
                }
            } catch (IllegalArgumentException ex) {
                throw new BusinessRuleException("Le format de l'URL du livrable est invalide.");
            }
        }
    }
}
