import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <!-- Navbar (mirrors Thymeleaf fragments/navbar.html) -->
    <nav class="navbar navbar-expand-lg navbar-dark iit-navbar sticky-top shadow-sm">
      <div class="container-fluid px-3">
        <button class="btn btn-outline-light btn-sm d-lg-none me-2"
                type="button"
                data-bs-toggle="offcanvas"
                data-bs-target="#mobileSidebar"
                aria-controls="mobileSidebar"
                aria-label="Ouvrir le menu de navigation">
          <i class="bi bi-list fs-5"></i>
        </button>

        <a class="navbar-brand d-flex align-items-center gap-2 fw-semibold" routerLink="/">
          <span class="iit-brand-badge"><i class="bi bi-mortarboard-fill"></i></span>
          <span>IIT <span class="d-none d-sm-inline fw-normal opacity-75">— Gestion des Stages</span></span>
        </a>

        <div class="ms-auto d-flex align-items-center gap-2">
          @if (!auth.isAuthenticated()) {
            <a routerLink="/login" class="btn btn-light btn-sm fw-medium text-primary-emphasis px-3">
              <i class="bi bi-box-arrow-in-right me-1"></i> Connexion
            </a>
          } @else {
            <span class="text-white small d-none d-md-inline">
              <i class="bi bi-person-circle me-1"></i>{{ user?.email }}
            </span>
            @if (user?.role === 'ADMIN') {
              <span class="badge bg-warning text-dark d-none d-sm-inline">ADMIN</span>
            } @else if (user?.role === 'ENSEIGNANT') {
              <span class="badge bg-info text-dark d-none d-sm-inline">ENSEIGNANT</span>
            } @else {
              <span class="badge bg-success d-none d-sm-inline">ÉTUDIANT</span>
            }
            <button type="button" class="btn btn-outline-light btn-sm" (click)="logout()">
              <i class="bi bi-box-arrow-right me-1"></i>
              <span class="d-none d-sm-inline">Déconnexion</span>
            </button>
          }
        </div>
      </div>
    </nav>

    <!-- Main Shell with Sidebar (mirrors Thymeleaf layout/base.html + fragments/sidebar.html) -->
    <div class="iit-shell d-flex flex-grow-1">
      <aside class="iit-sidebar d-none d-lg-flex flex-column flex-shrink-0 p-3 border-end bg-white">
        <ng-container *ngTemplateOutlet="sidebarNav"></ng-container>
      </aside>

      <!-- Mobile Offcanvas Sidebar -->
      <div class="offcanvas offcanvas-start iit-sidebar-offcanvas" tabindex="-1" id="mobileSidebar" aria-labelledby="mobileSidebarLabel">
        <div class="offcanvas-header border-bottom">
          <h5 class="offcanvas-title fw-semibold text-primary-emphasis" id="mobileSidebarLabel">
            <i class="bi bi-mortarboard-fill me-2"></i>Navigation
          </h5>
          <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Fermer"></button>
        </div>
        <div class="offcanvas-body p-3">
          <ng-container *ngTemplateOutlet="sidebarNav"></ng-container>
        </div>
      </div>

      <div class="iit-content-wrapper d-flex flex-column flex-grow-1 min-w-0">
        <main class="container-fluid p-4 flex-grow-1">
          <router-outlet />
        </main>

        <footer class="iit-footer border-top bg-white py-3 px-4 mt-auto">
          <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 small">
            <span><strong>Institut International de Technologie (IIT)</strong> — Gestion des Stages (A.U. 2026–2027)</span>
            <span class="text-muted">Interface CSR Angular 19 &middot; API REST JWT</span>
          </div>
        </footer>
      </div>
    </div>

    <ng-template #sidebarNav>
      <nav aria-label="Menu principal" class="d-flex flex-column gap-3 w-100">
        <div>
          <div class="iit-nav-section-title">Général</div>
          <ul class="nav nav-pills flex-column gap-1">
            <li class="nav-item">
              <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }" class="nav-link iit-nav-link">
                <i class="bi bi-house-door"></i><span>Accueil</span>
              </a>
            </li>
            @if (!auth.isAuthenticated()) {
              <li class="nav-item">
                <a routerLink="/login" routerLinkActive="active" class="nav-link iit-nav-link">
                  <i class="bi bi-box-arrow-in-right"></i><span>Connexion</span>
                </a>
              </li>
              <li class="nav-item">
                <a routerLink="/register" routerLinkActive="active" class="nav-link iit-nav-link">
                  <i class="bi bi-person-plus"></i><span>Créer un compte</span>
                </a>
              </li>
            }
          </ul>
        </div>

        @if (user?.role === 'ADMIN') {
          <div>
            <div class="iit-nav-section-title">Espace Administrateur</div>
            <ul class="nav nav-pills flex-column gap-1">
              <li class="nav-item">
                <a routerLink="/admin/etudiants" routerLinkActive="active" class="nav-link iit-nav-link">
                  <i class="bi bi-people"></i><span>Étudiants</span>
                </a>
              </li>
              <li class="nav-item">
                <a routerLink="/admin/enseignants" routerLinkActive="active" class="nav-link iit-nav-link">
                  <i class="bi bi-person-badge"></i><span>Enseignants</span>
                </a>
              </li>
              <li class="nav-item">
                <a routerLink="/admin/entreprises" routerLinkActive="active" class="nav-link iit-nav-link">
                  <i class="bi bi-building"></i><span>Entreprises</span>
                </a>
              </li>
              <li class="nav-item">
                <a routerLink="/admin/stages" routerLinkActive="active" class="nav-link iit-nav-link">
                  <i class="bi bi-diagram-3"></i><span>Stages &amp; Affectations</span>
                </a>
              </li>
              <li class="nav-item">
                <a routerLink="/admin/statistiques" routerLinkActive="active" class="nav-link iit-nav-link">
                  <i class="bi bi-bar-chart-line"></i><span>Statistiques</span>
                </a>
              </li>
            </ul>
          </div>
        }

        @if (user?.role === 'ENSEIGNANT' || user?.role === 'ADMIN') {
          <div>
            <div class="iit-nav-section-title">Espace Enseignant</div>
            <ul class="nav nav-pills flex-column gap-1">
              <li class="nav-item">
                <a routerLink="/enseignant" routerLinkActive="active" class="nav-link iit-nav-link">
                  <i class="bi bi-journal-check"></i><span>Mes Étudiants</span>
                </a>
              </li>
            </ul>
          </div>
        }

        @if (user?.role === 'ETUDIANT' || user?.role === 'ADMIN') {
          <div>
            <div class="iit-nav-section-title">Espace Étudiant</div>
            <ul class="nav nav-pills flex-column gap-1">
              <li class="nav-item">
                <a routerLink="/etudiant" routerLinkActive="active" class="nav-link iit-nav-link">
                  <i class="bi bi-briefcase"></i><span>Mon Stage</span>
                </a>
              </li>
            </ul>
          </div>
        }
      </nav>
    </ng-template>
  `
})
export class AppComponent {
  constructor(public readonly auth: AuthService, private readonly router: Router) {}

  get user() {
    return this.auth.getUser();
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
