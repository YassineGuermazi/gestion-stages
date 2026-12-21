package tn.iit.stages.service.impl;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.UtilisateurRepository;
import tn.iit.stages.service.EtudiantService;

@Service
@Transactional(readOnly = true)
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final StageRepository stageRepository;
    private final UtilisateurRepository utilisateurRepository;

    public EtudiantServiceImpl(
            EtudiantRepository etudiantRepository,
            StageRepository stageRepository,
            UtilisateurRepository utilisateurRepository) {
        this.etudiantRepository = etudiantRepository;
        this.stageRepository = stageRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public List<Etudiant> findAll() {
        return etudiantRepository.findAll();
    }

    @Override
    public List<Etudiant> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String term = keyword.trim();
        return etudiantRepository
                .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrMatriculeContainingIgnoreCaseOrFiliereContainingIgnoreCase(
                        term, term, term, term);
    }

    @Override
    public Etudiant findById(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", "id", id));
    }

    @Override
    public Etudiant findByEmail(String email) {
        return etudiantRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", "email", email));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Etudiant create(Etudiant etudiant) {
        normalize(etudiant);
        if (etudiantRepository.existsByMatricule(etudiant.getMatricule())) {
            throw new DuplicateResourceException("Étudiant", "matricule", etudiant.getMatricule());
        }
        if (etudiantRepository.existsByEmail(etudiant.getEmail())) {
            throw new DuplicateResourceException("Étudiant", "email", etudiant.getEmail());
        }
        etudiant.setId(null);
        return etudiantRepository.save(etudiant);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Etudiant update(Long id, Etudiant etudiant) {
        Etudiant existing = findById(id);
        normalize(etudiant);
        if (etudiantRepository.existsByMatriculeAndIdNot(etudiant.getMatricule(), id)) {
            throw new DuplicateResourceException("Étudiant", "matricule", etudiant.getMatricule());
        }
        if (etudiantRepository.existsByEmailAndIdNot(etudiant.getEmail(), id)) {
            throw new DuplicateResourceException("Étudiant", "email", etudiant.getEmail());
        }
        existing.setMatricule(etudiant.getMatricule());
        existing.setNom(etudiant.getNom());
        existing.setPrenom(etudiant.getPrenom());
        existing.setEmail(etudiant.getEmail());
        existing.setFiliere(etudiant.getFiliere());
        existing.setNiveau(etudiant.getNiveau());
        return etudiantRepository.save(existing);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Etudiant existing = findById(id);
        if (stageRepository.existsByEtudiantIdAndStatutIn(id, StatutStage.ACTIFS)) {
            throw new BusinessRuleException(
                    "Impossible de supprimer l'étudiant : il est lié à un stage actif.");
        }
        utilisateurRepository.findByEtudiantId(id).ifPresent(user -> {
            user.setEtudiant(null);
            utilisateurRepository.save(user);
        });
        etudiantRepository.delete(existing);
    }

    private void normalize(Etudiant etudiant) {
        if (etudiant.getMatricule() != null) etudiant.setMatricule(etudiant.getMatricule().trim());
        if (etudiant.getNom() != null) etudiant.setNom(etudiant.getNom().trim());
        if (etudiant.getPrenom() != null) etudiant.setPrenom(etudiant.getPrenom().trim());
        if (etudiant.getEmail() != null) etudiant.setEmail(etudiant.getEmail().trim().toLowerCase());
        if (etudiant.getFiliere() != null) etudiant.setFiliere(etudiant.getFiliere().trim());
        if (etudiant.getNiveau() != null) etudiant.setNiveau(etudiant.getNiveau().trim());
    }
}
