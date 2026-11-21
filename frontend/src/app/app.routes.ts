import { Routes } from '@angular/router';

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
    loadComponent: () => import('./pages/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },
  {
    path: 'profile',
    loadComponent: () => import('./pages/profile/profile.component').then(m => m.ProfileComponent)
  },
  {
    path: 'payouts',
    loadComponent: () => import('./pages/payouts/payouts.component').then(m => m.PayoutsComponent)
  },
  {
    path: 'help',
    loadComponent: () => import('./pages/help/help.component').then(m => m.HelpComponent)
  },
  {
    path: 'events/create',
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
