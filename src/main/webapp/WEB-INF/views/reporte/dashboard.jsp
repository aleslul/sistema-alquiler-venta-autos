<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reportes | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
    <style>
        .kpis {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
            gap: 14px;
            margin-bottom: 26px;
        }
        .kpi-card {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            padding: 16px;
        }
        .kpi-label {
            font-size: 12px;
            font-weight: 700;
            text-transform: uppercase;
            color: var(--adm-muted);
        }
        .kpi-valor {
            font-size: 24px;
            font-weight: 700;
            color: var(--adm-navy-900);
            margin-top: 4px;
        }
        .seccion-reporte { margin-bottom: 28px; }
        .seccion-reporte h2 { margin-bottom: 10px; font-size: 18px; }
    </style>
</head>
<body class="admin-body">

<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="reportes" />
    <jsp:param name="titulo" value="Reportes" />
</jsp:include>

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Reportes</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/sucursales">Sucursales</a>
            <a class="btn btn-secundario" href="${ctx}/movimientos-flota">Movimientos</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <c:if test="${not empty resumen}">
        <div class="kpis">
            <div class="kpi-card">
                <div class="kpi-label">Sucursales</div>
                <div class="kpi-valor">${resumen.totalSucursales()}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Vehículos</div>
                <div class="kpi-valor">${resumen.totalVehiculos()}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Reservas Alquiler</div>
                <div class="kpi-valor">${resumen.totalReservasAlquiler()}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Reservas Venta</div>
                <div class="kpi-valor">${resumen.totalReservasVenta()}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Ingresos Totales</div>
                <div class="kpi-valor">${resumen.ingresosTotales()}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Movimientos Flota</div>
                <div class="kpi-valor">${resumen.totalMovimientos()}</div>
            </div>
        </div>
    </c:if>

    <!-- 1. Ingresos por sucursal -->
    <div class="seccion-reporte">
        <h2>Ingresos por Sucursal</h2>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>Sucursal</th>
                        <th>Detalle</th>
                        <th>Cantidad</th>
                        <th>Monto Total</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="f" items="${ingresosSucursal}">
                        <tr>
                            <td><span class="celda-principal"><c:out value="${f.etiqueta()}" /></span></td>
                            <td><c:out value="${f.subtitulo()}" /></td>
                            <td>${f.cantidad()}</td>
                            <td>${f.monto()}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty ingresosSucursal}">
                        <tr><td colspan="4" class="vacio">Sin datos registrados.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <!-- 2. Autos más alquilados -->
    <div class="seccion-reporte">
        <h2>Vehículos Más Alquilados</h2>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>Placa</th>
                        <th>Vehículo / Métrica</th>
                        <th>Veces</th>
                        <th>Subtotal</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="f" items="${autosAlquilados}">
                        <tr>
                            <td><span class="celda-principal"><c:out value="${f.etiqueta()}" /></span></td>
                            <td><c:out value="${f.subtitulo()}" /></td>
                            <td>${f.cantidad()}</td>
                            <td>${f.monto()}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty autosAlquilados}">
                        <tr><td colspan="4" class="vacio">Sin alquileres registrados aún.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <!-- 3. Autos más vendidos -->
    <div class="seccion-reporte">
        <h2>Vehículos Más Vendidos</h2>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>Placa</th>
                        <th>Vehículo / Métrica</th>
                        <th>Ventas</th>
                        <th>Monto</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="f" items="${autosVendidos}">
                        <tr>
                            <td><span class="celda-principal"><c:out value="${f.etiqueta()}" /></span></td>
                            <td><c:out value="${f.subtitulo()}" /></td>
                            <td>${f.cantidad()}</td>
                            <td>${f.monto()}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty autosVendidos}">
                        <tr><td colspan="4" class="vacio">Sin ventas registradas aún.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <!-- 4. Accesorios y Seguros más usados -->
    <div class="grid-2 seccion-reporte">
        <div>
            <h2>Accesorios Más Usados</h2>
            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>Accesorio</th>
                            <th>Detalle</th>
                            <th>Unidades</th>
                            <th>Subtotal</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="f" items="${accesoriosUsados}">
                            <tr>
                                <td><span class="celda-principal"><c:out value="${f.etiqueta()}" /></span></td>
                                <td><c:out value="${f.subtitulo()}" /></td>
                                <td>${f.cantidad()}</td>
                                <td>${f.monto()}</td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty accesoriosUsados}">
                            <tr><td colspan="4" class="vacio">Sin accesorios asignados aún.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <div>
            <h2>Seguros Más Usados</h2>
            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>Plan de Seguro</th>
                            <th>Detalle</th>
                            <th>Veces</th>
                            <th>Total</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="f" items="${segurosUsados}">
                            <tr>
                                <td><span class="celda-principal"><c:out value="${f.etiqueta()}" /></span></td>
                                <td><c:out value="${f.subtitulo()}" /></td>
                                <td>${f.cantidad()}</td>
                                <td>${f.monto()}</td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty segurosUsados}">
                            <tr><td colspan="4" class="vacio">Sin seguros aplicados aún.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- 5. Trabajadores con más operaciones -->
    <div class="seccion-reporte">
        <h2>Trabajadores con Más Operaciones</h2>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>Código</th>
                        <th>Trabajador / Métrica</th>
                        <th>Operaciones</th>
                        <th>Monto Gestionado</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="f" items="${trabajadoresTop}">
                        <tr>
                            <td><span class="celda-principal"><c:out value="${f.etiqueta()}" /></span></td>
                            <td><c:out value="${f.subtitulo()}" /></td>
                            <td>${f.cantidad()}</td>
                            <td>${f.monto()}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty trabajadoresTop}">
                        <tr><td colspan="4" class="vacio">Sin transacciones registradas aún.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>