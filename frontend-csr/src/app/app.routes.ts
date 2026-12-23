import { Routes } from '@angular/router';
import { HomeComponent } from './features/home/home.component';
import { AdminPlaceholderComponent } from './features/admin/admin-placeholder.component';
import { EnseignantPlaceholderComponent } from './features/enseignant/enseignant-placeholder.component';
import { EtudiantPlaceholderComponent } from './features/etudiant/etudiant-placeholder.component';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'admin', component: AdminPlaceholderComponent },
  { path: 'enseignant', component: EnseignantPlaceholderComponent },
  { path: 'etudiant', component: EtudiantPlaceholderComponent },
  { path: '**', redirectTo: '' }
];
