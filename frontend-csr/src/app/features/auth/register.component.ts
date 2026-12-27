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
    <div class="card" style="max-width: 500px; margin: 2rem auto;">
      <h2>Créer un compte</h2>
      <p style="font-size: 0.9rem; color: #64748b; margin-bottom: 1rem;">
        Choisissez votre profil (<strong>Étudiant</strong> ou <strong>Enseignant</strong>).
      </p>
      <form (ngSubmit)="onSubmit()">
        <div style="margin-bottom: 0.85rem;">
          <label for="role">Rôle</label><br>
          <select id="role" name="role" [(ngModel)]="form.role" style="width: 100%; padding: 0.5rem;">
            <option value="ETUDIANT">Étudiant stagiaire</option>
            <option value="ENSEIGNANT">Enseignant encadrant</option>
          </select>
        </div>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem; margin-bottom: 0.85rem;">
          <div>
            <label for="prenom">Prénom</label><br>
            <input id="prenom" name="prenom" [(ngModel)]="form.prenom" required style="width: 100%; padding: 0.5rem;">
          </div>
          <div>
            <label for="nom">Nom</label><br>
            <input id="nom" name="nom" [(ngModel)]="form.nom" required style="width: 100%; padding: 0.5rem;">
          </div>
        </div>
        <div style="margin-bottom: 0.85rem;">
          <label for="email">Email</label><br>
          <input id="email" name="email" type="email" [(ngModel)]="form.email" required style="width: 100%; padding: 0.5rem;">
        </div>
        <div style="margin-bottom: 0.85rem;">
          <label for="password">Mot de passe (min. 6 caractères)</label><br>
          <input id="password" name="password" type="password" [(ngModel)]="form.password" minlength="6" required style="width: 100%; padding: 0.5rem;">
        </div>

        @if (form.role === 'ETUDIANT') {
          <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 0.75rem; margin-bottom: 0.85rem;">
            <div>
              <label for="matricule">Matricule</label><br>
              <input id="matricule" name="matricule" [(ngModel)]="form.matricule" required style="width: 100%; padding: 0.5rem;">
            </div>
            <div>
              <label for="filiere">Filière</label><br>
              <input id="filiere" name="filiere" [(ngModel)]="form.filiere" required style="width: 100%; padding: 0.5rem;">
            </div>
            <div>
              <label for="niveau">Niveau</label><br>
              <input id="niveau" name="niveau" [(ngModel)]="form.niveau" required style="width: 100%; padding: 0.5rem;">
            </div>
          </div>
        } @else {
          <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem; margin-bottom: 0.85rem;">
            <div>
              <label for="departement">Département</label><br>
              <input id="departement" name="departement" [(ngModel)]="form.departement" required style="width: 100%; padding: 0.5rem;">
            </div>
            <div>
              <label for="specialite">Spécialité</label><br>
              <input id="specialite" name="specialite" [(ngModel)]="form.specialite" required style="width: 100%; padding: 0.5rem;">
            </div>
          </div>
        }

        @if (error) {
          <p style="color: #dc2626;">{{ error }}</p>
        }
        <button type="submit" style="padding: 0.55rem 1.2rem; cursor: pointer;">Créer mon compte</button>
      </form>
      <p style="margin-top: 1rem; font-size: 0.9rem;">
        Déjà inscrit ? <a routerLink="/login">Se connecter</a>
      </p>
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
