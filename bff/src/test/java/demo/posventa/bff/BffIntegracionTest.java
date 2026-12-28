package demo.posventa.bff;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/** El BFF completo contra cuatro servicios HTTP falsos (WireMock): tiempos, fallos y circuit breaker de verdad. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD) // circuitos limpios en cada prueba
class BffIntegracionTest {
  @RegisterExtension
  static WireMockExtension servicios = WireMockExtension.newInstance().options(options().dynamicPort()).build();

  @DynamicPropertySource
  static void propiedades(DynamicPropertyRegistry registro) {
    registro.add("servicios.url", servicios::baseUrl);
  }

  @Autowired MockMvc mvc;

  @BeforeEach
  void todoFunciona() {
    responder("lineas", "[{\"numero\":\"900 000 101\",\"plan\":\"Plan Hogar\",\"activa\":true}]");
    responder("recibos", "[{\"id\":\"R-1\",\"periodo\":\"2026-12\",\"monto\":129.90,\"pagado\":false}]");
    responder("reclamos", "[{\"id\":\"C-1\",\"motivo\":\"Sin señal\",\"estado\":\"EN_REVISION\"}]");
    responder("visitas", "[{\"id\":\"V-1\",\"fecha\":\"2027-01-05\",\"motivo\":\"Revisión\",\"tecnico\":\"Cuadrilla 4\"}]");
  }

  @Test
  void respondeConLaFormaDelContrato() throws Exception {
    resumen("1001")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.clienteId").value("1001"))
        .andExpect(jsonPath("$.lineas.estado").value("OK"))
        .andExpect(jsonPath("$.recibos.datos[0].monto").value(129.90))
        .andExpect(jsonPath("$.reclamos.datos[0].estado").value("EN_REVISION"))
        .andExpect(jsonPath("$.visitas.datos[0].fecha").value("2027-01-05"));
  }

  @Test
  void unServicioLentoNoDetieneLaPantalla() throws Exception {
    servicios.stubFor(get(urlEqualTo("/recibos/1001")).willReturn(okJson("[]").withFixedDelay(5_000)));

    var inicio = System.nanoTime();
    resumen("1001")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.recibos.estado").value("NO_DISPONIBLE"))
        .andExpect(jsonPath("$.lineas.estado").value("OK"));

    assertThat(Duration.ofNanos(System.nanoTime() - inicio)).isLessThan(Duration.ofSeconds(3));
  }

  @Test
  void trasVariasFallasDejaDeLlamarAlServicio() throws Exception {
    servicios.stubFor(get(urlEqualTo("/recibos/1001")).willReturn(aResponse().withStatus(500)));

    for (int i = 0; i < 8; i++) resumen("1001").andExpect(jsonPath("$.recibos.estado").value("NO_DISPONIBLE"));

    // A las 5 fallas se abre el circuito de recibos. Los otros servicios se siguen llamando siempre.
    servicios.verify(5, getRequestedFor(urlEqualTo("/recibos/1001")));
    servicios.verify(8, getRequestedFor(urlEqualTo("/lineas/1001")));
  }

  @Test
  void unClienteDesconocidoResponde404() throws Exception {
    servicios.stubFor(get(urlEqualTo("/lineas/9999")).willReturn(aResponse().withStatus(404)));
    for (var s : new String[] {"recibos", "reclamos", "visitas"}) {
      servicios.stubFor(get(urlEqualTo("/" + s + "/9999")).willReturn(okJson("[]")));
    }

    resumen("9999").andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value("No existe el cliente 9999"));
  }

  @Test
  void unIdQueNoCumpleElContratoResponde400SinLlamarANadie() throws Exception {
    resumen("abc").andExpect(status().isBadRequest());

    servicios.verify(0, getRequestedFor(urlEqualTo("/lineas/abc")));
  }

  @Test
  void sinElServicioDeVisitasSuListaResponde503() throws Exception {
    servicios.stubFor(get(urlEqualTo("/visitas/1001")).willReturn(aResponse().withStatus(500)));

    mvc.perform(MockMvcRequestBuilders.get("/api/clientes/1001/visitas"))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.detail").value("El servicio de visitas no está disponible"));
  }

  private ResultActions resumen(String clienteId) throws Exception {
    return mvc.perform(MockMvcRequestBuilders.get("/api/clientes/{id}/resumen", clienteId));
  }

  private static void responder(String servicio, String json) {
    servicios.stubFor(get(urlEqualTo("/" + servicio + "/1001")).willReturn(okJson(json)));
  }
}
