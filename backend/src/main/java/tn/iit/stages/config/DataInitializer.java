package tn.iit.stages.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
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
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.entity.enums.Role;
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
import tn.iit.stages.repository.UtilisateurRepository;

/**
 * Rich, strictly idempotent seed data loader for IIT demo & development (Issues #3, #40, #22).
 * Populates 6 students, 3 supervisors, 4 host companies, 5 internships across statuses
 * (including 1 unassigned stage), steps in all 5 states, meetings, observations, deliverables,
 * and BCrypt-hashed {@link Utilisateur} demo accounts.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    public static final String DEMO_ADMIN_EMAIL = "admin@iit.ens.tn";
    public static final String DEMO_ADMIN_PASSWORD = "admin123";
    public static final String DEMO_ENSEIGNANT_EMAIL = "mohamed.zayani@iit.ens.tn";
    public static final String DEMO_ENSEIGNANT_PASSWORD = "Enseignant@2026";
    public static final String DEMO_ETUDIANT_EMAIL = "amine.benali@iit.ens.tn";
    public static final String DEMO_ETUDIANT_PASSWORD = "Etudiant@2026";

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;
    private final EtapeProgressionRepository etapeProgressionRepository;
    private final ReunionSuiviRepository reunionSuiviRepository;
    private final ObservationRepository observationRepository;
    private final LivrableRepository livrableRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean demoDataEnabled;

    public DataInitializer(
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            EntrepriseRepository entrepriseRepository,
            StageRepository stageRepository,
            EtapeProgressionRepository etapeProgressionRepository,
            ReunionSuiviRepository reunionSuiviRepository,
            ObservationRepository observationRepository,
            LivrableRepository livrableRepository,
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.demo-data:false}") boolean demoDataEnabled) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
        this.etapeProgressionRepository = etapeProgressionRepository;
        this.reunionSuiviRepository = reunionSuiviRepository;
        this.observationRepository = observationRepository;
        this.livrableRepository = livrableRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoDataEnabled = demoDataEnabled;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUserIfAbsent(DEMO_ADMIN_EMAIL, DEMO_ADMIN_PASSWORD, Role.ADMIN, null, null);

        if (!demoDataEnabled) {
            log.info("DataInitializer: demo data disabled; ensured ADMIN account {} exists.", DEMO_ADMIN_EMAIL);
            return;
        }

        List<Etudiant> etudiants;
        List<Enseignant> enseignants;

        if (etudiantRepository.count() == 0 && stageRepository.count() == 0) {
            etudiants = etudiantRepository.saveAll(List.of(
                    new Etudiant("IIT-2026-001", "Ben Ali", "Amine", DEMO_ETUDIANT_EMAIL, "Génie Informatique", "3ème année"),
                    new Etudiant("IIT-2026-002", "Kammoun", "Nour", "nour.kammoun@iit.ens.tn", "Génie Logiciel", "3ème année"),
                    new Etudiant("IIT-2026-003", "Masmoudi", "Sami", "sami.masmoudi@iit.ens.tn", "Data & IA", "3ème année"),
                    new Etudiant("IIT-2026-004", "Triki", "Ines", "ines.triki@iit.ens.tn", "Génie Informatique", "2ème année"),
                    new Etudiant("IIT-2026-005", "Elleuch", "Omar", "omar.elleuch@iit.ens.tn", "Génie Logiciel", "3ème année"),
                    new Etudiant("IIT-2026-006", "Sellami", "Mariem", "mariem.sellami@iit.ens.tn", "Systèmes Embarqués", "2ème année")
            ));

            enseignants = enseignantRepository.saveAll(List.of(
                    new Enseignant("Zayani", "Mohamed", DEMO_ENSEIGNANT_EMAIL, "Informatique", "Architectures Logicielles & Spring"),
                    new Enseignant("Frikha", "Nadia", "nadia.frikha@iit.ens.tn", "Informatique", "Data Engineering & Cloud"),
                    new Enseignant("Bouaziz", "Hichem", "hichem.bouaziz@iit.ens.tn", "Génie Logiciel", "Web Full-Stack & DevOps")
            ));

            List<Entreprise> entreprises = entrepriseRepository.saveAll(List.of(
                    new Entreprise("SfaxTech Solutions", "Développement Logiciel", "Route de Tunis Km 5, Sfax", "contact@sfaxtech.tn", "+216 74 000 100", "Karim Trabelsi"),
                    new Entreprise("TunisiaCloud Labs", "Cloud & DevOps", "Technopole de Sfax", "rh@tunisiacloud.tn", "+216 74 220 330", "Sonia Abid"),
                    new Entreprise("MedData Analytics", "Data & IA", "Les Berges du Lac, Tunis", "stages@meddata.tn", "+216 71 440 550", "Walid Gharbi"),
                    new Entreprise("DigitalFactory Sfax", "Conseil IT & Angular", "Avenue Majida Boulila, Sfax", "hello@digitalfactory.tn", "+216 74 660 770", "Rami Rekik")
            ));

            seedStage1EnCours(etudiants.get(0), enseignants.get(0), entreprises.get(0));
            seedStage2EnCoursCorrection(etudiants.get(1), enseignants.get(0), entreprises.get(1));
            seedStage3Termine(etudiants.get(2), enseignants.get(1), entreprises.get(2));
            seedStage4EnCoursAvance(etudiants.get(3), enseignants.get(2), entreprises.get(3));
            seedStage5EnAttenteSansEncadrant(etudiants.get(4), entreprises.get(0));

            log.info("DataInitializer: enriched demo dataset inserted (6 students, 3 supervisors, 4 companies, 5 internships).");
        } else {
            etudiants = etudiantRepository.findAll();
            enseignants = enseignantRepository.findAll();
        }

        seedUserIfAbsent(DEMO_ADMIN_EMAIL, DEMO_ADMIN_PASSWORD, Role.ADMIN, null, null);
        for (Enseignant ens : enseignants) {
            seedUserIfAbsent(ens.getEmail(), DEMO_ENSEIGNANT_PASSWORD, Role.ENSEIGNANT, null, ens);
        }
        for (Etudiant etu : etudiants) {
            seedUserIfAbsent(etu.getEmail(), DEMO_ETUDIANT_PASSWORD, Role.ETUDIANT, etu, null);
        }
    }

    private void seedStage1EnCours(Etudiant etu, Enseignant ens, Entreprise ent) {
        Stage stage = stageRepository.save(new Stage(
                "Plateforme hybride de suivi des stages (Spring Boot + Angular)",
                "Conception et réalisation d'une application modulaire combinant SSR Thymeleaf, API REST sécurisée JWT et SPA Angular.",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 5, 31),
                StatutStage.EN_COURS,
                etu, ens, ent));

        EtapeProgression e1 = new EtapeProgression(
                "Cadrage & Conception UML", "Diagrammes de cas d'utilisation, paquetages et classes.",
                1, 100, StatutEtape.VALIDEE, LocalDate.of(2026, 2, 20), stage);
        e1.setDateValidation(LocalDate.of(2026, 2, 18));
        e1.setCommentaireValidation("Conception très claire et bien justifiée.");

        EtapeProgression e2 = new EtapeProgression(
                "Persistance JPA & Services Métier", "Entités, repositories, services et sécurité RBAC.",
                2, 85, StatutEtape.SOUMISE, LocalDate.of(2026, 3, 25), stage);

        EtapeProgression e3 = new EtapeProgression(
                "API REST & Frontend Angular", "Contrôleurs REST, DTO, JWT et interface CSR.",
                3, 55, StatutEtape.EN_COURS, LocalDate.of(2026, 4, 25), stage);

        EtapeProgression e4 = new EtapeProgression(
                "Docker, Tests & Rapport Final", "Conteneurisation complète et rédaction du mémoire.",
                4, 0, StatutEtape.A_FAIRE, LocalDate.of(2026, 5, 25), stage);

        saveStepsAndSyncProgression(stage, List.of(e1, e2, e3, e4));

        reunionSuiviRepository.saveAll(List.of(
                new ReunionSuivi(
                        LocalDateTime.of(2026, 2, 22, 10, 0), "Salle B12 / Google Meet",
                        "Revue des diagrammes UML et du modèle de données JPA",
                        "Architecture validée. Démarrage de l'implémentation des services et de la sécurité.",
                        StatutReunion.REALISEE, stage, ens),
                new ReunionSuivi(
                        LocalDateTime.of(2026, 3, 28, 14, 30), "https://meet.google.com/iit-suivi-01",
                        "Validation de la couche service et préparation de l'API REST",
                        null, StatutReunion.PLANIFIEE, stage, ens)
        ));

        observationRepository.saveAll(List.of(
                new Observation("Très bonne structuration en couches. Continuer sur cette lancée.", TypeObservation.FELICITATION, stage, ens),
                new Observation("Penser à isoler strictement les DTO des entités JPA dans la couche REST.", TypeObservation.RECOMMANDATION, stage, ens)
        ));

        livrableRepository.saveAll(List.of(
                new Livrable("Cahier des charges & UML v1", TypeLivrable.CAHIER_CHARGES,
                        "https://github.com/YassineGuermazi/gestion-stages/tree/develop/docs",
                        "Version validée par l'encadrant.", stage),
                new Livrable("Dépôt Backend Sprint 1", TypeLivrable.CODE_SOURCE,
                        "https://github.com/YassineGuermazi/gestion-stages",
                        "Code source Spring Boot + tests.", stage)
        ));
    }

    private void seedStage2EnCoursCorrection(Etudiant etu, Enseignant ens, Entreprise ent) {
        Stage stage = stageRepository.save(new Stage(
                "Supervision Kubernetes & CI/CD Multi-Environnements",
                "Automatisation des pipelines GitHub Actions, conteneurisation Docker et monitoring Prometheus/Grafana.",
                LocalDate.of(2026, 2, 10),
                LocalDate.of(2026, 6, 10),
                StatutStage.EN_COURS,
                etu, ens, ent));

        EtapeProgression e1 = new EtapeProgression(
                "Étude de l'infrastructure cible", "Audit des services existants et architecture cible.",
                1, 100, StatutEtape.VALIDEE, LocalDate.of(2026, 3, 1), stage);
        e1.setDateValidation(LocalDate.of(2026, 2, 28));

        EtapeProgression e2 = new EtapeProgression(
                "Pipeline CI/CD & Sécurité Images", "Build multi-stage, scan de vulnérabilités et déploiement.",
                2, 70, StatutEtape.A_CORRIGER, LocalDate.of(2026, 4, 5), stage);
        e2.setCommentaireValidation("Ajouter les healthchecks Docker et externaliser les secrets via .env.");

        EtapeProgression e3 = new EtapeProgression(
                "Observabilité & Alerting", "Tableaux de bord Grafana et alertes.",
                3, 30, StatutEtape.EN_COURS, LocalDate.of(2026, 5, 10), stage);

        EtapeProgression e4 = new EtapeProgression(
                "Documentation & Soutenance", "Guide d'exploitation et rapport final.",
                4, 0, StatutEtape.A_FAIRE, LocalDate.of(2026, 6, 5), stage);

        saveStepsAndSyncProgression(stage, List.of(e1, e2, e3, e4));

        reunionSuiviRepository.saveAll(List.of(
                new ReunionSuivi(
                        LocalDateTime.of(2026, 3, 5, 11, 0), "Technopole Sfax - Salle 2",
                        "Revue du pipeline CI/CD", "Corrections demandées sur la gestion des secrets.",
                        StatutReunion.REALISEE, stage, ens),
                new ReunionSuivi(
                        LocalDateTime.of(2026, 3, 18, 16, 0), "Google Meet",
                        "Point intermédiaire annulé (reporté)", "Reporté à la semaine suivante.",
                        StatutReunion.ANNULEE, stage, ens)
        ));

        observationRepository.saveAll(List.of(
                new Observation("Des variables sensibles étaient codées en dur dans le YAML ; corriger avant validation.", TypeObservation.AVERTISSEMENT, stage, ens),
                new Observation("Bonne maîtrise de Docker Compose multi-services.", TypeObservation.OBSERVATION, stage, ens)
        ));

        livrableRepository.save(new Livrable(
                "Rapport intermédiaire Architecture DevOps", TypeLivrable.RAPPORT,
                "https://docs.example.com/stages/nour-devops-v1.pdf",
                "Première version du rapport d'architecture.", stage));
    }

    private void seedStage3Termine(Etudiant etu, Enseignant ens, Entreprise ent) {
        Stage stage = stageRepository.save(new Stage(
                "Tableau de bord prédictif des ventes retail",
                "Pipeline ETL Python/Spring Batch et tableau de bord analytique pour prévision de la demande.",
                LocalDate.of(2025, 9, 15),
                LocalDate.of(2026, 1, 20),
                StatutStage.TERMINE,
                etu, ens, ent));

        EtapeProgression e1 = validatedStep("Cadrage & Collecte des données", 1, LocalDate.of(2025, 10, 10), stage);
        EtapeProgression e2 = validatedStep("Modélisation & Entraînement ML", 2, LocalDate.of(2025, 11, 15), stage);
        EtapeProgression e3 = validatedStep("API de scoring & Dashboard", 3, LocalDate.of(2025, 12, 20), stage);
        EtapeProgression e4 = validatedStep("Rapport final & Soutenance", 4, LocalDate.of(2026, 1, 15), stage);

        saveStepsAndSyncProgression(stage, List.of(e1, e2, e3, e4));

        reunionSuiviRepository.save(new ReunionSuivi(
                LocalDateTime.of(2026, 1, 12, 9, 30), "IIT - Amphithéâtre A",
                "Répétition générale avant soutenance", "Présentation fluide et démonstration concluante.",
                StatutReunion.REALISEE, stage, ens));

        observationRepository.saveAll(List.of(
                new Observation("Stage mené avec rigueur jusqu'à la livraison finale.", TypeObservation.VALIDATION, stage, ens),
                new Observation("Excellente qualité de présentation et métriques convaincantes.", TypeObservation.FELICITATION, stage, ens)
        ));

        livrableRepository.saveAll(List.of(
                new Livrable("Rapport Final PFE (PDF)", TypeLivrable.RAPPORT,
                        "https://docs.example.com/stages/sami-rapport-final.pdf",
                        "Version finale validée pour soutenance.", stage),
                new Livrable("Support de soutenance", TypeLivrable.PRESENTATION,
                        "https://docs.example.com/stages/sami-slides.pdf",
                        "Slides de soutenance finale.", stage)
        ));
    }

    private void seedStage4EnCoursAvance(Etudiant etu, Enseignant ens, Entreprise ent) {
        Stage stage = stageRepository.save(new Stage(
                "Portail client Angular & Microservice de facturation",
                "Refonte front-end Angular 19 avec gestion de rôles et intégration d'une API REST Spring Boot.",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 5, 15),
                StatutStage.EN_COURS,
                etu, ens, ent));

        EtapeProgression e1 = validatedStep("Spécifications UI/UX & Maquettes", 1, LocalDate.of(2026, 2, 20), stage);
        EtapeProgression e2 = validatedStep("API Facturation & Sécurité JWT", 2, LocalDate.of(2026, 3, 20), stage);
        EtapeProgression e3 = new EtapeProgression(
                "Intégration Frontend Angular", "Écrans factures, filtres et export PDF.",
                3, 80, StatutEtape.SOUMISE, LocalDate.of(2026, 4, 20), stage);
        EtapeProgression e4 = new EtapeProgression(
                "Tests E2E & Mise en production", "Tests de non-régression et livraison Nginx.",
                4, 20, StatutEtape.EN_COURS, LocalDate.of(2026, 5, 10), stage);

        saveStepsAndSyncProgression(stage, List.of(e1, e2, e3, e4));

        reunionSuiviRepository.save(new ReunionSuivi(
                LocalDateTime.of(2026, 4, 22, 15, 0), "https://meet.google.com/iit-suivi-04",
                "Démonstration des écrans Angular et validation étape 3", null,
                StatutReunion.PLANIFIEE, stage, ens));

        observationRepository.save(new Observation(
                "Ajouter la gestion des états de chargement et d'erreur HTTP dans l'intercepteur Angular.",
                TypeObservation.RECOMMANDATION, stage, ens));

        livrableRepository.save(new Livrable(
                "Prototype Angular + Swagger", TypeLivrable.CODE_SOURCE,
                "https://github.com/example/portail-facturation",
                "Version démonstration Sprint 2.", stage));
    }

    private void seedStage5EnAttenteSansEncadrant(Etudiant etu, Entreprise ent) {
        Stage stage = stageRepository.save(new Stage(
                "Application mobile & API de gestion de flotte",
                "Sujet validé par l'entreprise, en attente d'affectation d'un enseignant encadrant académique.",
                LocalDate.of(2026, 3, 15),
                LocalDate.of(2026, 7, 15),
                StatutStage.EN_ATTENTE,
                etu, null, ent));

        EtapeProgression e1 = new EtapeProgression(
                "Cadrage & Cahier des charges", "Définition du périmètre initial.",
                1, 0, StatutEtape.A_FAIRE, LocalDate.of(2026, 4, 15), stage);
        EtapeProgression e2 = new EtapeProgression(
                "Conception & Architecture", "Modélisation UML et contrat d'API.",
                2, 0, StatutEtape.A_FAIRE, LocalDate.of(2026, 5, 15), stage);

        saveStepsAndSyncProgression(stage, List.of(e1, e2));
    }

    private EtapeProgression validatedStep(String titre, int ordre, LocalDate date, Stage stage) {
        EtapeProgression step = new EtapeProgression(
                titre, "Étape complétée et validée.", ordre, 100, StatutEtape.VALIDEE, date, stage);
        step.setDateValidation(date);
        step.setCommentaireValidation("Validé.");
        return step;
    }

    private void saveStepsAndSyncProgression(Stage stage, List<EtapeProgression> steps) {
        etapeProgressionRepository.saveAll(steps);
        int avg = (int) Math.round(steps.stream()
                .mapToInt(EtapeProgression::getPourcentageAvancement)
                .average()
                .orElse(0.0));
        stage.setProgressionGlobale(avg);
        stageRepository.save(stage);
    }

    private void seedUserIfAbsent(
            String email,
            String rawPassword,
            Role role,
            Etudiant etudiant,
            Enseignant enseignant) {
        if (utilisateurRepository.existsByEmail(email)) {
            return;
        }
        Utilisateur user = new Utilisateur(email, passwordEncoder.encode(rawPassword), role, true);
        user.setEtudiant(etudiant);
        user.setEnseignant(enseignant);
        utilisateurRepository.save(user);
    }
}
