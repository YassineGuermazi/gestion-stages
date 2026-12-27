import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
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
  description?: string;
  dateDebut?: string;
  dateFin?: string;
  statut: string;
  progressionGlobale: number;
  etudiantId?: number;
  etudiantNomComplet: string;
  enseignantId: number | null;
  enseignantNomComplet: string | null;
  entrepriseId?: number;
  entrepriseNom: string;
}

interface Statistiques {
  totalEtudiants: number;
  totalEnseignants: number;
  totalEntreprises: number;
  totalStages: number;
  stagesSansEncadrant: number;
  stagesParStatut?: Record<string, number>;
  stagesParEntreprise?: Record<string, number>;
  stagesParEnseignant?: Record<string, number>;
  progressionMoyenneGlobale: number;
}

type AdminSection = 'statistiques' | 'etudiants' | 'enseignants' | 'entreprises' | 'stages';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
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

    <!-- ==================== STATISTIQUES ==================== -->
    @if (section === 'statistiques') {
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
          <h1 class="h3 fw-bold mb-1">
            <i class="bi bi-bar-chart-line text-primary me-2"></i>Statistiques Globales
          </h1>
          <p class="text-muted small mb-0">Vue synthétique des stages, des affectations et de la progression moyenne.</p>
        </div>
        <a routerLink="/admin/stages" class="btn btn-outline-primary btn-sm">
          <i class="bi bi-diagram-3 me-1"></i>Gérer les stages
        </a>
      </div>

      @if (stats) {
        <!-- KPI Cards (exact Thymeleaf 5-column layout) -->
        <div class="row g-3 mb-4">
          <div class="col-6 col-lg">
            <div class="card border-0 shadow-sm rounded-4 p-3 h-100">
              <div class="text-muted small">Étudiants</div>
              <div class="fs-2 fw-bold text-primary">{{ stats.totalEtudiants }}</div>
            </div>
          </div>
          <div class="col-6 col-lg">
            <div class="card border-0 shadow-sm rounded-4 p-3 h-100">
              <div class="text-muted small">Enseignants</div>
              <div class="fs-2 fw-bold text-info">{{ stats.totalEnseignants }}</div>
            </div>
          </div>
          <div class="col-6 col-lg">
            <div class="card border-0 shadow-sm rounded-4 p-3 h-100">
              <div class="text-muted small">Entreprises</div>
              <div class="fs-2 fw-bold text-success">{{ stats.totalEntreprises }}</div>
            </div>
          </div>
          <div class="col-6 col-lg">
            <div class="card border-0 shadow-sm rounded-4 p-3 h-100">
              <div class="text-muted small">Total Stages</div>
              <div class="fs-2 fw-bold text-dark">{{ stats.totalStages }}</div>
            </div>
          </div>
          <div class="col-12 col-lg">
            <div class="card border-0 shadow-sm rounded-4 p-3 h-100">
              <div class="text-muted small">Sans encadrant</div>
              <div class="fs-2 fw-bold text-warning">{{ stats.stagesSansEncadrant }}</div>
            </div>
          </div>
        </div>

        <!-- Répartitions -->
        <div class="row g-4">
          <div class="col-12 col-lg-4">
            <div class="card border-0 shadow-sm rounded-4 h-100">
              <div class="card-header bg-white border-bottom py-3">
                <h2 class="h6 fw-bold mb-0">Par statut</h2>
              </div>
              <div class="card-body p-0">
                @if (statEntries(stats.stagesParStatut).length === 0) {
                  <div class="p-4 text-center text-muted small">Aucune donnée disponible.</div>
                } @else {
                  <table class="table table-hover mb-0">
                    <tbody>
                      @for (entry of statEntries(stats.stagesParStatut); track entry[0]) {
                        <tr>
                          <td><span class="badge" [ngClass]="stageBadgeClass(entry[0])">{{ stageStatutLabel(entry[0]) }}</span></td>
                          <td class="text-end fw-bold">{{ entry[1] }}</td>
                        </tr>
                      }
                    </tbody>
                  </table>
                }
              </div>
            </div>
          </div>

          <div class="col-12 col-lg-4">
            <div class="card border-0 shadow-sm rounded-4 h-100">
              <div class="card-header bg-white border-bottom py-3">
                <h2 class="h6 fw-bold mb-0">Par entreprise</h2>
              </div>
              <div class="card-body p-0">
                @if (statEntries(stats.stagesParEntreprise).length === 0) {
                  <div class="p-4 text-center text-muted small">Aucune donnée disponible.</div>
                } @else {
                  <table class="table table-hover mb-0">
                    <tbody>
                      @for (entry of statEntries(stats.stagesParEntreprise); track entry[0]) {
                        <tr>
                          <td>{{ entry[0] }}</td>
                          <td class="text-end fw-bold">{{ entry[1] }}</td>
                        </tr>
                      }
                    </tbody>
                  </table>
                }
              </div>
            </div>
          </div>

          <div class="col-12 col-lg-4">
            <div class="card border-0 shadow-sm rounded-4 h-100">
              <div class="card-header bg-white border-bottom py-3">
                <h2 class="h6 fw-bold mb-0">Par enseignant</h2>
              </div>
              <div class="card-body p-0">
                @if (statEntries(stats.stagesParEnseignant).length === 0) {
                  <div class="p-4 text-center text-muted small">Aucune donnée disponible.</div>
                } @else {
                  <table class="table table-hover mb-0">
                    <tbody>
                      @for (entry of statEntries(stats.stagesParEnseignant); track entry[0]) {
                        <tr>
                          <td>{{ entry[0] }}</td>
                          <td class="text-end fw-bold">{{ entry[1] }}</td>
                        </tr>
                      }
                    </tbody>
                  </table>
                }
              </div>
            </div>
          </div>
        </div>
      }
    }

    <!-- ==================== ÉTUDIANTS ==================== -->
    @if (section === 'etudiants') {
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
          <h1 class="h3 fw-bold mb-1">
            <i class="bi bi-people text-primary me-2"></i>Gestion des Étudiants
            <span class="badge bg-primary-subtle text-primary fs-6 align-middle ms-2">{{ etudiants.length }}</span>
          </h1>
          <p class="text-muted small mb-0">Créez, recherchez, modifiez ou supprimez les étudiants stagiaires.</p>
        </div>
        <button type="button" class="btn btn-primary" (click)="showForm = !showForm">
          <i class="bi" [ngClass]="showForm ? 'bi-x-lg' : 'bi-plus-lg'"></i>
          {{ showForm ? ' Fermer' : ' Nouvel étudiant' }}
        </button>
      </div>

      @if (showForm) {
        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-header bg-white border-bottom py-3">
            <h2 class="h6 fw-bold mb-0"><i class="bi bi-person-plus text-primary me-2"></i>Ajouter un étudiant</h2>
          </div>
          <div class="card-body">
            <form (ngSubmit)="createEtudiant()" class="row g-3">
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Matricule *</label><input class="form-control" [(ngModel)]="newEtudiant.matricule" name="matricule" placeholder="IIT2026-001" required></div>
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Nom *</label><input class="form-control" [(ngModel)]="newEtudiant.nom" name="nom" required></div>
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Prénom *</label><input class="form-control" [(ngModel)]="newEtudiant.prenom" name="prenom" required></div>
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Email *</label><input class="form-control" type="email" [(ngModel)]="newEtudiant.email" name="email" placeholder="prenom.nom@iit.ens.tn" required></div>
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Filière *</label><input class="form-control" [(ngModel)]="newEtudiant.filiere" name="filiere" placeholder="Génie Logiciel" required></div>
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Niveau *</label><input class="form-control" [(ngModel)]="newEtudiant.niveau" name="niveau" placeholder="GL3" required></div>
              <div class="col-12 d-flex gap-2">
                <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg me-1"></i>Enregistrer</button>
                <button type="button" class="btn btn-outline-secondary" (click)="showForm = false">Annuler</button>
              </div>
            </form>
          </div>
        </div>
      }

      <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-body">
          <div class="row g-2 align-items-center">
            <div class="col-12 col-md-8 col-lg-6">
              <div class="input-group">
                <span class="input-group-text bg-light"><i class="bi bi-search"></i></span>
                <input type="text" class="form-control" [(ngModel)]="searchQuery"
                       placeholder="Rechercher par nom, prénom, matricule, email ou filière...">
              </div>
            </div>
            @if (searchQuery) {
              <div class="col-auto">
                <button type="button" class="btn btn-outline-secondary" (click)="searchQuery = ''">
                  <i class="bi bi-x-lg me-1"></i>Réinitialiser
                </button>
              </div>
            }
          </div>
        </div>
      </div>

      <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
        @if (filteredEtudiants.length === 0) {
          <div class="p-5 text-center text-muted">
            <i class="bi bi-inbox fs-1 d-block mb-2"></i>
            <p class="mb-0">Aucun étudiant trouvé.</p>
          </div>
        } @else {
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead class="table-light">
                <tr>
                  <th>Matricule</th>
                  <th>Nom &amp; Prénom</th>
                  <th>Email</th>
                  <th>Filière</th>
                  <th>Niveau</th>
                  <th class="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                @for (etudiant of filteredEtudiants; track etudiant.id) {
                  <tr>
                    <td><span class="badge text-bg-light border font-monospace">{{ etudiant.matricule }}</span></td>
                    <td class="fw-medium">{{ etudiant.nom }} {{ etudiant.prenom }}</td>
                    <td><a [href]="'mailto:' + etudiant.email" class="text-decoration-none">{{ etudiant.email }}</a></td>
                    <td>{{ etudiant.filiere }}</td>
                    <td><span class="badge bg-info-subtle text-info-emphasis">{{ etudiant.niveau }}</span></td>
                    <td class="text-end text-nowrap">
                      <button type="button" class="btn btn-sm btn-outline-danger" (click)="deleteEtudiant(etudiant.id!)">
                        <i class="bi bi-trash"></i> Supprimer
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

    <!-- ==================== ENSEIGNANTS ==================== -->
    @if (section === 'enseignants') {
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
          <h1 class="h3 fw-bold mb-1">
            <i class="bi bi-person-badge text-primary me-2"></i>Gestion des Enseignants
            <span class="badge bg-primary-subtle text-primary fs-6 align-middle ms-2">{{ enseignants.length }}</span>
          </h1>
          <p class="text-muted small mb-0">Gérez les enseignants encadrants de l'institut.</p>
        </div>
        <button type="button" class="btn btn-primary" (click)="showForm = !showForm">
          <i class="bi" [ngClass]="showForm ? 'bi-x-lg' : 'bi-plus-lg'"></i>
          {{ showForm ? ' Fermer' : ' Nouvel enseignant' }}
        </button>
      </div>

      @if (showForm) {
        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-header bg-white border-bottom py-3">
            <h2 class="h6 fw-bold mb-0"><i class="bi bi-person-plus text-info me-2"></i>Ajouter un enseignant</h2>
          </div>
          <div class="card-body">
            <form (ngSubmit)="createEnseignant()" class="row g-3">
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Nom *</label><input class="form-control" [(ngModel)]="newEnseignant.nom" name="ensNom" required></div>
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Prénom *</label><input class="form-control" [(ngModel)]="newEnseignant.prenom" name="ensPrenom" required></div>
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Email *</label><input class="form-control" type="email" [(ngModel)]="newEnseignant.email" name="ensEmail" required></div>
              <div class="col-12 col-md-6"><label class="form-label small fw-medium">Département *</label><input class="form-control" [(ngModel)]="newEnseignant.departement" name="departement" required></div>
              <div class="col-12 col-md-6"><label class="form-label small fw-medium">Spécialité *</label><input class="form-control" [(ngModel)]="newEnseignant.specialite" name="specialite" required></div>
              <div class="col-12 d-flex gap-2">
                <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg me-1"></i>Enregistrer</button>
                <button type="button" class="btn btn-outline-secondary" (click)="showForm = false">Annuler</button>
              </div>
            </form>
          </div>
        </div>
      }

      <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
        @if (enseignants.length === 0) {
          <div class="p-5 text-center text-muted">
            <i class="bi bi-inbox fs-1 d-block mb-2"></i>
            <p class="mb-0">Aucun enseignant trouvé.</p>
          </div>
        } @else {
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead class="table-light">
                <tr>
                  <th>Nom &amp; Prénom</th>
                  <th>Email</th>
                  <th>Département</th>
                  <th>Spécialité</th>
                  <th class="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                @for (ens of enseignants; track ens.id) {
                  <tr>
                    <td class="fw-medium">{{ ens.nom }} {{ ens.prenom }}</td>
                    <td><a [href]="'mailto:' + ens.email" class="text-decoration-none">{{ ens.email }}</a></td>
                    <td>{{ ens.departement }}</td>
                    <td><span class="badge bg-info-subtle text-info-emphasis">{{ ens.specialite }}</span></td>
                    <td class="text-end text-nowrap">
                      <button type="button" class="btn btn-sm btn-outline-danger" (click)="deleteEnseignant(ens.id!)">
                        <i class="bi bi-trash"></i> Supprimer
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

    <!-- ==================== ENTREPRISES ==================== -->
    @if (section === 'entreprises') {
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
          <h1 class="h3 fw-bold mb-1">
            <i class="bi bi-building text-primary me-2"></i>Gestion des Entreprises
            <span class="badge bg-primary-subtle text-primary fs-6 align-middle ms-2">{{ entreprises.length }}</span>
          </h1>
          <p class="text-muted small mb-0">Référentiel des entreprises partenaires accueillant des stagiaires.</p>
        </div>
        <button type="button" class="btn btn-primary" (click)="showForm = !showForm">
          <i class="bi" [ngClass]="showForm ? 'bi-x-lg' : 'bi-plus-lg'"></i>
          {{ showForm ? ' Fermer' : ' Nouvelle entreprise' }}
        </button>
      </div>

      @if (showForm) {
        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-header bg-white border-bottom py-3">
            <h2 class="h6 fw-bold mb-0"><i class="bi bi-building-add text-primary me-2"></i>Ajouter une entreprise</h2>
          </div>
          <div class="card-body">
            <form (ngSubmit)="createEntreprise()" class="row g-3">
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Nom *</label><input class="form-control" [(ngModel)]="newEntreprise.nom" name="entNom" required></div>
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Secteur *</label><input class="form-control" [(ngModel)]="newEntreprise.secteur" name="secteur" required></div>
              <div class="col-12 col-md-4"><label class="form-label small fw-medium">Email de contact *</label><input class="form-control" type="email" [(ngModel)]="newEntreprise.emailContact" name="emailContact" required></div>
              <div class="col-12 col-md-6"><label class="form-label small fw-medium">Adresse *</label><input class="form-control" [(ngModel)]="newEntreprise.adresse" name="adresse" required></div>
              <div class="col-12 col-md-3"><label class="form-label small fw-medium">Téléphone</label><input class="form-control" [(ngModel)]="newEntreprise.telephone" name="telephone"></div>
              <div class="col-12 col-md-3"><label class="form-label small fw-medium">Tuteur</label><input class="form-control" [(ngModel)]="newEntreprise.tuteurEntreprise" name="tuteur"></div>
              <div class="col-12 d-flex gap-2">
                <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg me-1"></i>Enregistrer</button>
                <button type="button" class="btn btn-outline-secondary" (click)="showForm = false">Annuler</button>
              </div>
            </form>
          </div>
        </div>
      }

      <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
        @if (entreprises.length === 0) {
          <div class="p-5 text-center text-muted">
            <i class="bi bi-inbox fs-1 d-block mb-2"></i>
            <p class="mb-0">Aucune entreprise trouvée.</p>
          </div>
        } @else {
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead class="table-light">
                <tr>
                  <th>Nom</th>
                  <th>Secteur</th>
                  <th>Adresse</th>
                  <th>Contact</th>
                  <th>Tuteur</th>
                  <th class="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                @for (ent of entreprises; track ent.id) {
                  <tr>
                    <td class="fw-medium">{{ ent.nom }}</td>
                    <td><span class="badge bg-info-subtle text-info-emphasis">{{ ent.secteur }}</span></td>
                    <td class="small text-muted">{{ ent.adresse }}</td>
                    <td><a [href]="'mailto:' + ent.emailContact" class="text-decoration-none">{{ ent.emailContact }}</a></td>
                    <td class="small">{{ ent.tuteurEntreprise || '—' }}</td>
                    <td class="text-end text-nowrap">
                      <button type="button" class="btn btn-sm btn-outline-danger" (click)="deleteEntreprise(ent.id!)">
                        <i class="bi bi-trash"></i> Supprimer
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

    <!-- ==================== STAGES & AFFECTATIONS ==================== -->
    @if (section === 'stages') {
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
          <h1 class="h3 fw-bold mb-1">
            <i class="bi bi-diagram-3 text-primary me-2"></i>Stages &amp; Affectations
            <span class="badge bg-primary-subtle text-primary fs-6 align-middle ms-2">{{ filteredStages.length }}</span>
          </h1>
          <p class="text-muted small mb-0">Créez des stages, filtrez par statut et affectez les enseignants encadrants.</p>
        </div>
        <button type="button" class="btn btn-primary" (click)="showForm && !editingStage ? cancelStageForm() : openNewStage()">
          <i class="bi" [ngClass]="showForm && !editingStage ? 'bi-x-lg' : 'bi-plus-lg'"></i>
          {{ showForm && !editingStage ? ' Fermer' : ' Nouveau stage' }}
        </button>
      </div>

      @if (showForm) {
        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-header bg-white border-bottom py-3 d-flex justify-content-between align-items-center">
            <h2 class="h6 fw-bold mb-0">
              <i class="bi me-2 text-primary" [ngClass]="editingStage ? 'bi-pencil-square' : 'bi-plus-circle'"></i>
              {{ editingStage ? 'Modifier un stage' : 'Nouveau stage' }}
            </h2>
            <button type="button" class="btn btn-outline-secondary btn-sm" (click)="cancelStageForm()">
              <i class="bi bi-arrow-left me-1"></i>Retour à la liste
            </button>
          </div>
          <div class="card-body p-4">
            <form (ngSubmit)="saveStage()">
              <div class="row g-3">
                <div class="col-12 col-md-8">
                  <label for="stageTitre" class="form-label fw-medium">Titre du stage <span class="text-danger">*</span></label>
                  <input type="text" id="stageTitre" name="stageTitre" class="form-control"
                         [(ngModel)]="stageForm.titre" required>
                </div>

                <div class="col-12 col-md-4">
                  <label for="stageStatut" class="form-label fw-medium">Statut <span class="text-danger">*</span></label>
                  <select id="stageStatut" name="stageStatut" class="form-select" [(ngModel)]="stageForm.statut">
                    @for (s of stageStatuts; track s) {
                      <option [value]="s">{{ s }}</option>
                    }
                  </select>
                </div>

                <div class="col-12">
                  <label for="stageDescription" class="form-label fw-medium">Description</label>
                  <textarea id="stageDescription" name="stageDescription" rows="3" class="form-control"
                            [(ngModel)]="stageForm.description"
                            placeholder="Objectifs et périmètre technique du stage..."></textarea>
                </div>

                <div class="col-12 col-md-6">
                  <label for="stageDateDebut" class="form-label fw-medium">Date de début <span class="text-danger">*</span></label>
                  <input type="date" id="stageDateDebut" name="stageDateDebut" class="form-control"
                         [(ngModel)]="stageForm.dateDebut" required>
                </div>

                <div class="col-12 col-md-6">
                  <label for="stageDateFin" class="form-label fw-medium">Date de fin <span class="text-danger">*</span></label>
                  <input type="date" id="stageDateFin" name="stageDateFin" class="form-control"
                         [(ngModel)]="stageForm.dateFin" required>
                </div>

                @if (!editingStage) {
                  <div class="col-12 col-md-4">
                    <label for="stageEtudiantId" class="form-label fw-medium">Étudiant <span class="text-danger">*</span></label>
                    <select id="stageEtudiantId" name="stageEtudiantId" class="form-select"
                            [(ngModel)]="stageForm.etudiantId" required>
                      <option value="">— Sélectionner un étudiant —</option>
                      @for (e of etudiants; track e.id) {
                        <option [value]="e.id">{{ e.nom }} {{ e.prenom }} ({{ e.matricule }})</option>
                      }
                    </select>
                  </div>

                  <div class="col-12 col-md-4">
                    <label for="stageEntrepriseId" class="form-label fw-medium">Entreprise <span class="text-danger">*</span></label>
                    <select id="stageEntrepriseId" name="stageEntrepriseId" class="form-select"
                            [(ngModel)]="stageForm.entrepriseId" required>
                      <option value="">— Sélectionner une entreprise —</option>
                      @for (ent of entreprises; track ent.id) {
                        <option [value]="ent.id">{{ ent.nom }}</option>
                      }
                    </select>
                  </div>

                  <div class="col-12 col-md-4">
                    <label for="stageEnseignantId" class="form-label fw-medium">Encadrant (optionnel)</label>
                    <select id="stageEnseignantId" name="stageEnseignantId" class="form-select"
                            [(ngModel)]="stageForm.enseignantId">
                      <option value="">— Affecter plus tard —</option>
                      @for (ens of enseignants; track ens.id) {
                        <option [value]="ens.id">{{ ens.nom }} {{ ens.prenom }}</option>
                      }
                    </select>
                  </div>
                } @else {
                  <div class="col-12 col-md-4">
                    <div class="text-muted small">Étudiant</div>
                    <div class="fw-medium">{{ editingStage.etudiantNomComplet || '—' }}</div>
                  </div>
                  <div class="col-12 col-md-4">
                    <div class="text-muted small">Entreprise</div>
                    <div class="fw-medium">{{ editingStage.entrepriseNom || '—' }}</div>
                  </div>
                  <div class="col-12 col-md-4">
                    <div class="text-muted small">Encadrant actuel</div>
                    <div class="fw-medium">{{ editingStage.enseignantNomComplet || 'Non affecté' }}</div>
                  </div>
                }
              </div>

              <div class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
                <button type="button" class="btn btn-outline-secondary" (click)="cancelStageForm()">Annuler</button>
                <button type="submit" class="btn btn-primary">
                  <i class="bi bi-check-lg me-1"></i>
                  {{ editingStage ? 'Enregistrer les modifications' : 'Créer le stage' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      }

      <!-- Filtres par statut (exact match to Thymeleaf admin/stages/list.html) -->
      <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-body d-flex flex-wrap align-items-center gap-2">
          <span class="small fw-semibold text-muted me-2"><i class="bi bi-funnel me-1"></i>Filtrer par statut :</span>
          <button type="button" class="btn btn-sm"
                  [ngClass]="selectedStatut === null ? 'btn-primary' : 'btn-outline-secondary'"
                  (click)="selectedStatut = null">Tous</button>
          @for (s of stageStatuts; track s) {
            <button type="button" class="btn btn-sm"
                    [ngClass]="selectedStatut === s ? 'btn-primary' : 'btn-outline-secondary'"
                    (click)="selectedStatut = s">{{ s }}</button>
          }
        </div>
      </div>

      <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
        @if (filteredStages.length === 0) {
          <div class="p-5 text-center text-muted">
            <i class="bi bi-inbox fs-1 d-block mb-2"></i>
            <p class="mb-0">Aucun stage trouvé pour ce filtre.</p>
          </div>
        } @else {
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead class="table-light">
                <tr>
                  <th>Titre</th>
                  <th>Étudiant</th>
                  <th>Entreprise</th>
                  <th>Période</th>
                  <th>Statut</th>
                  <th style="min-width: 240px;">Encadrant (Affectation)</th>
                  <th class="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                @for (stage of filteredStages; track stage.id) {
                  <tr>
                    <td class="fw-medium">{{ stage.titre }}</td>
                    <td>{{ stage.etudiantNomComplet }}</td>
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
                      <div class="d-flex gap-1">
                        <select class="form-select form-select-sm"
                                [value]="stage.enseignantId ?? ''"
                                (change)="pendingAffectations[stage.id] = $any($event.target).value">
                          <option value="" disabled>Non affecté</option>
                          @for (ens of enseignants; track ens.id) {
                            <option [value]="ens.id">{{ ens.nom }} {{ ens.prenom }}</option>
                          }
                        </select>
                        <button type="button" class="btn btn-sm btn-outline-primary text-nowrap"
                                title="Affecter"
                                (click)="affecter(stage.id, pendingAffectations[stage.id])">
                          <i class="bi bi-check2"></i>
                        </button>
                      </div>
                    </td>
                    <td class="text-end text-nowrap">
                      <button type="button" class="btn btn-sm btn-outline-primary me-1" title="Modifier"
                              (click)="editStage(stage)">
                        <i class="bi bi-pencil"></i>
                      </button>
                      <button type="button" class="btn btn-sm btn-outline-danger" title="Supprimer"
                              (click)="deleteStage(stage.id)">
                        <i class="bi bi-trash"></i>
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
  `
})
export class AdminDashboardComponent implements OnInit {
  section: AdminSection = 'statistiques';
  showForm = false;
  searchQuery = '';
  selectedStatut: string | null = null;
  readonly stageStatuts = ['EN_ATTENTE', 'EN_COURS', 'TERMINE', 'ANNULE'];
  pendingAffectations: Record<number, string> = {};

  stats: Statistiques | null = null;
  etudiants: Etudiant[] = [];
  enseignants: Enseignant[] = [];
  entreprises: Entreprise[] = [];
  stages: Stage[] = [];
  message: string | null = null;
  error: string | null = null;

  newEtudiant: Etudiant = { matricule: '', nom: '', prenom: '', email: '', filiere: '', niveau: '' };
  newEnseignant: Enseignant = { nom: '', prenom: '', email: '', departement: '', specialite: '' };
  newEntreprise: Entreprise = { nom: '', secteur: '', adresse: '', emailContact: '', telephone: '', tuteurEntreprise: '' };
  editingStage: Stage | null = null;
  stageForm = {
    titre: '',
    description: '',
    dateDebut: '',
    dateFin: '',
    statut: 'EN_ATTENTE',
    etudiantId: '',
    entrepriseId: '',
    enseignantId: ''
  };

  constructor(private readonly api: ApiService, private readonly route: ActivatedRoute) {}

  ngOnInit(): void {
    this.route.data.subscribe((data) => {
      this.section = (data['section'] as AdminSection) ?? 'statistiques';
      this.showForm = false;
      this.editingStage = null;
      this.searchQuery = '';
      this.message = null;
      this.error = null;
    });
    this.loadAll();
  }

  get filteredEtudiants(): Etudiant[] {
    const q = this.searchQuery.trim().toLowerCase();
    if (!q) return this.etudiants;
    return this.etudiants.filter((e) =>
      `${e.matricule} ${e.nom} ${e.prenom} ${e.email} ${e.filiere} ${e.niveau}`.toLowerCase().includes(q)
    );
  }

  get filteredStages(): Stage[] {
    if (!this.selectedStatut) return this.stages;
    return this.stages.filter((s) => s.statut === this.selectedStatut);
  }

  statEntries(map?: Record<string, number>): [string, number][] {
    return map ? Object.entries(map) : [];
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

  loadAll(): void {
    this.api.get<Statistiques>('/statistiques').subscribe({ next: (d) => (this.stats = d) });
    this.api.get<Etudiant[]>('/etudiants').subscribe({ next: (d) => (this.etudiants = d) });
    this.api.get<Enseignant[]>('/enseignants').subscribe({ next: (d) => (this.enseignants = d) });
    this.api.get<Entreprise[]>('/entreprises').subscribe({ next: (d) => (this.entreprises = d) });
    this.api.get<Stage[]>('/stages').subscribe({
      next: (d) => {
        this.stages = d;
        for (const s of d) {
          this.pendingAffectations[s.id] = s.enseignantId ? String(s.enseignantId) : '';
        }
      }
    });
  }

  createEtudiant(): void {
    this.error = null;
    this.api.post<Etudiant>('/etudiants', this.newEtudiant).subscribe({
      next: () => {
        this.message = 'Étudiant créé avec succès.';
        this.newEtudiant = { matricule: '', nom: '', prenom: '', email: '', filiere: '', niveau: '' };
        this.showForm = false;
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur création étudiant')
    });
  }

  deleteEtudiant(id: number): void {
    if (!confirm('Confirmer la suppression de cet étudiant ?')) return;
    this.error = null;
    this.api.delete<void>(`/etudiants/${id}`).subscribe({
      next: () => {
        this.message = 'Étudiant supprimé.';
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Suppression impossible')
    });
  }

  createEnseignant(): void {
    this.error = null;
    this.api.post<Enseignant>('/enseignants', this.newEnseignant).subscribe({
      next: () => {
        this.message = 'Enseignant créé avec succès.';
        this.newEnseignant = { nom: '', prenom: '', email: '', departement: '', specialite: '' };
        this.showForm = false;
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur création enseignant')
    });
  }

  deleteEnseignant(id: number): void {
    if (!confirm('Confirmer la suppression de cet enseignant ?')) return;
    this.error = null;
    this.api.delete<void>(`/enseignants/${id}`).subscribe({
      next: () => {
        this.message = 'Enseignant supprimé.';
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Suppression impossible')
    });
  }

  createEntreprise(): void {
    this.error = null;
    this.api.post<Entreprise>('/entreprises', this.newEntreprise).subscribe({
      next: () => {
        this.message = 'Entreprise créée avec succès.';
        this.newEntreprise = { nom: '', secteur: '', adresse: '', emailContact: '', telephone: '', tuteurEntreprise: '' };
        this.showForm = false;
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur création entreprise')
    });
  }

  deleteEntreprise(id: number): void {
    if (!confirm('Confirmer la suppression de cette entreprise ?')) return;
    this.error = null;
    this.api.delete<void>(`/entreprises/${id}`).subscribe({
      next: () => {
        this.message = 'Entreprise supprimée.';
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Suppression impossible')
    });
  }

  affecter(stageId: number, enseignantIdStr: string): void {
    const enseignantId = Number(enseignantIdStr);
    if (!enseignantId) {
      return;
    }
    this.error = null;
    this.api.patch<Stage>(`/stages/${stageId}/affecter`, { enseignantId }).subscribe({
      next: () => {
        this.message = 'Enseignant affecté avec succès.';
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Erreur affectation')
    });
  }

  openNewStage(): void {
    this.editingStage = null;
    this.stageForm = {
      titre: '',
      description: '',
      dateDebut: '',
      dateFin: '',
      statut: 'EN_ATTENTE',
      etudiantId: '',
      entrepriseId: '',
      enseignantId: ''
    };
    this.error = null;
    this.showForm = true;
  }

  editStage(stage: Stage): void {
    this.editingStage = stage;
    this.stageForm = {
      titre: stage.titre,
      description: stage.description ?? '',
      dateDebut: stage.dateDebut ?? '',
      dateFin: stage.dateFin ?? '',
      statut: stage.statut,
      etudiantId: stage.etudiantId ? String(stage.etudiantId) : '',
      entrepriseId: stage.entrepriseId ? String(stage.entrepriseId) : '',
      enseignantId: stage.enseignantId ? String(stage.enseignantId) : ''
    };
    this.error = null;
    this.showForm = true;
  }

  cancelStageForm(): void {
    this.showForm = false;
    this.editingStage = null;
  }

  saveStage(): void {
    this.error = null;
    const payload = {
      titre: this.stageForm.titre,
      description: this.stageForm.description || null,
      dateDebut: this.stageForm.dateDebut,
      dateFin: this.stageForm.dateFin,
      statut: this.stageForm.statut,
      etudiantId: Number(this.stageForm.etudiantId),
      entrepriseId: Number(this.stageForm.entrepriseId),
      enseignantId: this.stageForm.enseignantId ? Number(this.stageForm.enseignantId) : null,
      genererEtapesInitiales: false
    };

    if (this.editingStage) {
      this.api.put<Stage>(`/stages/${this.editingStage.id}`, payload).subscribe({
        next: () => {
          this.message = 'Stage modifié avec succès.';
          this.cancelStageForm();
          this.loadAll();
        },
        error: (err) => (this.error = err?.error?.message ?? 'Erreur modification du stage')
      });
    } else {
      this.api.post<Stage>('/stages', payload).subscribe({
        next: () => {
          this.message = 'Stage créé avec succès.';
          this.cancelStageForm();
          this.loadAll();
        },
        error: (err) => (this.error = err?.error?.message ?? 'Erreur création du stage')
      });
    }
  }

  deleteStage(id: number): void {
    if (!confirm('Confirmer la suppression de ce stage ?')) return;
    this.error = null;
    this.api.delete<void>(`/stages/${id}`).subscribe({
      next: () => {
        this.message = 'Stage supprimé.';
        this.loadAll();
      },
      error: (err) => (this.error = err?.error?.message ?? 'Suppression impossible')
    });
  }
}
