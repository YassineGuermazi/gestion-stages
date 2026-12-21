package tn.iit.stages.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.EtapeProgression;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.ReunionSuivi;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.enums.StatutEtape;
import tn.iit.stages.entity.enums.StatutReunion;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.entity.enums.TypeLivrable;
import tn.iit.stages.entity.enums.TypeObservation;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtapeProgressionRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionSuiviRepository;
import tn.iit.stages.repository.StageRepository;

/**
 * Minimal idempotent seed data loader for Sprint 1 (Issue #3).
 * Controlled via {@code app.seed.enabled} (true by default in dev/docker, false in tests).
 * Will be enriched with a fuller multi-actor dataset in Issue #22 and demo accounts in Issue #40.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;
    private final EtapeProgressionRepository etapeProgressionRepository;
    private final ReunionSuiviRepository reunionSuiviRepository;
    private final ObservationRepository observationRepository;
    private final LivrableRepository livrableRepository;

    public DataInitializer(
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            EntrepriseRepository entrepriseRepository,
            StageRepository stageRepository,
            EtapeProgressionRepository etapeProgressionRepository,
            ReunionSuiviRepository reunionSuiviRepository,
            ObservationRepository observationRepository,
            LivrableRepository livrableRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
        this.etapeProgressionRepository = etapeProgressionRepository;
        this.reunionSuiviRepository = reunionSuiviRepository;
        this.observationRepository = observationRepository;
        this.livrableRepository = livrableRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (etudiantRepository.count() > 0 || stageRepository.count() > 0) {
            log.info("DataInitializer: existing domain data detected, skipping minimal seed.");
            return;
        }

        Etudiant etudiant = etudiantRepository.save(new Etudiant(
                "IIT-2026-001",
                "Ben Ali",
                "Amine",
                "amine.benali@iit.ens.tn",
                "Génie Informatique",
                "3ème année"
        ));

        Enseignant enseignant = enseignantRepository.save(new Enseignant(
                "Zayani",
                "Mohamed",
                "mohamed.zayani@iit.ens.tn",
                "Informatique",
                "Architectures Logicielles & Spring"
        ));

        Entreprise entreprise = entrepriseRepository.save(new Entreprise(
                "SfaxTech Solutions",
                "Développement Logiciel",
                "Route de Tunis Km 5, Sfax",
                "contact@sfaxtech.tn",
                "+216 74 000 100",
                "Karim Trabelsi"
        ));

        Stage stage = new Stage(
                "Conception d'une plateforme de suivi des stages",
                "Mise en place d'une architecture hybride Spring Boot (SSR Thymeleaf + API REST / Angular).",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 5, 31),
                StatutStage.EN_COURS,
                etudiant,
                enseignant,
                entreprise
        );
        stage.setProgressionGlobale(50);
        stage = stageRepository.save(stage);

        EtapeProgression etape1 = new EtapeProgression(
                "Analyse & Conception UML",
                "Rédaction du cahier des charges et modélisation des diagrammes UML.",
                1,
                100,
                StatutEtape.VALIDEE,
                LocalDate.of(2026, 2, 20),
                stage
        );
        etape1.setDateValidation(LocalDate.of(2026, 2, 18));
        etapeProgressionRepository.save(etape1);

        EtapeProgression etape2 = new EtapeProgression(
                "Développement Backend & Persistance JPA",
                "Implémentation des entités, repositories et services métier.",
                2,
                50,
                StatutEtape.EN_COURS,
                LocalDate.of(2026, 3, 25),
                stage
        );
        etapeProgressionRepository.save(etape2);

        reunionSuiviRepository.save(new ReunionSuivi(
                LocalDateTime.of(2026, 2, 25, 10, 0),
                "Salle B12 / Google Meet",
                "Revue de la modélisation JPA et validation du plan des sprints",
                "Modèle de données validé. Prochaine étape : services métier et tests.",
                StatutReunion.REALISEE,
                stage,
                enseignant
        ));

        observationRepository.save(new Observation(
                "Très bonne structuration en couches. Veiller à bien isoler les DTO des entités JPA.",
                TypeObservation.RECOMMANDATION,
                stage,
                enseignant
        ));

        livrableRepository.save(new Livrable(
                "Cahier des charges & Diagrammes UML v1",
                TypeLivrable.CAHIER_CHARGES,
                "https://github.com/YassineGuermazi/gestion-stages/tree/develop/docs",
                "Version initiale validée par l'encadrant académique.",
                stage
        ));

        log.info("DataInitializer: minimal demo dataset inserted successfully.");
    }
}
