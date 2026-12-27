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
    <div class="card" style="max-width: 420px; margin: 2rem auto;">
      <h2>Connexion (JWT)</h2>
      <form (ngSubmit)="onSubmit()">
        <div style="margin-bottom: 1rem;">
          <label for="email">Email</label><br>
          <input id="email" name="email" type="email" [(ngModel)]="email" required style="width: 100%; padding: 0.5rem;">
        </div>
        <div style="margin-bottom: 1rem;">
          <label for="password">Mot de passe</label><br>
          <input id="password" name="password" type="password" [(ngModel)]="password" required style="width: 100%; padding: 0.5rem;">
        </div>
        @if (error) {
          <p style="color: #dc2626;">{{ error }}</p>
        }
        <button type="submit" style="padding: 0.5rem 1rem; cursor: pointer;">Se connecter</button>
      </form>
      <p style="margin-top: 1rem; font-size: 0.9rem;">
        Pas encore de compte ? <a routerLink="/register">Créer un compte</a>
      </p>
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
        this.error = 'Identifiants invalides';
      }
    });
  }
}
