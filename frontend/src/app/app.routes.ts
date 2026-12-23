import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./pages/home/home.component').then(m => m.HomeComponent)
  },
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./pages/register/register.component').then(m => m.RegisterComponent)
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },
  {
    path: 'profile',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/profile/profile.component').then(m => m.ProfileComponent)
  },
  {
    path: 'help',
    loadComponent: () => import('./pages/help/help.component').then(m => m.HelpComponent)
  },
  {
    path: 'events/create',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/create-event/create-event.component').then(m => m.CreateEventComponent)
  },
  {
    path: 'events/:id',
    loadComponent: () => import('./pages/event-detail/event-detail.component').then(m => m.EventDetailComponent)
  },
  {
    path: 'contribute/:eventId',
    loadComponent: () => import('./pages/contribute/contribute.component').then(m => m.ContributeComponent)
  },
  {
    path: 'contribute/:eventId/:itemId',
    loadComponent: () => import('./pages/contribute/contribute.component').then(m => m.ContributeComponent)
  },
  {
    path: 'rsvp/:eventId',
    loadComponent: () => import('./pages/rsvp/rsvp.component').then(m => m.RsvpComponent)
  },
  {
    path: 'contribution-success',
    loadComponent: () => import('./pages/contribution-success/contribution-success.component').then(m => m.ContributionSuccessComponent)
  },
  {
    path: '**',
    redirectTo: ''
  }
];
