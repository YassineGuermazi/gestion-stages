import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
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

interface Reunion {
  id: number;
  dateHeure: string;
  lieuOuLien: string;
  ordreDuJour: string;
  compteRendu?: string;
  statut: string;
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
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
      <div>
        <h1 class="h3 fw-bold mb-1">
          <i class="bi bi-briefcase text-success me-2"></i>Mon Stage
        </h1>
        <p class="text-muted small mb-0">{{ userEmail }}</p>
      </div>
      @if (stage) {
        <span class="badge fs-6" [ngClass]="stageBadgeClass(stage.statut)">{{ stageStatutLabel(stage.statut) }}</span>
      }
    </div>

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

    <!-- État vide (matches Thymeleaf etudiant/stage.html) -->
    @if (!stage) {
      <div class="card border-0 shadow-sm rounded-4 p-5 text-center">
        <div class="mb-3">
          <span class="d-inline-flex align-items-center justify-content-center rounded-circle bg-success-subtle text-success"
                style="width: 72px; height: 72px;">
            <i class="bi bi-folder-x fs-1"></i>
          </span>
        </div>
        <h2 class="h4 fw-bold mb-2">Aucun stage affecté pour le moment</h2>
        <p class="text-muted mb-4 mx-auto" style="max-width: 520px;">
          Votre dossier de stage n'a pas encore été enregistré ou affecté par l'administration pédagogique.
          Dès qu'un stage sera créé, vous pourrez suivre votre progression, vos réunions et les observations de votre encadrant ici.
        </p>
        <div>
          <a routerLink="/" class="btn btn-outline-primary">
            <i class="bi bi-house-door me-1"></i>Retour à l'accueil
          </a>
        </div>
      </div>
    } @else {
      <!-- Résumé & progression globale -->
      <div class="card border-0 shadow-sm rounded-4 p-4 mb-4">
        <h2 class="h5 fw-bold mb-2">{{ stage.titre }}</h2>
        <p class="text-muted small mb-3">{{ stage.description || 'Aucune description renseignée.' }}</p>
        <div class="d-flex flex-wrap align-items-center gap-3 small text-muted mb-3">
          <span>
            <i class="bi bi-calendar-range me-1"></i>
            Du <strong>{{ stage.dateDebut }}</strong> au <strong>{{ stage.dateFin }}</strong>
          </span>
        </div>
        <div class="d-flex justify-content-between align-items-center mb-1">
          <span class="small fw-semibold">Progression globale</span>
          <span class="fw-bold text-success">{{ stage.progressionGlobale }}%</span>
        </div>
        <div class="progress" style="height: 12px;">
          <div class="progress-bar bg-success"
               role="progressbar"
               [style.width.%]="stage.progressionGlobale"
               aria-valuemin="0"
               aria-valuemax="100"></div>
        </div>
      </div>

      <!-- Entreprise & Encadrant -->
      <div class="row g-4 mb-4">
        <div class="col-12 col-md-6">
          <div class="card border-0 shadow-sm rounded-4 h-100">
            <div class="card-header bg-white border-bottom py-3">
              <h2 class="h6 fw-bold mb-0"><i class="bi bi-building me-2 text-primary"></i>Entreprise d'accueil</h2>
            </div>
            <div class="card-body">
              <div class="fw-bold fs-6">{{ stage.entrepriseNom }}</div>
            </div>
          </div>
        </div>
        <div class="col-12 col-md-6">
          <div class="card border-0 shadow-sm rounded-4 h-100">
            <div class="card-header bg-white border-bottom py-3">
              <h2 class="h6 fw-bold mb-0"><i class="bi bi-person-workspace me-2 text-info"></i>Enseignant encadrant</h2>
            </div>
            <div class="card-body">
              @if (stage.enseignantNomComplet) {
                <div class="fw-bold fs-6">{{ stage.enseignantNomComplet }}</div>
              } @else {
                <div class="text-muted small">Aucun encadrant affecté pour le moment.</div>
              }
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
          <div class="p-4 text-center text-muted small">Aucune réunion planifiée pour le moment.</div>
        } @else {
          <div class="list-group list-group-flush">
            @for (reunion of reunions; track reunion.id) {
              <div class="list-group-item p-3">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-1">
                  <div class="fw-semibold">
                    <i class="bi bi-clock me-1 text-muted"></i>
                    <span>{{ reunion.dateHeure | date:'dd/MM/yyyy HH:mm' }}</span>
                    <span class="text-muted fw-normal ms-2">{{ reunion.lieuOuLien }}</span>
                  </div>
                  <span class="badge" [ngClass]="reunionBadgeClass(reunion.statut)">{{ reunion.statut }}</span>
                </div>
                <div class="small mb-1"><strong>Ordre du jour :</strong> {{ reunion.ordreDuJour }}</div>
                @if (reunion.compteRendu) {
                  <div class="small text-muted"><strong>Compte-rendu :</strong> {{ reunion.compteRendu }}</div>
                }
              </div>
            }
          </div>
        }
      </div>

      <!-- Livrables déposés -->
      <div class="card border-0 shadow-sm rounded-4 overflow-hidden mb-4">
        <div class="card-header bg-white border-bottom py-3">
          <h2 class="h6 fw-bold mb-0">
            <i class="bi bi-file-earmark-arrow-up me-2 text-success"></i>Livrables déposés
            <span class="badge bg-success-subtle text-success ms-2">{{ livrables.length }}</span>
          </h2>
        </div>
        @if (livrables.length === 0) {
          <div class="p-4 text-center text-muted small">Aucun livrable déposé pour le moment.</div>
        } @else {
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead class="table-light">
                <tr>
                  <th>Titre</th>
                  <th>Type</th>
                  <th>Lien / Référence</th>
                  <th>Date de dépôt</th>
                </tr>
              </thead>
              <tbody>
                @for (livrable of livrables; track livrable.id) {
                  <tr>
                    <td>
                      <div class="fw-medium">{{ livrable.titre }}</div>
                      @if (livrable.description) {
                        <div class="small text-muted">{{ livrable.description }}</div>
                      }
                    </td>
                    <td><span class="badge bg-success-subtle text-success">{{ livrable.type }}</span></td>
                    <td>
                      <a [href]="livrable.urlOuReference" target="_blank" rel="noopener noreferrer" class="text-decoration-none">
                        {{ livrable.urlOuReference }}
                      </a>
                    </td>
                    <td class="small text-muted text-nowrap">{{ livrable.dateDepot | date:'dd/MM/yyyy HH:mm' }}</td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
        <div class="card-footer bg-light border-top p-3">
          <form (ngSubmit)="deposerLivrable()" class="row g-2 align-items-end">
            <div class="col-12 col-md-3">
              <label for="livTitre" class="form-label small fw-medium mb-1">Titre du livrable *</label>
              <input type="text" id="livTitre" name="titre" class="form-control form-control-sm"
                     [(ngModel)]="newLivrable.titre" placeholder="Ex : Rapport intermédiaire" required>
            </div>
            <div class="col-12 col-md-2">
              <label for="livType" class="form-label small fw-medium mb-1">Type</label>
              <select id="livType" name="type" class="form-select form-select-sm" [(ngModel)]="newLivrable.type">
                <option value="RAPPORT">RAPPORT</option>
                <option value="CODE_SOURCE">CODE_SOURCE</option>
                <option value="PRESENTATION">PRESENTATION</option>
                <option value="CAHIER_CHARGES">CAHIER_CHARGES</option>
              </select>
            </div>
            <div class="col-12 col-md-3">
              <label for="livUrl" class="form-label small fw-medium mb-1">URL / Référence *</label>
              <input type="text" id="livUrl" name="urlOuReference" class="form-control form-control-sm"
                     [(ngModel)]="newLivrable.urlOuReference" placeholder="https://github.com/..." required>
            </div>
            <div class="col-12 col-md-2">
              <label for="livDesc" class="form-label small fw-medium mb-1">Description</label>
              <input type="text" id="livDesc" name="description" class="form-control form-control-sm"
                     [(ngModel)]="newLivrable.description" placeholder="Optionnel">
            </div>
            <div class="col-12 col-md-2 d-grid">
              <button type="submit" class="btn btn-sm btn-success">
                <i class="bi bi-upload me-1"></i>Déposer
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
      </div>
    }
  `
})
export class EtudiantDashboardComponent implements OnInit {
  stage: StageSummary | null = null;
  reunions: Reunion[] = [];
  livrables: Livrable[] = [];
  observations: Observation[] = [];
  message: string | null = null;
  error: string | null = null;

  newLivrable = { titre: '', type: 'RAPPORT', urlOuReference: '', description: '' };

  constructor(private readonly api: ApiService, private readonly auth: AuthService) {}

  get userEmail(): string {
    return this.auth.getUser()?.email ?? '';
  }

  ngOnInit(): void {
    const etudiantId = this.auth.getUser()?.etudiantId;
    if (etudiantId) {
      this.api.get<StageSummary>(`/etudiants/${etudiantId}/stage`).subscribe({
        next: (s) => {
          this.stage = s;
          this.api.get<Reunion[]>(`/stages/${s.id}/reunions`).subscribe({ next: (d) => (this.reunions = d) });
          this.api.get<Livrable[]>(`/stages/${s.id}/livrables`).subscribe({ next: (d) => (this.livrables = d) });
          this.api.get<Observation[]>(`/stages/${s.id}/observations`).subscribe({ next: (d) => (this.observations = d) });
        },
        error: () => {
          this.stage = null;
        }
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

  deposerLivrable(): void {
    if (!this.stage) return;
    this.api.post<Livrable>(`/stages/${this.stage.id}/livrables`, this.newLivrable).subscribe({
      next: (l) => {
        this.livrables = [...this.livrables, l];
        this.newLivrable = { titre: '', type: 'RAPPORT', urlOuReference: '', description: '' };
        this.message = 'Livrable déposé avec succès.';
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur dépôt livrable')
    });
  }
}
