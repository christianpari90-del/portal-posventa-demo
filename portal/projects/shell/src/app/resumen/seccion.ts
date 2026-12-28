import { Component, input } from '@angular/core';
import type { EstadoSeccion } from '../../../../contrato';

/** Una parte de la pantalla. Si su servicio no respondió, lo dice aquí y no afecta a las demás. */
@Component({
  selector: 'pos-seccion',
  template: `
    <h2>{{ titulo() }}</h2>
    @if (estado() === 'NO_DISPONIBLE') {
      <p class="aviso">No disponible en este momento.</p>
    } @else if (vacia()) {
      <p>Sin registros.</p>
    } @else {
      <ul>
        <ng-content />
      </ul>
    }
  `,
  styles: `
    :host {
      display: block;
      padding: 1.125rem 1.25rem;
      border-radius: 8px;
      background: #fff;
    }
    h2 {
      margin: 0 0 0.5rem;
      font-size: 1rem;
    }
    ul {
      margin: 0;
      padding: 0;
      list-style: none;
    }
    p {
      margin: 0;
      color: #4a5a70;
    }
    .aviso {
      padding: 0.75rem;
      background: #fff7e8;
      color: #7c3a05;
    }
  `,
})
export class Seccion {
  readonly titulo = input.required<string>();
  readonly estado = input.required<EstadoSeccion>();
  readonly vacia = input(false);
}
