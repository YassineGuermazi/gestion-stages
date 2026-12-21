package tn.iit.stages.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 * Idempotent seed data loader for domain entities (Issue #3) and BCrypt demo accounts (Issue #40).
 * Controlled via {@code app.seed.enabled} (true by default in dev/docker, false in tests).
 * Will be enriched with a fuller multi-actor dataset in Issue #22.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    public static final String DEMO_ADMIN_EMAIL = "admin@iit.ens.tn";
    public static final String DEMO_ADMIN_PASSWORD = "Admin@2026";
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
            PasswordEncoder passwordEncoder) {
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
    }

    @Override
    @Transactional
    public void run(String... args) {
        Etudiant etudiant;
        Enseignant enseignant;

        if (etudiantRepository.count() == 0 && stageRepository.count() == 0) {
            etudiant = etudiantRepository.save(new Etudiant(
                    "IIT-2026-001",
                    "Ben Ali",
                    "Amine",
                    DEMO_ETUDIANT_EMAIL,
                    "Génie Informatique",
                    "3ème année"
            ));

            enseignant = enseignantRepository.save(new Enseignant(
                    "Zayani",
                    "Mohamed",
                    DEMO_ENSEIGNANT_EMAIL,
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

            log.info("DataInitializer: minimal domain dataset inserted successfully.");
        } else {
            etudiant = etudiantRepository.findByEmail(DEMO_ETUDIANT_EMAIL).orElse(null);
            enseignant = enseignantRepository.findByEmail(DEMO_ENSEIGNANT_EMAIL).orElse(null);
        }

        seedUserIfAbsent(DEMO_ADMIN_EMAIL, DEMO_ADMIN_PASSWORD, Role.ADMIN, null, null);
        seedUserIfAbsent(DEMO_ENSEIGNANT_EMAIL, DEMO_ENSEIGNANT_PASSWORD, Role.ENSEIGNANT, null, enseignant);
        seedUserIfAbsent(DEMO_ETUDIANT_EMAIL, DEMO_ETUDIANT_PASSWORD, Role.ETUDIANT, etudiant, null);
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
        log.info("DataInitializer: seeded demo user {} with role {}", email, role);
    }
}
