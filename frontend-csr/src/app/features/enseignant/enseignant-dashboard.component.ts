import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

interface StageSummary {
  id: number;
  titre: string;
  etudiantNomComplet: string;
  entrepriseNom: string;
  statut: string;
  progressionGlobale: number;
}

interface Reunion {
  id: number;
  dateHeure: string;
  lieuOuLien: string;
  ordreDuJour: string;
  statut: string;
}

interface Observation {
  id: number;
  contenu: string;
  type: string;
  dateCreation: string;
}

@Component({
  selector: 'app-enseignant-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card" style="margin-bottom: 1rem;">
      <h2>Espace Enseignant — Mes étudiants encadrés</h2>
      @if (message) { <p style="color: #059669;">{{ message }}</p> }
      @if (error) { <p style="color: #dc2626;">{{ error }}</p> }
      <table border="1" cellpadding="6" style="width: 100%; border-collapse: collapse;">
        <thead><tr><th>Stage</th><th>Étudiant</th><th>Entreprise</th><th>Progression</th><th>Action</th></tr></thead>
        <tbody>
          @for (s of stages; track s.id) {
            <tr>
              <td>{{ s.titre }}</td>
              <td>{{ s.etudiantNomComplet }}</td>
              <td>{{ s.entrepriseNom }}</td>
              <td>{{ s.progressionGlobale }}% ({{ s.statut }})</td>
              <td><button (click)="selectStage(s)">Suivre</button></td>
            </tr>
          }
        </tbody>
      </table>
    </div>

    @if (selectedStage) {
      <div class="card" style="margin-bottom: 1rem;">
        <h3>Suivi : {{ selectedStage.titre }} ({{ selectedStage.etudiantNomComplet }})</h3>
        <h4>Réunions de suivi ({{ reunions.length }})</h4>
        <form (ngSubmit)="planifierReunion()" style="display: flex; flex-wrap: wrap; gap: 0.5rem; margin-bottom: 0.5rem;">
          <input type="datetime-local" [(ngModel)]="newReunion.dateHeure" name="dateHeure" required>
          <input [(ngModel)]="newReunion.lieuOuLien" name="lieuOuLien" placeholder="Lieu ou lien visio" required>
          <input [(ngModel)]="newReunion.ordreDuJour" name="ordreDuJour" placeholder="Ordre du jour" required>
          <button type="submit">Planifier</button>
        </form>
        <ul>
          @for (r of reunions; track r.id) {
            <li>{{ r.dateHeure }} — {{ r.lieuOuLien }} : {{ r.ordreDuJour }} ({{ r.statut }})</li>
          }
        </ul>
      </div>

      <div class="card">
        <h4>Observations &amp; Recommandations ({{ observations.length }})</h4>
        <form (ngSubmit)="ajouterObservation()" style="display: flex; flex-wrap: wrap; gap: 0.5rem; margin-bottom: 0.5rem;">
          <input [(ngModel)]="newObservation.contenu" name="contenu" placeholder="Observation / recommandation" required style="flex: 1;">
          <select [(ngModel)]="newObservation.type" name="type">
            <option value="OBSERVATION">Observation</option>
            <option value="RECOMMANDATION">Recommandation</option>
          </select>
          <button type="submit">Ajouter</button>
        </form>
        <ul>
          @for (o of observations; track o.id) {
            <li><strong>[{{ o.type }}]</strong> {{ o.contenu }} <small>({{ o.dateCreation }})</small></li>
          }
        </ul>
      </div>
    }
  `
})
export class EnseignantDashboardComponent implements OnInit {
  stages: StageSummary[] = [];
  selectedStage: StageSummary | null = null;
  reunions: Reunion[] = [];
  observations: Observation[] = [];
  message: string | null = null;
  error: string | null = null;

  newReunion = { dateHeure: '', lieuOuLien: '', ordreDuJour: '' };
  newObservation = { contenu: '', type: 'OBSERVATION' };

  constructor(private readonly api: ApiService, private readonly auth: AuthService) {}

  ngOnInit(): void {
    const enseignantId = this.auth.getUser()?.enseignantId;
    if (enseignantId) {
      this.api.get<StageSummary[]>(`/enseignants/${enseignantId}/stages`).subscribe({
        next: (data) => (this.stages = data),
        error: () => (this.error = 'Impossible de charger les stages encadrés')
      });
    }
  }

  selectStage(stage: StageSummary): void {
    this.selectedStage = stage;
    this.api.get<Reunion[]>(`/stages/${stage.id}/reunions`).subscribe({ next: (d) => (this.reunions = d) });
    this.api.get<Observation[]>(`/stages/${stage.id}/observations`).subscribe({ next: (d) => (this.observations = d) });
  }

  planifierReunion(): void {
    const enseignantId = this.auth.getUser()?.enseignantId;
    if (!this.selectedStage || !enseignantId) return;
    this.api.post<Reunion>(`/stages/${this.selectedStage.id}/reunions`, {
      ...this.newReunion,
      enseignantId
    }).subscribe({
      next: (r) => {
        this.reunions = [...this.reunions, r];
        this.newReunion = { dateHeure: '', lieuOuLien: '', ordreDuJour: '' };
        this.message = 'Réunion planifiée.';
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur planification')
    });
  }

  ajouterObservation(): void {
    const enseignantId = this.auth.getUser()?.enseignantId;
    if (!this.selectedStage || !enseignantId) return;
    this.api.post<Observation>(`/stages/${this.selectedStage.id}/observations`, {
      ...this.newObservation,
      enseignantId
    }).subscribe({
      next: (o) => {
        this.observations = [...this.observations, o];
        this.newObservation = { contenu: '', type: 'OBSERVATION' };
        this.message = 'Observation ajoutée.';
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur ajout observation')
    });
  }
}
