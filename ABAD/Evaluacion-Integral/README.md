# Evaluación Integral · Sistema de Pedidos con Microservicios

**Curso:** Desarrollo de Aplicaciones Empresariales Avanzado · **NRC:** 4622 · **Grupo:** 02 · **Periodo:** 2026-20

## Integrantes (orden alfabético por apellido paterno)

| Apellidos y nombres | Rol principal |
|---|---|
| Angeles, Jeremy | Arquitectura y configuración (Eureka, Gateway y Actuator). |
| Huaman Cruz, Nancy Ariadna Sofía | Reportes y supervisión de pedidos (RestClient, estadísticas, interfaz JSP y seguridad). |
| Sulca, Elias | Backend y revisión de pedidos (migración, transacciones, endpoints REST y pruebas JUnit). |
| [COMPLETAR] | [COMPLETAR] |

## Datos del repositorio

- **Repositorio:** https://github.com/JeremyAngeles/isil-2026-ii
- **Rama evaluada:** `feature/ei-grupo-02`
- **Rama de trabajo del integrante 3:** `feat/ei-grupo-02-integrante3`
- **Carpeta de trabajo:** `ABAD/Evaluacion-Integral`
- **Hash inicial (commit con los 6 ZIP del docente):** `35d40768382f6dbaacc117a6824a198e83a13f5d`
- **Hash final:** [COMPLETAR al entregar con `git rev-parse HEAD`]
- **Video de sustentación:** [COMPLETAR]

> Las carpetas `Sesión 1`, `Sesión 4`, `Sesión 5`, `Sesión 12`, `Sesión 14` y `Sesión 15` corresponden al historial del docente y no se ejecutan. La versión evaluada es la de `ABAD/Evaluacion-Integral`, construida desde los seis ZIP entregados.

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
- MySQL con la base de datos `pedidosdb`.
- SQL Server (base de datos de Inventario).
- WildFly (para `inventario-service`).
- Git.

Las versiones de Spring Boot y Spring Cloud están declaradas en el `pom.xml` de cada proyecto.

> **Nota IntelliJ:** si el IDE falla al importar con el error `ArtifactHandlerManager`, usar *Settings → Build Tools → Maven → Maven home path → Bundled (Maven 3)*. Desde terminal, `./mvnw` funciona normalmente.

## Orden de arranque

1. Iniciar las bases de datos MySQL y SQL Server.
2. Desplegar `inventario-service` en WildFly, puerto 8082.
3. Ejecutar `discovery-server` (Eureka), puerto 8761.
4. Ejecutar `pedidos-service` (8085) y `pedidos-reportes-service` (8083).
5. Ejecutar `api-gateway` (18080).
6. Ejecutar `pedidos-web-client` (8081).

Cada proyecto Spring se ejecuta desde su carpeta con:

```bash
./mvnw spring-boot:run
```

En Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Verificar que **API-GATEWAY**, **PEDIDOS-SERVICE** y **PEDIDOS-REPORTES-SERVICE** aparezcan en estado `UP` en http://localhost:8761.

## Scripts SQL

- **SQL Server (Inventario):** `inventario-service/database/01_crear_inventario.sql`, `02_reset_stock_demo.sql` y `03_agregar_precio_catalogo.sql`.
- **MySQL (Pedidos y revisión):** [COMPLETAR: indicar la ruta del script de migración que agrega `pedido.revisado` y crea `pedido_revision`].

## Variables de entorno

Los valores por defecto sirven para el laboratorio local. No se deben publicar credenciales reales.

| Variable | Proyecto | Uso |
|---|---|---|
| `DB_URL` | `pedidos-service`, `pedidos-reportes-service` | URL JDBC de MySQL (`pedidosdb`). |
| `DB_USERNAME` | `pedidos-service`, `pedidos-reportes-service` | Usuario de la base de datos. |
| `DB_PASSWORD` | `pedidos-service`, `pedidos-reportes-service` | Contraseña de la base de datos. |
| `INVENTARIO_URL` | `pedidos-service` | URL base de la API de Inventario. |
| `EUREKA_URL` | Gateway, Pedidos y Reportes | URL de Eureka (`http://localhost:8761/eureka/`). |
| `INVENTARIO_ORIGIN` | `api-gateway` | Origen HTTP directo de Inventario (`http://localhost:8082`). |
| `GATEWAY_URL` | `pedidos-web-client` | URL del Gateway (`http://localhost:18080`). |
| `PEDIDOS_OPERADOR_PASSWORD` | `pedidos-web-client` | Contraseña del rol `OPERADOR`. |
| `PEDIDOS_CONSULTA_PASSWORD` | `pedidos-web-client` | Contraseña del rol `CONSULTA`. |
| `PEDIDOS_API_URL` | `pedidos-reportes-service` | URL base de Pedidos; por defecto `http://pedidos-service`. |

## Rutas publicadas por el Gateway

**Base URL:** `http://localhost:18080`

| Método y ruta pública | Destino |
|---|---|
| `GET`, `POST /api/v1/pedidos` | `lb://pedidos-service`. |
| `POST /api/v1/pedidos/{id}/revisiones` | `lb://pedidos-service` (ruta `pedidos-revision`). |
| `GET /api/v1/reportes/revisiones` | `lb://pedidos-reportes-service`, con reescritura a `/pedidos-reportes-service/api/v1/pedidos/revisiones`. |
| `GET /api/v1/reportes/estadisticas/revisiones` | `lb://pedidos-reportes-service` (ruta específica de estadísticas). |
| `GET /api/v1/reportes/**` | `lb://pedidos-reportes-service`, con reescritura hacia los endpoints históricos de reportes. |
| `GET /api/v1/inventario/productos` | Inventario (HTTP directo). |
| `GET /api/v1/inventario/productos/codigo/{codigo}/stock` | Inventario (HTTP directo). |

La reserva de stock (`POST` en Inventario) **no** se publica por el Gateway: `pedidos-service` la invoca directamente.

## Ejemplos de solicitudes y respuestas

### Registrar la revisión de un pedido

```http
POST http://localhost:18080/api/v1/pedidos/1/revisiones
Content-Type: application/json

{
  "observacion": "Conforme"
}
```

**Respuesta esperada:** `201 Created`.

```json
{
  "pedidoId": 1,
  "revisado": true,
  "observacion": "Conforme",
  "fechaRevision": "2026-12-13T10:15:30"
}
```

El valor de `fechaRevision` es ilustrativo; la respuesta real depende del momento en que se registre la revisión.

### Consultar revisiones (endpoint interno de Pedidos)

```http
GET http://localhost:8085/api/v1/pedidos/revisiones?estado=PENDIENTE
```

Los estados permitidos son `PENDIENTE` y `REVISADO`. Si se omite el parámetro `estado`, se devuelven todos los registros. Un estado inválido devuelve `400 Bad Request`.

Cada elemento de la consulta contiene `pedidoId`, `cliente`, `productoCodigo`, `total`, `revisado`, `observacion` y `fechaRevision` (este último con valor `null` cuando el pedido está pendiente).

## Actuator

Cada aplicación Spring expone el endpoint `health`:

- http://localhost:8761/actuator/health
- http://localhost:18080/actuator/health
- http://localhost:8085/actuator/health
- http://localhost:8083/pedidos-reportes-service/actuator/health
- http://localhost:8081/sistema-pedidos/actuator/health

## Participación y responsabilidades individuales

### Integrante 1: Jeremy Angeles

**Responsabilidad principal:** arquitectura y configuración de la infraestructura de microservicios.

**Áreas asignadas:**
- `discovery-server` (Eureka Server).
- `api-gateway` (Spring Cloud Gateway MVC).
- Configuración de registro y descubrimiento de servicios.
- Exposición y configuración de Actuator.

**Actividades específicas, archivos principales, commit y evidencias:** [COMPLETAR con la información proporcionada por el integrante].

### Integrante 2: Elias Sulca

**Responsabilidad principal:** backend de revisión de pedidos en `pedidos-service`, servicio propietario de los datos de revisión utilizando MySQL.

#### Actividades desarrolladas

**1. Migración de base de datos**

Se implementó el script `migracion_revision.sql`, encargado de:

- Agregar la columna `pedido.revisado`, inicializada en `FALSE`.
- Crear la tabla `pedido_revision`.
- Definir `pedido_id` como campo único y clave foránea hacia `pedido`.
- Registrar la observación y la fecha de revisión.
- Permitir la ejecución repetida del script sin volver a agregar una columna existente.

**2. Componentes backend implementados**

| Componente | Archivo o responsabilidad |
|---|---|
| DTO | `RevisionRequest`, `RevisionResponse`, `PedidoRevisionDto`. |
| Repositorio | `PedidoRevisionJdbcRepository`. |
| Servicio | `PedidoRevisionServiceImpl`. |
| Controlador | `PedidoRevisionApiController`. |
| Manejo de errores | `PedidoApiAdvice`. |

**3. Revisión transaccional**

Se implementó la revisión mediante `@Transactional`, garantizando que:

- Se actualice el estado del pedido.
- Se inserte el registro correspondiente en `pedido_revision`.
- Ambas operaciones se ejecuten dentro de una misma transacción.
- Si falla la inserción de la revisión, se revierta también la actualización del pedido.
- No se modifique ni consulte el stock de Inventario.

**4. Validaciones y manejo de errores**

| Código HTTP | Situación |
|---|---|
| `201 Created` | Pedido existente y pendiente con observación válida. |
| `400 Bad Request` | ID no positivo, observación vacía, mayor de 255 caracteres o cuerpo inválido. |
| `404 Not Found` | El pedido solicitado no existe. |
| `409 Conflict` | El pedido ya fue revisado. |

El manejo centralizado de errores se implementó mediante `PedidoApiAdvice`.

**5. Protección frente a revisiones duplicadas**

Se implementaron dos mecanismos para evitar revisiones simultáneas del mismo pedido:

- Actualización condicional mediante `UPDATE ... WHERE id = ? AND revisado = FALSE`.
- Restricción `UNIQUE(pedido_id)` en la tabla `pedido_revision`.

De esta manera, una segunda solicitud no puede modificar la observación ni generar un registro adicional.

#### Endpoints implementados

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| `POST` | `/api/v1/pedidos/{id}/revisiones` | Registrar la revisión de un pedido. | Público mediante Gateway. |
| `GET` | `/api/v1/pedidos/revisiones?estado=` | Consultar pedidos pendientes o revisados. | Interno, consumido por Reportes. |

**Ejemplo de solicitud para registrar una revisión:**

```http
POST http://localhost:18080/api/v1/pedidos/1/revisiones
Content-Type: application/json

{
  "observacion": "Conforme"
}
```

**Respuesta esperada: `201 Created`**

```json
{
  "pedidoId": 1,
  "revisado": true,
  "observacion": "Conforme",
  "fechaRevision": "2026-12-13T10:15:30"
}
```

**Consulta interna de revisiones:**

```http
GET http://localhost:8085/api/v1/pedidos/revisiones?estado=PENDIENTE
```

Cada elemento de la consulta contiene:

- `pedidoId`
- `cliente`
- `productoCodigo`
- `total`
- `revisado`
- `observacion`
- `fechaRevision` (valor `null` cuando el pedido está pendiente).

#### Archivos principales

Los archivos desarrollados se encuentran dentro de `pedidos-service`:

| Ruta | Contenido |
|---|---|
| `database/` | Script de migración de revisión. |
| `src/main/java/com/isil/pe/` | Controladores, DTO, servicios, repositorios y excepciones. |
| `src/test/` | Pruebas de integración y contrato HTTP. |
| `http/revision.http` | Solicitudes HTTP con aserciones para IntelliJ IDEA. |

#### Pruebas JUnit

Se implementaron pruebas de integración y pruebas HTTP utilizando JUnit, Spring Boot Test, MockMvc y una base de datos H2 en memoria configurada en modo MySQL.

| Clase de prueba | Método | Resultado que verifica | Caso |
|---|---|---|---|
| `PedidoRevisionIntegrationTest` | `revisionValidaHaceCommit` | El pedido queda revisado y se registra una fila en `pedido_revision`. | C2 |
| `PedidoRevisionIntegrationTest` | `falloEnInsertRevierteElUpdate` | Si falla el INSERT, se revierte el UPDATE y no quedan registros nuevos. | C6 |
| `PedidoRevisionApiTest` | `revisionDuplicadaDevuelve409` | La primera revisión devuelve 201 y la repetición devuelve 409. | C3 |
| `PedidoRevisionApiTest` | `observacionVaciaDevuelve400` | Una observación en blanco devuelve 400. | C4 |
| `PedidoRevisionApiTest` | `pedidoInexistenteDevuelve404` | Un pedido inexistente devuelve 404. | C4 |

**Ejecución de pruebas desde la carpeta `pedidos-service`:**

```bash
./mvnw test
```

En Windows PowerShell:

```powershell
.\mvnw.cmd test
```

Las pruebas utilizan H2 en memoria, por lo que no necesitan una instancia activa de MySQL ni de los demás microservicios.

#### Decisiones de diseño

- La revisión pertenece exclusivamente a `pedidos-service`.
- La actualización condicional y la restricción única protegen frente a solicitudes duplicadas concurrentes.
- La anotación `@Transactional` garantiza la atomicidad entre la actualización del pedido y la inserción de su revisión.
- La revisión no consulta ni modifica el servicio de Inventario.
- La comunicación entre servicios se realiza mediante DTO y API REST, sin compartir entidades JPA.
- El servicio de Reportes consume el endpoint interno de consulta de revisiones.

### Integrante 3: Nancy Huaman Cruz

**Responsabilidad principal:** implementación de reportes y supervisión de pedidos, así como la integración del cliente web con los servicios mediante el API Gateway.

**Proyectos trabajados:**

- `pedidos-reportes-service`.
- `pedidos-web-client`.
- Configuración de rutas del `api-gateway` relacionadas con la consulta de estadísticas de revisiones.

#### Actividades desarrolladas

1. Implementación del cliente HTTP `PedidosRestClient` en `pedidos-reportes-service`, utilizando `RestClient` para consumir la API de `pedidos-service`.
2. Configuración del cliente HTTP con tiempos de conexión y lectura, además del manejo de errores cuando el servicio de Pedidos no está disponible.
3. Desarrollo de la lógica de consulta y filtrado de revisiones por estado (`PENDIENTE` y `REVISADO`).
4. Implementación del cálculo de estadísticas de revisión: total de pedidos, pedidos revisados, pedidos pendientes y porcentaje de revisión.
5. Desarrollo del controlador de reportes para exponer los endpoints de consulta de revisiones y estadísticas.
6. Implementación de la comunicación desde `pedidos-web-client` hacia los endpoints de reportes mediante el API Gateway.
7. Desarrollo de la interfaz JSP de supervisión de pedidos, con información de estados, filtros, estadísticas y registro de observaciones.
8. Implementación de las restricciones de acceso mediante Spring Security, diferenciando los permisos de los roles `OPERADOR` y `CONSULTA`, manteniendo la protección CSRF.
9. Configuración de las propiedades necesarias para la comunicación entre servicios y el Gateway.

#### Archivos principales desarrollados o modificados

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

### Integrante 4: [COMPLETAR]

**Responsabilidad principal:** [COMPLETAR].

**Actividades desarrolladas, archivos principales, commit y evidencias:** [COMPLETAR con la información proporcionada por el integrante].

## Pruebas

- **Postman:** colección y entorno en [COMPLETAR: ruta de la carpeta `postman`]. Configurar la variable `baseGateway` con el valor `http://localhost:18080`.
- **Pruebas Java:** ejecutar `./mvnw test` dentro de cada proyecto Spring modificado. En Windows PowerShell, utilizar `.\mvnw.cmd test`.
- **Casos C1–C7:** registrar la matriz y las evidencias en el informe PDF.
- **Supervisión de pedidos:** verificar el listado filtrado, las estadísticas y el registro de observaciones desde la interfaz web.
- **Seguridad:** comprobar que el rol `OPERADOR` pueda registrar revisiones y que el rol `CONSULTA` tenga acceso de lectura, sin permisos para registrar revisiones.

## Limitaciones

- Se considera una instancia por servicio, en un entorno local de laboratorio.
- `@Transactional` no revierte una llamada HTTP remota. Si la reserva en Inventario se confirma y luego falla MySQL, el stock queda reservado sin pedido.
- No se repite automáticamente el POST de reserva ni el de revisión tras un timeout.
- Las lecturas históricas de Reportes siguen usando JDBC (deuda documentada).
- La integración de reportes y supervisión requiere que los endpoints correspondientes de `pedidos-service` estén disponibles y respeten los contratos definidos.
- Fuera de alcance: .NET, Azure, Docker, Kubernetes, Kafka, Saga/Outbox y OAuth/JWT.
- [COMPLETAR con las limitaciones identificadas por los demás integrantes].

---

## Pendientes antes de la entrega

- [ ] Completar el cuarto integrante y su responsabilidad.
- [ ] Confirmar la ruta exacta del script MySQL de migración.
- [ ] Completar el hash final del repositorio.
- [ ] Agregar el enlace del video de sustentación.
- [ ] Completar el commit, las pruebas y las evidencias individuales de cada integrante.
- [ ] Incorporar la ruta de la colección y el entorno de Postman.
- [ ] Verificar que el JSON de respuesta y las rutas documentadas coincidan con la ejecución final.
