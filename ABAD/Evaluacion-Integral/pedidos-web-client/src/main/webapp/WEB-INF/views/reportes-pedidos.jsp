<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reportes de Pedidos - ISIL</title>

    <c:url var="cssUrl" value="/assets/css/app.css"/>
    <link rel="stylesheet" href="${cssUrl}">
</head>

<body>
<div class="contenedor">

    <!-- ENCABEZADO -->
    <header class="cabecera">
        <div>
            <p class="eyebrow">Spring MVC + Spring REST</p>
            <h1>Reportes de pedidos</h1>
            <p class="subtitulo">
                MVC → PedidoReporteClient → pedidos-reportes-service.
                Consulta estadísticas y reportes de ventas.
            </p>
        </div>

        <div class="acciones-cabecera">
            <c:url var="pedidosUrl" value="/pedidos"/>
            <a href="${pedidosUrl}" class="boton-link boton-link-secundario">
                <span aria-hidden="true">←</span>
                Volver a pedidos
            </a>

            <c:url var="logoutUrl" value="/logout"/>
            <form method="post" action="${logoutUrl}">
                <input type="hidden"
                       name="${_csrf.parameterName}"
                       value="${_csrf.token}">
                <button type="submit">Cerrar sesión</button>
            </form>
        </div>
    </header>

    <!-- MENSAJE DE ERROR GENERAL -->
    <c:if test="${not empty errorReporte}">
        <div class="alerta error">
            <strong>Error en el servicio de reportes:</strong>
            <c:out value="${errorReporte}"/>
        </div>
    </c:if>

    <c:url var="reporteUrl" value="/reportes/pedidos"/>

    <!-- 1. RESUMEN GENERAL -->
    <section class="tarjeta">
        <h2>1. Resumen general de pedidos</h2>

        <c:choose>
            <c:when test="${not empty resumen}">
                <div class="resumen-grid">

                    <div class="resumen-card">
                        <span>Total de pedidos</span>
                        <strong>
                            <c:out value="${resumen.totalPedidos}"/>
                        </strong>
                    </div>

                    <div class="resumen-card">
                        <span>Total de unidades vendidas</span>
                        <strong>
                            <c:out value="${resumen.totalUnidades}"/>
                        </strong>
                    </div>

                    <div class="resumen-card">
                        <span>Importe acumulado</span>
                        <strong>
                            S/
                            <fmt:formatNumber
                                value="${resumen.importeAcumulado}"
                                minFractionDigits="2"
                                maxFractionDigits="2"/>
                        </strong>
                    </div>

                    <div class="resumen-card">
                        <span>Ticket promedio</span>
                        <strong>
                            S/
                            <fmt:formatNumber
                                value="${resumen.ticketPromedio}"
                                minFractionDigits="2"
                                maxFractionDigits="2"/>
                        </strong>
                    </div>

                </div>
            </c:when>

            <c:otherwise>
                <p class="sin-datos">
                    No hay información de resumen disponible.
                </p>
            </c:otherwise>
        </c:choose>
    </section>

    <!-- 2. PRODUCTOS MÁS VENDIDOS -->
    <section class="tarjeta">
        <h2>2. Productos más vendidos</h2>

        <c:choose>
            <c:when test="${not empty productos}">
                <div class="tabla-scroll">
                    <table>
                        <thead>
                        <tr>
                            <th>Código</th>
                            <th>Producto</th>
                            <th>Total de pedidos</th>
                            <th>Unidades vendidas</th>
                            <th>Importe acumulado</th>
                        </tr>
                        </thead>

                        <tbody>
                        <c:forEach var="producto" items="${productos}">
                            <tr>
                                <td>
                                    <c:out value="${producto.productoCodigo}"/>
                                </td>

                                <td>
                                    <c:out value="${producto.productoNombre}"/>
                                </td>

                                <td>
                                    <c:out value="${producto.totalPedidos}"/>
                                </td>

                                <td>
                                    <c:out value="${producto.totalUnidades}"/>
                                </td>

                                <td>
                                    S/
                                    <fmt:formatNumber
                                        value="${producto.importeAcumulado}"
                                        minFractionDigits="2"
                                        maxFractionDigits="2"/>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>

            <c:otherwise>
                <p class="sin-datos">
                    No hay productos vendidos para mostrar.
                </p>
            </c:otherwise>
        </c:choose>
    </section>

    <!-- 2.1. GRÁFICO DE PRODUCTOS MÁS VENDIDOS -->
    <c:if test="${not empty productos}">
        <section class="tarjeta">
            <h2>2.1. Gráfico de productos más vendidos</h2>

            <p>
                Comparación de las unidades vendidas por producto.
            </p>

            <div class="grafico-card">
                <div class="grafico-contenedor">
                    <canvas id="graficoProductos"
                            aria-label="Gráfico de unidades vendidas por producto"
                            role="img">
                    </canvas>
                </div>
            </div>

            <!-- DATOS PARA CHART.JS -->
            <ul id="datosProductosGrafico" hidden>
                <c:forEach var="producto" items="${productos}">
                    <li
                        data-label="${fn:escapeXml(producto.productoNombre)}"
                        data-value="${producto.totalUnidades}">
                    </li>
                </c:forEach>
            </ul>
        </section>
    </c:if>

    <!-- 3. BÚSQUEDA SIMPLE POR CLIENTE -->
    <section class="tarjeta">
        <h2>3. Búsqueda de pedidos por cliente</h2>

        <p>
            Consulta los pedidos registrados utilizando el nombre del cliente.
        </p>

        <form method="get"
              action="${reporteUrl}"
              class="form-grid">

            <div class="campo">
                <label for="cliente">Nombre del cliente</label>

                <input type="text"
                       id="cliente"
                       name="cliente"
                       maxlength="120"
                       value="${fn:escapeXml(cliente)}"
                       placeholder="Ingrese el nombre del cliente">
            </div>

            <button type="submit" class="boton">
                Buscar pedidos
            </button>
        </form>

        <c:choose>
            <c:when test="${empty cliente}">
                <p class="subtitulo">
                    Ingrese un cliente para consultar sus pedidos.
                </p>
            </c:when>

            <c:otherwise>
                <h3>Resultados de búsqueda</h3>

                <div class="tabla-scroll">
                    <table>
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Cliente</th>
                            <th>Producto</th>
                            <th>Cantidad</th>
                            <th>Total</th>
                            <th>Fecha</th>
                        </tr>
                        </thead>

                        <tbody>
                        <c:forEach var="pedido" items="${pedidos}">
                            <tr>
                                <td><c:out value="${pedido.id}"/></td>
                                <td><c:out value="${pedido.cliente}"/></td>
                                <td><c:out value="${pedido.productoNombre}"/></td>
                                <td><c:out value="${pedido.cantidad}"/></td>
                                <td>
                                    S/
                                    <fmt:formatNumber
                                        value="${pedido.total}"
                                        minFractionDigits="2"
                                        maxFractionDigits="2"/>
                                </td>
                                <td><c:out value="${pedido.fecha}"/></td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty pedidos}">
                            <tr>
                                <td colspan="6" class="sin-datos">
                                    No se encontraron pedidos para
                                    <strong><c:out value="${cliente}"/></strong>.
                                </td>
                            </tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <!-- PIE DE PÁGINA -->
    <footer class="pie">
        <p>Sistema de gestión de pedidos</p>
        <p>Reportes generados mediante pedidos-reportes-service.</p>
    </footer>

</div>

<!-- LIBRERÍA CHART.JS -->
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<!-- CONFIGURACIÓN DEL GRÁFICO -->
<script>
document.addEventListener("DOMContentLoaded", function () {

    const canvasProductos = document.getElementById("graficoProductos");
    const datosProductos = document.querySelectorAll(
        "#datosProductosGrafico li"
    );

    if (!canvasProductos || datosProductos.length === 0) {
        return;
    }

    if (typeof Chart === "undefined") {
        canvasProductos.parentElement.innerHTML =
            "<p class='sin-datos'>"
            + "No se pudo cargar la biblioteca Chart.js."
            + "</p>";

        return;
    }

    const nombresProductos = [];
    const unidadesVendidas = [];

    datosProductos.forEach(function (item) {

        const nombre = item.dataset.label || "Producto sin nombre";
        const unidades = Number(item.dataset.value);

        if (Number.isFinite(unidades)) {
            nombresProductos.push(nombre);
            unidadesVendidas.push(unidades);
        }
    });

    if (nombresProductos.length === 0) {
        canvasProductos.parentElement.innerHTML =
            "<p class='sin-datos'>"
            + "No existen datos válidos para generar el gráfico."
            + "</p>";

        return;
    }

    new Chart(canvasProductos, {

        type: "bar",

        data: {
            labels: nombresProductos,

            datasets: [{
                label: "Unidades vendidas",
                data: unidadesVendidas,
                backgroundColor: "rgba(37, 99, 235, 0.75)",
                borderColor: "#2563eb",
                borderWidth: 1,
                borderRadius: 6
            }]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,
            indexAxis: "y",

            plugins: {
                legend: {
                    display: true,
                    position: "bottom"
                },

                tooltip: {
                    enabled: true,

                    callbacks: {
                        label: function (context) {
                            return context.dataset.label + ": "
                                + context.parsed.x + " unidades";
                        }
                    }
                }
            },

            scales: {
                x: {
                    beginAtZero: true,

                    ticks: {
                        precision: 0
                    },

                    title: {
                        display: true,
                        text: "Unidades vendidas"
                    }
                },

                y: {
                    title: {
                        display: true,
                        text: "Productos"
                    }
                }
            }
        }
    });

});
</script>

</body>
</html>
