<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="hayFiltros" value="${not empty filtroQ or not empty filtroEstado}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reservas de Venta | Becerra Autos</title>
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
    <jsp:param name="titulo" value="Ventas" />
</jsp:include>

<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Reservas de Venta</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-exito" href="${ctx}/reservas-venta/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Registrar Separación</a>
        </div>
    </div>

    <form class="filtros-server" method="get" action="${ctx}/reservas-venta">
        <div class="filtros-server-fila">
            <input type="search" name="q" value="${fn:escapeXml(filtroQ)}"
                   placeholder="Buscar por código (RV-...), cliente, documento, marca, modelo o identificador..."
                   aria-label="Buscar reservas de venta" autocomplete="off">

            <select name="estado" aria-label="Filtrar por estado" onchange="this.form.submit()">
                <option value="">Todos los estados</option>
                <option value="Confirmada" ${filtroEstado == 'Confirmada' ? 'selected' : ''}>Confirmada</option>
                <option value="Finalizada" ${filtroEstado == 'Finalizada' ? 'selected' : ''}>Finalizada</option>
                <option value="Cancelada" ${filtroEstado == 'Cancelada' ? 'selected' : ''}>Cancelada</option>
            </select>

            <button type="submit" class="btn btn-sm">Buscar</button>
            <c:if test="${hayFiltros}">
                <a class="btn btn-sm btn-secundario" href="${ctx}/reservas-venta">Limpiar</a>
            </c:if>
        </div>
    </form>

    <div class="tabla-contenedor">
        <table class="tabla">
            <thead>
                <tr>
                    <th>N° Reserva</th>
                    <th>Cliente Comprador</th>
                    <th><c:out value="${not empty etiquetaColumnaIdentificador ? etiquetaColumnaIdentificador : 'Vehículo / Identificador'}" /></th>
                    <th>Modalidad</th>
                    <th>Precio Pactado</th>
                    <th>Abonado (Caja)</th>
                    <th>F. Entrega</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="r" items="${reservas}">
                    <c:choose>
                        <c:when test="${r.nombreEstado == 'Confirmada'}"><c:set var="claseEst" value="badge-confirmada" /></c:when>
                        <c:when test="${r.nombreEstado == 'Finalizada'}"><c:set var="claseEst" value="badge-finalizada" /></c:when>
                        <c:when test="${r.nombreEstado == 'Cancelada'}"><c:set var="claseEst" value="badge-cancelada" /></c:when>
                        <c:otherwise><c:set var="claseEst" value="badge-pendiente" /></c:otherwise>
                    </c:choose>
                    <tr>
                        <td><span class="codigo-pill"><c:out value="${r.codigoFormateado}" /></span></td>
                        <td><span class="celda-principal"><c:out value="${r.nombreCliente}" /></span></td>
                        <td>
                            <strong><c:out value="${r.identificadorVehiculo}" /></strong>
                            <c:if test="${not empty r.descripcionVehiculo}">
                                <span class="celda-secundaria"><c:out value="${r.descripcionVehiculo}" /></span>
                            </c:if>
                        </td>
                        <td><c:out value="${r.nombreModalidad}" /></td>
                        <td style="color: var(--marino); font-weight: 600;">S/ ${r.precioAcordado}</td>
                        <td style="color: #18794b; font-weight: 600;">
                            S/ ${r.montoSeparacion}
                            <span class="celda-secundaria">Saldo: S/ ${r.saldoPendiente}</span>
                        </td>
                        <td>
                            <c:out value="${r.entregaPactadaTexto}" />
                            <span class="celda-secundaria"><c:out value="${r.nombreSucursalEntrega}" /></span>
                        </td>
                        <td><span class="badge-estado ${claseEst}"><c:out value="${r.nombreEstado}" /></span></td>
                        <td>
                            <div class="acciones">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/reservas-venta/${r.token}">Detalle</a>
                                <c:if test="${r.nombreEstado != 'Cancelada'}">
                                    <a class="btn btn-sm btn-proforma"
                                       href="${ctx}/mi-reserva/comprobante.pdf?tipo=venta&amp;token=${r.tokenComprobante}"
                                       target="_blank" rel="noopener">
                                        <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-download"/></svg>Proforma
                                    </a>
                                </c:if>
                                <c:if test="${r.nombreEstado == 'Confirmada'}">
                                    <form method="post" action="${ctx}/reservas-venta"
                                          data-confirmar="¿Confirmar el pago del saldo pendiente (S/ ${r.saldoPendiente}) y registrar la entrega definitiva del vehículo?"
                                          data-confirmar-titulo="Liquidar y entregar venta"
                                          data-confirmar-boton="Confirmar liquidación"
                                          data-confirmar-tipo="exito">
                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                        <input type="hidden" name="accion" value="liquidar">
                                        <input type="hidden" name="token" value="${r.token}">
                                        <button type="submit" class="btn btn-sm btn-exito">Liquidar</button>
                                    </form>
                                    <form method="post" action="${ctx}/reservas-venta"
                                          data-confirmar="¿Cancelar la reserva ${fn:escapeXml(r.codigoFormateado)}? El monto de separación NO es reembolsable y el vehículo volverá a estar Disponible."
                                          data-confirmar-titulo="Cancelar separación de venta"
                                          data-confirmar-boton="Sí, cancelar"
                                          data-confirmar-tipo="peligro">
                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                        <input type="hidden" name="accion" value="cancelar">
                                        <input type="hidden" name="token" value="${r.token}">
                                        <button type="submit" class="btn btn-sm btn-peligro">Cancelar</button>
                                    </form>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty reservas}">
                    <tr>
                        <td colspan="9" class="ui-vacio">
                            <div class="ui-vacio-icono" aria-hidden="true">
                                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                                    <polyline points="14 2 14 8 20 8"></polyline>
                                    <line x1="16" y1="13" x2="8" y2="13"></line>
                                    <line x1="16" y1="17" x2="8" y2="17"></line>
                                </svg>
                            </div>
                            <p class="ui-vacio-titulo">${hayFiltros ? 'Sin resultados para tu búsqueda' : 'No hay separaciones de venta'}</p>
                            <p class="ui-vacio-texto">
                                ${hayFiltros ? 'Intenta con otro término o restablece el filtro de estado.' : 'Registra una separación de venta para emitir proformas y gestionar la entrega.'}
                            </p>
                            <c:choose>
                                <c:when test="${hayFiltros}">
                                    <a class="btn btn-sm btn-secundario" href="${ctx}/reservas-venta">Limpiar filtros</a>
                                </c:when>
                                <c:otherwise>
                                    <a class="btn btn-sm btn-exito" href="${ctx}/reservas-venta/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Registrar Separación</a>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <jsp:include page="/WEB-INF/views/componentes/paginacion.jsp">
        <jsp:param name="baseUrl" value="/reservas-venta" />
    </jsp:include>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
