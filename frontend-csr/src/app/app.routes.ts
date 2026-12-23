import { Routes } from '@angular/router';
import { HomeComponent } from './features/home/home.component';
import { LoginComponent } from './features/auth/login.component';
import { AdminPlaceholderComponent } from './features/admin/admin-placeholder.component';
import { EnseignantPlaceholderComponent } from './features/enseignant/enseignant-placeholder.component';
import { EtudiantPlaceholderComponent } from './features/etudiant/etudiant-placeholder.component';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'admin', component: AdminPlaceholderComponent, canActivate: [authGuard, roleGuard(['ADMIN'])] },
  { path: 'enseignant', component: EnseignantPlaceholderComponent, canActivate: [authGuard, roleGuard(['ENSEIGNANT', 'ADMIN'])] },
  { path: 'etudiant', component: EtudiantPlaceholderComponent, canActivate: [authGuard, roleGuard(['ETUDIANT', 'ADMIN'])] },
  { path: '**', redirectTo: '' }
];
