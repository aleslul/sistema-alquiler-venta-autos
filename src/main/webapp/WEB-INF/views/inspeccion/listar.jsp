<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Inspecciones de Vehículos</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <style>
        .contenedor-amplio { max-width: 1320px; }
        .filtros-barra {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 10px;
        }
        .filtros-barra select {
            height: 38px;
            padding: 0 10px;
            border: 1px solid var(--color-borde, #cbd5e1);
            border-radius: 8px;
            background: #ffffff;
            color: var(--color-texto, #0f172a);
            font-family: inherit;
            font-size: 0.85rem;
        }
        .filtros-barra .buscador { flex: 1 1 220px; min-width: 200px; }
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
        .paginacion {
            display: flex; flex-wrap: wrap; justify-content: center; gap: 6px; margin-top: 16px;
        }
        .paginacion button {
            display: inline-flex; align-items: center; justify-content: center; gap: 4px;
            min-width: 34px; height: 34px; padding: 0 10px;
            border: 1px solid #cbd5e1; border-radius: 8px;
            background: #ffffff; color: #1e293b; font-weight: 600; font-size: 0.84rem; cursor: pointer;
        }
        .paginacion button.activa { background: #1d4ed8; border-color: #1d4ed8; color: #ffffff; }
        .paginacion button:disabled { opacity: 0.45; cursor: not-allowed; }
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
            <h1>Inspecciones de Vehículos</h1>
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

    <!-- ===== Filtros en tiempo real ===== -->
    <div class="filtros">
        <div class="filtros-barra">
            <select id="filtroTipo" aria-label="Filtrar por tipo de inspección">
                <option value="TODOS">Todos los tipos</option>
                <c:forEach var="t" items="${tiposInspeccion}">
                    <option value="${fn:escapeXml(t.nombre)}"><c:out value="${t.nombre}" /></option>
                </c:forEach>
            </select>

            <select id="filtroResultado" aria-label="Filtrar por resultado">
                <option value="TODOS">Todos los resultados</option>
                <c:forEach var="r" items="${resultadosInspeccion}">
                    <option value="${fn:escapeXml(r.nombre)}"><c:out value="${r.nombre}" /></option>
                </c:forEach>
            </select>

            <div class="buscador">
                <input type="search" id="buscador"
                       placeholder="Buscar por #reserva, cliente, placa, VIN, vehículo o inspector..."
                       autocomplete="off">
            </div>

            <button type="button" id="btnLimpiar" class="btn btn-sm btn-secundario">Limpiar</button>
        </div>
    </div>

    <p class="contador">
        Mostrando <strong id="rangoFilas">0</strong> de <strong id="contadorFilas">0</strong> inspecciones
        <span style="color:#64748b;">(total: ${fn:length(inspecciones)})</span>
    </p>

    <div class="tabla-contenedor">
        <table class="tabla" id="tablaInspecciones">
            <thead>
                <tr>
                    <th>Fecha / ID</th>
                    <th>Reserva y Cliente</th>
                    <th>Vehículo</th>
                    <th>Tipo de Inspección</th>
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
                    <tr data-tipo="${fn:escapeXml(ins.nombreTipo)}"
                        data-resultado="${fn:escapeXml(ins.nombreResultado)}"
                        data-texto="res-${ins.reservaId} ${ins.reservaId} ${fn:escapeXml(fn:toLowerCase(ins.nombreCliente))} ${fn:escapeXml(fn:toLowerCase(ins.placaVehiculo))} ${fn:escapeXml(fn:toLowerCase(ins.identificadorVehiculo))} ${fn:escapeXml(fn:toLowerCase(ins.vehiculoDescripcion))} ${fn:escapeXml(fn:toLowerCase(ins.nombreTrabajador))} ${fn:escapeXml(fn:toLowerCase(ins.observaciones))}">
                        <td>
                            <span class="celda-principal">#${ins.inspeccionId}</span>
                            <span class="celda-secundaria">${ins.fechaHoraFormateada}</span>
                        </td>
                        <td>
                            <span class="celda-principal">Reserva #${ins.reservaId} · <c:out value="${ins.tipoReserva}" /></span>
                            <span class="celda-secundaria"><c:out value="${ins.nombreCliente}" /></span>
                        </td>
                        <td>
                            <span class="celda-principal"><c:out value="${ins.vehiculoDescripcion}" /></span>
                            <span class="celda-secundaria">
                                <c:out value="${not empty ins.placaVehiculo ? ins.placaVehiculo : 'Sin placa'}" />
                                · <c:out value="${ins.identificadorVehiculo}" />
                            </span>
                        </td>
                        <td><strong><c:out value="${ins.nombreTipo}" /></strong></td>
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
                                        + Reportar Incidencia
                                    </a>
                                </div>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty inspecciones and empty error}">
                    <tr><td colspan="8" class="vacio">No hay inspecciones registradas aún.</td></tr>
                </c:if>
                <tr id="filaSinResultados" style="display:none;">
                    <td colspan="8" class="vacio">Ninguna inspección coincide con los filtros.</td>
                </tr>
            </tbody>
        </table>
    </div>

    <nav class="paginacion" id="paginacion" aria-label="Paginación de inspecciones"></nav>
</div>

<script>
(function () {
    const POR_PAGINA = 10;
    const filas = Array.from(document.querySelectorAll('#tablaInspecciones tbody tr[data-tipo]'));
    const selTipo = document.getElementById('filtroTipo');
    const selRes = document.getElementById('filtroResultado');
    const buscador = document.getElementById('buscador');
    const btnLimpiar = document.getElementById('btnLimpiar');
    const elRango = document.getElementById('rangoFilas');
    const elContador = document.getElementById('contadorFilas');
    const sinResultados = document.getElementById('filaSinResultados');
    const navPag = document.getElementById('paginacion');

    let filtradas = [];
    let pagina = 1;

    function render() {
        const total = filtradas.length;
        const totalPag = Math.max(1, Math.ceil(total / POR_PAGINA));
        if (pagina > totalPag) pagina = totalPag;
        const ini = (pagina - 1) * POR_PAGINA;
        const fin = ini + POR_PAGINA;

        filas.forEach(tr => tr.style.display = 'none');
        filtradas.slice(ini, fin).forEach(tr => tr.style.display = '');

        elContador.textContent = total;
        elRango.textContent = total === 0 ? '0' : (ini + 1) + '–' + Math.min(fin, total);
        sinResultados.style.display = (filas.length > 0 && total === 0) ? '' : 'none';

        navPag.innerHTML = '';
        if (totalPag <= 1) return;

        const btn = (html, p, dis, act) => {
            const b = document.createElement('button');
            b.type = 'button'; b.innerHTML = html; b.disabled = dis;
            if (act) b.className = 'activa';
            b.addEventListener('click', () => { pagina = p; render(); });
            return b;
        };
        navPag.appendChild(btn('<svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-left"/></svg> Anterior', pagina - 1, pagina === 1, false));
        for (let p = 1; p <= totalPag; p++) navPag.appendChild(btn(String(p), p, false, p === pagina));
        navPag.appendChild(btn('Siguiente <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-right"/></svg>', pagina + 1, pagina === totalPag, false));
    }

    function filtrar() {
        const t = selTipo.value;
        const r = selRes.value;
        const q = buscador.value.trim().toLowerCase();
        filtradas = filas.filter(tr =>
            (t === 'TODOS' || tr.dataset.tipo === t) &&
            (r === 'TODOS' || tr.dataset.resultado === r) &&
            (q === '' || tr.dataset.texto.includes(q))
        );
        pagina = 1;
        render();
    }

    selTipo.addEventListener('change', filtrar);
    selRes.addEventListener('change', filtrar);
    buscador.addEventListener('input', filtrar);
    btnLimpiar.addEventListener('click', () => {
        selTipo.value = 'TODOS';
        selRes.value = 'TODOS';
        buscador.value = '';
        filtrar();
    });
    filtrar();
})();
</script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
