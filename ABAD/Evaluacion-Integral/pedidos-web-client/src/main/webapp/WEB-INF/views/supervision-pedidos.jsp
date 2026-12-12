<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Supervisión de pedidos - ISIL</title>

    <c:url var="cssUrl" value="/assets/css/app.css"/>
    <link rel="stylesheet" href="${cssUrl}">
</head>

<body>
<div class="contenedor">

    <header class="cabecera">
        <div>
            <p class="eyebrow">
                Spring Boot · Spring MVC · RestClient
            </p>

            <h1>Supervisión de pedidos</h1>

            <p class="subtitulo">
                Consulta el estado de revisión de los pedidos y registra
                observaciones sobre aquellos que se encuentran pendientes.
            </p>
        </div>

        <c:url var="logoutUrl" value="/logout"/>
        <form method="post" action="${logoutUrl}">
            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}">
            <button type="submit">Cerrar sesión</button>
        </form>

        <div class="flujo">
            pedidos-web-client → Gateway → pedidos-reportes-service
            → RestClient → pedidos-service
        </div>
    </header>

    <!-- RESUMEN DE REVISIONES -->
    <section class="tarjeta">

        <c:if test="${not empty mensajeExito}">
            <div class="alerta exito">
                <c:out value="${mensajeExito}"/>
            </div>
        </c:if>

        <c:if test="${not empty mensajeError}">
            <div class="alerta error">
                <c:out value="${mensajeError}"/>
            </div>
        </c:if>

        <h2>Resumen de revisiones</h2>

        <div class="estadisticas-grid">

            <div class="estadistica">
                <strong>Total de pedidos</strong>
                <p><c:out value="${estadisticas.totalPedidos}"/></p>
            </div>

            <div class="estadistica">
                <strong>Pedidos revisados</strong>
                <p><c:out value="${estadisticas.totalRevisados}"/></p>
            </div>

            <div class="estadistica">
                <strong>Pedidos pendientes</strong>
                <p><c:out value="${estadisticas.totalPendientes}"/></p>
            </div>

            <div class="estadistica">
                <strong>Porcentaje revisado</strong>
                <p>
                    <fmt:formatNumber
                        value="${estadisticas.porcentajeRevisado}"
                        minFractionDigits="2"
                        maxFractionDigits="2"/> %
                </p>
            </div>

        </div>

    </section>

    <!-- DISTRIBUCIÓN DE REVISIONES -->
    <section class="tarjeta">

        <h2>Distribución de revisiones</h2>

        <div style="max-width: 420px; margin: 0 auto;">
            <canvas id="graficoRevisiones"></canvas>
        </div>

    </section>

    <!-- LISTADO DE PEDIDOS -->
    <section class="tarjeta">

        <div class="titulo-tabla">
            <div>
                <h2>Listado de pedidos</h2>
                <p>
                    Filtra los pedidos según su estado de revisión.
                </p>
            </div>
        </div>

        <c:url var="supervisionUrl" value="/supervision/pedidos"/>

        <form method="get" action="${supervisionUrl}" class="form-grid">

            <label>
                Estado de revisión

                <select name="estado">

                    <option value="PENDIENTE"
                            ${estadoSeleccionado eq 'PENDIENTE' ? 'selected' : ''}>
                        Pendientes
                    </option>

                    <option value="REVISADO"
                            ${estadoSeleccionado eq 'REVISADO' ? 'selected' : ''}>
                        Revisados
                    </option>

                    <option value="TODOS"
                            ${estadoSeleccionado eq 'TODOS' ? 'selected' : ''}>
                        Todos
                    </option>

                </select>
            </label>

            <button type="submit">Filtrar</button>

        </form>

        <div class="tabla-scroll">

            <table>

                <thead>
                <tr>
                    <th>ID</th>
                    <th>Cliente</th>
                    <th>Producto</th>
                    <th>Total</th>
                    <th>Estado</th>
                    <th>Observación</th>
                    <th>Fecha de revisión</th>

                    <c:if test="${puedeRevisar}">
                        <th>Acción</th>
                    </c:if>
                </tr>
                </thead>

                <tbody>

                <c:forEach var="revision" items="${revisiones}">

                    <tr>

                        <td>
                            <c:out value="${revision.pedidoId}"/>
                        </td>

                        <td>
                            <c:out value="${revision.cliente}"/>
                        </td>

                        <td>
                            <c:out value="${revision.productoCodigo}"/>
                        </td>

                        <td>
                            S/
                            <fmt:formatNumber
                                value="${revision.total}"
                                minFractionDigits="2"
                                maxFractionDigits="2"/>
                        </td>

                        <td>
                            <c:choose>

                                <c:when test="${revision.revisado}">
                                    <span class="estado-revisado">
                                        Revisado
                                    </span>
                                </c:when>

                                <c:otherwise>
                                    <span class="estado-pendiente">
                                        Pendiente
                                    </span>
                                </c:otherwise>

                            </c:choose>
                        </td>

                        <td>
                            <c:choose>

                                <c:when test="${not empty revision.observacion}">
                                    <c:out value="${revision.observacion}"/>
                                </c:when>

                                <c:otherwise>
                                    Sin observación
                                </c:otherwise>

                            </c:choose>
                        </td>

                        <td>
                            <c:choose>

                                <c:when test="${not empty revision.fechaRevision}">
                                    <c:out value="${revision.fechaRevision}"/>
                                </c:when>

                                <c:otherwise>
                                    -
                                </c:otherwise>

                            </c:choose>
                        </td>

                        <c:if test="${puedeRevisar}">

                            <td>

                                <c:if test="${not revision.revisado}">

                                    <c:url var="revisarUrl"
                                           value="/supervision/pedidos/${revision.pedidoId}/revisar"/>

                                    <form method="post" action="${revisarUrl}">

                                        <input type="hidden"
                                               name="${_csrf.parameterName}"
                                               value="${_csrf.token}">

                                        <label>
                                            Observación

                                            <textarea name="observacion"
                                                      rows="3"
                                                      maxlength="500"
                                                      required
                                                      placeholder="Ingrese la observación de la revisión"></textarea>
                                        </label>

                                        <button type="submit">
                                            Registrar revisión
                                        </button>

                                    </form>

                                </c:if>

                            </td>

                        </c:if>

                    </tr>

                </c:forEach>

                <c:if test="${empty revisiones}">
                    <tr>
                        <td colspan="${puedeRevisar ? 8 : 7}"
                            class="sin-datos">
                            No se encontraron pedidos para el estado seleccionado.
                        </td>
                    </tr>
                </c:if>

                </tbody>

            </table>

        </div>

    </section>

    <!-- REGRESAR AL SISTEMA -->
    <section class="tarjeta">

        <c:url var="pedidosUrl" value="/pedidos"/>

        <a href="${pedidosUrl}" class="boton-link boton-link-primario">
            Volver al sistema de pedidos
        </a>

    </section>

</div>

<!-- CHART.JS -->
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<!-- GRÁFICO DE DISTRIBUCIÓN DE REVISIONES -->
<script>

    const totalRevisados =
        Number("<c:out value='${estadisticas.totalRevisados}'/>");

    const totalPendientes =
        Number("<c:out value='${estadisticas.totalPendientes}'/>");

    const contexto =
        document.getElementById("graficoRevisiones");

    new Chart(contexto, {

        type: "doughnut",

        data: {

            labels: ["Revisados", "Pendientes"],

            datasets: [{

                data: [totalRevisados, totalPendientes],

                backgroundColor: [
                    "#16a34a",
                    "#d9a441"
                ],

                borderColor: [
                    "#ffffff",
                    "#ffffff"
                ],

                borderWidth: 3,

                hoverOffset: 8

            }]

        },

        options: {

            responsive: true,

            maintainAspectRatio: true,

            cutout: "65%",

            plugins: {

                legend: {
                    position: "bottom"
                },

                title: {
                    display: true,
                    text: "Estado de revisión de pedidos",
                    font: {
                        size: 16
                    }
                },

                tooltip: {
                    callbacks: {
                        label: function(context) {

                            const total = context.dataset.data.reduce(
                                (a, b) => a + b, 0
                            );

                            const porcentaje = total > 0
                                ? ((context.raw / total) * 100).toFixed(2)
                                : "0.00";

                            return context.label + ": "
                                + context.raw + " (" + porcentaje + "%)";
                        }
                    }
                }

            }

        }

    });

</script>

</body>
</html>
