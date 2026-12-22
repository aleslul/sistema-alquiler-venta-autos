<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="hayFiltros" value="${not empty filtroQ or not empty filtroTipo or not empty filtroEstado or not empty filtroDesde or not empty filtroHasta}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Caja y Transacciones | Becerra Autos</title>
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
    <jsp:param name="activo" value="caja" />
    <jsp:param name="titulo" value="Caja" />
</jsp:include>

<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Caja y Transacciones</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-exito" href="${ctx}/transacciones/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Registrar Movimiento</a>
        </div>
    </div>

    <c:if test="${not empty resumen}">
        <div class="ui-kpi-grid">
            <div class="ui-kpi-card verde">
                <span class="ui-kpi-etiqueta">Total Recaudado</span>
                <span class="ui-kpi-valor" style="color: #18794b;">S/ ${resumen.totalRecaudado()}</span>
            </div>
            <div class="ui-kpi-card">
                <span class="ui-kpi-etiqueta">Saldos Pendientes por Cobrar</span>
                <span class="ui-kpi-valor" style="color: #a6342c;">S/ ${resumen.totalPendiente()}</span>
            </div>
            <div class="ui-kpi-card destacado">
                <span class="ui-kpi-etiqueta">Garantías Devueltas</span>
                <span class="ui-kpi-valor">S/ ${resumen.totalGarantiasDevueltas()}</span>
            </div>
            <div class="ui-kpi-card">
                <span class="ui-kpi-etiqueta">Movimientos Registrados</span>
                <span class="ui-kpi-valor">${resumen.cantidadMovimientos()}</span>
            </div>
        </div>
    </c:if>

    <form class="filtros-server" method="get" action="${ctx}/transacciones">
        <div class="filtros-server-fila">
            <input type="search" name="q" value="${fn:escapeXml(filtroQ)}"
                   placeholder="Buscar por código (RA-/RV-), cliente, documento o trabajador..."
                   aria-label="Buscar transacciones" autocomplete="off">

            <select name="tipo" aria-label="Filtrar por tipo de transacción" onchange="this.form.submit()">
                <option value="">Todos los conceptos</option>
                <c:forEach var="t" items="${tiposTransaccion}">
                    <option value="${fn:escapeXml(t.nombre())}" ${filtroTipo == t.nombre() ? 'selected' : ''}><c:out value="${t.nombre()}" /></option>
                </c:forEach>
            </select>

            <select name="estado" aria-label="Filtrar por estado de pago" onchange="this.form.submit()">
                <option value="">Todos los estados</option>
                <c:forEach var="e" items="${estadosPago}">
                    <option value="${fn:escapeXml(e.nombre())}" ${filtroEstado == e.nombre() ? 'selected' : ''}><c:out value="${e.nombre()}" /></option>
                </c:forEach>
            </select>
        </div>

        <div class="filtros-server-fila">
            <span class="filtros-etiqueta">Desde</span>
            <input type="date" name="desde" value="${fn:escapeXml(filtroDesde)}" aria-label="Fecha desde"
                   style="padding: 8px 12px; border: 1px solid var(--borde); border-radius: 6px; font-family: inherit;">
            <span class="filtros-etiqueta">Hasta</span>
            <input type="date" name="hasta" value="${fn:escapeXml(filtroHasta)}" aria-label="Fecha hasta"
                   style="padding: 8px 12px; border: 1px solid var(--borde); border-radius: 6px; font-family: inherit;">
            <button type="submit" class="btn btn-sm">Filtrar</button>
            <c:if test="${hayFiltros}">
                <a class="btn btn-sm btn-secundario" href="${ctx}/transacciones">Limpiar</a>
            </c:if>
        </div>
    </form>

    <div class="tabla-contenedor">
        <table class="tabla">
            <thead>
                <tr>
                    <th>Fecha</th>
                    <th>Reserva</th>
                    <th>Cliente</th>
                    <th>Concepto</th>
                    <th>Monto</th>
                    <th>Estado</th>
                    <th>Responsable</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="tx" items="${transacciones}">
                    <tr>
                        <td><c:out value="${tx.fechaTexto()}" /></td>
                        <td>
                            <a href="${ctx}/${tx.tipoReserva() == 'Venta' ? 'reservas-venta' : 'reservas-alquiler'}/${tx.reservaToken()}" style="text-decoration:none;">
                                <span class="codigo-pill"><c:out value="${tx.codigoReserva()}" /></span>
                            </a>
                            <span class="celda-secundaria"><c:out value="${tx.tipoReserva()}" /></span>
                        </td>
                        <td>
                            <span class="celda-principal"><c:out value="${tx.nombreCliente()}" /></span>
                            <span class="celda-secundaria"><c:out value="${tx.documentoCliente()}" /></span>
                        </td>
                        <td><c:out value="${tx.tipoTransaccion()}" /></td>
                        <td style="font-weight: 700; color: ${tx.tipoTransaccion() == 'Devolución Garantía' ? '#8a5a14' : 'var(--marino)'};">
                            S/ ${tx.monto()}
                        </td>
                        <td>
                            <span class="badge-estado ${tx.pendiente() ? 'badge-pendiente' : 'badge-activo'}">
                                <c:out value="${tx.estadoPago()}" />
                            </span>
                        </td>
                        <td><c:out value="${tx.nombreTrabajador()}" /></td>
                        <td>
                            <div class="acciones">
                                <c:if test="${tx.pendiente()}">
                                    <form method="post" action="${ctx}/transacciones"
                                          data-confirmar="¿Confirmar el cobro en caja de S/ ${tx.monto()} correspondiente a ${fn:escapeXml(tx.codigoReserva())}?"
                                          data-confirmar-titulo="Cobrar saldo pendiente"
                                          data-confirmar-boton="Confirmar cobro"
                                          data-confirmar-tipo="exito">
                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                        <input type="hidden" name="accion" value="cobrar">
                                        <input type="hidden" name="token" value="${tx.token()}">
                                        <button type="submit" class="btn btn-sm btn-exito">Cobrar</button>
                                    </form>
                                </c:if>
                                <a class="btn btn-sm btn-secundario"
                                   href="${ctx}/${tx.tipoReserva() == 'Venta' ? 'reservas-venta' : 'reservas-alquiler'}/${tx.reservaToken()}">Ver reserva</a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty transacciones}">
                    <tr>
                        <td colspan="8" class="ui-vacio">
                            <div class="ui-vacio-icono" aria-hidden="true">
                                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <rect x="2" y="5" width="20" height="14" rx="2"></rect>
                                    <line x1="2" y1="10" x2="22" y2="10"></line>
                                </svg>
                            </div>
                            <p class="ui-vacio-titulo">${hayFiltros ? 'Sin movimientos para estos filtros' : 'No hay movimientos de caja'}</p>
                            <p class="ui-vacio-texto">
                                ${hayFiltros ? 'Prueba ampliando el rango de fechas o limpiando los filtros.' : 'Los pagos de alquileres, garantías, separaciones y liquidaciones aparecerán aquí.'}
                            </p>
                            <c:if test="${hayFiltros}">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/transacciones">Limpiar filtros</a>
                            </c:if>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <jsp:include page="/WEB-INF/views/componentes/paginacion.jsp">
        <jsp:param name="baseUrl" value="/transacciones" />
    </jsp:include>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
