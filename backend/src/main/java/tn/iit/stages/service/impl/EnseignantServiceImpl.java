package tn.iit.stages.service.impl;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.UtilisateurRepository;
import tn.iit.stages.service.EnseignantService;

@Service
@Transactional(readOnly = true)
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final StageRepository stageRepository;
    private final UtilisateurRepository utilisateurRepository;

    public EnseignantServiceImpl(
            EnseignantRepository enseignantRepository,
            StageRepository stageRepository,
            UtilisateurRepository utilisateurRepository) {
        this.enseignantRepository = enseignantRepository;
        this.stageRepository = stageRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public List<Enseignant> findAll() {
        return enseignantRepository.findAll();
    }

    @Override
    public List<Enseignant> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String term = keyword.trim();
        return enseignantRepository
                .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrDepartementContainingIgnoreCaseOrSpecialiteContainingIgnoreCase(
                        term, term, term, term);
    }

    @Override
    public Enseignant findById(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", "id", id));
    }

    @Override
    public Enseignant findByEmail(String email) {
        return enseignantRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", "email", email));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Enseignant create(Enseignant enseignant) {
        normalize(enseignant);
        if (enseignantRepository.existsByEmail(enseignant.getEmail())) {
            throw new DuplicateResourceException("Enseignant", "email", enseignant.getEmail());
        }
        enseignant.setId(null);
        return enseignantRepository.save(enseignant);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Enseignant update(Long id, Enseignant enseignant) {
        Enseignant existing = findById(id);
        normalize(enseignant);
        if (enseignantRepository.existsByEmailAndIdNot(enseignant.getEmail(), id)) {
            throw new DuplicateResourceException("Enseignant", "email", enseignant.getEmail());
        }
        existing.setNom(enseignant.getNom());
        existing.setPrenom(enseignant.getPrenom());
        existing.setEmail(enseignant.getEmail());
        existing.setDepartement(enseignant.getDepartement());
        existing.setSpecialite(enseignant.getSpecialite());
        return enseignantRepository.save(existing);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Enseignant existing = findById(id);
        if (stageRepository.existsByEnseignantIdAndStatutIn(id, StatutStage.ACTIFS)) {
            throw new BusinessRuleException(
                    "Impossible de supprimer l'enseignant : il encadre actuellement un stage actif.");
        }
        utilisateurRepository.findByEnseignantId(id).ifPresent(user -> {
            user.setEnseignant(null);
            utilisateurRepository.save(user);
        });
        enseignantRepository.delete(existing);
    }

    private void normalize(Enseignant enseignant) {
        if (enseignant.getNom() != null) enseignant.setNom(enseignant.getNom().trim());
        if (enseignant.getPrenom() != null) enseignant.setPrenom(enseignant.getPrenom().trim());
        if (enseignant.getEmail() != null) enseignant.setEmail(enseignant.getEmail().trim().toLowerCase());
        if (enseignant.getDepartement() != null) enseignant.setDepartement(enseignant.getDepartement().trim());
        if (enseignant.getSpecialite() != null) enseignant.setSpecialite(enseignant.getSpecialite().trim());
    }
}
