package demo.posventa.bff;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import demo.posventa.bff.contrato.EstadoSeccion;
import demo.posventa.bff.contrato.Linea;
import demo.posventa.bff.contrato.Visita;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.Answer;

class ResumenServiceTest {
  private final ServiciosClient servicios = mock(ServiciosClient.class);
  private final ResumenService resumen = new ResumenService(servicios);

  @Test
  void pideLasCuatroPartesALaVez() {
    // Cada servicio espera a que los otros tres hayan empezado. Si se pidieran uno por uno, ninguno terminaría bien.
    var empezaron = new CountDownLatch(4);
    Answer<List<?>> espera = i -> {
      empezaron.countDown();
      if (!empezaron.await(3, TimeUnit.SECONDS)) throw new IllegalStateException("no fueron en paralelo");
      return List.of();
    };
    when(servicios.lineas(any())).thenAnswer(espera);
    when(servicios.recibos(any())).thenAnswer(espera);
    when(servicios.reclamos(any())).thenAnswer(espera);
    when(servicios.visitas(any())).thenAnswer(espera);

    assertThat(resumen.resumen("1001").getLineas().getEstado()).isEqualTo(EstadoSeccion.OK);
  }

  @Test
  void siUnServicioFallaMuestraElResto() {
    when(servicios.lineas("1001")).thenReturn(List.of(new Linea("900 000 101", "Plan Hogar", true)));
    when(servicios.recibos("1001")).thenThrow(new ServicioNoDisponibleException("recibos", new RuntimeException()));

    var r = resumen.resumen("1001");

    assertThat(r.getRecibos().getEstado()).isEqualTo(EstadoSeccion.NO_DISPONIBLE);
    assertThat(r.getRecibos().getDatos()).isEmpty();
    assertThat(r.getLineas().getEstado()).isEqualTo(EstadoSeccion.OK);
    assertThat(r.getLineas().getDatos()).hasSize(1);
  }

  @Test
  void unClienteQueNoExisteNoEsUnaSeccionCaida() {
    when(servicios.lineas("9999")).thenThrow(new ClienteNoEncontradoException("9999"));

    assertThatThrownBy(() -> resumen.resumen("9999")).isInstanceOf(ClienteNoEncontradoException.class);
  }

  @Test
  void ordenaLasVisitasPorFecha() {
    var lejana = new Visita("V-2", LocalDate.of(2027, 1, 20), "Cambio de router", "Cuadrilla 7");
    var proxima = new Visita("V-1", LocalDate.of(2027, 1, 5), "Revisión", "Cuadrilla 4");
    when(servicios.visitas("1001")).thenReturn(List.of(lejana, proxima));

    assertThat(resumen.visitas("1001")).containsExactly(proxima, lejana);
  }
}
