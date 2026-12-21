package tn.iit.stages.service.impl;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.DuplicateResourceException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.EntrepriseService;

@Service
@Transactional(readOnly = true)
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public EntrepriseServiceImpl(
            EntrepriseRepository entrepriseRepository,
            StageRepository stageRepository) {
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    public List<Entreprise> findAll() {
        return entrepriseRepository.findAll();
    }

    @Override
    public List<Entreprise> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String term = keyword.trim();
        return entrepriseRepository.findByNomContainingIgnoreCaseOrSecteurContainingIgnoreCase(term, term);
    }

    @Override
    public Entreprise findById(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", "id", id));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Entreprise create(Entreprise entreprise) {
        normalize(entreprise);
        if (entrepriseRepository.existsByNomIgnoreCase(entreprise.getNom())) {
            throw new DuplicateResourceException("Entreprise", "nom", entreprise.getNom());
        }
        entreprise.setId(null);
        return entrepriseRepository.save(entreprise);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Entreprise update(Long id, Entreprise entreprise) {
        Entreprise existing = findById(id);
        normalize(entreprise);
        if (entrepriseRepository.existsByNomIgnoreCaseAndIdNot(entreprise.getNom(), id)) {
            throw new DuplicateResourceException("Entreprise", "nom", entreprise.getNom());
        }
        existing.setNom(entreprise.getNom());
        existing.setSecteur(entreprise.getSecteur());
        existing.setAdresse(entreprise.getAdresse());
        existing.setEmailContact(entreprise.getEmailContact());
        existing.setTelephone(entreprise.getTelephone());
        existing.setTuteurEntreprise(entreprise.getTuteurEntreprise());
        return entrepriseRepository.save(existing);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Entreprise existing = findById(id);
        if (stageRepository.existsByEntrepriseIdAndStatutIn(id, StatutStage.ACTIFS)) {
            throw new BusinessRuleException(
                    "Impossible de supprimer l'entreprise : elle accueille actuellement un stage actif.");
        }
        entrepriseRepository.delete(existing);
    }

    private void normalize(Entreprise entreprise) {
        if (entreprise.getNom() != null) entreprise.setNom(entreprise.getNom().trim());
        if (entreprise.getSecteur() != null) entreprise.setSecteur(entreprise.getSecteur().trim());
        if (entreprise.getAdresse() != null) entreprise.setAdresse(entreprise.getAdresse().trim());
        if (entreprise.getEmailContact() != null) entreprise.setEmailContact(entreprise.getEmailContact().trim().toLowerCase());
        if (entreprise.getTelephone() != null) entreprise.setTelephone(entreprise.getTelephone().trim());
        if (entreprise.getTuteurEntreprise() != null) entreprise.setTuteurEntreprise(entreprise.getTuteurEntreprise().trim());
    }
}
