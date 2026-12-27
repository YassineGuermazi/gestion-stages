import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService, RegisterRequest } from '../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="d-flex align-items-center justify-content-center py-4">
      <div class="w-100" style="max-width: 540px;">
        <div class="text-center mb-4">
          <a routerLink="/" class="text-decoration-none d-inline-flex align-items-center gap-2 mb-2">
            <span class="d-inline-flex align-items-center justify-content-center rounded-3 text-white shadow-sm"
                  style="width: 48px; height: 48px; background: linear-gradient(135deg, #0d3b66, #1d5fa7);">
              <i class="bi bi-person-plus-fill fs-4"></i>
            </span>
          </a>
          <h1 class="h4 fw-bold text-dark mb-1">Créer un compte — IIT</h1>
          <p class="text-muted small mb-0">Inscrivez-vous en tant qu'<strong>Étudiant</strong> ou <strong>Enseignant encadrant</strong>.</p>
        </div>

        <div class="card border-0 shadow-sm rounded-4 p-4">
          @if (error) {
            <div class="alert alert-danger d-flex align-items-center gap-2 py-2 small" role="alert">
              <i class="bi bi-exclamation-triangle-fill flex-shrink-0"></i>
              <span>{{ error }}</span>
            </div>
          }

          <form (ngSubmit)="onSubmit()">
            <div class="mb-3">
              <label for="role" class="form-label fw-medium small">Type de compte</label>
              <select id="role" name="role" class="form-select" [(ngModel)]="form.role" required>
                <option value="ETUDIANT">Étudiant stagiaire</option>
                <option value="ENSEIGNANT">Enseignant encadrant</option>
              </select>
            </div>

            <div class="row g-3 mb-3">
              <div class="col-md-6">
                <label for="prenom" class="form-label fw-medium small">Prénom</label>
                <input id="prenom" name="prenom" class="form-control" [(ngModel)]="form.prenom" required>
              </div>
              <div class="col-md-6">
                <label for="nom" class="form-label fw-medium small">Nom</label>
                <input id="nom" name="nom" class="form-control" [(ngModel)]="form.nom" required>
              </div>
            </div>

            <div class="row g-3 mb-3">
              <div class="col-md-6">
                <label for="email" class="form-label fw-medium small">Adresse e-mail</label>
                <input id="email" name="email" type="email" class="form-control" [(ngModel)]="form.email"
                       placeholder="nom.prenom@iit.ens.tn" required>
              </div>
              <div class="col-md-6">
                <label for="password" class="form-label fw-medium small">Mot de passe</label>
                <input id="password" name="password" type="password" class="form-control" [(ngModel)]="form.password"
                       minlength="6" placeholder="Min. 6 caractères" required>
              </div>
            </div>

            @if (form.role === 'ETUDIANT') {
              <div class="border rounded-3 p-3 bg-light mb-3">
                <h2 class="h6 fw-semibold text-primary mb-3"><i class="bi bi-backpack me-1"></i>Informations Étudiant</h2>
                <div class="row g-3">
                  <div class="col-md-4">
                    <label for="matricule" class="form-label fw-medium small">Matricule</label>
                    <input id="matricule" name="matricule" class="form-control" [(ngModel)]="form.matricule" placeholder="IIT-2026-XXX" required>
                  </div>
                  <div class="col-md-4">
                    <label for="filiere" class="form-label fw-medium small">Filière</label>
                    <input id="filiere" name="filiere" class="form-control" [(ngModel)]="form.filiere" placeholder="Génie Informatique" required>
                  </div>
                  <div class="col-md-4">
                    <label for="niveau" class="form-label fw-medium small">Niveau</label>
                    <input id="niveau" name="niveau" class="form-control" [(ngModel)]="form.niveau" placeholder="3ème année" required>
                  </div>
                </div>
              </div>
            } @else {
              <div class="border rounded-3 p-3 bg-light mb-3">
                <h2 class="h6 fw-semibold text-primary mb-3"><i class="bi bi-person-badge me-1"></i>Informations Enseignant</h2>
                <div class="row g-3">
                  <div class="col-md-6">
                    <label for="departement" class="form-label fw-medium small">Département</label>
                    <input id="departement" name="departement" class="form-control" [(ngModel)]="form.departement" placeholder="Informatique" required>
                  </div>
                  <div class="col-md-6">
                    <label for="specialite" class="form-label fw-medium small">Spécialité</label>
                    <input id="specialite" name="specialite" class="form-control" [(ngModel)]="form.specialite" placeholder="Architectures Logicielles" required>
                  </div>
                </div>
              </div>
            }

            <button type="submit" class="btn btn-primary w-100 fw-semibold py-2">
              <i class="bi bi-person-check me-1"></i>Créer mon compte
            </button>
          </form>

          <div class="text-center mt-3 pt-3 border-top">
            <span class="small text-muted">Vous avez déjà un compte ?</span>
            <a routerLink="/login" class="small fw-semibold text-decoration-none ms-1">Se connecter</a>
          </div>
        </div>

        <div class="text-center mt-3">
          <a routerLink="/" class="text-decoration-none small text-muted">
            <i class="bi bi-arrow-left me-1"></i>Retour à l'accueil
          </a>
        </div>
      </div>
    </div>
  `
})
export class RegisterComponent {
  form: RegisterRequest = {
    email: '',
    password: '',
    role: 'ETUDIANT',
    nom: '',
    prenom: '',
    matricule: '',
    filiere: '',
    niveau: '',
    departement: '',
    specialite: ''
  };
  error: string | null = null;

  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  onSubmit(): void {
    this.error = null;
    this.auth.register(this.form).subscribe({
      next: (res) => {
        if (res.user.role === 'ENSEIGNANT') {
          this.router.navigate(['/enseignant']);
        } else {
          this.router.navigate(['/etudiant']);
        }
      },
      error: (err) => {
        this.error = err?.error?.message || 'Erreur lors de la création du compte.';
      }
    });
  }
}
