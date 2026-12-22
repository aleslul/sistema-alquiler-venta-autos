<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:choose>
    <c:when test="${reserva.nombreEstado == 'Confirmada'}"><c:set var="claseEst" value="badge-confirmada" /></c:when>
    <c:when test="${reserva.nombreEstado == 'Finalizada'}"><c:set var="claseEst" value="badge-finalizada" /></c:when>
    <c:when test="${reserva.nombreEstado == 'Cancelada'}"><c:set var="claseEst" value="badge-cancelada" /></c:when>
    <c:when test="${reserva.nombreEstado == 'En curso'}"><c:set var="claseEst" value="badge-en-curso" /></c:when>
    <c:otherwise><c:set var="claseEst" value="badge-pendiente" /></c:otherwise>
</c:choose>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Detalle de Reserva <c:out value="${reserva.codigoFormateado}" /> | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="alquiler" />
    <jsp:param name="titulo" value="Detalle de Alquiler" />
</jsp:include>

<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Detalle de Reserva <span class="codigo-pill" style="font-size: 16px; vertical-align: middle;"><c:out value="${reserva.codigoFormateado}" /></span></h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/reservas-alquiler">Volver al listado</a>
            <c:if test="${reserva.nombreEstado != 'Cancelada'}">
                <a class="btn btn-proforma"
                   href="${ctx}/mi-reserva/comprobante.pdf?tipo=alquiler&amp;token=${reserva.tokenComprobante}"
                   target="_blank" rel="noopener">
                    <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-download"/></svg>Comprobante
                </a>
            </c:if>
            <c:if test="${reserva.nombreEstado == 'Confirmada' or reserva.nombreEstado == 'En curso'}">
                <a class="btn btn-exito" href="${ctx}/reservas-alquiler/${reserva.token}/liquidar">Liquidar / Devolver</a>
            </c:if>
            <c:if test="${mostrarEnlacesCompanero}">
                <a class="btn btn-suave" href="${ctx}${rutaInspecciones}">Inspecciones</a>
                <a class="btn btn-suave" href="${ctx}${rutaIncidencias}">Incidencias</a>
            </c:if>
        </div>
    </div>

    <div class="ui-kpi-grid">
        <div class="ui-kpi-card destacado">
            <span class="ui-kpi-etiqueta">Total Alquiler</span>
            <span class="ui-kpi-valor">S/ ${reserva.montoTotal}</span>
        </div>
        <div class="ui-kpi-card verde">
            <span class="ui-kpi-etiqueta">Garantía Reembolsable</span>
            <span class="ui-kpi-valor" style="color: #18794b;">S/ ${reserva.depositoGarantia}</span>
        </div>
        <div class="ui-kpi-card">
            <span class="ui-kpi-etiqueta">Unidades Reservadas</span>
            <span class="ui-kpi-valor">${reserva.cantidadVehiculos}</span>
        </div>
        <div class="ui-kpi-card">
            <span class="ui-kpi-etiqueta">Estado Actual</span>
            <div style="margin-top: 6px;">
                <span class="badge-estado ${claseEst}"><c:out value="${reserva.nombreEstado}" /></span>
            </div>
        </div>
    </div>

    <div class="seccion-tipo" style="display:block;">
        <h3>Información General</h3>
        <div class="grid-2" style="margin-bottom: 14px;">
            <div>
                <span class="celda-secundaria">Cliente Titular</span>
                <span class="celda-principal"><c:out value="${reserva.nombreCliente}" /></span>
            </div>
            <div>
                <span class="celda-secundaria">Fecha de Registro</span>
                <span><c:out value="${reserva.creacionTexto}" /></span>
            </div>
        </div>
        <div class="grid-2">
            <div>
                <span class="celda-secundaria">Recogida</span>
                <span><c:out value="${reserva.recogidaTexto}" /></span>
                <span class="celda-secundaria"><c:out value="${reserva.nombreSucursalRecogida}" /></span>
            </div>
            <div>
                <span class="celda-secundaria">Devolución Prevista</span>
                <span><c:out value="${reserva.devPrevistaTexto}" /></span>
                <span class="celda-secundaria"><c:out value="${reserva.nombreSucursalDevolucion}" /></span>
            </div>
        </div>
    </div>

    <div class="seccion-tipo" style="display:block;">
        <h3>Vehículos y Conductores</h3>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr>
                        <th><c:out value="${not empty etiquetaIdentificador ? etiquetaIdentificador : 'Placa / Identificador'}" /></th>
                        <th>Vehículo</th>
                        <th>Conductor Asignado</th>
                        <th>Licencia</th>
                        <th>Vence</th>
                        <th>Tarifa/día</th>
                        <th>Subtotal</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="v" items="${vehiculos}">
                    <tr>
                        <td><strong><c:out value="${v[0]}" /></strong></td>
                        <td><c:out value="${v[1]}" /></td>
                        <td><c:out value="${v[2]}" /></td>
                        <td><c:out value="${v[3]}" /></td>
                        <td><c:out value="${v[4]}" /></td>
                        <td>S/ ${v[5]}</td>
                        <td style="font-weight:600; color:var(--marino);">S/ ${v[6]}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <div class="grid-2">
        <div class="seccion-tipo" style="display:block;">
            <h3>Accesorios Extras</h3>
            <c:choose>
                <c:when test="${empty accesorios}"><p class="celda-secundaria">Sin accesorios añadidos.</p></c:when>
                <c:otherwise>
                    <div class="tabla-contenedor">
                        <table class="tabla">
                            <thead><tr><th>Accesorio</th><th>Cant.</th><th>Unit.</th><th>Subtotal</th></tr></thead>
                            <tbody>
                            <c:forEach var="a" items="${accesorios}">
                                <tr><td><c:out value="${a[0]}" /></td><td>${a[1]}</td><td>S/ ${a[2]}</td><td>S/ ${a[3]}</td></tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="seccion-tipo" style="display:block;">
            <h3>Cobertura de Seguro</h3>
            <c:choose>
                <c:when test="${empty seguro}"><p class="celda-secundaria">Sin seguro contratado.</p></c:when>
                <c:otherwise>
                    <div class="tabla-contenedor">
                        <table class="tabla">
                            <thead><tr><th>Seguro</th><th>Costo/día</th><th>Costo Total</th></tr></thead>
                            <tbody>
                            <c:forEach var="s" items="${seguro}">
                                <tr><td><c:out value="${s[0]}" /></td><td>S/ ${s[1]}</td><td>S/ ${s[2]}</td></tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <c:if test="${not empty incidencias or not empty inspecciones}">
        <div class="grid-2">
            <div class="seccion-tipo" style="display:block;">
                <h3>Incidencias Registradas</h3>
                <c:choose>
                    <c:when test="${empty incidencias}"><p class="celda-secundaria">Sin incidencias registradas.</p></c:when>
                    <c:otherwise>
                        <div class="tabla-contenedor">
                            <table class="tabla">
                                <thead><tr><th><c:out value="${etiquetaIdentificador}" /></th><th>Gravedad</th><th>Penalidad</th><th>Estado</th></tr></thead>
                                <tbody>
                                <c:forEach var="inc" items="${incidencias}">
                                    <tr>
                                        <td><strong><c:out value="${inc.identificadorVehiculo()}" /></strong></td>
                                        <td><c:out value="${inc.gravedad()}" /></td>
                                        <td style="font-weight:600; color:#a6342c;">S/ ${inc.costoPenalidad()}</td>
                                        <td><c:out value="${inc.estadoPago()}" /></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="seccion-tipo" style="display:block;">
                <h3>Inspecciones Técnicas</h3>
                <c:choose>
                    <c:when test="${empty inspecciones}"><p class="celda-secundaria">Sin inspecciones registradas.</p></c:when>
                    <c:otherwise>
                        <div class="tabla-contenedor">
                            <table class="tabla">
                                <thead><tr><th>Tipo</th><th>Resultado</th><th>Km</th><th>Fecha</th></tr></thead>
                                <tbody>
                                <c:forEach var="ins" items="${inspecciones}">
                                    <tr>
                                        <td><c:out value="${ins.tipoInspeccion()}" /></td>
                                        <td><c:out value="${ins.resultado()}" /></td>
                                        <td>${ins.kilometraje()} km</td>
                                        <td><c:out value="${ins.fechaTexto()}" /></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </c:if>

    <div class="seccion-tipo" style="display:block;">
        <h3>Movimientos Financieros</h3>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr><th>Concepto</th><th>Monto</th><th>Fecha</th><th>Estado</th><th>Cajero / Responsable</th></tr>
                </thead>
                <tbody>
                <c:forEach var="t" items="${transacciones}">
                    <tr>
                        <td><c:out value="${t[0]}" /></td>
                        <td style="font-weight:600; color: #18794b;">S/ ${t[1]}</td>
                        <td><c:out value="${t[2]}" /></td>
                        <td><span class="badge-estado ${t[3] == 'Cancelado' || t[3] == 'Pagado' ? 'badge-activo' : 'badge-pendiente'}"><c:out value="${t[3]}" /></span></td>
                        <td><c:out value="${t[4]}" /></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
