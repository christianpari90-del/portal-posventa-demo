import { Component, input } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

/** Marco de un cliente: su número y las pestañas. Cada pestaña puede venir de un micro frontend distinto. */
@Component({
  selector: 'pos-cliente',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <h1>Cliente {{ clienteId() }}</h1>
    <nav aria-label="Secciones del cliente">
      <a
        [routerLink]="['/clientes', clienteId()]"
        routerLinkActive="activa"
        ariaCurrentWhenActive="page"
        [routerLinkActiveOptions]="{ exact: true }"
        >Resumen</a
      >
      <a
        [routerLink]="['/clientes', clienteId(), 'visitas']"
        routerLinkActive="activa"
        ariaCurrentWhenActive="page"
        >Visitas técnicas</a
      >
    </nav>
    <router-outlet />
  `,
  styles: `
    h1 {
      margin: 0 0 0.75rem;
      font-size: 1.75rem;
    }
    nav {
      display: flex;
      gap: 1.5rem;
      margin-bottom: 1.5rem;
      border-bottom: 1px solid #cdd5df;
    }
    a {
      padding: 0.625rem 0;
      border-bottom: 3px solid transparent;
      color: #4a5a70;
      text-decoration: none;
    }
    a.activa {
      border-color: #14213d;
      color: #14213d;
      font-weight: 600;
    }
  `,
})
export class Cliente {
  readonly clienteId = input.required<string>();
}
