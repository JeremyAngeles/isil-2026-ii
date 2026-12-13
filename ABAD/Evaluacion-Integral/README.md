# Evaluación Integral · Sistema de Pedidos con Microservicios

**Curso:** Desarrollo de Aplicaciones Empresariales Avanzado · **NRC:** 4622 · **Grupo:** 02 · **Periodo:** 2026-20

## Integrantes (orden alfabético por apellido paterno)

| Apellidos y nombres | Rol principal |
| --- | --- |
| Angeles , Jeremy | Arquitectura y configuración (Eureka, Gateway, Actuator)       |
| Sulca , Elias| Backend y revisión de pedidos (migración, transacción, endpoints REST y JUnit) |
| [COMPLETAR] | [COMPLETAR] |
| [COMPLETAR] | [COMPLETAR] |


## Datos del repositorio

- **Repositorio:** https://github.com/JeremyAngeles/isil-2026-ii
- **Rama evaluada:** `feature/ei-grupo-02`
- **Carpeta de trabajo:** `ABAD/Evaluacion-Integral`
- **Hash inicial (commit con los 6 ZIP del docente):** `35d40768382f6dbaacc117a6824a198e83a13f5d`
- **Hash final:** [COMPLETAR al entregar con `git rev-parse HEAD`]
- **Video de sustentación:** [COMPLETAR]

> Las carpetas `Sesión 1`, `Sesión 4`, `Sesión 5`, `Sesión 12`, `Sesión 14` y `Sesión 15` son el historial del docente y no se ejecutan.
> La versión evaluada es la de `ABAD/Evaluacion-Integral`, construida desde los seis ZIP entregados.

## Proyectos y puertos

| Proyecto | Rol | Puerto | Context path | Registro en Eureka |
| --- | --- | --- | --- | --- |
| `discovery-server` | Eureka Server | 8761 | `/` | No (es el servidor) |
| `api-gateway` | Spring Cloud Gateway MVC | 18080 | `/` | Sí |
| `inventario-service` | Jakarta EE en WildFly (SQL Server) | 8082 | `/inventario-service` | No |
| `pedidos-service` | Spring Boot REST (MySQL) | 8085 | `/` | Sí |
| `pedidos-reportes-service` | Spring Boot REST (MySQL) | 8083 | `/pedidos-reportes-service` | Sí |
| `pedidos-web-client` | Spring MVC + JSP | 8081 | `/sistema-pedidos` | No |

## Requisitos

- Java 21 (JDK)
- Maven (cada proyecto Spring incluye Maven Wrapper `mvnw`)
- MySQL con la base `pedidosdb`
- SQL Server (base de Inventario)
- WildFly (para `inventario-service`)
- Git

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

Verificar que **API-GATEWAY**, **PEDIDOS-SERVICE** y **PEDIDOS-REPORTES-SERVICE** aparezcan en estado `UP` en http://localhost:8761.

## Scripts SQL

- **SQL Server (Inventario):** `inventario-service/database/01_crear_inventario.sql`, `02_reset_stock_demo.sql`, `03_agregar_precio_catalogo.sql`.
- **MySQL (Pedidos, revisión):** [COMPLETAR: ruta del script de migración de `pedido.revisado` y `pedido_revision`].

## Variables de entorno

Los valores por defecto sirven para laboratorio local. No se deben publicar credenciales reales.

| Variable | Proyecto | Uso |
| --- | --- | --- |
| `DB_URL` | pedidos-service, pedidos-reportes-service | URL JDBC de MySQL (`pedidosdb`) |
| `DB_USERNAME` | pedidos-service, pedidos-reportes-service | Usuario de base de datos |
| `DB_PASSWORD` | pedidos-service, pedidos-reportes-service | Contraseña de base de datos |
| `INVENTARIO_URL` | pedidos-service | URL base de la API de Inventario |
| `EUREKA_URL` | gateway, pedidos, reportes | URL de Eureka (`http://localhost:8761/eureka/`) |
| `INVENTARIO_ORIGIN` | api-gateway | Origen HTTP directo de Inventario (`http://localhost:8082`) |
| `GATEWAY_URL` | pedidos-web-client | URL del Gateway (`http://localhost:18080`) |
| `PEDIDOS_OPERADOR_PASSWORD` | pedidos-web-client | Contraseña del rol operador |
| `PEDIDOS_CONSULTA_PASSWORD` | pedidos-web-client | Contraseña del rol consulta |

## Rutas publicadas por el Gateway (http://localhost:18080)

| Método y ruta pública | Destino |
| --- | --- |
| `GET`, `POST /api/v1/pedidos` | `lb://pedidos-service` |
| `POST /api/v1/pedidos/{id}/revisiones` | `lb://pedidos-service` (ruta `pedidos-revision`) |
| `GET /api/v1/reportes/**` | `lb://pedidos-reportes-service`, con reescritura a `/pedidos-reportes-service/api/v1/pedidos/**` |
| `GET /api/v1/inventario/productos` | Inventario (HTTP directo) |
| `GET /api/v1/inventario/productos/codigo/{codigo}/stock` | Inventario (HTTP directo) |

La reserva de stock (`POST` en Inventario) **no** se publica por el Gateway: Pedidos la invoca directamente.

## Ejemplos JSON

Revisión de un pedido:

```http
POST http://localhost:18080/api/v1/pedidos/1/revisiones
Content-Type: application/json

{ "observacion": "Conforme" }
```

Respuesta esperada (`201`): [COMPLETAR con la respuesta real: pedidoId, revisado, observacion, fechaRevision]

## Actuator

Cada aplicación Spring expone `health`:

- http://localhost:8761/actuator/health
- http://localhost:18080/actuator/health
- http://localhost:8085/actuator/health
- http://localhost:8083/pedidos-reportes-service/actuator/health
- http://localhost:8081/sistema-pedidos/actuator/health

## Participación y responsabilidades individuales

### Integrante 2: Elias Sulca Chambi

**Responsabilidad principal:** Backend de revisión de pedidos en `pedidos-service`, servicio propietario de los datos de revisión utilizando MySQL.

#### Actividades desarrolladas

**1. Migración de base de datos**

Se implementó el script `migracion_revision.sql`, encargado de:

- Agregar la columna `pedido.revisado`, inicializada en `FALSE`.
- Crear la tabla `pedido_revision`.
- Definir `pedido_id` como campo único y clave foránea hacia `pedido`.
- Registrar la observación y la fecha de revisión.
- Permitir la ejecución repetida del script sin volver a agregar una columna existente.

**2. Componentes backend implementados**

| Componente | Archivo / responsabilidad |
|---|---|
| DTO | `RevisionRequest`, `RevisionResponse`, `PedidoRevisionDto` |
| Repositorio | `PedidoRevisionJdbcRepository` |
| Servicio | `PedidoRevisionServiceImpl` |
| Controlador | `PedidoRevisionApiController` |
| Manejo de errores | `PedidoApiAdvice` |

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
| `POST` | `/api/v1/pedidos/{id}/revisiones` | Registrar la revisión de un pedido. | Público mediante Gateway |
| `GET` | `/api/v1/pedidos/revisiones?estado=` | Consultar pedidos pendientes o revisados. | Interno, consumido por Reportes |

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

Los estados permitidos son `PENDIENTE` y `REVISADO`. Si se omite el parámetro `estado`, se devuelven todos los registros. Un estado inválido devuelve `400 Bad Request`.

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




## Pruebas

- **Postman:** colección y entorno en [COMPLETAR: ruta de la carpeta `postman`]. Variable `baseGateway=http://localhost:18080`.
- **Java:** `./mvnw test` dentro de cada proyecto Spring modificado.
- **Casos C1–C7:** matriz y evidencias en el informe PDF.

## Limitaciones

- Una instancia por servicio, en entorno local de laboratorio.
- `@Transactional` no revierte una llamada HTTP remota. Si la reserva en Inventario se confirma y luego falla MySQL, el stock queda reservado sin pedido. No se repite el POST de reserva ni de revisión automáticamente tras un timeout.
- Las lecturas históricas de Reportes siguen usando JDBC (deuda documentada).
- Fuera de alcance: .NET, Azure, Docker, Kubernetes, Kafka, Saga/Outbox, OAuth/JWT.
- [COMPLETAR con las limitaciones que encuentren los demás integrantes]
