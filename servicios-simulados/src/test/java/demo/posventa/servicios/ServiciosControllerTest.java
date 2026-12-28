package demo.posventa.servicios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ServiciosController.class)
@Import(Simulacion.class)
class ServiciosControllerTest {
  @Autowired MockMvc mvc;

  @Test
  void unServicioCaidoResponde503YLosDemasSiguen() throws Exception {
    mvc.perform(put("/simulacion/RECIBOS/CAIDO")).andExpect(jsonPath("$.RECIBOS").value("CAIDO"));
    mvc.perform(get("/recibos/1001")).andExpect(status().isServiceUnavailable());
    mvc.perform(get("/lineas/1001")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
  }

  @Test
  void unClienteDesconocidoResponde404() throws Exception {
    mvc.perform(get("/lineas/9999")).andExpect(status().isNotFound());
  }
}
