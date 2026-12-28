package demo.posventa.bff;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("servicios")
record ServiciosProperties(String url, Duration esperaConexion, Duration esperaRespuesta) {}
