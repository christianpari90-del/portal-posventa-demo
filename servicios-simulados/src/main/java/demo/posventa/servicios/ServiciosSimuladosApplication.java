package demo.posventa.servicios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Hace de los cuatro microservicios del portal. Los datos son inventados y viven en memoria. */
@SpringBootApplication
public class ServiciosSimuladosApplication {
  public static void main(String[] args) {
    SpringApplication.run(ServiciosSimuladosApplication.class, args);
  }
}
