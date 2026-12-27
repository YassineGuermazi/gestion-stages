import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="d-flex align-items-center justify-content-center py-4">
      <div class="w-100" style="max-width: 440px;">
        <div class="text-center mb-4">
          <a routerLink="/" class="text-decoration-none d-inline-flex align-items-center gap-2 mb-2">
            <span class="d-inline-flex align-items-center justify-content-center rounded-3 text-white shadow-sm"
                  style="width: 48px; height: 48px; background: linear-gradient(135deg, #0d3b66, #1d5fa7);">
              <i class="bi bi-mortarboard-fill fs-4"></i>
            </span>
          </a>
          <h1 class="h4 fw-bold text-dark mb-1">Gestion des Stages — IIT</h1>
          <p class="text-muted small mb-0">Connectez-vous pour accéder à votre espace personnel.</p>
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
              <label for="email" class="form-label fw-medium small">Adresse e-mail</label>
              <div class="input-group">
                <span class="input-group-text bg-light"><i class="bi bi-envelope"></i></span>
                <input id="email" name="email" type="email" class="form-control"
                       [(ngModel)]="email" placeholder="nom.prenom@iit.ens.tn" autocomplete="username" required>
              </div>
            </div>

            <div class="mb-4">
              <label for="password" class="form-label fw-medium small">Mot de passe</label>
              <div class="input-group">
                <span class="input-group-text bg-light"><i class="bi bi-lock"></i></span>
                <input id="password" name="password" type="password" class="form-control"
                       [(ngModel)]="password" placeholder="••••••••" autocomplete="current-password" required>
              </div>
            </div>

            <button type="submit" class="btn btn-primary w-100 fw-semibold py-2">
              <i class="bi bi-box-arrow-in-right me-1"></i>Se connecter
            </button>
          </form>

          <div class="text-center mt-3 pt-3 border-top">
            <span class="small text-muted">Pas encore de compte ?</span>
            <a routerLink="/register" class="small fw-semibold text-decoration-none ms-1">Créer un compte</a>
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
export class LoginComponent {
  email = '';
  password = '';
  error: string | null = null;

  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  onSubmit(): void {
    this.error = null;
    this.auth.login(this.email, this.password).subscribe({
      next: (res) => {
        if (res.user.role === 'ADMIN') {
          this.router.navigate(['/admin']);
        } else if (res.user.role === 'ENSEIGNANT') {
          this.router.navigate(['/enseignant']);
        } else {
          this.router.navigate(['/etudiant']);
        }
      },
      error: () => {
        this.error = 'Identifiants incorrects ou compte désactivé.';
      }
    });
  }
}
