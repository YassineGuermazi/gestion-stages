import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';

interface Etudiant {
  id?: number;
  matricule: string;
  nom: string;
  prenom: string;
  email: string;
  filiere: string;
  niveau: string;
}

interface Enseignant {
  id?: number;
  nom: string;
  prenom: string;
  email: string;
  departement: string;
  specialite: string;
}

interface Entreprise {
  id?: number;
  nom: string;
  secteur: string;
  adresse: string;
  emailContact: string;
  telephone?: string;
  tuteurEntreprise?: string;
}

interface Stage {
  id: number;
  titre: string;
  statut: string;
  progressionGlobale: number;
  etudiantNomComplet: string;
  enseignantId: number | null;
  enseignantNomComplet: string | null;
  entrepriseNom: string;
}

interface Statistiques {
  totalEtudiants: number;
  totalEnseignants: number;
  totalEntreprises: number;
  totalStages: number;
  stagesSansEncadrant: number;
  progressionMoyenneGlobale: number;
}

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card" style="margin-bottom: 1rem;">
      <h2>Espace Administrateur — Tableau de bord</h2>
      @if (stats) {
        <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 0.75rem;">
          <div class="card"><strong>{{ stats.totalEtudiants }}</strong><br>Étudiants</div>
          <div class="card"><strong>{{ stats.totalEnseignants }}</strong><br>Enseignants</div>
          <div class="card"><strong>{{ stats.totalEntreprises }}</strong><br>Entreprises</div>
          <div class="card"><strong>{{ stats.totalStages }}</strong><br>Stages</div>
          <div class="card"><strong>{{ stats.stagesSansEncadrant }}</strong><br>Sans encadrant</div>
          <div class="card"><strong>{{ stats.progressionMoyenneGlobale | number:'1.0-1' }}%</strong><br>Progression moy.</div>
        </div>
      }
      @if (message) { <p style="color: #059669;">{{ message }}</p> }
      @if (error) { <p style="color: #dc2626;">{{ error }}</p> }
    </div>

    <div class="card" style="margin-bottom: 1rem;">
      <h3>Étudiants ({{ etudiants.length }})</h3>
      <form (ngSubmit)="createEtudiant()" style="display: flex; flex-wrap: wrap; gap: 0.5rem; margin-bottom: 0.75rem;">
        <input [(ngModel)]="newEtudiant.matricule" name="matricule" placeholder="Matricule" required>
        <input [(ngModel)]="newEtudiant.nom" name="nom" placeholder="Nom" required>
        <input [(ngModel)]="newEtudiant.prenom" name="prenom" placeholder="Prénom" required>
        <input [(ngModel)]="newEtudiant.email" name="email" placeholder="Email" type="email" required>
        <input [(ngModel)]="newEtudiant.filiere" name="filiere" placeholder="Filière" required>
        <input [(ngModel)]="newEtudiant.niveau" name="niveau" placeholder="Niveau" required>
        <button type="submit">Ajouter</button>
      </form>
      <table border="1" cellpadding="6" style="width: 100%; border-collapse: collapse;">
        <thead><tr><th>Matricule</th><th>Nom</th><th>Email</th><th>Filière</th><th>Actions</th></tr></thead>
        <tbody>
          @for (e of etudiants; track e.id) {
            <tr>
              <td>{{ e.matricule }}</td>
              <td>{{ e.prenom }} {{ e.nom }}</td>
              <td>{{ e.email }}</td>
              <td>{{ e.filiere }} ({{ e.niveau }})</td>
              <td><button (click)="deleteEtudiant(e.id!)">Supprimer</button></td>
            </tr>
          }
        </tbody>
      </table>
    </div>

    <div class="card" style="margin-bottom: 1rem;">
      <h3>Enseignants ({{ enseignants.length }})</h3>
      <form (ngSubmit)="createEnseignant()" style="display: flex; flex-wrap: wrap; gap: 0.5rem; margin-bottom: 0.75rem;">
        <input [(ngModel)]="newEnseignant.nom" name="ensNom" placeholder="Nom" required>
        <input [(ngModel)]="newEnseignant.prenom" name="ensPrenom" placeholder="Prénom" required>
        <input [(ngModel)]="newEnseignant.email" name="ensEmail" placeholder="Email" type="email" required>
        <input [(ngModel)]="newEnseignant.departement" name="departement" placeholder="Département" required>
        <input [(ngModel)]="newEnseignant.specialite" name="specialite" placeholder="Spécialité" required>
        <button type="submit">Ajouter</button>
      </form>
      <ul>
        @for (ens of enseignants; track ens.id) {
          <li>{{ ens.prenom }} {{ ens.nom }} — {{ ens.departement }} ({{ ens.email }})
            <button (click)="deleteEnseignant(ens.id!)">Supprimer</button>
          </li>
        }
      </ul>
    </div>

    <div class="card" style="margin-bottom: 1rem;">
      <h3>Entreprises ({{ entreprises.length }})</h3>
      <form (ngSubmit)="createEntreprise()" style="display: flex; flex-wrap: wrap; gap: 0.5rem; margin-bottom: 0.75rem;">
        <input [(ngModel)]="newEntreprise.nom" name="entNom" placeholder="Nom" required>
        <input [(ngModel)]="newEntreprise.secteur" name="secteur" placeholder="Secteur" required>
        <input [(ngModel)]="newEntreprise.adresse" name="adresse" placeholder="Adresse" required>
        <input [(ngModel)]="newEntreprise.emailContact" name="emailContact" placeholder="Email" type="email" required>
        <button type="submit">Ajouter</button>
      </form>
      <ul>
        @for (ent of entreprises; track ent.id) {
          <li>{{ ent.nom }} — {{ ent.secteur }} ({{ ent.emailContact }})
            <button (click)="deleteEntreprise(ent.id!)">Supprimer</button>
          </li>
        }
      </ul>
    </div>

    <div class="card">
      <h3>Stages &amp; Affectations ({{ stages.length }})</h3>
      <table border="1" cellpadding="6" style="width: 100%; border-collapse: collapse;">
        <thead><tr><th>Titre</th><th>Étudiant</th><th>Entreprise</th><th>Encadrant</th><th>Statut</th><th>Affecter</th></tr></thead>
        <tbody>
          @for (s of stages; track s.id) {
            <tr>
              <td>{{ s.titre }}</td>
              <td>{{ s.etudiantNomComplet }}</td>
              <td>{{ s.entrepriseNom }}</td>
              <td>{{ s.enseignantNomComplet ?? 'Non affecté' }}</td>
              <td>{{ s.statut }} ({{ s.progressionGlobale }}%)</td>
              <td>
                <select (change)="affecter(s.id, $any($event.target).value)">
                  <option value="">-- Choisir --</option>
                  @for (ens of enseignants; track ens.id) {
                    <option [value]="ens.id">{{ ens.prenom }} {{ ens.nom }}</option>
                  }
                </select>
              </td>
            </tr>
          }
        </tbody>
      </table>
    </div>
  `
})
export class AdminDashboardComponent implements OnInit {
  stats: Statistiques | null = null;
  etudiants: Etudiant[] = [];
  enseignants: Enseignant[] = [];
  entreprises: Entreprise[] = [];
  stages: Stage[] = [];
  message: string | null = null;
  error: string | null = null;

  newEtudiant: Etudiant = { matricule: '', nom: '', prenom: '', email: '', filiere: '', niveau: '' };
  newEnseignant: Enseignant = { nom: '', prenom: '', email: '', departement: '', specialite: '' };
  newEntreprise: Entreprise = { nom: '', secteur: '', adresse: '', emailContact: '' };

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.api.get<Statistiques>('/statistiques').subscribe({ next: (d) => (this.stats = d) });
    this.api.get<Etudiant[]>('/etudiants').subscribe({ next: (d) => (this.etudiants = d) });
    this.api.get<Enseignant[]>('/enseignants').subscribe({ next: (d) => (this.enseignants = d) });
    this.api.get<Entreprise[]>('/entreprises').subscribe({ next: (d) => (this.entreprises = d) });
    this.api.get<Stage[]>('/stages').subscribe({ next: (d) => (this.stages = d) });
  }

  createEtudiant(): void {
    this.api.post<Etudiant>('/etudiants', this.newEtudiant).subscribe({
      next: () => {
        this.message = 'Étudiant créé.';
        this.newEtudiant = { matricule: '', nom: '', prenom: '', email: '', filiere: '', niveau: '' };
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur création étudiant')
    });
  }

  deleteEtudiant(id: number): void {
    this.api.delete<void>(`/etudiants/${id}`).subscribe({ next: () => this.loadAll() });
  }

  createEnseignant(): void {
    this.api.post<Enseignant>('/enseignants', this.newEnseignant).subscribe({
      next: () => {
        this.message = 'Enseignant créé.';
        this.newEnseignant = { nom: '', prenom: '', email: '', departement: '', specialite: '' };
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur création enseignant')
    });
  }

  deleteEnseignant(id: number): void {
    this.api.delete<void>(`/enseignants/${id}`).subscribe({ next: () => this.loadAll() });
  }

  createEntreprise(): void {
    this.api.post<Entreprise>('/entreprises', this.newEntreprise).subscribe({
      next: () => {
        this.message = 'Entreprise créée.';
        this.newEntreprise = { nom: '', secteur: '', adresse: '', emailContact: '' };
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur création entreprise')
    });
  }

  deleteEntreprise(id: number): void {
    this.api.delete<void>(`/entreprises/${id}`).subscribe({ next: () => this.loadAll() });
  }

  affecter(stageId: number, enseignantIdStr: string): void {
    const enseignantId = Number(enseignantIdStr);
    if (!enseignantId) {
      return;
    }
    this.api.patch<Stage>(`/stages/${stageId}/affecter`, { enseignantId }).subscribe({
      next: () => {
        this.message = 'Enseignant affecté.';
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur affectation')
    });
  }
}
