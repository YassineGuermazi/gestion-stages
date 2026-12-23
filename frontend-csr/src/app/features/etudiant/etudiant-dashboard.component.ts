import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

interface StageSummary {
  id: number;
  titre: string;
  description: string;
  dateDebut: string;
  dateFin: string;
  statut: string;
  progressionGlobale: number;
  entrepriseNom: string;
  enseignantNomComplet: string | null;
}

interface Livrable {
  id: number;
  titre: string;
  type: string;
  urlOuReference: string;
  description: string;
  dateDepot: string;
}

interface Observation {
  id: number;
  contenu: string;
  type: string;
  dateCreation: string;
}

@Component({
  selector: 'app-etudiant-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card" style="margin-bottom: 1rem;">
      <h2>Espace Étudiant — Mon Stage</h2>
      @if (message) { <p style="color: #059669;">{{ message }}</p> }
      @if (error) { <p style="color: #dc2626;">{{ error }}</p> }
      @if (stage) {
        <p><strong>{{ stage.titre }}</strong> ({{ stage.entrepriseNom }})</p>
        <p>Encadrant : {{ stage.enseignantNomComplet ?? 'Non affecté' }} | Période : {{ stage.dateDebut }} → {{ stage.dateFin }}</p>
        <p>Statut : <strong>{{ stage.statut }}</strong> — Progression globale : <strong>{{ stage.progressionGlobale }}%</strong></p>
      } @else {
        <p>Aucun stage actif trouvé.</p>
      }
    </div>

    @if (stage) {
      <div class="card" style="margin-bottom: 1rem;">
        <h3>Mes Livrables ({{ livrables.length }})</h3>
        <form (ngSubmit)="deposerLivrable()" style="display: flex; flex-wrap: wrap; gap: 0.5rem; margin-bottom: 0.5rem;">
          <input [(ngModel)]="newLivrable.titre" name="titre" placeholder="Titre du livrable" required>
          <select [(ngModel)]="newLivrable.type" name="type">
            <option value="RAPPORT">Rapport</option>
            <option value="CODE_SOURCE">Code source</option>
            <option value="PRESENTATION">Présentation</option>
          </select>
          <input [(ngModel)]="newLivrable.urlOuReference" name="urlOuReference" placeholder="URL / référence" required>
          <button type="submit">Déposer</button>
        </form>
        <ul>
          @for (l of livrables; track l.id) {
            <li><strong>[{{ l.type }}]</strong> {{ l.titre }} — <a [href]="l.urlOuReference" target="_blank">{{ l.urlOuReference }}</a></li>
          }
        </ul>
      </div>

      <div class="card">
        <h3>Observations de mon encadrant ({{ observations.length }})</h3>
        <ul>
          @for (o of observations; track o.id) {
            <li><strong>[{{ o.type }}]</strong> {{ o.contenu }} <small>({{ o.dateCreation }})</small></li>
          }
        </ul>
      </div>
    }
  `
})
export class EtudiantDashboardComponent implements OnInit {
  stage: StageSummary | null = null;
  livrables: Livrable[] = [];
  observations: Observation[] = [];
  message: string | null = null;
  error: string | null = null;

  newLivrable = { titre: '', type: 'RAPPORT', urlOuReference: '', description: '' };

  constructor(private readonly api: ApiService, private readonly auth: AuthService) {}

  ngOnInit(): void {
    const etudiantId = this.auth.getUser()?.etudiantId;
    if (etudiantId) {
      this.api.get<StageSummary>(`/etudiants/${etudiantId}/stage`).subscribe({
        next: (s) => {
          this.stage = s;
          this.api.get<Livrable[]>(`/stages/${s.id}/livrables`).subscribe({ next: (d) => (this.livrables = d) });
          this.api.get<Observation[]>(`/stages/${s.id}/observations`).subscribe({ next: (d) => (this.observations = d) });
        },
        error: () => (this.error = 'Impossible de charger votre stage')
      });
    }
  }

  deposerLivrable(): void {
    if (!this.stage) return;
    this.api.post<Livrable>(`/stages/${this.stage.id}/livrables`, this.newLivrable).subscribe({
      next: (l) => {
        this.livrables = [...this.livrables, l];
        this.newLivrable = { titre: '', type: 'RAPPORT', urlOuReference: '', description: '' };
        this.message = 'Livrable déposé.';
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur dépôt livrable')
    });
  }
}
