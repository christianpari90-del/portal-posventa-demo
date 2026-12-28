import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'clientes/:clienteId/visitas',
    loadChildren: () => import('./visitas.routes').then((m) => m.routes),
  },
  { path: '**', redirectTo: 'clientes/1001/visitas' },
];
