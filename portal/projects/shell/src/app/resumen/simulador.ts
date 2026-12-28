import { HttpClient, httpResource } from '@angular/common/http';
import { Component, inject, output } from '@angular/core';

type Servicio = 'LINEAS' | 'RECIBOS' | 'RECLAMOS' | 'VISITAS';
type Modo = 'NORMAL' | 'LENTO' | 'CAIDO';

/** Herramienta de la demostración: cambia cómo se porta cada microservicio para ver qué hace el BFF. */
@Component({
  selector: 'pos-simulador',
  template: `
    <fieldset>
      <legend>Simular fallas en los servicios</legend>
      @for (s of servicios; track s.id) {
        <label>
          {{ s.nombre }}
          <select #modo (change)="cambiar(s.id, modo.value)">
            @for (m of modos; track m.id) {
              <option [value]="m.id" [selected]="actual.value()?.[s.id] === m.id">{{ m.nombre }}</option>
            }
          </select>
        </label>
      }
    </fieldset>
  `,
  styles: `
    fieldset {
      display: flex;
      flex-wrap: wrap;
      gap: 0.75rem 1.5rem;
      margin: 2rem 0 0;
      padding: 1rem 1.25rem;
      border: 1px dashed #8a99ad;
      border-radius: 8px;
    }
    legend {
      padding: 0 0.5rem;
      font-weight: 600;
    }
    label {
      display: grid;
      gap: 0.25rem;
    }
    select {
      min-width: 9rem;
      min-height: 2.75rem;
      padding: 0 0.5rem;
      border: 1px solid #8a99ad;
      border-radius: 6px;
      background: #fff;
      color: inherit;
      font: inherit;
    }
  `,
})
export class Simulador {
  private readonly http = inject(HttpClient);

  readonly cambio = output();

  protected readonly servicios: { id: Servicio; nombre: string }[] = [
    { id: 'LINEAS', nombre: 'Líneas' },
    { id: 'RECIBOS', nombre: 'Recibos' },
    { id: 'RECLAMOS', nombre: 'Reclamos' },
    { id: 'VISITAS', nombre: 'Visitas' },
  ];
  protected readonly modos: { id: Modo; nombre: string }[] = [
    { id: 'NORMAL', nombre: 'Normal' },
    { id: 'LENTO', nombre: 'Lento (5 s)' },
    { id: 'CAIDO', nombre: 'Caído' },
  ];
  protected readonly actual = httpResource<Record<Servicio, Modo>>(() => '/simulacion', {
    defaultValue: { LINEAS: 'NORMAL', RECIBOS: 'NORMAL', RECLAMOS: 'NORMAL', VISITAS: 'NORMAL' },
  });

  protected cambiar(servicio: Servicio, modo: string) {
    this.http.put(`/simulacion/${servicio}/${modo}`, null).subscribe(() => this.cambio.emit());
  }
}
