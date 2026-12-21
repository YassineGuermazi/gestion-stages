package tn.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.Objects;
import tn.iit.stages.entity.enums.StatutEtape;

@Entity
@Table(name = "etapes_progression")
public class EtapeProgression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre de l'étape est obligatoire")
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "L'ordre de l'étape est obligatoire")
    @Min(1)
    @Column(nullable = false)
    private Integer ordre;

    @NotNull
    @Min(0)
    @Max(100)
    @Column(name = "pourcentage_avancement", nullable = false)
    private Integer pourcentageAvancement = 0;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutEtape statut = StatutEtape.A_FAIRE;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "date_validation")
    private LocalDate dateValidation;

    @Column(name = "commentaire_validation", columnDefinition = "TEXT")
    private String commentaireValidation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    public EtapeProgression() {
    }

    public EtapeProgression(
            String titre,
            String description,
            Integer ordre,
            Integer pourcentageAvancement,
            StatutEtape statut,
            LocalDate dateEcheance,
            Stage stage) {
        this.titre = titre;
        this.description = description;
        this.ordre = ordre;
        this.pourcentageAvancement = pourcentageAvancement != null ? pourcentageAvancement : 0;
        this.statut = statut != null ? statut : StatutEtape.A_FAIRE;
        this.dateEcheance = dateEcheance;
        this.stage = stage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getOrdre() {
        return ordre;
    }

    public void setOrdre(Integer ordre) {
        this.ordre = ordre;
    }

    public Integer getPourcentageAvancement() {
        return pourcentageAvancement;
    }

    public void setPourcentageAvancement(Integer pourcentageAvancement) {
        this.pourcentageAvancement = pourcentageAvancement;
    }

    public StatutEtape getStatut() {
        return statut;
    }

    public void setStatut(StatutEtape statut) {
        this.statut = statut;
    }

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(LocalDate dateEcheance) {
        this.dateEcheance = dateEcheance;
    }

    public LocalDate getDateValidation() {
        return dateValidation;
    }

    public void setDateValidation(LocalDate dateValidation) {
        this.dateValidation = dateValidation;
    }

    public String getCommentaireValidation() {
        return commentaireValidation;
    }

    public void setCommentaireValidation(String commentaireValidation) {
        this.commentaireValidation = commentaireValidation;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EtapeProgression that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "EtapeProgression{id=" + id + ", titre='" + titre + "', ordre=" + ordre + ", statut=" + statut + "}";
    }
}
