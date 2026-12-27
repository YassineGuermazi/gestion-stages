import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService, HealthResponse } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <!-- Hero Section (mirrors Thymeleaf index.html) -->
    <section class="iit-hero rounded-4 p-4 p-md-5 mb-4 text-white shadow-sm">
      <div class="row align-items-center g-4">
        <div class="col-lg-8">
          <span class="badge bg-light text-primary-emphasis mb-3 px-3 py-2 fw-semibold">
            <i class="bi bi-mortarboard me-1"></i> Institut International de Technologie — Sfax
          </span>
          <h1 class="display-6 fw-bold mb-3">
            Plateforme de Gestion des Stages &amp; du Suivi Pédagogique
          </h1>
          <p class="lead mb-0 opacity-90">
            Centralisez la gestion des étudiants, des entreprises d'accueil, des affectations
            d'encadrants, des réunions de suivi, des observations et des livrables de stage.
          </p>
        </div>
        <div class="col-lg-4 text-lg-end">
          @if (!auth.isAuthenticated()) {
            <div class="d-inline-flex flex-column gap-2 align-items-lg-end">
              <a routerLink="/login" class="btn btn-warning btn-lg fw-semibold px-4 shadow-sm">
                <i class="bi bi-box-arrow-in-right me-2"></i>Se connecter
              </a>
              <a routerLink="/register" class="btn btn-outline-light btn-sm px-3">
                <i class="bi bi-person-plus me-1"></i>Créer un compte
              </a>
            </div>
          } @else {
            <div class="d-inline-flex flex-column align-items-lg-end gap-2">
              <span class="small opacity-75">Connecté en tant que</span>
              <span class="badge bg-white text-dark fs-6 px-3 py-2">{{ auth.getUser()?.email }}</span>
            </div>
          }
        </div>
      </div>
    </section>

    <!-- 3 Actor Spaces -->
    <section aria-labelledby="spaces-heading">
      <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
        <div>
          <h2 id="spaces-heading" class="h4 fw-bold text-dark mb-1">Accès rapide aux espaces métiers</h2>
          <p class="text-muted mb-0">Sélectionnez votre espace pour accéder à vos fonctionnalités dédiées.</p>
        </div>
        @if (health) {
          <span class="badge text-bg-success-subtle text-success border border-success-subtle px-3 py-2">
            <i class="bi bi-check-circle-fill me-1"></i>API {{ health.status }}
          </span>
        } @else if (error) {
          <span class="badge text-bg-danger-subtle text-danger border border-danger-subtle px-3 py-2">
            <i class="bi bi-exclamation-triangle-fill me-1"></i>API indisponible
          </span>
        }
      </div>

      <div class="row g-4">
        @if (!auth.isAuthenticated() || auth.hasRole('ADMIN')) {
          <div class="col-12 col-md-4">
            <div class="card h-100 actor-card actor-card-admin shadow-sm border-0">
              <div class="card-body d-flex flex-column p-4">
                <div class="d-flex align-items-center justify-content-between mb-3">
                  <span class="actor-icon actor-icon-admin"><i class="bi bi-shield-check"></i></span>
                  <span class="badge rounded-pill text-bg-primary">ADMIN</span>
                </div>
                <h3 class="h5 fw-bold mb-2">Administrateur pédagogique</h3>
                <p class="text-muted small flex-grow-1 mb-4">
                  Pilotez le référentiel des étudiants, enseignants et entreprises d'accueil,
                  gérez les affectations de stages et consultez le tableau de bord statistique.
                </p>
                <div class="d-grid">
                  <a routerLink="/admin" class="btn btn-primary btn-sm">
                    <i class="bi bi-speedometer2 me-1"></i> Ouvrir le tableau de bord
                  </a>
                </div>
              </div>
            </div>
          </div>
        }

        @if (!auth.isAuthenticated() || auth.hasRole('ENSEIGNANT') || auth.hasRole('ADMIN')) {
          <div class="col-12 col-md-4">
            <div class="card h-100 actor-card actor-card-enseignant shadow-sm border-0">
              <div class="card-body d-flex flex-column p-4">
                <div class="d-flex align-items-center justify-content-between mb-3">
                  <span class="actor-icon actor-icon-enseignant"><i class="bi bi-person-workspace"></i></span>
                  <span class="badge rounded-pill text-bg-info">ENSEIGNANT</span>
                </div>
                <h3 class="h5 fw-bold mb-2">Enseignant encadrant</h3>
                <p class="text-muted small flex-grow-1 mb-4">
                  Suivez vos étudiants affectés, planifiez les réunions avec comptes-rendus,
                  ajoutez des observations et validez les étapes de progression du stage.
                </p>
                <div class="d-grid">
                  <a routerLink="/enseignant" class="btn btn-info text-dark fw-medium btn-sm">
                    <i class="bi bi-journal-check me-1"></i> Consulter mes étudiants
                  </a>
                </div>
              </div>
            </div>
          </div>
        }

        @if (!auth.isAuthenticated() || auth.hasRole('ETUDIANT') || auth.hasRole('ADMIN')) {
          <div class="col-12 col-md-4">
            <div class="card h-100 actor-card actor-card-etudiant shadow-sm border-0">
              <div class="card-body d-flex flex-column p-4">
                <div class="d-flex align-items-center justify-content-between mb-3">
                  <span class="actor-icon actor-icon-etudiant"><i class="bi bi-backpack2"></i></span>
                  <span class="badge rounded-pill text-bg-success">ÉTUDIANT</span>
                </div>
                <h3 class="h5 fw-bold mb-2">Étudiant stagiaire</h3>
                <p class="text-muted small flex-grow-1 mb-4">
                  Consultez les détails de votre stage et les retours de votre encadrant,
                  déclarez votre avancement par étape et déposez vos livrables.
                </p>
                <div class="d-grid">
                  <a routerLink="/etudiant" class="btn btn-success btn-sm">
                    <i class="bi bi-briefcase me-1"></i> Accéder à mon stage
                  </a>
                </div>
              </div>
            </div>
          </div>
        }
      </div>
    </section>
  `
})
export class HomeComponent implements OnInit {
  health: HealthResponse | null = null;
  error: string | null = null;

  constructor(private readonly api: ApiService, public readonly auth: AuthService) {}

  ngOnInit(): void {
    this.api.getHealth().subscribe({
      next: (res) => (this.health = res),
      error: (err) => (this.error = err?.message ?? 'Erreur de connexion')
    });
  }
}
