import { Routes } from '@angular/router';
import { HomeComponent } from './features/home/home.component';
import { LoginComponent } from './features/auth/login.component';
import { RegisterComponent } from './features/auth/register.component';
import { AdminDashboardComponent } from './features/admin/admin-dashboard.component';
import { EnseignantDashboardComponent } from './features/enseignant/enseignant-dashboard.component';
import { EtudiantDashboardComponent } from './features/etudiant/etudiant-dashboard.component';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'admin', redirectTo: 'admin/statistiques', pathMatch: 'full' },
  {
    path: 'admin/statistiques',
    component: AdminDashboardComponent,
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    data: { section: 'statistiques' }
  },
  {
    path: 'admin/etudiants',
    component: AdminDashboardComponent,
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    data: { section: 'etudiants' }
  },
  {
    path: 'admin/enseignants',
    component: AdminDashboardComponent,
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    data: { section: 'enseignants' }
  },
  {
    path: 'admin/entreprises',
    component: AdminDashboardComponent,
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    data: { section: 'entreprises' }
  },
  {
    path: 'admin/stages',
    component: AdminDashboardComponent,
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    data: { section: 'stages' }
  },
  { path: 'enseignant', component: EnseignantDashboardComponent, canActivate: [authGuard, roleGuard(['ENSEIGNANT', 'ADMIN'])] },
  { path: 'etudiant', component: EtudiantDashboardComponent, canActivate: [authGuard, roleGuard(['ETUDIANT', 'ADMIN'])] },
  { path: '**', redirectTo: '' }
];
