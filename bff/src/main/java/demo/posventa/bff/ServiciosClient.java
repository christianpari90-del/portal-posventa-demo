package demo.posventa.bff;

import demo.posventa.bff.contrato.Linea;
import demo.posventa.bff.contrato.Reclamo;
import demo.posventa.bff.contrato.Recibo;
import demo.posventa.bff.contrato.Visita;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Habla con los cuatro microservicios. Cada llamada tiene un tiempo máximo y su propio circuit breaker: si un servicio
 * falla varias veces seguidas, se deja de llamar unos segundos para no gastar tiempo ni empeorar su caída.
 */
@Component
class ServiciosClient {
  private final RestClient http;
  private final CircuitBreakerRegistry circuitos;

  ServiciosClient(RestClient.Builder builder, ServiciosProperties propiedades) {
    var cliente = HttpClient.newBuilder().connectTimeout(propiedades.esperaConexion()).build();
    var fabrica = new JdkClientHttpRequestFactory(cliente);
    fabrica.setReadTimeout(propiedades.esperaRespuesta());
    this.http = builder.baseUrl(propiedades.url()).requestFactory(fabrica).build();
    this.circuitos = CircuitBreakerRegistry.of(CircuitBreakerConfig.custom()
        .slidingWindowSize(10)
        .minimumNumberOfCalls(5)
        .failureRateThreshold(50)
        .waitDurationInOpenState(Duration.ofSeconds(10))
        .permittedNumberOfCallsInHalfOpenState(2)
        // Un 404 es una respuesta válida («ese cliente no existe»), no una falla del servicio.
        .ignoreExceptions(HttpClientErrorException.NotFound.class)
        .build());
  }

  List<Linea> lineas(String clienteId) {
    try {
      return pedir("lineas", clienteId, new ParameterizedTypeReference<>() {});
    } catch (HttpClientErrorException.NotFound e) {
      throw new ClienteNoEncontradoException(clienteId);
    }
  }

  List<Recibo> recibos(String clienteId) {
    return pedir("recibos", clienteId, new ParameterizedTypeReference<>() {});
  }

  List<Reclamo> reclamos(String clienteId) {
    return pedir("reclamos", clienteId, new ParameterizedTypeReference<>() {});
  }

  List<Visita> visitas(String clienteId) {
    return pedir("visitas", clienteId, new ParameterizedTypeReference<>() {});
  }

  private <T> List<T> pedir(String servicio, String clienteId, ParameterizedTypeReference<List<T>> tipo) {
    try {
      return circuitos.circuitBreaker(servicio).executeSupplier(
          () -> http.get().uri("/{servicio}/{clienteId}", servicio, clienteId).retrieve().body(tipo));
    } catch (HttpClientErrorException.NotFound e) {
      throw e;
    } catch (RestClientException | CallNotPermittedException e) {
      throw new ServicioNoDisponibleException(servicio, e);
    }
  }
}
