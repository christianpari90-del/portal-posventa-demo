import { Component } from '@angular/core';

@Component({
  selector: 'pos-modulo-no-disponible',
  template: `
    <div role="alert">
      <p>Esta parte del portal no está disponible en este momento. Puedes seguir usando las demás.</p>
      <button type="button" (click)="recargar()">Volver a intentar</button>
    </div>
  `,
  styles: `
    div {
      padding: 1rem;
      border-left: 4px solid #b45309;
      background: #fff7e8;
    }
    p {
      margin: 0 0 0.75rem;
    }
    button {
      min-height: 2.75rem;
      padding: 0 1rem;
      border: 1px solid #14213d;
      border-radius: 6px;
      background: #fff;
      color: #14213d;
      font: inherit;
      cursor: pointer;
    }
  `,
})
export class ModuloNoDisponible {
  protected recargar() {
    location.reload();
  }
}
