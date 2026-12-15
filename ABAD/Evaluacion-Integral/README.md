# Evaluación Integral · Sistema de Pedidos con Microservicios

**Curso:** Desarrollo de Aplicaciones Empresariales Avanzado  
**NRC:** 4622 · **Grupo:** 02 · **Periodo:** 2026-20

## 1. Integrantes

*Orden alfabético por apellido paterno.*

| Apellidos y nombres | Rol principal |
|---|---|
| Angeles, Jeremy | Arquitectura e infraestructura de microservicios: Eureka, Gateway y Actuator. |
| Huaman Cruz, Nancy Ariadna Sofía | Reportes y supervisión de pedidos: RestClient, estadísticas, interfaz JSP y seguridad. |
| Sulca, Elias | Backend y revisión de pedidos: persistencia, transacciones, endpoints REST y pruebas JUnit. |
| Burga Paredes franchesca | Responsable de integración, pruebas automatizadas y validación de inventario.|

## 2. Datos del repositorio

- **Repositorio:** https://github.com/JeremyAngeles/isil-2026-ii
- **Rama de integración:** `feature/ei-grupo-02`
- **Rama de trabajo del integrante 3:** `feat/ei-grupo-02-integrante3`
- **Carpeta del proyecto:** `ABAD/Evaluacion-Integral`
- **Hash inicial:** `35d40768382f6dbaacc117a6824a198e83a13f5d` (commit que incorpora los seis ZIP entregados por el docente).
- **Hash final:** [COMPLETAR al finalizar la integración con `git rev-parse HEAD`].
- **Video de sustentación:** [COMPLETAR].

> Las carpetas `Sesión 1`, `Sesión 4`, `Sesión 5`, `Sesión 12`, `Sesión 14` y `Sesión 15` corresponden al material histórico proporcionado por el docente. No forman parte de la versión ejecutable del sistema. La solución evaluada se encuentra en `ABAD/Evaluacion-Integral`.

## 3. Arquitectura y proyectos

### 3.1. Proyectos y puertos

| Proyecto | Tecnología / función | Puerto | Context path | Registro en Eureka |
|---|---|---:|---|---|
| `discovery-server` | Spring Cloud Netflix Eureka Server | 8761 | `/` | No (es el servidor de descubrimiento). |
| `api-gateway` | Spring Cloud Gateway MVC | 18080 | `/` | Sí |
| `inventario-service` | Jakarta EE / JAX-RS desplegado en WildFly | 8082 | `/inventario-service` | No |
| `pedidos-service` | Spring Boot REST con MySQL | 8085 | `/` | Sí |
| `pedidos-reportes-service` | Spring Boot REST con MySQL | 8083 | `/pedidos-reportes-service` | Sí |
| `pedidos-web-client` | Spring MVC + JSP | 8081 | `/sistema-pedidos` | No |

### 3.2. Requisitos

- Java 21 (JDK).
- Maven. Cada proyecto Spring incluye Maven Wrapper (`mvnw`).
- MySQL para la persistencia de pedidos y revisiones.
- Base de datos configurada para el servicio de Inventario.
- WildFly para desplegar `inventario-service`.
- Git.

Las versiones de Spring Boot y Spring Cloud se encuentran declaradas en los archivos `pom.xml` correspondientes.

**Nota para IntelliJ IDEA:** si el IDE presenta el error `ArtifactHandlerManager` durante la importación del proyecto, se puede configurar Maven desde:

`Settings → Build Tools → Maven → Maven home path → Bundled (Maven 3)`.

Desde la terminal también se puede utilizar el Maven Wrapper incluido en cada proyecto.

### 3.3. Orden de arranque

1. Iniciar los motores de base de datos requeridos por los servicios.
2. Desplegar `inventario-service` en WildFly, puerto 8082.
3. Ejecutar `discovery-server` (Eureka), puerto 8761.
4. Ejecutar `pedidos-service` (8085).
5. Ejecutar `pedidos-reportes-service` (8083).
6. Ejecutar `api-gateway` (18080).
7. Ejecutar `pedidos-web-client` (8081).

Cada proyecto Spring se ejecuta desde su propia carpeta:

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

**Windows PowerShell:**

```powershell
.\mvnw.cmd spring-boot:run
```

Una vez iniciados los servicios, verificar en http://localhost:8761 que las aplicaciones `API-GATEWAY`, `PEDIDOS-SERVICE` y `PEDIDOS-REPORTES-SERVICE` aparezcan registradas con estado `UP`.

## 4. Base de datos y scripts SQL

### 4.1. Inventario

Los scripts de preparación de la base de datos de Inventario se encuentran en:

- `inventario-service/database/01_crear_inventario.sql`
- `inventario-service/database/02_reset_stock_demo.sql`
- `inventario-service/database/03_agregar_precio_catalogo.sql`

### 4.2. Pedidos y revisiones

Los scripts relacionados con la base de datos MySQL de Pedidos se encuentran en:

- `pedidos-service/database/esquema_base.sql`: creación del esquema y tabla base de pedidos.
- `pedidos-service/database/migracion_revision.sql`: incorporación del campo `pedido.revisado` y creación de la tabla `pedido_revision`.

La migración incorpora una relación entre los pedidos y sus revisiones, con una restricción única sobre `pedido_id` para impedir que un mismo pedido tenga más de un registro de revisión.

> Ejecutar los scripts en el orden correspondiente y verificar que la estructura de la base de datos coincida con las entidades y consultas utilizadas por los servicios.

## 5. Variables de entorno

Los valores por defecto están destinados al entorno local de laboratorio. Para otros entornos se recomienda configurar las credenciales mediante variables de entorno y evitar publicar contraseñas reales.

| Variable | Proyecto | Uso |
|---|---|---|
| `DB_URL` | `pedidos-service`, `pedidos-reportes-service` | URL JDBC de MySQL (`pedidosdb`). |
| `DB_USERNAME` | `pedidos-service`, `pedidos-reportes-service` | Usuario de conexión a MySQL. |
| `DB_PASSWORD` | `pedidos-service`, `pedidos-reportes-service` | Contraseña de conexión a MySQL. |
| `INVENTARIO_URL` | `pedidos-service` | URL base de la API de Inventario. |
| `EUREKA_URL` | Gateway, Pedidos y Reportes | URL del servidor Eureka (`http://localhost:8761/eureka/`). |
| `INVENTARIO_ORIGIN` | `api-gateway` | Origen HTTP de Inventario (`http://localhost:8082`). |
| `GATEWAY_URL` | `pedidos-web-client` | URL del Gateway (`http://localhost:18080`). |
| `PEDIDOS_OPERADOR_PASSWORD` | `pedidos-web-client` | Contraseña del usuario con rol `OPERADOR`. |
| `PEDIDOS_CONSULTA_PASSWORD` | `pedidos-web-client` | Contraseña del usuario con rol `CONSULTA`. |
| `PEDIDOS_API_URL` | `pedidos-reportes-service` | URL base de la API de Pedidos; por defecto, `http://pedidos-service`. |

## 6. Rutas publicadas por el API Gateway

**URL base:** `http://localhost:18080`

| Método y ruta pública | Destino |
|---|---|
| `GET /api/v1/pedidos` | `lb://pedidos-service`. |
| `POST /api/v1/pedidos` | `lb://pedidos-service`. |
| `POST /api/v1/pedidos/{id}/revisiones` | `lb://pedidos-service`, mediante la ruta `pedidos-revision`. |
| `GET /api/v1/reportes/revisiones` | `lb://pedidos-reportes-service`, con reescritura hacia `/pedidos-reportes-service/api/v1/pedidos/revisiones`. |
| `GET /api/v1/reportes/estadisticas/revisiones` | `lb://pedidos-reportes-service`, mediante la ruta específica de estadísticas. |
| `GET /api/v1/reportes/**` | `lb://pedidos-reportes-service`, con reescritura hacia los endpoints históricos de reportes. |
| `GET /api/v1/inventario/productos` | Inventario mediante HTTP directo. |
| `GET /api/v1/inventario/productos/codigo/{codigo}/stock` | Inventario mediante HTTP directo. |

La reserva de stock (`POST` en Inventario) no se expone directamente mediante el Gateway. Es `pedidos-service` quien consume el servicio de Inventario para realizar dicha operación.

## 7. Ejemplos de solicitudes y respuestas

### 7.1. Registrar la revisión de un pedido

**Solicitud:**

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

El valor de `fechaRevision` es ilustrativo. La fecha y hora reales dependen del momento en que se registre la revisión.

### 7.2. Consultar revisiones desde Pedidos

**Solicitud interna:**

```http
GET http://localhost:8085/api/v1/pedidos/revisiones?estado=PENDIENTE
```

El endpoint permite consultar los pedidos según su estado de revisión:

- `PENDIENTE`: pedidos que todavía no han sido revisados.
- `REVISADO`: pedidos que ya cuentan con una revisión.
- Sin parámetro `estado`: devuelve todos los pedidos.

Un valor de estado no permitido devuelve `400 Bad Request`.

Cada elemento de la respuesta contiene los siguientes campos:

- `pedidoId`
- `cliente`
- `productoCodigo`
- `total`
- `revisado`
- `observacion`
- `fechaRevision`

Cuando el pedido todavía está pendiente, los campos `observacion` y `fechaRevision` pueden tener valor `null`.

## 8. Actuator

Las aplicaciones Spring exponen el endpoint `health` de Actuator para consultar su estado.

- Eureka: http://localhost:8761/actuator/health
- Gateway: http://localhost:18080/actuator/health
- Pedidos: http://localhost:8085/actuator/health
- Reportes: http://localhost:8083/pedidos-reportes-service/actuator/health
- Cliente web: http://localhost:8081/sistema-pedidos/actuator/health

La disponibilidad de cada endpoint depende de que la aplicación correspondiente esté iniciada y tenga configurada la exposición de Actuator.

---

# 9. Participación y responsabilidades individuales

## 9.1. Integrante 1: Jeremy Angeles

**Responsabilidad principal:** arquitectura y configuración de la infraestructura de microservicios.

**Dificultad asignada:** Media-Alta.  
**Carga de trabajo estimada:** 25 %.

**Proyectos a cargo:**

- `discovery-server`.
- `api-gateway`.

### Actividades desarrolladas

De acuerdo con la distribución de responsabilidades del equipo, el Integrante 1 tuvo a su cargo la preparación de la infraestructura inicial y la configuración de los componentes encargados del descubrimiento y enrutamiento de los microservicios.

Sus actividades comprendieron:

1. **Preparación del repositorio grupal:** creación del repositorio compartido y configuración de la rama de integración del grupo.
2. **Preparación de los proyectos base:** organización e incorporación de los seis proyectos iniciales proporcionados para el desarrollo de la solución.
3. **Configuración de Eureka Server:** implementación de `discovery-server` para permitir el registro y descubrimiento de los servicios.
4. **Configuración de API Gateway:** implementación de `api-gateway` y definición de las rutas para acceder a los servicios de la solución.
5. **Registro y descubrimiento de servicios:** preparación de la infraestructura para que las aplicaciones Spring puedan registrarse y ser localizadas mediante Eureka.
6. **Coordinación de Actuator:** configuración y coordinación de los endpoints de supervisión de las aplicaciones Spring.
7. **Documentación de arquitectura:** elaboración de los diagramas correspondientes a la arquitectura de microservicios.
8. **Caso C7:** preparación de la validación de descubrimiento y balanceo de servicios.
9. **Documentación del proyecto:** apoyo en la elaboración del README, incluyendo las instrucciones de configuración y ejecución.

### Componentes principales

| Proyecto | Responsabilidad |
|---|---|
| `discovery-server` | Servidor Eureka para el registro y descubrimiento de servicios. |
| `api-gateway` | Punto de entrada para el enrutamiento de solicitudes hacia los microservicios. |

### Estado de las validaciones coordinadas

En el seguimiento compartido por el Integrante 1, algunas verificaciones quedaron pendientes de la integración de los módulos desarrollados por los demás integrantes.

| Tarea / actividad | Estado reportado | Detalle |
|---|---|---|
| Verificar el registro en Eureka | En espera | Se había verificado `API-GATEWAY` en estado `UP`. Faltaba comprobar el registro de `PEDIDOS-SERVICE` y `PEDIDOS-REPORTES-SERVICE` una vez finalizadas las implementaciones de los integrantes 2 y 3. |
| Coordinar Actuator en las aplicaciones Spring | En espera | Se habían probado Eureka (`8761`) y Gateway (`18080`). Faltaba verificar los endpoints de Pedidos (`8085`), Reportes (`8083`) y Cliente Web (`8081`). |
| Realizar el caso C7 | En espera | Pendiente de levantar el sistema integrado y realizar las verificaciones de descubrimiento y balanceo. |

### Evidencias previstas para el caso C7

Para completar la validación integral se requiere levantar los componentes del sistema y recopilar las siguientes evidencias:

- Captura del panel de Eureka mostrando las instancias registradas en estado `UP`.
- Verificación de los cinco endpoints `/actuator/health` de las aplicaciones Spring.
- Comprobación del acceso público al endpoint de consulta de stock de Inventario mediante el Gateway.
- Verificación de que el endpoint POST de reserva de stock de Inventario no se encuentre expuesto directamente mediante el Gateway.
- Evidencia del descubrimiento y balanceo de servicios correspondiente al caso C7.

**Evidencias y resultados finales:** [COMPLETAR con las capturas y resultados obtenidos durante la validación integral del sistema].

## 9.2. Integrante 2: Elias Sulca

**Responsabilidad principal:** desarrollo del backend de revisión de pedidos en `pedidos-service`, servicio propietario de los datos de revisión y de su persistencia en MySQL.

### Actividades desarrolladas

**1. Migración de base de datos**

Se implementó el script `migracion_revision.sql`, encargado de:

- Agregar la columna `pedido.revisado`, inicializada en `FALSE`.
- Crear la tabla `pedido_revision`.
- Definir `pedido_id` como campo único y clave foránea hacia `pedido`.
- Registrar la observación y la fecha de revisión.
- Permitir la ejecución repetida de la migración sin volver a agregar una columna existente.

**2. Componentes backend implementados**

| Componente | Archivo o responsabilidad |
|---|---|
| DTO | `RevisionRequest`, `RevisionResponse`, `PedidoRevisionDto`. |
| Repositorio | `PedidoRevisionJdbcRepository`. |
| Servicio | `PedidoRevisionServiceImpl`. |
| Controlador | `PedidoRevisionApiController`. |
| Manejo de errores | `PedidoApiAdvice`. |

**3. Implementación de la revisión transaccional**

Se implementó el registro de revisiones mediante `@Transactional`, garantizando que:

- Se actualice el estado de revisión del pedido.
- Se inserte el registro correspondiente en `pedido_revision`.
- Ambas operaciones se ejecuten dentro de una misma transacción.
- Si ocurre un error durante la inserción de la revisión, se revierta también la actualización del pedido.
- La revisión no modifique ni consulte el stock de Inventario.

**4. Validaciones y manejo de errores**

| Código HTTP | Situación |
|---|---|
| `201 Created` | Pedido existente y pendiente con observación válida. |
| `400 Bad Request` | ID no positivo, observación vacía, observación superior a 255 caracteres o cuerpo inválido. |
| `404 Not Found` | El pedido solicitado no existe. |
| `409 Conflict` | El pedido ya fue revisado. |

El manejo centralizado de excepciones se implementó mediante `PedidoApiAdvice`.

**5. Protección frente a revisiones duplicadas**

Se incorporaron dos mecanismos para evitar que un mismo pedido sea revisado más de una vez:

- Actualización condicional mediante `UPDATE ... WHERE id = ? AND revisado = FALSE`.
- Restricción `UNIQUE(pedido_id)` en la tabla `pedido_revision`.

Estos mecanismos impiden que una segunda solicitud registre otra revisión del mismo pedido.

### Endpoints implementados

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/v1/pedidos/{id}/revisiones` | Registrar la revisión de un pedido. |
| `GET` | `/api/v1/pedidos/revisiones?estado=` | Consultar pedidos pendientes o revisados. |

El endpoint POST está expuesto mediante el API Gateway. El endpoint GET es consumido internamente por `pedidos-reportes-service`.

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

Cada elemento de la consulta contiene `pedidoId`, `cliente`, `productoCodigo`, `total`, `revisado`, `observacion` y `fechaRevision`.

### Archivos principales

Los componentes desarrollados se encuentran dentro de `pedidos-service`:

| Ruta | Contenido |
|---|---|
| `database/esquema_base.sql` | Esquema inicial de la base de datos. |
| `database/migracion_revision.sql` | Migración de la funcionalidad de revisión. |
| `src/main/java/com/isil/pe/` | Controladores, DTO, servicios, repositorios y excepciones. |
| `src/test/` | Pruebas de integración y API. |
| `src/test/resources/` | Configuración y esquema de pruebas H2. |
| `http/revision.http` | Solicitudes HTTP con aserciones para IntelliJ IDEA. |

### Pruebas JUnit

Se implementaron pruebas de integración y pruebas HTTP utilizando JUnit, Spring Boot Test, MockMvc y una base de datos H2 en memoria configurada en modo MySQL.

| Clase de prueba | Método | Resultado que verifica | Caso |
|---|---|---|---|
| `PedidoRevisionIntegrationTest` | `revisionValidaHaceCommit` | El pedido queda revisado y se registra una fila en `pedido_revision`. | C2 |
| `PedidoRevisionIntegrationTest` | `falloEnInsertRevierteElUpdate` | Si falla el INSERT, se revierte el UPDATE y no quedan registros nuevos. | C6 |
| `PedidoRevisionApiTest` | `revisionDuplicadaDevuelve409` | La primera revisión devuelve 201 y la repetición devuelve 409. | C3 |
| `PedidoRevisionApiTest` | `observacionVaciaDevuelve400` | Una observación en blanco devuelve 400. | C4 |
| `PedidoRevisionApiTest` | `pedidoInexistenteDevuelve404` | Un pedido inexistente devuelve 404. | C4 |

**Ejecución de pruebas desde la carpeta `pedidos-service`:**

Linux / macOS:

```bash
./mvnw test
```

Windows PowerShell:

```powershell
.\mvnw.cmd test
```

Las pruebas utilizan H2 en memoria, por lo que no necesitan una instancia activa de MySQL ni de los demás microservicios.

### Decisiones de diseño

- La revisión pertenece exclusivamente a `pedidos-service`.
- La actualización condicional y la restricción única protegen frente a solicitudes duplicadas concurrentes.
- La anotación `@Transactional` garantiza la atomicidad entre la actualización del pedido y la inserción de su revisión.
- La revisión no consulta ni modifica el servicio de Inventario.
- La comunicación entre servicios se realiza mediante DTO y API REST, sin compartir entidades JPA.
- El servicio de Reportes consume el endpoint de consulta de revisiones.

## 9.3. Integrante 3: Nancy Huaman Cruz

**Responsabilidad principal:** implementación de reportes y supervisión de pedidos, así como la integración del cliente web con los servicios mediante el API Gateway.

**Proyectos y componentes trabajados:**

- `pedidos-reportes-service`.
- `pedidos-web-client`.
- Rutas del `api-gateway` relacionadas con la consulta de reportes y estadísticas de revisiones.

### Actividades desarrolladas

**1. Comunicación entre microservicios**

- Implementación del cliente HTTP `PedidosRestClient` en `pedidos-reportes-service`, utilizando `RestClient` para consumir la API de `pedidos-service`.
- Configuración de tiempos de conexión y lectura.
- Manejo de errores cuando el servicio de Pedidos no está disponible.

**2. Reportes y estadísticas**

- Desarrollo de la lógica para consultar y filtrar revisiones por estado (`PENDIENTE` y `REVISADO`).
- Implementación del cálculo de estadísticas de revisión: total de pedidos, pedidos revisados, pedidos pendientes y porcentaje de revisión.
- Desarrollo del controlador de reportes para exponer los endpoints de consulta de revisiones y estadísticas.

**3. Integración del cliente web**

- Implementación de la comunicación desde `pedidos-web-client` hacia los endpoints de Reportes mediante el API Gateway.
- Integración de los servicios de consulta y registro de revisiones con la capa de presentación.

**4. Interfaz web de supervisión**

- Desarrollo de la interfaz JSP de supervisión de pedidos.
- Presentación de estadísticas y estados de revisión.
- Incorporación de filtros para consultar pedidos pendientes y revisados.
- Implementación del formulario para registrar observaciones de revisión.

**5. Seguridad**

- Configuración de Spring Security para diferenciar los permisos de los roles `OPERADOR` y `CONSULTA`.
- Restricción del registro de revisiones al rol `OPERADOR`.
- Habilitación del acceso de lectura para los roles autorizados.
- Mantenimiento de la protección CSRF en los formularios de la interfaz web.

**6. Configuración del Gateway**

- Configuración de las rutas necesarias para acceder a las consultas de Reportes y a las estadísticas de revisiones.
- Integración de las rutas con los servicios registrados en Eureka.

### Endpoints de Reportes

| Método | Endpoint público | Descripción |
|---|---|---|
| `GET` | `/api/v1/reportes/revisiones` | Consultar revisiones y filtrar por estado. |
| `GET` | `/api/v1/reportes/estadisticas/revisiones` | Obtener estadísticas de revisión. |

Los endpoints públicos se consumen a través del API Gateway. El servicio de Reportes consulta internamente a `pedidos-service` para obtener los datos de revisión.

### Archivos principales desarrollados o modificados

**En `pedidos-reportes-service`:**

- `src/main/java/com/isil/edu/pe/pedidos/reportes/client/`
- `src/main/java/com/isil/edu/pe/pedidos/reportes/config/PedidosRestClientConfig.java`
- `src/main/java/com/isil/edu/pe/pedidos/reportes/controller/RevisionReporteController.java`
- `src/main/java/com/isil/edu/pe/pedidos/reportes/service/`
- `src/main/java/com/isil/edu/pe/pedidos/reportes/exception/`

**En `pedidos-web-client`:**

- `src/main/java/com/isil/edu/pe/spedidos/controller/SupervisionPedidoController.java`
- `src/main/java/com/isil/edu/pe/spedidos/client/reportes/`
- `src/main/java/com/isil/edu/pe/spedidos/service/`
- `src/main/java/com/isil/edu/pe/spedidos/config/SecurityConfig.java`
- `src/main/webapp/WEB-INF/views/supervision-pedidos.jsp`
- `src/main/webapp/assets/css/app.css`

**En `api-gateway`:**

- `src/main/resources/application.yml`

### Rama y commits

**Rama de trabajo:** `feat/ei-grupo-02-integrante3`.

**Commits publicados:**

| Hash | Mensaje |
|---|---|
| `50c64ff` | `feat: implementa reportes y supervision de pedidos` |
| `2f6e1f2` | `fix: mejora supervision y manejo de revisiones` |

**Pull Request:** [PR #4 – Implementación de reportes y supervisión de pedidos](https://github.com/JeremyAngeles/isil-2026-ii/pull/4).

### Pruebas y evidencias

Las verificaciones de esta implementación comprenden:

- Consultas de revisiones a través de los endpoints de Reportes.
- Obtención de estadísticas de pedidos revisados y pendientes.
- Integración entre `pedidos-reportes-service` y `pedidos-service`.
- Visualización de la interfaz web de supervisión.
- Verificación de los filtros de estado.
- Registro de observaciones mediante el formulario web.
- Comprobación de permisos diferenciados para `OPERADOR` y `CONSULTA`.
- Verificación de la protección CSRF.

**Evidencias:** [COMPLETAR con las capturas de Postman, interfaz JSP, seguridad y resultados de pruebas].

> La validación integral de los endpoints de revisión y de los reportes debe realizarse con los cambios de `pedidos-service` integrados y disponibles. Las evidencias de pruebas conjuntas deben corresponder a una ejecución real de todos los componentes.


## 9.4. Integrante 4: [Burga Paredes Franchesca]

**Responsabilidad principal:** validación de la integración entre microservicios, verificación del inventario, ejecución de pruebas automatizadas con Postman y comprobación de la consistencia de los datos entre MySQL y SQL Server.

**Proyectos y componentes trabajados:**

- `inventario-service`.
- `pedidos-service`.
- `pedidos-reportes-service`.
- `api-gateway`.
- Colección y entorno de pruebas Postman.

### Actividades desarrolladas

**1. Configuración y ejecución de los servicios**

- Configuración del entorno de trabajo con Java 21 y Maven.
- Configuración de las conexiones a MySQL y SQL Server.
- Ejecución de los seis proyectos que conforman el sistema.
- Verificación de la disponibilidad de los servicios mediante Eureka y Actuator.

**2. Validación del inventario**

- Verificación del funcionamiento de `inventario-service` mediante Jakarta EE y WildFly.
- Consulta del catálogo de productos y del stock disponible.
- Comprobación del descuento de stock después de registrar un pedido.
- Verificación de que el registro de una revisión no modifica el inventario.
- Elaboración de scripts SQL para consultar los datos antes y después de las operaciones.

**3. Corrección de problemas de integración**

- Identificación y corrección de errores HTTP 500 durante las consultas de reportes.
- Modificación de las rutas del API Gateway mediante el filtro `SetPath`.
- Corrección de la configuración de `PedidosRestClientConfig.java` para diferenciar los clientes HTTP utilizados por Eureka y la comunicación entre microservicios.
- Verificación del funcionamiento de las rutas públicas después de aplicar las correcciones.

**4. Pruebas automatizadas con Postman**

- Elaboración de una colección con 17 solicitudes HTTP.
- Configuración de variables de entorno para reutilizar las solicitudes.
- Validación de códigos de respuesta HTTP y contenido JSON.
- Comprobación del registro de pedidos y descuento de stock.
- Validación del registro de revisiones y rechazo de revisiones duplicadas.
- Comprobación de las respuestas ante observaciones vacías, identificadores inexistentes y estados inválidos.
- Verificación de los filtros y estadísticas de revisión.
- Comprobación de que la operación interna de reserva de inventario no se encuentra publicada mediante el Gateway.
- Ejecución de las pruebas mediante Postman Collection Runner.

**5. Consistencia entre bases de datos**

- Verificación de los pedidos registrados en MySQL.
- Comprobación del stock disponible en SQL Server.
- Elaboración de scripts para verificar los registros y facilitar la limpieza de los datos de prueba.
- Análisis de las limitaciones de las transacciones locales cuando intervienen diferentes microservicios.

### Endpoints verificados

| Método | Endpoint público | Resultado esperado |
| ------ | ---------------- | ------------------ |
| `GET` | `/api/v1/inventario/productos` | 200 OK |
| `GET` | `/api/v1/inventario/productos/codigo/{codigo}/stock` | 200 OK |
| `POST` | `/api/v1/pedidos` | 201 Created |
| `GET` | `/api/v1/pedidos` | 200 OK |
| `POST` | `/api/v1/pedidos/{id}/revisiones` | 201 Created |
| `POST` | Revisión duplicada | 409 Conflict |
| `POST` | Revisión con observación vacía | 400 Bad Request |
| `POST` | Revisión de pedido inexistente | 404 Not Found |
| `GET` | `/api/v1/reportes/revisiones?estado=REVISADO` | 200 OK |
| `GET` | `/api/v1/reportes/revisiones?estado=PENDIENTE` | 200 OK |
| `GET` | `/api/v1/reportes/revisiones?estado=INVALIDO` | 400 Bad Request |
| `GET` | `/api/v1/reportes/estadisticas/revisiones` | 200 OK |

Todas las pruebas de los endpoints públicos se realizaron mediante el API Gateway en el puerto `18080`.

### Archivos principales desarrollados o modificados

**En `inventario-service`:**

- `database/04_verificar_stock_ei.sql`

**En `pedidos-service`:**

- `database/limpiar_demo_integrante4.sql`
- `database/verificar_ei_integrante4.sql`

**En `pedidos-reportes-service`:**

- `src/main/java/com/isil/edu/pe/pedidos/reportes/config/PedidosRestClientConfig.java`

**En `api-gateway`:**

- `src/main/resources/application.yml`

**En `postman`:**

- `EI_Grupo02.postman_collection.json`
- `EI_Grupo02_Local.postman_environment.json`

### Rama y commits

**Rama de trabajo:** `feat/ei-grupo-02-integrante4`.

**Commit publicado:**

| Hash | Mensaje |
| ---- | ------- |
| `1ace2c2` | `feat: integrar pruebas Postman y validacion de inventario` |

**Pull Request:** [PR #5 – Integración de pruebas Postman y validación de inventario](https://github.com/JeremyAngeles/isil-2026-ii/pull/5).

### Pruebas y evidencias

Las pruebas automatizadas fueron ejecutadas mediante Postman Collection Runner, obteniendo los siguientes resultados:

| Indicador | Resultado |
| --------- | --------- |
| Solicitudes de la colección | 17 |
| Validaciones ejecutadas | 29 |
| Validaciones aprobadas | 29 |
| Validaciones fallidas | 0 |
| Errores de ejecución | 0 |
| Porcentaje de éxito | 100 % |
| Duración total | 4.227 segundos |
| Tiempo promedio de respuesta | 141 ms |

### Resultados de los casos de prueba

| Caso | Descripción | Resultado Postman |
| ---- | ----------- | ----------------- |
| C1 | Registro de pedido y descuento de stock. | PASS |
| C2 | Registro de una revisión válida. | PASS |
| C3 | Rechazo de una revisión duplicada. | PASS |
| C4 | Validación de datos incorrectos. | PASS |
| C5 | Consulta de filtros y estadísticas. | PASS |
| C6 | Rollback de una transacción local. | Prueba Java del integrante 2 |
| C7 | Validación de rutas públicas y restringidas del Gateway. | PASS |

Los resultados permitieron comprobar el funcionamiento de las operaciones evaluadas mediante Postman y la comunicación entre los servicios.

**Evidencias:**

- Ejecución de los servicios en el entorno local.
- Consultas de inventario y stock.
- Solicitudes y respuestas de Postman.
- Resultado de Collection Runner con 29 validaciones aprobadas.
- Commit individual y Pull Request #5.

Las capturas correspondientes se presentan en el informe grupal de la Evaluación Integral.

### Análisis de consistencia

El sistema utiliza MySQL para almacenar los pedidos y sus revisiones, mientras que SQL Server administra los productos y el stock.

Cuando se registra un pedido, el servicio de Pedidos solicita la reserva de stock al servicio de Inventario mediante una llamada HTTP y posteriormente registra el pedido en MySQL.

Si la reserva se realiza correctamente, pero ocurre un error al guardar el pedido, la transacción local de MySQL no puede revertir automáticamente el cambio realizado en SQL Server. Esto podría generar una diferencia entre el stock disponible y los pedidos registrados.

Como posible mejora, se podría implementar un mecanismo de compensación que permita recuperar el stock cuando falle el registro del pedido, evitando también repetir automáticamente las solicitudes de reserva.

Este mecanismo se considera una mejora futura y no forma parte de la implementación actual.


# 10. Pruebas y validación del sistema

La validación de la solución contempla pruebas automatizadas, pruebas de API y verificaciones funcionales de la interfaz web.

### 10.1. Pruebas automatizadas

- Ejecutar `./mvnw test` desde cada proyecto Spring que contenga pruebas.
- En Windows PowerShell, utilizar `.\mvnw.cmd test`.
- Verificar los resultados de las pruebas JUnit y Spring Boot Test.
- Registrar los resultados reales de ejecución, incluyendo pruebas exitosas, fallidas, errores y pruebas omitidas.

### 10.2. Pruebas de API con Postman

- **Colección:** [COMPLETAR: ruta de la colección de Postman].
- **Entorno:** [COMPLETAR: ruta del entorno de Postman].
- **Variable `baseGateway`:** `http://localhost:18080`.

Los casos de prueba C1–C7 deben documentarse con sus respectivas solicitudes, respuestas y evidencias en el informe de evaluación.

### 10.3. Pruebas de supervisión web

Verificar desde la interfaz de supervisión:

- Listado de pedidos pendientes y revisados.
- Filtrado por estado.
- Visualización de estadísticas.
- Registro de observaciones.
- Actualización del estado de revisión después de registrar una revisión.

### 10.4. Pruebas de seguridad

- Comprobar que el rol `OPERADOR` pueda consultar pedidos y registrar revisiones.
- Comprobar que el rol `CONSULTA` pueda acceder a las funciones de lectura.
- Verificar que el rol `CONSULTA` no pueda registrar revisiones.
- Comprobar la protección CSRF de los formularios.

> Los resultados definitivos de la integración deben registrarse después de ejecutar el sistema completo con los cambios de todos los integrantes disponibles.

# 11. Limitaciones y consideraciones

- Se considera una instancia por servicio en un entorno local de laboratorio.
- La anotación `@Transactional` no revierte por sí sola una llamada HTTP remota. Si la reserva de stock en Inventario se confirma y posteriormente falla la persistencia local del pedido, el stock puede quedar reservado sin que se registre el pedido.
- No se implementa un mecanismo automático de reintento para las solicitudes POST de reserva ni de revisión ante un timeout.
- Las consultas históricas de Reportes continúan utilizando JDBC.
- La funcionalidad de reportes y supervisión depende de la disponibilidad de los endpoints correspondientes de `pedidos-service` y del cumplimiento de los contratos definidos entre servicios.
- La solución se desarrolla para un entorno local de laboratorio y no contempla despliegue distribuido de producción.
- Fuera del alcance del proyecto: .NET, Azure, Docker, Kubernetes, Kafka, Saga/Outbox y OAuth/JWT.
- [COMPLETAR con las limitaciones identificadas por los demás integrantes].

---

# 12. Pendientes antes de la entrega

- [ ] Completar los datos del cuarto integrante.
- [ ] Incorporar las evidencias finales del Integrante 1: Eureka, Actuator, diagramas de arquitectura y caso C7.
- [ ] Confirmar las rutas y el contenido definitivo de los scripts SQL.
- [ ] Completar el hash final del repositorio después de la integración.
- [ ] Agregar el enlace del video de sustentación.
- [ ] Completar las evidencias individuales de cada integrante.
- [ ] Incorporar la ruta de la colección y del entorno de Postman.
- [ ] Registrar los resultados reales de las pruebas automatizadas.
- [ ] Incorporar las evidencias de los casos C1–C7 en el informe.
- [ ] Verificar que los JSON de respuesta y las rutas documentadas coincidan con la ejecución final.
- [ ] Verificar el arranque completo de los servicios y su registro en Eureka.
- [ ] Confirmar que los Pull Requests hayan sido integrados en `feature/ei-grupo-02`.
- [ ] Ejecutar una validación integral del sistema después de la integración.
