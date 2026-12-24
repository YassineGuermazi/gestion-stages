import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar">
      <strong>IIT — Gestion des Stages</strong>
      <div>
        <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">Accueil</a>
        <a routerLink="/admin" routerLinkActive="active">Admin</a>
        <a routerLink="/enseignant" routerLinkActive="active">Enseignant</a>
        <a routerLink="/etudiant" routerLinkActive="active">Étudiant</a>
      </div>
    </nav>
    <main class="container">
      <router-outlet />
    </main>
  `
})
export class AppComponent {}
