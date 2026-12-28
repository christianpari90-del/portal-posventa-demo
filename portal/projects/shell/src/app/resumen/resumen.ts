import { DatePipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { defer, map } from 'rxjs';
import type { ResumenCliente } from '../../../../contrato';
import { Seccion } from './seccion';
import { Simulador } from './simulador';

@Component({
  selector: 'pos-resumen',
  imports: [DatePipe, Seccion, Simulador],
  templateUrl: './resumen.html',
  styleUrl: './resumen.css',
})
export class Resumen {
  private readonly http = inject(HttpClient);

  readonly clienteId = input.required<string>();

  /** Una sola llamada para toda la pantalla. Si cambia el cliente, la petición anterior se cancela. */
  protected readonly resumen = rxResource({
    params: () => this.clienteId(),
    stream: ({ params: clienteId }) =>
      defer(() => {
        const inicio = performance.now();
        return this.http
          .get<ResumenCliente>(`/api/clientes/${clienteId}/resumen`)
          .pipe(map((datos) => ({ datos, ms: Math.round(performance.now() - inicio) })));
      }),
  });

  protected readonly mensajeDeError = computed(() => {
    const error = this.resumen.error();
    if (!error) return null;
    // Un recurso puede envolver el error original: se mira también su causa.
    const http = [error, error.cause].find((e) => e instanceof HttpErrorResponse);
    if (http?.status === 404) return 'No existe un cliente con ese número.';
    if (http?.status === 400) return 'El número de cliente solo puede tener dígitos.';
    return 'No pudimos cargar este cliente. Vuelve a intentarlo.';
  });
}
