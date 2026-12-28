package demo.posventa.bff;

import demo.posventa.bff.contrato.ClientesApi;
import demo.posventa.bff.contrato.ResumenCliente;
import demo.posventa.bff.contrato.Visita;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

/** Las rutas y las validaciones vienen de ClientesApi, generada desde contratos/bff.openapi.yaml. */
@RestController
class ClientesController implements ClientesApi {
  private final ResumenService resumen;

  ClientesController(ResumenService resumen) {
    this.resumen = resumen;
  }

  @Override
  public ResponseEntity<ResumenCliente> obtenerResumen(String clienteId) {
    return ResponseEntity.ok(resumen.resumen(clienteId));
  }

  @Override
  public ResponseEntity<List<Visita>> listarVisitas(String clienteId) {
    return ResponseEntity.ok(resumen.visitas(clienteId));
  }

  /** El contrato valida el id con una expresión regular. Sin esto, Spring respondería 500 en lugar de 400. */
  @ExceptionHandler
  ProblemDetail pedidoInvalido(ConstraintViolationException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "El número de cliente no es válido");
  }

  @ExceptionHandler
  ProblemDetail noEncontrado(ClienteNoEncontradoException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
  }

  @ExceptionHandler
  ProblemDetail noDisponible(ServicioNoDisponibleException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
  }
}
