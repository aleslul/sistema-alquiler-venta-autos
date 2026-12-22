<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:choose>
    <c:when test="${reserva.nombreEstado == 'Confirmada'}"><c:set var="claseEst" value="badge-confirmada" /></c:when>
    <c:when test="${reserva.nombreEstado == 'Finalizada'}"><c:set var="claseEst" value="badge-finalizada" /></c:when>
    <c:when test="${reserva.nombreEstado == 'Cancelada'}"><c:set var="claseEst" value="badge-cancelada" /></c:when>
    <c:otherwise><c:set var="claseEst" value="badge-pendiente" /></c:otherwise>
</c:choose>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Detalle de Venta <c:out value="${reserva.codigoFormateado}" /> | Becerra Autos</title>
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
    <jsp:param name="activo" value="venta" />
    <jsp:param name="titulo" value="Detalle de Venta" />
</jsp:include>

<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Detalle de Venta <span class="codigo-pill" style="font-size: 16px; vertical-align: middle;"><c:out value="${reserva.codigoFormateado}" /></span></h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/reservas-venta">Volver al listado</a>
            <c:if test="${reserva.nombreEstado != 'Cancelada'}">
                <a class="btn btn-proforma"
                   href="${ctx}/mi-reserva/comprobante.pdf?tipo=venta&amp;token=${reserva.tokenComprobante}"
                   target="_blank" rel="noopener">
                    <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-download"/></svg>Proforma
                </a>
            </c:if>
        </div>
    </div>

    <div class="ui-kpi-grid">
        <div class="ui-kpi-card destacado">
            <span class="ui-kpi-etiqueta">Precio Acordado</span>
            <span class="ui-kpi-valor">S/ ${reserva.precioAcordado}</span>
        </div>
        <div class="ui-kpi-card verde">
            <span class="ui-kpi-etiqueta">Separación (No reembolsable)</span>
            <span class="ui-kpi-valor" style="color: #18794b;">S/ ${reserva.montoSeparacion}</span>
        </div>
        <div class="ui-kpi-card">
            <span class="ui-kpi-etiqueta">Saldo Pendiente</span>
            <span class="ui-kpi-valor" style="color: var(--azul);">S/ ${reserva.saldoPendiente}</span>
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
                <span class="celda-secundaria">Cliente Comprador</span>
                <span class="celda-principal"><c:out value="${reserva.nombreCliente}" /></span>
                <span class="celda-secundaria"><c:out value="${reserva.documentoCliente}" /></span>
            </div>
            <div>
                <span class="celda-secundaria">Vehículo (<c:out value="${not empty etiquetaIdentificador ? etiquetaIdentificador : 'Placa / Identificador'}" />)</span>
                <span class="celda-principal"><c:out value="${reserva.descripcionVehiculo}" /></span>
                <span class="celda-secundaria"><c:out value="${reserva.identificadorVehiculo}" /></span>
            </div>
            <div>
                <span class="celda-secundaria">Sucursal de Entrega y Modalidad</span>
                <span><c:out value="${reserva.nombreSucursalEntrega}" /></span>
                <span class="celda-secundaria"><c:out value="${reserva.nombreModalidad}" /></span>
            </div>
            <div>
                <span class="celda-secundaria">Registro y Fechas de Entrega</span>
                <span>Registrada: <c:out value="${reserva.creacionTexto}" /></span>
                <span class="celda-secundaria">Pactada: <c:out value="${reserva.entregaPactadaTexto}" /> · Real: <c:out value="${reserva.entregaRealTexto}" /></span>
            </div>
        </div>

        <c:if test="${reserva.nombreEstado == 'Confirmada'}">
            <div class="acciones" style="margin-top: 16px; padding-top: 14px; border-top: 1px solid var(--borde);">
                <form method="post" action="${ctx}/reservas-venta"
                      data-confirmar="¿Confirmar el pago del saldo pendiente (S/ ${reserva.saldoPendiente}) y entregar definitivamente el vehículo?"
                      data-confirmar-titulo="Liquidar y entregar venta"
                      data-confirmar-boton="Confirmar liquidación"
                      data-confirmar-tipo="exito">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <input type="hidden" name="accion" value="liquidar">
                    <input type="hidden" name="token" value="${reserva.token}">
                    <button type="submit" class="btn btn-exito">Liquidar y Entregar</button>
                </form>
                <form method="post" action="${ctx}/reservas-venta"
                      data-confirmar="¿Cancelar la reserva ${fn:escapeXml(reserva.codigoFormateado)}? El monto de separación NO será reembolsado y el vehículo volverá a estar Disponible."
                      data-confirmar-titulo="Cancelar separación de venta"
                      data-confirmar-boton="Sí, cancelar"
                      data-confirmar-tipo="peligro">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <input type="hidden" name="accion" value="cancelar">
                    <input type="hidden" name="token" value="${reserva.token}">
                    <button type="submit" class="btn btn-peligro">Cancelar Separación</button>
                </form>
            </div>
        </c:if>
    </div>

    <c:if test="${not empty inspecciones}">
        <div class="seccion-tipo" style="display:block;">
            <h3>Inspección Pre-Entrega de Venta</h3>
            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead><tr><th>Tipo</th><th>Resultado</th><th>Kilometraje</th><th>Combustible</th><th>Fecha</th></tr></thead>
                    <tbody>
                    <c:forEach var="ins" items="${inspecciones}">
                        <tr>
                            <td><c:out value="${ins.tipoInspeccion()}" /></td>
                            <td>
                                <span class="badge-estado ${ins.resultado() == 'Aprobada' ? 'badge-activo' : (ins.resultado() == 'Rechazada' ? 'badge-cancelada' : 'badge-pendiente')}">
                                    <c:out value="${ins.resultado()}" />
                                </span>
                            </td>
                            <td>${ins.kilometraje()} km</td>
                            <td><c:out value="${ins.nivelCombustible()}" /></td>
                            <td><c:out value="${ins.fechaTexto()}" /></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </c:if>

    <div class="seccion-tipo" style="display:block;">
        <h3>Movimientos Financieros</h3>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>Concepto</th>
                        <th>Monto</th>
                        <th>Fecha</th>
                        <th>Estado</th>
                        <th>Responsable</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="t" items="${transacciones}">
                    <tr>
                        <td><c:out value="${t[0]}" /></td>
                        <td style="font-weight:600; color: var(--marino);">S/ ${t[1]}</td>
                        <td><c:out value="${t[2]}" /></td>
                        <td><span class="badge-estado ${t[3] == 'Cancelado' || t[3] == 'Pagado' ? 'badge-activo' : 'badge-pendiente'}"><c:out value="${t[3]}" /></span></td>
                        <td><c:out value="${t[4]}" /></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty transacciones}">
                    <tr><td colspan="5" class="vacio">No hay movimientos registrados para esta venta.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
