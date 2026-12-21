package tn.iit.stages.service.impl;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.exception.BusinessRuleException;
import tn.iit.stages.exception.ResourceNotFoundException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtapeProgressionRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionSuiviRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.model.StageSuiviComplet;

@Service
@Transactional(readOnly = true)
public class StageServiceImpl implements StageService {

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtapeProgressionRepository etapeProgressionRepository;
    private final ReunionSuiviRepository reunionSuiviRepository;
    private final ObservationRepository observationRepository;
    private final LivrableRepository livrableRepository;

    public StageServiceImpl(
            StageRepository stageRepository,
            EtudiantRepository etudiantRepository,
            EntrepriseRepository entrepriseRepository,
            EnseignantRepository enseignantRepository,
            EtapeProgressionRepository etapeProgressionRepository,
            ReunionSuiviRepository reunionSuiviRepository,
            ObservationRepository observationRepository,
            LivrableRepository livrableRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.enseignantRepository = enseignantRepository;
        this.etapeProgressionRepository = etapeProgressionRepository;
        this.reunionSuiviRepository = reunionSuiviRepository;
        this.observationRepository = observationRepository;
        this.livrableRepository = livrableRepository;
    }

    @Override
    public List<Stage> findAll() {
        return stageRepository.findAllWithDetails();
    }

    @Override
    public List<Stage> findByStatut(StatutStage statut) {
        if (statut == null) {
            return findAll();
        }
        return stageRepository.findByStatutWithDetails(statut);
    }

    @Override
    public Stage findById(Long id) {
        return stageRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", "id", id));
    }

    @Override
    public List<Stage> findByEnseignantId(Long enseignantId) {
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new ResourceNotFoundException("Enseignant", "id", enseignantId);
        }
        return stageRepository.findByEnseignantIdWithDetails(enseignantId);
    }

    @Override
    public List<Stage> findByEtudiantId(Long etudiantId) {
        if (!etudiantRepository.existsById(etudiantId)) {
            throw new ResourceNotFoundException("Étudiant", "id", etudiantId);
        }
        return stageRepository.findByEtudiantIdWithDetails(etudiantId);
    }

    @Override
    public List<Stage> findByEntrepriseId(Long entrepriseId) {
        if (!entrepriseRepository.existsById(entrepriseId)) {
            throw new ResourceNotFoundException("Entreprise", "id", entrepriseId);
        }
        return stageRepository.findByEntrepriseIdWithDetails(entrepriseId);
    }

    @Override
    public Optional<Stage> findActiveStageByEtudiantId(Long etudiantId) {
        if (!etudiantRepository.existsById(etudiantId)) {
            throw new ResourceNotFoundException("Étudiant", "id", etudiantId);
        }
        List<Stage> activeStages = stageRepository.findByEtudiantIdAndStatutInWithDetails(
                etudiantId, StatutStage.ACTIFS);
        return activeStages.isEmpty() ? Optional.empty() : Optional.of(activeStages.get(0));
    }

    @Override
    public StageSuiviComplet getSuiviCompletByStageId(Long stageId) {
        Stage stage = findById(stageId);
        return new StageSuiviComplet(
                stage,
                etapeProgressionRepository.findByStageIdOrderByOrdreAsc(stageId),
                reunionSuiviRepository.findByStageIdWithDetails(stageId),
                observationRepository.findByStageIdWithDetails(stageId),
                livrableRepository.findByStageIdWithStage(stageId)
        );
    }

    @Override
    public StageSuiviComplet getSuiviCompletByEtudiantId(Long etudiantId) {
        Stage stage = findActiveStageByEtudiantId(etudiantId)
                .orElseGet(() -> {
                    List<Stage> all = stageRepository.findByEtudiantIdWithDetails(etudiantId);
                    if (all.isEmpty()) {
                        throw new ResourceNotFoundException("Aucun stage trouvé pour l'étudiant id : " + etudiantId);
                    }
                    return all.get(0);
                });
        return getSuiviCompletByStageId(stage.getId());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Stage create(
            Stage stage,
            Long etudiantId,
            Long entrepriseId,
            Long enseignantId,
            boolean genererEtapesInitiales) {
        validateDates(stage.getDateDebut(), stage.getDateFin());

        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", "id", etudiantId));
        Entreprise entreprise = entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", "id", entrepriseId));
        Enseignant enseignant = null;
        if (enseignantId != null) {
            enseignant = enseignantRepository.findById(enseignantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant", "id", enseignantId));
        }

        StatutStage targetStatut = stage.getStatut() != null
                ? stage.getStatut()
                : (enseignant != null ? StatutStage.EN_COURS : StatutStage.EN_ATTENTE);

        if (targetStatut.isActif()
                && stageRepository.existsByEtudiantIdAndStatutIn(etudiantId, StatutStage.ACTIFS)) {
            throw new BusinessRuleException(
                    "L'étudiant possède déjà un stage actif et ne peut pas en avoir deux simultanément.");
        }

        stage.setId(null);
        stage.setTitre(stage.getTitre() != null ? stage.getTitre().trim() : null);
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        stage.setEnseignant(enseignant);
        stage.setStatut(targetStatut);
        stage.setProgressionGlobale(0);

        Stage saved = stageRepository.save(stage);

        if (genererEtapesInitiales) {
            List<EtapeProgression> defaultSteps = buildDefaultEtapes(saved);
            etapeProgressionRepository.saveAll(defaultSteps);
            saved.getEtapes().addAll(defaultSteps);
        }

        return saved;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Stage update(Long id, Stage stage) {
        Stage existing = findById(id);
        validateDates(stage.getDateDebut(), stage.getDateFin());

        StatutStage nextStatut = stage.getStatut() != null ? stage.getStatut() : existing.getStatut();
        if (nextStatut.isActif()
                && stageRepository.existsByEtudiantIdAndStatutInAndIdNot(
                        existing.getEtudiant().getId(), StatutStage.ACTIFS, id)) {
            throw new BusinessRuleException(
                    "L'étudiant possède déjà un autre stage actif.");
        }

        existing.setTitre(stage.getTitre() != null ? stage.getTitre().trim() : existing.getTitre());
        existing.setDescription(stage.getDescription());
        existing.setDateDebut(stage.getDateDebut());
        existing.setDateFin(stage.getDateFin());
        existing.setStatut(nextStatut);

        return stageRepository.save(existing);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Stage affecterEnseignant(Long stageId, Long enseignantId) {
        Stage stage = findById(stageId);
        if (!stage.getStatut().isActif()) {
            throw new BusinessRuleException(
                    "Impossible d'affecter un enseignant à un stage terminé ou annulé.");
        }
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", "id", enseignantId));

        stage.setEnseignant(enseignant);
        if (stage.getStatut() == StatutStage.EN_ATTENTE) {
            stage.setStatut(StatutStage.EN_COURS);
        }
        return stageRepository.save(stage);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Stage changerStatut(Long stageId, StatutStage statut) {
        if (statut == null) {
            throw new BusinessRuleException("Le statut du stage est obligatoire.");
        }
        Stage stage = findById(stageId);
        if (statut.isActif()
                && stageRepository.existsByEtudiantIdAndStatutInAndIdNot(
                        stage.getEtudiant().getId(), StatutStage.ACTIFS, stageId)) {
            throw new BusinessRuleException(
                    "L'étudiant possède déjà un autre stage actif.");
        }
        stage.setStatut(statut);
        return stageRepository.save(stage);
    }

    @Override
    @Transactional
    public Stage recalculerProgressionGlobale(Long stageId) {
        Stage stage = findById(stageId);
        List<EtapeProgression> etapes = etapeProgressionRepository.findByStageIdOrderByOrdreAsc(stageId);
        int rounded = 0;
        if (!etapes.isEmpty()) {
            double avg = etapes.stream()
                    .mapToInt(e -> e.getPourcentageAvancement() != null ? e.getPourcentageAvancement() : 0)
                    .average()
                    .orElse(0.0);
            rounded = (int) Math.max(0, Math.min(100, Math.round(avg)));
        }
        stage.setProgressionGlobale(rounded);

        if (stage.getStatut() != StatutStage.ANNULE) {
            boolean allValidated = !etapes.isEmpty()
                    && etapes.stream().allMatch(e -> e.getStatut() == StatutEtape.VALIDEE);
            if (allValidated && rounded == 100) {
                stage.setStatut(StatutStage.TERMINE);
            } else if (rounded > 0 && stage.getStatut() == StatutStage.EN_ATTENTE) {
                stage.setStatut(StatutStage.EN_COURS);
            } else if (stage.getStatut() == StatutStage.TERMINE && !allValidated) {
                stage.setStatut(StatutStage.EN_COURS);
            }
        }
        return stageRepository.save(stage);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Stage stage = findById(id);
        stageRepository.delete(stage);
    }

    private void validateDates(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new BusinessRuleException("Les dates de début et de fin du stage sont obligatoires.");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new BusinessRuleException("La date de fin du stage doit être strictement postérieure à la date de début.");
        }
    }

    private List<EtapeProgression> buildDefaultEtapes(Stage stage) {
        LocalDate start = stage.getDateDebut();
        LocalDate end = stage.getDateFin();
        long totalDays = Math.max(4, ChronoUnit.DAYS.between(start, end));

        return List.of(
                new EtapeProgression(
                        "Cadrage & Cahier des charges",
                        "Définition du périmètre fonctionnel, des besoins et du planning du stage.",
                        1, 0, StatutEtape.A_FAIRE, start.plusDays(totalDays / 4), stage),
                new EtapeProgression(
                        "Analyse & Conception",
                        "Modélisation UML, architecture logicielle et conception de la base de données.",
                        2, 0, StatutEtape.A_FAIRE, start.plusDays(totalDays / 2), stage),
                new EtapeProgression(
                        "Réalisation & Tests",
                        "Développement des modules, intégration et rédaction des tests.",
                        3, 0, StatutEtape.A_FAIRE, start.plusDays((totalDays * 3) / 4), stage),
                new EtapeProgression(
                        "Rapport & Soutenance",
                        "Rédaction du rapport final, préparation des supports et soutenance.",
                        4, 0, StatutEtape.A_FAIRE, end, stage)
        );
    }
}
