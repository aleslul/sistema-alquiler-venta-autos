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
    <title>Reservas de Alquiler | Becerra Autos</title>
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
    <jsp:param name="titulo" value="Alquileres" />
</jsp:include>

<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Reservas de Alquiler</h1>
        </div>
        <div class="acciones">
            <a class="btn" href="${ctx}/reservas-alquiler/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nueva Reserva</a>
        </div>
    </div>

    <form class="filtros-server" method="get" action="${ctx}/reservas-alquiler">
        <div class="filtros-server-fila">
            <input type="search" name="q" value="${fn:escapeXml(filtroQ)}"
                   placeholder="Buscar por código (RA-...), cliente, documento, sede o identificador..."
                   aria-label="Buscar reservas de alquiler" autocomplete="off">

            <select name="estado" aria-label="Filtrar por estado" onchange="this.form.submit()">
                <option value="">Todos los estados</option>
                <option value="Confirmada" ${filtroEstado == 'Confirmada' ? 'selected' : ''}>Confirmada</option>
                <option value="En curso" ${filtroEstado == 'En curso' ? 'selected' : ''}>En curso</option>
                <option value="Finalizada" ${filtroEstado == 'Finalizada' ? 'selected' : ''}>Finalizada</option>
                <option value="Cancelada" ${filtroEstado == 'Cancelada' ? 'selected' : ''}>Cancelada</option>
                <option value="Pendiente" ${filtroEstado == 'Pendiente' ? 'selected' : ''}>Pendiente</option>
            </select>

            <button type="submit" class="btn btn-sm">Buscar</button>
            <c:if test="${hayFiltros}">
                <a class="btn btn-sm btn-secundario" href="${ctx}/reservas-alquiler">Limpiar</a>
            </c:if>
        </div>
    </form>

    <div class="tabla-contenedor">
        <table class="tabla">
            <thead>
                <tr>
                    <th>N° Reserva</th>
                    <th>Cliente</th>
                    <th>Recogida</th>
                    <th>Devolución</th>
                    <th>Sucursales</th>
                    <th><c:out value="${not empty etiquetaColumnaIdentificador ? etiquetaColumnaIdentificador : 'Vehículo / Identificador'}" /></th>
                    <th>Total</th>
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
                        <c:when test="${r.nombreEstado == 'En curso'}"><c:set var="claseEst" value="badge-en-curso" /></c:when>
                        <c:otherwise><c:set var="claseEst" value="badge-pendiente" /></c:otherwise>
                    </c:choose>
                    <tr>
                        <td><span class="codigo-pill"><c:out value="${r.codigoFormateado}" /></span></td>
                        <td><span class="celda-principal"><c:out value="${r.nombreCliente}" /></span></td>
                        <td><c:out value="${r.recogidaTexto}" /></td>
                        <td><c:out value="${r.devPrevistaTexto}" /></td>
                        <td>
                            <c:out value="${r.nombreSucursalRecogida}" />
                            <span class="celda-secundaria">Dev.: <c:out value="${r.nombreSucursalDevolucion}" /></span>
                        </td>
                        <td>
                            <strong>${r.cantidadVehiculos}</strong> unid.
                            <span class="celda-secundaria"><c:out value="${r.identificadoresVehiculos}" /></span>
                        </td>
                        <td style="color: var(--marino); font-weight: 600;">
                            S/ ${r.montoTotal}
                            <span class="celda-secundaria" style="color:#18794b;">Garantía: S/ ${r.depositoGarantia}</span>
                        </td>
                        <td><span class="badge-estado ${claseEst}"><c:out value="${r.nombreEstado}" /></span></td>
                        <td>
                            <div class="acciones">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/reservas-alquiler/${r.token}">Detalle</a>
                                <c:if test="${r.nombreEstado != 'Cancelada'}">
                                    <a class="btn btn-sm btn-proforma"
                                       href="${ctx}/mi-reserva/comprobante.pdf?tipo=alquiler&amp;token=${r.tokenComprobante}"
                                       target="_blank" rel="noopener">
                                        <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-download"/></svg>Comprobante
                                    </a>
                                </c:if>
                                <c:if test="${r.nombreEstado == 'Confirmada' or r.nombreEstado == 'En curso'}">
                                    <a class="btn btn-sm btn-exito" href="${ctx}/reservas-alquiler/${r.token}/liquidar">Liquidar</a>
                                </c:if>
                                <c:if test="${r.nombreEstado == 'Confirmada'}">
                                    <form method="post" action="${ctx}/reservas-alquiler"
                                          data-confirmar="¿Desea cancelar la reserva ${fn:escapeXml(r.codigoFormateado)}? Los vehículos volverán inmediatamente al estado Disponible."
                                          data-confirmar-titulo="Cancelar reserva de alquiler"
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
                                    <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                                    <line x1="16" y1="2" x2="16" y2="6"></line>
                                    <line x1="8" y1="2" x2="8" y2="6"></line>
                                    <line x1="3" y1="10" x2="21" y2="10"></line>
                                </svg>
                            </div>
                            <p class="ui-vacio-titulo">${hayFiltros ? 'Sin reservas que coincidan' : 'No hay reservas de alquiler'}</p>
                            <p class="ui-vacio-texto">
                                ${hayFiltros ? 'Prueba ajustando el texto de búsqueda o cambiando el filtro de estado.' : 'Registra la primera reserva consultando vehículos disponibles por sede y periodo.'}
                            </p>
                            <c:choose>
                                <c:when test="${hayFiltros}">
                                    <a class="btn btn-sm btn-secundario" href="${ctx}/reservas-alquiler">Limpiar filtros</a>
                                </c:when>
                                <c:otherwise>
                                    <a class="btn btn-sm" href="${ctx}/reservas-alquiler/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nueva Reserva</a>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <jsp:include page="/WEB-INF/views/componentes/paginacion.jsp">
        <jsp:param name="baseUrl" value="/reservas-alquiler" />
    </jsp:include>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
