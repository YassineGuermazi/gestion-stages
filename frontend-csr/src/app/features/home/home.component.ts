import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService, HealthResponse } from '../../core/services/api.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="card">
      <h1>Gestion des Stages — IIT (Interface CSR Angular)</h1>
      <p>Choisissez votre espace :</p>
      <ul>
        <li><a routerLink="/admin">Espace Administrateur</a></li>
        <li><a routerLink="/enseignant">Espace Enseignant</a></li>
        <li><a routerLink="/etudiant">Espace Étudiant</a></li>
      </ul>
      <hr>
      <h3>Statut de l'API Backend (<code>/api/health</code>)</h3>
      @if (health) {
        <p>Statut : <strong>{{ health.status }}</strong> — {{ health.application }} ({{ health.timestamp }})</p>
      } @else if (error) {
        <p>Backend indisponible : {{ error }}</p>
      } @else {
        <p>Vérification en cours...</p>
      }
    </div>
  `
})
export class HomeComponent implements OnInit {
  health: HealthResponse | null = null;
  error: string | null = null;

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.api.getHealth().subscribe({
      next: (res) => (this.health = res),
      error: (err) => (this.error = err?.message ?? 'Erreur de connexion')
    });
  }
}
