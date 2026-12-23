import { Routes } from '@angular/router';
import { HomeComponent } from './features/home/home.component';
import { LoginComponent } from './features/auth/login.component';
import { AdminDashboardComponent } from './features/admin/admin-dashboard.component';
import { EnseignantPlaceholderComponent } from './features/enseignant/enseignant-placeholder.component';
import { EtudiantPlaceholderComponent } from './features/etudiant/etudiant-placeholder.component';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'admin', component: AdminDashboardComponent, canActivate: [authGuard, roleGuard(['ADMIN'])] },
  { path: 'enseignant', component: EnseignantPlaceholderComponent, canActivate: [authGuard, roleGuard(['ENSEIGNANT', 'ADMIN'])] },
  { path: 'etudiant', component: EtudiantPlaceholderComponent, canActivate: [authGuard, roleGuard(['ETUDIANT', 'ADMIN'])] },
  { path: '**', redirectTo: '' }
];
