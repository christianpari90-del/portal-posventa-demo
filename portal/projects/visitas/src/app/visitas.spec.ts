import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Visitas } from './visitas';

describe('Visitas', () => {
  async function abrir() {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const pantalla = TestBed.createComponent(Visitas);
    pantalla.componentRef.setInput('clienteId', '1001');
    pantalla.detectChanges();
    const peticion = TestBed.inject(HttpTestingController).expectOne('/api/clientes/1001/visitas');
    return { pantalla, peticion, texto: () => (pantalla.nativeElement as HTMLElement).textContent };
  }

  it('muestra las visitas del cliente', async () => {
    const { pantalla, peticion, texto } = await abrir();
    peticion.flush([{ id: 'V-1', fecha: '2027-01-05', motivo: 'Revisión', tecnico: 'Cuadrilla 4' }]);
    await pantalla.whenStable();

    expect(texto()).toContain('05/01/2027');
    expect(texto()).toContain('Cuadrilla 4');
  });

  it('avisa y deja reintentar si el servicio no está', async () => {
    const { pantalla, peticion, texto } = await abrir();
    peticion.flush({ title: 'Service Unavailable', status: 503 }, { status: 503, statusText: 'x' });
    await pantalla.whenStable();

    expect(texto()).toContain('No pudimos cargar las visitas');
    (pantalla.nativeElement as HTMLElement).querySelector('button')!.click();
    pantalla.detectChanges();
    TestBed.inject(HttpTestingController).expectOne('/api/clientes/1001/visitas');
  });
});
