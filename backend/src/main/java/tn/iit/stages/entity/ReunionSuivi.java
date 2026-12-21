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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Objects;
import tn.iit.stages.entity.enums.StatutReunion;

@Entity
@Table(name = "reunions_suivi")
public class ReunionSuivi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La date et l'heure de la réunion sont obligatoires")
    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @NotBlank(message = "Le lieu ou le lien de visioconférence est obligatoire")
    @Size(max = 255)
    @Column(name = "lieu_ou_lien", nullable = false, length = 255)
    private String lieuOuLien;

    @NotBlank(message = "L'ordre du jour est obligatoire")
    @Column(name = "ordre_du_jour", nullable = false, columnDefinition = "TEXT")
    private String ordreDuJour;

    @Column(name = "compte_rendu", columnDefinition = "TEXT")
    private String compteRendu;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutReunion statut = StatutReunion.PLANIFIEE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Enseignant enseignant;

    public ReunionSuivi() {
    }

    public ReunionSuivi(
            LocalDateTime dateHeure,
            String lieuOuLien,
            String ordreDuJour,
            String compteRendu,
            StatutReunion statut,
            Stage stage,
            Enseignant enseignant) {
        this.dateHeure = dateHeure;
        this.lieuOuLien = lieuOuLien;
        this.ordreDuJour = ordreDuJour;
        this.compteRendu = compteRendu;
        this.statut = statut != null ? statut : StatutReunion.PLANIFIEE;
        this.stage = stage;
        this.enseignant = enseignant;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getLieuOuLien() {
        return lieuOuLien;
    }

    public void setLieuOuLien(String lieuOuLien) {
        this.lieuOuLien = lieuOuLien;
    }

    public String getOrdreDuJour() {
        return ordreDuJour;
    }

    public void setOrdreDuJour(String ordreDuJour) {
        this.ordreDuJour = ordreDuJour;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public void setCompteRendu(String compteRendu) {
        this.compteRendu = compteRendu;
    }

    public StatutReunion getStatut() {
        return statut;
    }

    public void setStatut(StatutReunion statut) {
        this.statut = statut;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReunionSuivi that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ReunionSuivi{id=" + id + ", dateHeure=" + dateHeure + ", statut=" + statut + "}";
    }
}
