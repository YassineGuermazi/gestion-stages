import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

interface StageSummary {
  id: number;
  titre: string;
  description?: string;
  dateDebut?: string;
  dateFin?: string;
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
  compteRendu?: string;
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
    @if (message) {
      <div class="alert alert-success alert-dismissible fade show py-2 small rounded-3 mb-3" role="alert">
        <i class="bi bi-check-circle-fill me-2"></i>{{ message }}
        <button type="button" class="btn-close py-2" (click)="message = null"></button>
      </div>
    }
    @if (error) {
      <div class="alert alert-danger alert-dismissible fade show py-2 small rounded-3 mb-3" role="alert">
        <i class="bi bi-exclamation-triangle-fill me-2"></i>{{ error }}
        <button type="button" class="btn-close py-2" (click)="error = null"></button>
      </div>
    }

    <!-- LISTE DES ÉTUDIANTS (matches Thymeleaf enseignant/etudiants.html) -->
    @if (!selectedStage) {
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
          <h1 class="h3 fw-bold mb-1">
            <i class="bi bi-journal-check text-info me-2"></i>
            Étudiants encadrés
            <span class="badge bg-info-subtle text-info-emphasis fs-6 align-middle ms-2">{{ stages.length }}</span>
          </h1>
          <p class="text-muted small mb-0">{{ userEmail }}</p>
        </div>
      </div>

      <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
        @if (stages.length === 0) {
          <div class="p-5 text-center text-muted">
            <i class="bi bi-inbox fs-1 d-block mb-2"></i>
            <p class="mb-0">Aucun étudiant affecté à cet enseignant pour le moment.</p>
          </div>
        } @else {
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead class="table-light">
                <tr>
                  <th>Étudiant</th>
                  <th>Stage</th>
                  <th>Entreprise</th>
                  <th>Période</th>
                  <th>Statut</th>
                  <th style="min-width: 150px;">Progression</th>
                  <th class="text-end">Action</th>
                </tr>
              </thead>
              <tbody>
                @for (stage of stages; track stage.id) {
                  <tr>
                    <td class="fw-medium">{{ stage.etudiantNomComplet }}</td>
                    <td class="fw-medium">{{ stage.titre }}</td>
                    <td>{{ stage.entrepriseNom }}</td>
                    <td class="small text-muted text-nowrap">
                      @if (stage.dateDebut && stage.dateFin) {
                        {{ stage.dateDebut }} → {{ stage.dateFin }}
                      } @else {
                        —
                      }
                    </td>
                    <td>
                      <span class="badge" [ngClass]="stageBadgeClass(stage.statut)">{{ stageStatutLabel(stage.statut) }}</span>
                    </td>
                    <td>
                      <div class="d-flex align-items-center gap-2">
                        <div class="progress flex-grow-1" style="height: 8px;">
                          <div class="progress-bar bg-info"
                               role="progressbar"
                               [style.width.%]="stage.progressionGlobale"
                               aria-valuemin="0"
                               aria-valuemax="100"></div>
                        </div>
                        <span class="small text-muted">{{ stage.progressionGlobale }}%</span>
                      </div>
                    </td>
                    <td class="text-end text-nowrap">
                      <button type="button" class="btn btn-sm btn-info text-dark fw-medium" (click)="selectStage(stage)">
                        <i class="bi bi-eye me-1"></i>Voir le suivi
                      </button>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      </div>
    }

    <!-- DÉTAIL DU SUIVI (matches Thymeleaf enseignant/stage-detail.html) -->
    @if (selectedStage) {
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
          <button type="button" class="btn btn-link p-0 text-decoration-none small text-muted d-inline-block mb-1"
                  (click)="selectedStage = null">
            <i class="bi bi-arrow-left me-1"></i>Retour à mes étudiants
          </button>
          <h1 class="h3 fw-bold mb-0">{{ selectedStage.titre }}</h1>
        </div>
        <span class="badge fs-6" [ngClass]="stageBadgeClass(selectedStage.statut)">
          {{ stageStatutLabel(selectedStage.statut) }}
        </span>
      </div>

      <!-- Résumé du stage -->
      <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-body p-4">
          <p class="text-muted mb-4">
            {{ selectedStage.description || 'Aucune description renseignée.' }}
          </p>
          <div class="row g-3">
            <div class="col-12 col-md-4">
              <div class="p-3 bg-light rounded-3 h-100">
                <div class="text-muted small mb-1"><i class="bi bi-person me-1"></i>Étudiant stagiaire</div>
                <div class="fw-bold">{{ selectedStage.etudiantNomComplet }}</div>
              </div>
            </div>
            <div class="col-12 col-md-4">
              <div class="p-3 bg-light rounded-3 h-100">
                <div class="text-muted small mb-1"><i class="bi bi-building me-1"></i>Entreprise d'accueil</div>
                <div class="fw-bold">{{ selectedStage.entrepriseNom }}</div>
              </div>
            </div>
            <div class="col-12 col-md-4">
              <div class="p-3 bg-light rounded-3 h-100">
                <div class="text-muted small mb-1"><i class="bi bi-calendar-range me-1"></i>Période du stage</div>
                <div class="fw-bold">
                  @if (selectedStage.dateDebut && selectedStage.dateFin) {
                    {{ selectedStage.dateDebut }} → {{ selectedStage.dateFin }}
                  } @else {
                    —
                  }
                </div>
                <div class="text-muted small mt-3 mb-1">Progression globale</div>
                <div class="d-flex align-items-center gap-2">
                  <div class="progress flex-grow-1" style="height: 10px;">
                    <div class="progress-bar bg-success"
                         role="progressbar"
                         [style.width.%]="selectedStage.progressionGlobale"
                         aria-valuemin="0"
                         aria-valuemax="100"></div>
                  </div>
                  <span class="fw-bold small">{{ selectedStage.progressionGlobale }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Réunions de suivi -->
      <div class="card border-0 shadow-sm rounded-4 overflow-hidden mb-4">
        <div class="card-header bg-white border-bottom py-3">
          <h2 class="h6 fw-bold mb-0">
            <i class="bi bi-calendar-event me-2 text-info"></i>Réunions de suivi
            <span class="badge bg-info-subtle text-info-emphasis ms-2">{{ reunions.length }}</span>
          </h2>
        </div>
        @if (reunions.length === 0) {
          <div class="p-4 text-center text-muted small">Aucune réunion planifiée pour ce stage.</div>
        } @else {
          <div class="list-group list-group-flush">
            @for (r of reunions; track r.id) {
              <div class="list-group-item p-3">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-1">
                  <div class="fw-semibold">
                    <i class="bi bi-clock me-1 text-muted"></i>
                    <span>{{ r.dateHeure | date:'dd/MM/yyyy HH:mm' }}</span>
                    <span class="text-muted fw-normal ms-2">{{ r.lieuOuLien }}</span>
                  </div>
                  <span class="badge" [ngClass]="reunionBadgeClass(r.statut)">{{ r.statut }}</span>
                </div>
                <div class="small mb-1"><strong>Ordre du jour :</strong> {{ r.ordreDuJour }}</div>
                @if (r.compteRendu) {
                  <div class="small text-muted"><strong>Compte-rendu :</strong> {{ r.compteRendu }}</div>
                }
              </div>
            }
          </div>
        }
        <div class="card-footer bg-light border-top p-3">
          <form (ngSubmit)="planifierReunion()" class="row g-2 align-items-end">
            <div class="col-12 col-md-3">
              <label class="form-label small fw-medium mb-1">Date &amp; heure *</label>
              <input class="form-control form-control-sm" type="datetime-local" [(ngModel)]="newReunion.dateHeure" name="dateHeure" required>
            </div>
            <div class="col-12 col-md-3">
              <label class="form-label small fw-medium mb-1">Lieu / Lien visio *</label>
              <input class="form-control form-control-sm" [(ngModel)]="newReunion.lieuOuLien" name="lieuOuLien" placeholder="Salle B12 ou Meet" required>
            </div>
            <div class="col-12 col-md-4">
              <label class="form-label small fw-medium mb-1">Ordre du jour *</label>
              <input class="form-control form-control-sm" [(ngModel)]="newReunion.ordreDuJour" name="ordreDuJour" placeholder="Point d'avancement..." required>
            </div>
            <div class="col-12 col-md-2 d-grid">
              <button type="submit" class="btn btn-sm btn-primary">
                <i class="bi bi-calendar-plus me-1"></i>Planifier
              </button>
            </div>
          </form>
        </div>
      </div>

      <!-- Observations & recommandations -->
      <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
        <div class="card-header bg-white border-bottom py-3">
          <h2 class="h6 fw-bold mb-0">
            <i class="bi bi-chat-left-text me-2 text-warning"></i>Observations &amp; recommandations
            <span class="badge bg-warning-subtle text-warning-emphasis ms-2">{{ observations.length }}</span>
          </h2>
        </div>
        @if (observations.length === 0) {
          <div class="p-4 text-center text-muted small">Aucune observation enregistrée pour le moment.</div>
        } @else {
          <div class="list-group list-group-flush">
            @for (obs of observations; track obs.id) {
              <div class="list-group-item p-3">
                <div class="d-flex justify-content-between align-items-center mb-1">
                  <span class="badge" [ngClass]="obsBadgeClass(obs.type)">{{ obs.type }}</span>
                  <span class="small text-muted">{{ obs.dateCreation | date:'dd/MM/yyyy HH:mm' }}</span>
                </div>
                <p class="mb-0 small">{{ obs.contenu }}</p>
              </div>
            }
          </div>
        }
        <div class="card-footer bg-light border-top p-3">
          <form (ngSubmit)="ajouterObservation()" class="row g-2 align-items-end">
            <div class="col-12 col-md-3">
              <label class="form-label small fw-medium mb-1">Type</label>
              <select class="form-select form-select-sm" [(ngModel)]="newObservation.type" name="type">
                <option value="OBSERVATION">Observation</option>
                <option value="RECOMMANDATION">Recommandation</option>
                <option value="VALIDATION">Validation</option>
                <option value="ALERTE">Alerte</option>
              </select>
            </div>
            <div class="col-12 col-md-7">
              <label class="form-label small fw-medium mb-1">Contenu *</label>
              <input class="form-control form-control-sm" [(ngModel)]="newObservation.contenu" name="contenu"
                     placeholder="Votre retour pédagogique..." required>
            </div>
            <div class="col-12 col-md-2 d-grid">
              <button type="submit" class="btn btn-sm btn-info text-dark fw-medium">
                <i class="bi bi-plus-lg me-1"></i>Ajouter
              </button>
            </div>
          </form>
        </div>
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

  get userEmail(): string {
    return this.auth.getUser()?.email ?? '';
  }

  ngOnInit(): void {
    const enseignantId = this.auth.getUser()?.enseignantId;
    if (enseignantId) {
      this.api.get<StageSummary[]>(`/enseignants/${enseignantId}/stages`).subscribe({
        next: (data) => (this.stages = data),
        error: () => (this.error = 'Impossible de charger les stages encadrés')
      });
    }
  }

  stageBadgeClass(statut: string): string {
    switch (statut) {
      case 'EN_COURS': return 'bg-primary-subtle text-primary';
      case 'TERMINE': return 'bg-success-subtle text-success';
      case 'EN_ATTENTE': return 'bg-warning-subtle text-warning-emphasis';
      case 'ANNULE': return 'bg-danger-subtle text-danger';
      default: return 'bg-secondary-subtle text-secondary';
    }
  }

  stageStatutLabel(statut: string): string {
    switch (statut) {
      case 'EN_COURS': return 'En cours';
      case 'TERMINE': return 'Terminé';
      case 'EN_ATTENTE': return 'En attente';
      case 'ANNULE': return 'Annulé';
      default: return statut || '—';
    }
  }

  reunionBadgeClass(statut: string): string {
    switch (statut) {
      case 'PLANIFIEE': return 'bg-info-subtle text-info-emphasis';
      case 'REALISEE': return 'bg-success-subtle text-success';
      case 'ANNULEE': return 'bg-danger-subtle text-danger';
      default: return 'bg-secondary-subtle text-secondary';
    }
  }

  obsBadgeClass(type: string): string {
    switch (type) {
      case 'RECOMMANDATION': return 'bg-info-subtle text-info-emphasis';
      case 'VALIDATION': return 'bg-success-subtle text-success';
      case 'ALERTE': return 'bg-danger-subtle text-danger';
      default: return 'bg-warning-subtle text-warning-emphasis';
    }
  }

  selectStage(stage: StageSummary): void {
    this.selectedStage = stage;
    this.message = null;
    this.error = null;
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
        this.message = 'Réunion planifiée avec succès.';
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
        this.message = 'Observation ajoutée avec succès.';
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur ajout observation')
    });
  }
}
