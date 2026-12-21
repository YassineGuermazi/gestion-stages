package tn.iit.stages.service.impl;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.enums.StatutStage;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.service.StatistiquesService;
import tn.iit.stages.service.model.StatistiquesGlobales;

@Service
@Transactional(readOnly = true)
public class StatistiquesServiceImpl implements StatistiquesService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public StatistiquesServiceImpl(
            EtudiantRepository etudiantRepository,
            EnseignantRepository enseignantRepository,
            EntrepriseRepository entrepriseRepository,
            StageRepository stageRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public StatistiquesGlobales getStatistiquesGlobales() {
        long totalEtudiants = etudiantRepository.count();
        long totalEnseignants = enseignantRepository.count();
        long totalEntreprises = entrepriseRepository.count();
        long totalStages = stageRepository.count();
        long stagesSansEncadrant = stageRepository.countByEnseignantIsNull();

        Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage statut : StatutStage.values()) {
            parStatut.put(statut, 0L);
        }
        for (Object[] row : stageRepository.countStagesGroupByStatut()) {
            StatutStage statut = (StatutStage) row[0];
            long count = ((Number) row[1]).longValue();
            if (statut != null) {
                parStatut.put(statut, count);
            }
        }

        Map<String, Long> parEntreprise = new LinkedHashMap<>();
        for (Object[] row : stageRepository.countStagesGroupByEntreprise()) {
            parEntreprise.put((String) row[0], ((Number) row[1]).longValue());
        }

        Map<String, Long> parEnseignant = new LinkedHashMap<>();
        for (Object[] row : stageRepository.countStagesGroupByEnseignant()) {
            parEnseignant.put((String) row[0], ((Number) row[1]).longValue());
        }

        Double rawAvg = stageRepository.findAverageProgressionGlobale();
        double moyenne = rawAvg == null ? 0.0 : Math.round(rawAvg * 100.0) / 100.0;

        return new StatistiquesGlobales(
                totalEtudiants,
                totalEnseignants,
                totalEntreprises,
                totalStages,
                stagesSansEncadrant,
                Collections.unmodifiableMap(parStatut),
                Collections.unmodifiableMap(parEntreprise),
                Collections.unmodifiableMap(parEnseignant),
                moyenne
        );
    }
}
