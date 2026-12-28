package demo.posventa.servicios;

import demo.posventa.servicios.Simulacion.Modo;
import demo.posventa.servicios.Simulacion.Servicio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class ServiciosController {
  record Linea(String numero, String plan, boolean activa) {}

  record Recibo(String id, String periodo, BigDecimal monto, boolean pagado) {}

  record Reclamo(String id, String motivo, String estado) {}

  record Visita(String id, LocalDate fecha, String motivo, String tecnico) {}

  private static final Map<String, List<Linea>> LINEAS = Map.of(
      "1001", List.of(new Linea("900 000 101", "Plan Hogar 200 Mbps", true), new Linea("900 000 102", "Plan Móvil 30 GB", true)),
      "1002", List.of(new Linea("900 000 201", "Plan Móvil 10 GB", false)));

  private static final Map<String, List<Recibo>> RECIBOS = Map.of(
      "1001", List.of(new Recibo("R-501", "2026-12", new BigDecimal("129.90"), false), new Recibo("R-478", "2026-11", new BigDecimal("129.90"), true)),
      "1002", List.of(new Recibo("R-512", "2026-12", new BigDecimal("39.90"), false)));

  private static final Map<String, List<Reclamo>> RECLAMOS = Map.of(
      "1001", List.of(new Reclamo("C-77", "Internet intermitente por las noches", "EN_REVISION")));

  private final Simulacion simulacion;

  ServiciosController(Simulacion simulacion) {
    this.simulacion = simulacion;
  }

  /** El servicio de líneas es el dueño del cliente: si no lo conoce, responde 404. */
  @GetMapping("/lineas/{clienteId}")
  List<Linea> lineas(@PathVariable String clienteId) {
    simulacion.aplicar(Servicio.LINEAS);
    var lineas = LINEAS.get(clienteId);
    if (lineas == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    return lineas;
  }

  @GetMapping("/recibos/{clienteId}")
  List<Recibo> recibos(@PathVariable String clienteId) {
    simulacion.aplicar(Servicio.RECIBOS);
    return RECIBOS.getOrDefault(clienteId, List.of());
  }

  @GetMapping("/reclamos/{clienteId}")
  List<Reclamo> reclamos(@PathVariable String clienteId) {
    simulacion.aplicar(Servicio.RECLAMOS);
    return RECLAMOS.getOrDefault(clienteId, List.of());
  }

  @GetMapping("/visitas/{clienteId}")
  List<Visita> visitas(@PathVariable String clienteId) {
    simulacion.aplicar(Servicio.VISITAS);
    if (!clienteId.equals("1001")) return List.of();
    var hoy = LocalDate.now();
    // Desordenadas a propósito: ordenarlas para la pantalla es trabajo del BFF.
    return List.of(
        new Visita("V-32", hoy.plusDays(9), "Cambio de router", "Cuadrilla 7"),
        new Visita("V-31", hoy.plusDays(2), "Revisión de la señal", "Cuadrilla 4"));
  }

  @GetMapping("/simulacion")
  Map<Servicio, Modo> verSimulacion() {
    return simulacion.modos();
  }

  @PutMapping("/simulacion/{servicio}/{modo}")
  Map<Servicio, Modo> cambiarSimulacion(@PathVariable Servicio servicio, @PathVariable Modo modo) {
    simulacion.cambiar(servicio, modo);
    return simulacion.modos();
  }
}
