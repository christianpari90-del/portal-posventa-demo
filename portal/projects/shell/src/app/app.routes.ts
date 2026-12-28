import { loadRemoteModule } from '@angular-architects/native-federation';
import { Routes } from '@angular/router';
import { Cliente } from './cliente/cliente';
import { Resumen } from './resumen/resumen';
import { ModuloNoDisponible } from './modulo-no-disponible';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'clientes/1001' },
  {
    path: 'clientes/:clienteId',
    component: Cliente,
    children: [
      { path: '', component: Resumen },
      {
        path: 'visitas',
        // Otro equipo publica este módulo por su cuenta. Si no carga, el resto del portal sigue en pie.
        loadChildren: () =>
          loadRemoteModule<{ routes: Routes }>('visitas', './routes')
            .then((m) => m.routes)
            .catch((error: unknown) => {
              console.error('No cargó el módulo de visitas', error);
              return [{ path: '', component: ModuloNoDisponible }];
            }),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
