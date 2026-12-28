import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import type { ResumenCliente } from '../../../../contrato';
import { Resumen } from './resumen';

const COMPLETO: ResumenCliente = {
  clienteId: '1001',
  lineas: { estado: 'OK', datos: [{ numero: '900 000 101', plan: 'Plan Hogar', activa: true }] },
  recibos: { estado: 'OK', datos: [{ id: 'R-1', periodo: '2026-12', monto: 129.9, pagado: false }] },
  reclamos: { estado: 'OK', datos: [] },
  visitas: {
    estado: 'OK',
    datos: [
      { id: 'V-1', fecha: '2027-01-05', motivo: 'Revisión', tecnico: 'Cuadrilla 4' },
      { id: 'V-2', fecha: '2027-01-20', motivo: 'Cambio de router', tecnico: 'Cuadrilla 7' },
    ],
  },
};

describe('Resumen', () => {
  let pantalla: ComponentFixture<Resumen>;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    pantalla = TestBed.createComponent(Resumen);
    http = TestBed.inject(HttpTestingController);
    pantalla.componentRef.setInput('clienteId', '1001');
    pantalla.detectChanges();
    http.expectOne('/simulacion').flush({});
  });

  const texto = () => (pantalla.nativeElement as HTMLElement).textContent;
  const pedido = (id: string) => http.expectOne(`/api/clientes/${id}/resumen`);

  it('muestra las cuatro partes con una sola llamada', async () => {
    pedido('1001').flush(COMPLETO);
    await pantalla.whenStable();

    expect(texto()).toContain('900 000 101');
    expect(texto()).toContain('S/ 129.90');
    expect(texto()).toContain('Sin registros.');
    expect(texto()).toContain('05/01/2027');
    expect(texto()).not.toContain('Cambio de router');
  });

  it('si una sección no está disponible, muestra el resto', async () => {
    pedido('1001').flush({ ...COMPLETO, recibos: { estado: 'NO_DISPONIBLE', datos: [] } });
    await pantalla.whenStable();

    expect(texto()).toContain('No disponible en este momento.');
    expect(texto()).toContain('900 000 101');
  });

  it('distingue un cliente que no existe', async () => {
    pedido('1001').flush({ title: 'Not Found', status: 404 }, { status: 404, statusText: 'Not Found' });
    await pantalla.whenStable();

    expect(texto()).toContain('No existe un cliente con ese número.');
  });

  it('al cambiar de cliente cancela la petición anterior', () => {
    const primera = pedido('1001');
    pantalla.componentRef.setInput('clienteId', '1002');
    pantalla.detectChanges();

    expect(primera.cancelled).toBe(true);
    pedido('1002');
  });
});
