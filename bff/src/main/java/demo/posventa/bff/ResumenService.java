package demo.posventa.bff;

import demo.posventa.bff.contrato.EstadoSeccion;
import demo.posventa.bff.contrato.ResumenCliente;
import demo.posventa.bff.contrato.SeccionLineas;
import demo.posventa.bff.contrato.SeccionReclamos;
import demo.posventa.bff.contrato.SeccionRecibos;
import demo.posventa.bff.contrato.SeccionVisitas;
import demo.posventa.bff.contrato.Visita;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Junta las cuatro partes de la pantalla. No tiene reglas de negocio: esas viven en cada microservicio. */
@Service
class ResumenService {
  private static final Logger LOG = LoggerFactory.getLogger(ResumenService.class);

  private final ServiciosClient servicios;

  ResumenService(ServiciosClient servicios) {
    this.servicios = servicios;
  }

  /** Pide las cuatro partes a la vez, cada una en un hilo virtual: el total es el de la más lenta, no la suma. */
  ResumenCliente resumen(String clienteId) {
    try (var hilos = Executors.newVirtualThreadPerTaskExecutor()) {
      var lineas = hilos.submit(() -> servicios.lineas(clienteId));
      var recibos = hilos.submit(() -> servicios.recibos(clienteId));
      var reclamos = hilos.submit(() -> servicios.reclamos(clienteId));
      var visitas = hilos.submit(() -> visitas(clienteId));
      return new ResumenCliente(
          clienteId,
          seccion(lineas, SeccionLineas::new),
          seccion(recibos, SeccionRecibos::new),
          seccion(reclamos, SeccionReclamos::new),
          seccion(visitas, SeccionVisitas::new));
    }
  }

  List<Visita> visitas(String clienteId) {
    return servicios.visitas(clienteId).stream().sorted(Comparator.comparing(Visita::getFecha)).toList();
  }

  /** Espera una parte. Si su servicio no está disponible, la sección sale vacía y marcada, sin tumbar la pantalla. */
  private static <T, S> S seccion(Future<List<T>> parte, BiFunction<EstadoSeccion, List<T>, S> crear) {
    try {
      return crear.apply(EstadoSeccion.OK, parte.get());
    } catch (ExecutionException e) {
      if (e.getCause() instanceof ServicioNoDisponibleException falla) {
        LOG.warn("{} ({})", falla.getMessage(), falla.getCause().getClass().getSimpleName());
        return crear.apply(EstadoSeccion.NO_DISPONIBLE, List.of());
      }
      if (e.getCause() instanceof RuntimeException otra) throw otra;
      throw new IllegalStateException(e.getCause());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException(e);
    }
  }
}
