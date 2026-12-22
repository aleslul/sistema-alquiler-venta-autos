<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="hayFiltros" value="${not empty filtroQ or not empty filtroTipoId or not empty filtroResultadoId or not empty filtroDesde or not empty filtroHasta or (esAdmin and not empty filtroSucursalId)}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Inspecciones de Vehículos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <style>
        .contenedor-amplio { max-width: 1320px; }
        .filtros-inspeccion {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 8px;
        }
        .filtros-inspeccion input[type="search"] {
            flex: 1 1 240px;
            min-width: 200px;
            height: 38px;
            padding: 0 12px;
            border: 1px solid var(--color-borde, #cbd5e1);
            border-radius: 6px;
            background: #ffffff;
            color: var(--color-texto, #0f172a);
            font-family: inherit;
            font-size: 0.86rem;
        }
        .filtros-inspeccion select,
        .filtros-inspeccion input[type="date"] {
            height: 38px;
            padding: 0 10px;
            border: 1px solid var(--color-borde, #cbd5e1);
            border-radius: 6px;
            background: #ffffff;
            color: var(--color-texto, #0f172a);
            font-family: inherit;
            font-size: 0.85rem;
        }
        .sede-tag {
            display: inline-flex;
            align-items: center;
            padding: 3px 10px;
            border-radius: 999px;
            background: #eff6ff;
            border: 1px solid #bfdbfe;
            color: #1e3a8a;
            font-size: 0.78rem;
            font-weight: 600;
            margin-left: 8px;
            vertical-align: middle;
        }
        #tablaInspecciones { width: 100%; font-size: 0.86rem; }
        #tablaInspecciones th, #tablaInspecciones td { padding: 10px 10px; vertical-align: middle; }
        .badge-ok { background: #dcfce7; color: #166534; }
        .badge-warn { background: #fef3c7; color: #92400e; }
        .badge-bad { background: #fee2e2; color: #991b1b; }
        .obs-celda {
            max-width: 230px;
            font-size: 0.82rem;
            color: #475569;
            white-space: normal;
            word-break: break-word;
        }
    </style>
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="inspecciones" />
    <jsp:param name="titulo" value="Inspecciones" />
</jsp:include>

<div class="contenedor contenedor-amplio">
    <div class="encabezado">
        <div>
            <h1>
                Inspecciones de Vehículos
                <c:if test="${not esAdmin and not empty sucursalUsuarioNombre}">
                    <span class="sede-tag">Sucursal: <c:out value="${sucursalUsuarioNombre}" /></span>
                </c:if>
            </h1>
        </div>
        <div class="acciones">
            <a class="btn" href="${ctx}/inspecciones?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nueva Inspección</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito" style="display:flex; flex-wrap:wrap; justify-content:space-between; align-items:center; gap:10px;">
            <span><c:out value="${mensaje}" /></span>
            <c:if test="${not empty sugerirIncidenciaDetalleId}">
                <a class="btn btn-sm" href="${ctx}/incidencias?accion=nuevo&detalleAlquilerId=${sugerirIncidenciaDetalleId}">
                    <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Reportar Incidencia ahora
                </a>
            </c:if>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <!-- ===== Barra de filtros en servidor (GET) ===== -->
    <form class="filtros-server" method="get" action="${ctx}/inspecciones">
        <div class="filtros-inspeccion">
            <input type="search" name="q" value="${fn:escapeXml(filtroQ)}"
                   placeholder="Código (RA-/RV-), placa, VIN o cliente..."
                   aria-label="Buscar inspecciones" autocomplete="off">

            <select name="tipoId" aria-label="Filtrar por tipo de inspección">
                <option value="">Todos los tipos</option>
                <c:forEach var="t" items="${tiposInspeccion}">
                    <option value="${t.tipoInspeccionId}" ${filtroTipoId == t.tipoInspeccionId ? 'selected' : ''}>
                        <c:out value="${t.nombre}" />
                    </option>
                </c:forEach>
            </select>

            <select name="resultadoId" aria-label="Filtrar por resultado">
                <option value="">Todos los resultados</option>
                <c:forEach var="r" items="${resultadosInspeccion}">
                    <option value="${r.resultadoInspeccionId}" ${filtroResultadoId == r.resultadoInspeccionId ? 'selected' : ''}>
                        <c:out value="${r.nombre}" />
                    </option>
                </c:forEach>
            </select>

            <input type="date" name="desde" value="${fn:escapeXml(filtroDesde)}" aria-label="Fecha desde" title="Desde">
            <input type="date" name="hasta" value="${fn:escapeXml(filtroHasta)}" aria-label="Fecha hasta" title="Hasta">

            <c:if test="${esAdmin}">
                <select name="sucursalId" aria-label="Filtrar por sucursal">
                    <option value="">Todas las sucursales</option>
                    <c:forEach var="s" items="${sucursales}">
                        <option value="${s.sucursalId}" ${filtroSucursalId == s.sucursalId ? 'selected' : ''}>
                            <c:out value="${s.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </c:if>

            <button type="submit" class="btn btn-sm">Buscar</button>
            <c:if test="${hayFiltros}">
                <a class="btn btn-sm btn-secundario" href="${ctx}/inspecciones">Limpiar</a>
            </c:if>
        </div>
    </form>

    <div class="tabla-contenedor">
        <table class="tabla" id="tablaInspecciones">
            <thead>
                <tr>
                    <th>Fecha / ID</th>
                    <th>Reserva y Cliente</th>
                    <th>Vehículo</th>
                    <th>Tipo / Sucursal</th>
                    <th>Km / Combustible</th>
                    <th>Inspector</th>
                    <th>Resultado</th>
                    <th>Observaciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="ins" items="${inspecciones}">
                    <c:set var="resLower" value="${fn:toLowerCase(ins.nombreResultado)}" />
                    <c:set var="claseRes" value="${fn:contains(resLower, 'rechaz') ? 'badge-bad' : (fn:contains(resLower, 'observ') ? 'badge-warn' : 'badge-ok')}" />
                    <tr>
                        <td>
                            <span class="celda-principal">#${ins.inspeccionId}</span>
                            <span class="celda-secundaria">${ins.fechaHoraFormateada}</span>
                        </td>
                        <td>
                            <span class="celda-principal">
                                <span class="codigo-pill"><c:out value="${not empty ins.codigoReserva ? ins.codigoReserva : 'Reserva #'.concat(ins.reservaId)}" /></span>
                                · <c:out value="${ins.tipoReserva}" />
                            </span>
                            <span class="celda-secundaria"><c:out value="${ins.nombreCliente}" /></span>
                        </td>
                        <td>
                            <span class="celda-principal"><c:out value="${ins.vehiculoDescripcion}" /></span>
                            <span class="celda-secundaria">
                                <c:out value="${not empty ins.placaVehiculo ? ins.placaVehiculo : 'Sin placa'}" />
                                · <c:out value="${ins.identificadorVehiculo}" />
                            </span>
                        </td>
                        <td>
                            <strong><c:out value="${ins.nombreTipo}" /></strong>
                            <c:if test="${not empty ins.nombreSucursal}">
                                <span class="celda-secundaria"><c:out value="${ins.nombreSucursal}" /></span>
                            </c:if>
                        </td>
                        <td>
                            <span class="celda-principal"><fmt:formatNumber value="${ins.kilometraje}" groupingUsed="true" /> km</span>
                            <span class="celda-secundaria">Combustible: <c:out value="${ins.nombreNivelCombustible}" /></span>
                        </td>
                        <td><c:out value="${ins.nombreTrabajador}" /></td>
                        <td>
                            <span class="badge ${claseRes}"><c:out value="${ins.nombreResultado}" /></span>
                        </td>
                        <td class="obs-celda">
                            <c:out value="${not empty ins.observaciones ? ins.observaciones : '—'}" />
                            <c:if test="${ins.sugiereIncidencia}">
                                <div style="margin-top:6px;">
                                    <a class="btn btn-sm btn-secundario"
                                       href="${ctx}/incidencias?accion=nuevo&detalleAlquilerId=${ins.detalleAlquilerId}">
                                        Reportar Incidencia
                                    </a>
                                </div>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty inspecciones and empty error}">
                    <tr>
                        <td colspan="8" class="vacio">
                            ${hayFiltros ? 'Ninguna inspección coincide con los filtros aplicados.' : 'No hay inspecciones registradas aún.'}
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <jsp:include page="/WEB-INF/views/componentes/paginacion.jsp">
        <jsp:param name="baseUrl" value="/inspecciones" />
    </jsp:include>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
