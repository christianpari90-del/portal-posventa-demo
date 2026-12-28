# Portal de posventa: demostración con Java, Angular y micro frontends

Un asesor abre la ficha de un cliente y ve sus líneas, recibos, reclamos y visitas técnicas. Cada parte vive en un
microservicio distinto. Un **BFF en Java** las pide a la vez y responde en una sola llamada; la pantalla es **Angular** y
la pestaña de visitas es un **micro frontend** que se publica por separado.

> **Qué es y qué no es.** Es un proyecto de demostración de diciembre de 2026. El código lo escribió una IA (Claude Code). No es
> un trabajo para un cliente ni está en producción. Los datos son inventados y los cuatro microservicios son simulados.

![Resumen de un cliente con la sección de recibos no disponible](docs/resumen-con-falla.png)

## El problema

Si la pantalla llama a cuatro servicios uno tras otro, el asesor espera la suma de todos. Y si uno falla, se queda sin nada.

| Situación | Resultado medido en local |
| --- | --- |
| Los cuatro servicios tardan 300 ms | El BFF responde en unos 330 ms, no en 1.200 |
| Recibos tarda 5 segundos | Responde en unos 820 ms; recibos sale «No disponible» y el resto se ve |
| Recibos falla varias veces seguidas | El circuito se abre y deja de llamarlo por 10 segundos |
| El micro frontend de visitas no carga | Esa pestaña avisa; el resumen sigue funcionando |

## Cómo está hecho

```mermaid
flowchart LR
  Shell["Shell Angular :4200"] -->|Native Federation| Visitas["Micro frontend de visitas :4201"]
  Shell -->|"/api"| BFF["BFF Spring Boot :8080"]
  Visitas -->|"/api"| BFF
  BFF --> L[Líneas]
  BFF --> R[Recibos]
  BFF --> C[Reclamos]
  BFF --> V[Visitas]
```

| Decisión | Por qué | Dónde |
| --- | --- | --- |
| BFF sin reglas de negocio | Solo junta y da forma; las reglas son de cada servicio | [`ResumenService`](bff/src/main/java/demo/posventa/bff/ResumenService.java) |
| Hilos virtuales | Esperar a cuatro servicios casi no cuesta, y el código se lee de arriba abajo | [`ResumenService`](bff/src/main/java/demo/posventa/bff/ResumenService.java) |
| Tiempo máximo y circuit breaker por servicio | Uno lento no puede arrastrar a los demás | [`ServiciosClient`](bff/src/main/java/demo/posventa/bff/ServiciosClient.java) |
| Contrato OpenAPI primero | De él salen la interfaz de Java y los tipos de TypeScript: si cambia, el código que quedó viejo no compila | [`contratos/bff.openapi.yaml`](contratos/bff.openapi.yaml) |
| Native Federation | Es la federación de módulos para el compilador actual de Angular (esbuild); la clásica depende de Webpack | [`federation.config.mjs`](portal/projects/visitas/federation.config.mjs) |
| El remoto publica rutas, no un componente | El shell no necesita saber qué hay dentro | [`app.routes.ts`](portal/projects/shell/src/app/app.routes.ts) |

## Cómo se ejecuta

Hace falta JDK 21 o superior y Node.js 24. En Windows, `./iniciar.ps1` abre todo. A mano, cada línea en su terminal:

```sh
./mvnw -pl servicios-simulados spring-boot:run
./mvnw -pl bff spring-boot:run
cd portal && npm ci && npm run start:visitas
cd portal && npm run start:shell
```

Después, `http://localhost:4200`. Hay dos clientes: `1001` y `1002`. Abajo de la ficha se puede poner cada servicio lento
o caído, para ver qué hace el BFF.

## Pruebas

```sh
./mvnw verify            # 12 pruebas de Java: JUnit, Mockito y WireMock
cd portal && npm test    # 6 pruebas de Angular con Vitest
```

Las de integración levantan el BFF contra servicios HTTP falsos y comprueban tiempos, fallas y circuit breaker reales. En
cada cambio, GitHub Actions corre todo con Java 21 y 25.

## Lo que falta para producción

- **Seguridad:** no hay inicio de sesión. Haría falta OAuth 2.0 con la sesión en una cookie HttpOnly, y que cada servicio
  valide que esa persona puede ver a ese cliente.
- **Límite de llamadas simultáneas por servicio:** los hilos virtuales no ponen un tope por sí solos.
- **Observabilidad:** métricas y trazas entre el BFF y los servicios.
- **Despliegue:** contenedores, y la dirección del micro frontend según el ambiente.
