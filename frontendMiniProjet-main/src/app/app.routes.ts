import { Routes } from '@angular/router';
import { Salles } from './salles/salles';
import { Utilisateurs } from './utilisateurs/utilisateurs';
import { Reservations } from './reservations/reservations';
import { Calendrier } from './calendrier/calendrier';
import { Login } from './login/login';
import { Register } from './register/register';
import { Home } from './home/home';
import { RoleGuard } from './service/role-guard';
import { AuthGuard } from './service/auth-guard';

export const routes: Routes = [
  // Routes publiques
  { path: 'login', component: Login },
  { path: 'register', component: Register },

  // Dashboard (ADMIN & USER)
  { path: 'home', component: Home, canActivate: [AuthGuard] },

  // Salles (ADMIN : gestion complète, USER : consultation & détails)
  { path: 'salles', component: Salles, canActivate: [AuthGuard] },

  // Calendrier global (ADMIN & USER)
  { path: 'calendrier', component: Calendrier, canActivate: [AuthGuard] },

  // Réservations (ADMIN : toutes, USER : ses propres réservations)
  { path: 'reservations', component: Reservations, canActivate: [AuthGuard] },

  // Nouvelle réservation directe (ouvre le formulaire de réservation)
  {
    path: 'nouvelle-reservation',
    component: Reservations,
    canActivate: [AuthGuard],
    data: { openNew: true },
  },

  // Gestion des utilisateurs (ADMIN uniquement)
  {
    path: 'utilisateurs',
    component: Utilisateurs,
    canActivate: [RoleGuard],
    data: { role: 'ROLE_ADMIN' },
  },

  // Route par défaut
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: '**', redirectTo: 'home' },
];
