package tn.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "entreprises")
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String nom;

    @NotBlank(message = "Le secteur d'activité est obligatoire")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String secteur;

    @NotBlank(message = "L'adresse est obligatoire")
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String adresse;

    @NotBlank(message = "L'email de contact est obligatoire")
    @Email(message = "Format d'email invalide")
    @Size(max = 150)
    @Column(name = "email_contact", nullable = false, length = 150)
    private String emailContact;

    @Size(max = 30)
    @Column(length = 30)
    private String telephone;

    @Size(max = 150)
    @Column(name = "tuteur_entreprise", length = 150)
    private String tuteurEntreprise;

    @OneToMany(mappedBy = "entreprise", fetch = FetchType.LAZY)
    private List<Stage> stages = new ArrayList<>();

    public Entreprise() {
    }

    public Entreprise(
            String nom,
            String secteur,
            String adresse,
            String emailContact,
            String telephone,
            String tuteurEntreprise) {
        this.nom = nom;
        this.secteur = secteur;
        this.adresse = adresse;
        this.emailContact = emailContact;
        this.telephone = telephone;
        this.tuteurEntreprise = tuteurEntreprise;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSecteur() {
        return secteur;
    }

    public void setSecteur(String secteur) {
        this.secteur = secteur;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getEmailContact() {
        return emailContact;
    }

    public void setEmailContact(String emailContact) {
        this.emailContact = emailContact;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getTuteurEntreprise() {
        return tuteurEntreprise;
    }

    public void setTuteurEntreprise(String tuteurEntreprise) {
        this.tuteurEntreprise = tuteurEntreprise;
    }

    public List<Stage> getStages() {
        return stages;
    }

    public void setStages(List<Stage> stages) {
        this.stages = stages;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Entreprise that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Entreprise{id=" + id + ", nom='" + nom + "', secteur='" + secteur + "'}";
    }
}
