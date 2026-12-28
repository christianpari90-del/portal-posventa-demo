import { DatePipe } from '@angular/common';
import { httpResource } from '@angular/common/http';
import { Component, input } from '@angular/core';
import type { Visita } from '../../../contrato';

@Component({
  selector: 'vis-visitas',
  imports: [DatePipe],
  templateUrl: './visitas.html',
  styleUrl: './visitas.css',
})
export class Visitas {
  /** Llega desde la ruta: clientes/:clienteId/visitas. */
  readonly clienteId = input.required<string>();

  // Si cambia el cliente, se vuelve a pedir solo, y la petición anterior se cancela.
  protected readonly visitas = httpResource<Visita[]>(() => `/api/clientes/${this.clienteId()}/visitas`);
}
