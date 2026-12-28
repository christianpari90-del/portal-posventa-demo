package demo.posventa.servicios;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Decide cómo se porta cada servicio, para ver qué hace el BFF cuando uno va lento o se cae. */
@Component
class Simulacion {
  enum Servicio { LINEAS, RECIBOS, RECLAMOS, VISITAS }

  enum Modo { NORMAL, LENTO, CAIDO }

  private static final long MS_NORMAL = 300;
  private static final long MS_LENTO = 5_000;

  private final Map<Servicio, Modo> modos = new ConcurrentHashMap<>();

  Map<Servicio, Modo> modos() {
    var todos = new EnumMap<Servicio, Modo>(Servicio.class);
    for (var s : Servicio.values()) todos.put(s, modos.getOrDefault(s, Modo.NORMAL));
    return todos;
  }

  void cambiar(Servicio servicio, Modo modo) {
    modos.put(servicio, modo);
  }

  /** Se llama al empezar cada consulta: espera o falla según el modo. */
  void aplicar(Servicio servicio) {
    var modo = modos.getOrDefault(servicio, Modo.NORMAL);
    if (modo == Modo.CAIDO) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
    try {
      Thread.sleep(modo == Modo.LENTO ? MS_LENTO : MS_NORMAL);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
