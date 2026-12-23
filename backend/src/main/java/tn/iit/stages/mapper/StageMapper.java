package tn.iit.stages.mapper;

import org.springframework.stereotype.Component;
import tn.iit.stages.dto.StageRequestDTO;
import tn.iit.stages.dto.StageResponseDTO;
import tn.iit.stages.dto.StatistiquesDTO;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.service.model.StatistiquesGlobales;

@Component
public class StageMapper {

    public StageResponseDTO toDto(Stage stage) {
        if (stage == null) {
            return null;
        }
        Etudiant etudiant = stage.getEtudiant();
        Enseignant enseignant = stage.getEnseignant();
        Entreprise entreprise = stage.getEntreprise();

        return new StageResponseDTO(
                stage.getId(),
                stage.getTitre(),
                stage.getDescription(),
                stage.getDateDebut(),
                stage.getDateFin(),
                stage.getStatut(),
                stage.getProgressionGlobale(),
                etudiant != null ? etudiant.getId() : null,
                etudiant != null ? etudiant.getPrenom() + " " + etudiant.getNom() : null,
                enseignant != null ? enseignant.getId() : null,
                enseignant != null ? enseignant.getPrenom() + " " + enseignant.getNom() : null,
                entreprise != null ? entreprise.getId() : null,
                entreprise != null ? entreprise.getNom() : null);
    }

    public Stage toEntity(StageRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Stage stage = new Stage();
        stage.setTitre(dto.titre());
        stage.setDescription(dto.description());
        stage.setDateDebut(dto.dateDebut());
        stage.setDateFin(dto.dateFin());
        if (dto.statut() != null) {
            stage.setStatut(dto.statut());
        }
        return stage;
    }

    public StatistiquesDTO toStatistiquesDto(StatistiquesGlobales stats) {
        if (stats == null) {
            return null;
        }
        return new StatistiquesDTO(
                stats.totalEtudiants(),
                stats.totalEnseignants(),
                stats.totalEntreprises(),
                stats.totalStages(),
                stats.stagesSansEncadrant(),
                stats.stagesParStatut(),
                stats.stagesParEntreprise(),
                stats.stagesParEnseignant(),
                stats.progressionMoyenneGlobale());
    }
}
