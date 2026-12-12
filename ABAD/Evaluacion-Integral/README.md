# Evaluación Integral · Sistema de Pedidos con Microservicios

**Curso:** Desarrollo de Aplicaciones Empresariales Avanzado · **NRC:** 4622 · **Grupo:** 02 · **Periodo:** 2026-20

## Integrantes (orden alfabético por apellido paterno)

| Apellidos y nombres | Rol principal |
|---|---|
| Angeles, Jeremy | Arquitectura y configuración (Eureka, Gateway, Actuator) |
| Huaman Cruz, Nancy Ariadna Sofía | Reportes y supervisión de pedidos (RestClient, estadísticas, interfaz JSP y seguridad) |
| [COMPLETAR] | [COMPLETAR] |
| [COMPLETAR] | [COMPLETAR] |

## Datos del repositorio

- **Repositorio:** https://github.com/JeremyAngeles/isil-2026-ii
- **Rama evaluada:** `feature/ei-grupo-02`
- **Rama de trabajo:** `feat/ei-grupo-02-integrante3`
- **Carpeta de trabajo:** `ABAD/Evaluacion-Integral`
- **Hash inicial (commit con los 6 ZIP del docente):** `35d40768382f6dbaacc117a6824a198e83a13f5d`
- **Hash final:** [COMPLETAR al entregar con `git rev-parse HEAD`]
- **Video de sustentación:** [COMPLETAR]

> Las carpetas `Sesión 1`, `Sesión 4`, `Sesión 5`, `Sesión 12`, `Sesión 14` y `Sesión 15` son el historial del docente y no se ejecutan.
>
> La versión evaluada es la de `ABAD/Evaluacion-Integral`, construida desde los seis ZIP entregados.

## Proyectos y puertos

| Proyecto | Rol | Puerto | Context path | Registro en Eureka |
|---|---|---:|---|---|
| `discovery-server` | Eureka Server | 8761 | `/` | No (es el servidor) |
| `api-gateway` | Spring Cloud Gateway MVC | 18080 | `/` | Sí |
| `inventario-service` | Jakarta EE en WildFly (SQL Server) | 8082 | `/inventario-service` | No |
| `pedidos-service` | Spring Boot REST (MySQL) | 8085 | `/` | Sí |
| `pedidos-reportes-service` | Spring Boot REST (MySQL) | 8083 | `/pedidos-reportes-service` | Sí |
| `pedidos-web-client` | Spring MVC + JSP | 8081 | `/sistema-pedidos` | No |

## Requisitos

- Java 21 (JDK).
- Maven (cada proyecto Spring incluye Maven Wrapper `mvnw`).
- MySQL con la base `pedidosdb`.
- SQL Server (base de Inventario).
- WildFly (para `inventario-service`).
- Git.

Las versiones de Spring Boot y Spring Cloud están declaradas en el `pom.xml` de cada proyecto.

> **Nota IntelliJ:** si el IDE falla al importar con el error `ArtifactHandlerManager`, usar *Settings → Build Tools → Maven → Maven home path → Bundled (Maven 3)*. Desde terminal, `./mvnw` funciona normalmente.

## Orden de arranque

1. Bases de datos: MySQL y SQL Server.
2. Inventario (`inventario-service`) en WildFly, puerto 8082.
3. Eureka (`discovery-server`), puerto 8761.
4. `pedidos-service` (8085) y `pedidos-reportes-service` (8083).
5. `api-gateway` (18080).
6. `pedidos-web-client` (8081).

Cada proyecto Spring se ejecuta desde su carpeta con:

```bash
./mvnw spring-boot:run
```

En Windows se puede ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

Verificar que **API-GATEWAY**, **PEDIDOS-SERVICE** y **PEDIDOS-REPORTES-SERVICE** aparezcan en estado `UP` en http://localhost:8761.

## Scripts SQL

- **SQL Server (Inventario):** `inventario-service/database/01_crear_inventario.sql`, `02_reset_stock_demo.sql`, `03_agregar_precio_catalogo.sql`.
- **MySQL (Pedidos, revisión):** [COMPLETAR: ruta del script de migración de `pedido.revisado` y `pedido_revision`].

## Variables de entorno

Los valores por defecto sirven para laboratorio local. No se deben publicar credenciales reales.

| Variable | Proyecto | Uso |
|---|---|---|
| `DB_URL` | pedidos-service, pedidos-reportes-service | URL JDBC de MySQL (`pedidosdb`) |
| `DB_USERNAME` | pedidos-service, pedidos-reportes-service | Usuario de base de datos |
| `DB_PASSWORD` | pedidos-service, pedidos-reportes-service | Contraseña de base de datos |
| `INVENTARIO_URL` | pedidos-service | URL base de la API de Inventario |
| `EUREKA_URL` | gateway, pedidos, reportes | URL de Eureka (`http://localhost:8761/eureka/`) |
| `INVENTARIO_ORIGIN` | api-gateway | Origen HTTP directo de Inventario (`http://localhost:8082`) |
| `GATEWAY_URL` | pedidos-web-client | URL del Gateway (`http://localhost:18080`) |
| `PEDIDOS_OPERADOR_PASSWORD` | pedidos-web-client | Contraseña del rol operador |
| `PEDIDOS_CONSULTA_PASSWORD` | pedidos-web-client | Contraseña del rol consulta |
| `PEDIDOS_API_URL` | pedidos-reportes-service | URL base de Pedidos; por defecto `http://pedidos-service` |

## Rutas publicadas por el Gateway

Base URL: `http://localhost:18080`

| Método y ruta pública | Destino |
|---|---|
| `GET`, `POST /api/v1/pedidos` | `lb://pedidos-service` |
| `POST /api/v1/pedidos/{id}/revisiones` | `lb://pedidos-service` (ruta `pedidos-revision`) |
| `GET /api/v1/reportes/revisiones` | `lb://pedidos-reportes-service`, con reescritura a `/pedidos-reportes-service/api/v1/pedidos/revisiones` |
| `GET /api/v1/reportes/estadisticas/revisiones` | `lb://pedidos-reportes-service`, ruta específica de estadísticas |
| `GET /api/v1/reportes/**` | `lb://pedidos-reportes-service`, con reescritura hacia los endpoints históricos de reportes |
| `GET /api/v1/inventario/productos` | Inventario (HTTP directo) |
| `GET /api/v1/inventario/productos/codigo/{codigo}/stock` | Inventario (HTTP directo) |

La reserva de stock (`POST` en Inventario) **no** se publica por el Gateway: Pedidos la invoca directamente.

## Ejemplos JSON

**Registrar la revisión de un pedido:**

```http
POST http://localhost:18080/api/v1/pedidos/1/revisiones
Content-Type: application/json

{
  "observacion": "Conforme"
}
```

**Respuesta esperada:** [COMPLETAR con la respuesta real del endpoint, incluyendo código HTTP y campos devueltos].

## Actuator

Cada aplicación Spring expone `health`:

- http://localhost:8761/actuator/health
- http://localhost:18080/actuator/health
- http://localhost:8085/actuator/health
- http://localhost:8083/pedidos-reportes-service/actuator/health
- http://localhost:8081/sistema-pedidos/actuator/health

## Participación y responsabilidades individuales

### Integrante 3: Nancy Huaman Cruz

**Responsabilidad principal:** implementación de reportes y supervisión de pedidos, así como la integración del cliente web con los servicios mediante el API Gateway.

**Proyectos trabajados:**

- `pedidos-reportes-service`
- `pedidos-web-client`
- Configuración de rutas del `api-gateway` relacionadas con la consulta de estadísticas de revisiones.

**Actividades desarrolladas:**

1. Implementación del cliente HTTP `PedidosRestClient` en `pedidos-reportes-service`, utilizando `RestClient` para consumir la API de `pedidos-service`.
2. Configuración del cliente HTTP con tiempos de conexión y lectura, además del manejo de errores cuando el servicio de Pedidos no está disponible.
3. Desarrollo de la lógica de consulta y filtrado de revisiones por estado (`PENDIENTE` y `REVISADO`).
4. Implementación del cálculo de estadísticas de revisión: total de pedidos, pedidos revisados, pedidos pendientes y porcentaje de revisión.
5. Desarrollo del controlador de reportes para exponer los endpoints de consulta de revisiones y estadísticas.
6. Implementación de la comunicación desde `pedidos-web-client` hacia los endpoints de reportes mediante el API Gateway.
7. Desarrollo de la interfaz JSP de supervisión de pedidos, con información de estados, filtros, estadísticas y registro de observaciones.
8. Implementación de las restricciones de acceso mediante Spring Security, diferenciando los permisos de los roles `OPERADOR` y `CONSULTA`, manteniendo la protección CSRF.
9. Configuración de las propiedades necesarias para la comunicación entre servicios y el Gateway.

**Archivos principales desarrollados o modificados:**

- `pedidos-reportes-service/src/main/java/com/isil/edu/pe/pedidos/reportes/client/`
- `pedidos-reportes-service/src/main/java/com/isil/edu/pe/pedidos/reportes/config/PedidosRestClientConfig.java`
- `pedidos-reportes-service/src/main/java/com/isil/edu/pe/pedidos/reportes/controller/RevisionReporteController.java`
- `pedidos-reportes-service/src/main/java/com/isil/edu/pe/pedidos/reportes/service/`
- `pedidos-reportes-service/src/main/java/com/isil/edu/pe/pedidos/reportes/exception/`
- `pedidos-web-client/src/main/java/com/isil/edu/pe/spedidos/controller/SupervisionPedidoController.java`
- `pedidos-web-client/src/main/java/com/isil/edu/pe/spedidos/client/reportes/`
- `pedidos-web-client/src/main/java/com/isil/edu/pe/spedidos/service/`
- `pedidos-web-client/src/main/java/com/isil/edu/pe/spedidos/config/SecurityConfig.java`
- `pedidos-web-client/src/main/webapp/WEB-INF/views/supervision-pedidos.jsp`
- `pedidos-web-client/src/main/resources/static/css/app.css`

**Rama de trabajo:** `feat/ei-grupo-02-integrante3`.

**Commit:** [COMPLETAR con el hash y mensaje del commit].

**Pruebas y evidencias:** [COMPLETAR con las pruebas ejecutadas, capturas, resultados de Postman y evidencia de integración].

> La integración completa de los endpoints de revisión depende de la publicación y disponibilidad de los cambios correspondientes en `pedidos-service`. Las pruebas de integración deben registrarse una vez que ambos componentes estén disponibles.

## Pruebas

- **Postman:** colección y entorno en [COMPLETAR: ruta de la carpeta `postman`].
- **Java:** ejecutar `./mvnw test` dentro de cada proyecto Spring modificado.
- **Casos C1–C7:** matriz y evidencias en el informe PDF.
- **Supervisión de pedidos:** verificar el listado filtrado, las estadísticas y el registro de observaciones desde la interfaz web.
- **Seguridad:** comprobar que el rol `OPERADOR` pueda registrar revisiones y que el rol `CONSULTA` tenga acceso de lectura, sin permisos para registrar revisiones.

## Limitaciones

- Una instancia por servicio, en entorno local de laboratorio.
- `@Transactional` no revierte una llamada HTTP remota. Si la reserva en Inventario se confirma y luego falla MySQL, el stock queda reservado sin pedido. No se repite el POST de reserva ni de revisión automáticamente tras un timeout.
- Las lecturas históricas de Reportes siguen usando JDBC (deuda documentada).
- La integración de reportes y supervisión requiere que los endpoints correspondientes de `pedidos-service` estén disponibles y respeten los contratos definidos.
- Fuera de alcance: .NET, Azure, Docker, Kubernetes, Kafka, Saga/Outbox, OAuth/JWT.
- [COMPLETAR con las limitaciones que encuentren los demás integrantes].
