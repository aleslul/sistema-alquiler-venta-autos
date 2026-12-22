<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%-- Resolver dinámicamente el ID de estado de pago "Pagado" o "Cancelado" para botón rápido --%>
<c:set var="idPagado" value="0" />
<c:forEach var="ep" items="${estadosPago}">
    <c:set var="epLow" value="${fn:toLowerCase(ep.nombre)}" />
    <c:if test="${idPagado == 0 and (fn:contains(epLow, 'pagad') or fn:contains(epLow, 'cancelad'))}">
        <c:set var="idPagado" value="${ep.estadoPagoId}" />
    </c:if>
</c:forEach>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Incidencias y Penalidades</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <style>
        .contenedor-amplio { max-width: 1320px; }
        .filtros-barra {
            display: flex; flex-wrap: wrap; align-items: center; gap: 10px;
        }
        .filtros-barra select {
            height: 38px; padding: 0 10px;
            border: 1px solid var(--color-borde, #cbd5e1); border-radius: 8px;
            background: #ffffff; color: var(--color-texto, #0f172a);
            font-family: inherit; font-size: 0.85rem;
        }
        .filtros-barra .buscador { flex: 1 1 220px; min-width: 200px; }
        #tablaIncidencias { width: 100%; font-size: 0.86rem; }
        #tablaIncidencias th, #tablaIncidencias td { padding: 10px 10px; vertical-align: middle; }
        .badge-leve { background: #fef9c3; color: #854d0e; }
        .badge-moderado { background: #ffedd5; color: #9a3412; }
        .badge-grave { background: #fee2e2; color: #991b1b; }
        .badge-pagado { background: #dcfce7; color: #166534; }
        .badge-pendiente { background: #f1f5f9; color: #475569; }
        .desc-celda { max-width: 220px; font-size: 0.82rem; color: #334155; word-break: break-word; }
        .btn-evidencia {
            display: inline-flex; align-items: center; gap: 6px;
            padding: 4px 8px; border: 1px solid #cbd5e1; border-radius: 8px;
            background: #f8fafc; color: #1e293b; font-size: 0.78rem; font-weight: 600; cursor: pointer;
        }
        .btn-evidencia:hover { border-color: #2563eb; color: #2563eb; }
        .btn-evidencia img { width: 32px; height: 24px; object-fit: cover; border-radius: 4px; }
        .acciones-celda { display: flex; flex-direction: column; gap: 5px; min-width: 96px; }
        .acciones-celda .btn { width: 100%; text-align: center; padding: 5px 8px; font-size: 0.78rem; box-sizing: border-box; }
        .paginacion { display: flex; flex-wrap: wrap; justify-content: center; gap: 6px; margin-top: 16px; }
        .paginacion button {
            min-width: 34px; height: 34px; padding: 0 10px;
            border: 1px solid #cbd5e1; border-radius: 8px;
            background: #ffffff; color: #1e293b; font-weight: 600; font-size: 0.84rem; cursor: pointer;
        }
        .paginacion button.activa { background: #1d4ed8; border-color: #1d4ed8; color: #ffffff; }
        .paginacion button:disabled { opacity: 0.45; cursor: not-allowed; }

        /* Modal visor de evidencias adaptable al tamaño real de la imagen */
        .modal-ev-overlay {
            position: fixed; inset: 0; background: rgba(15, 23, 42, 0.78);
            backdrop-filter: blur(4px);
            display: none; align-items: center; justify-content: center;
            padding: 20px 64px; z-index: 2000; box-sizing: border-box;
        }
        .modal-ev-overlay.abierto { display: flex; }
        .modal-ev-caja {
            position: relative;
            width: fit-content;
            max-width: 92vw;
            max-height: 90vh;
            display: flex;
            flex-direction: column;
            background: #0f172a; color: #ffffff;
            border-radius: 10px; padding: 12px; border: 1px solid #334155;
            box-sizing: border-box;
            overflow: auto;
        }
        .modal-ev-header {
            display: flex; justify-content: space-between; align-items: center; gap: 16px;
            margin-bottom: 10px; flex-shrink: 0;
        }
        .modal-ev-header h3 { margin: 0; font-size: 0.94rem; color: #f8fafc; }
        .modal-ev-cerrar {
            width: 34px; height: 34px; flex-shrink: 0; border: 1px solid rgba(255, 255, 255, 0.2); border-radius: 50%;
            background: rgba(255, 255, 255, 0.12); color: #ffffff; cursor: pointer;
            display: inline-flex; align-items: center; justify-content: center;
        }
        .modal-ev-cerrar:hover { background: rgba(255, 255, 255, 0.24); }
        .modal-ev-visor {
            position: relative; border-radius: 6px;
            overflow: hidden; background: #1e293b;
            display: flex; align-items: center; justify-content: center;
        }
        .modal-ev-visor img {
            display: block;
            width: auto;
            height: auto;
            max-width: 90vw;
            max-height: 82vh;
            object-fit: contain;
        }
        .modal-ev-nav {
            position: fixed; top: 50%; transform: translateY(-50%);
            z-index: 2010;
            width: 42px; height: 42px; border: 1px solid rgba(255, 255, 255, 0.2); border-radius: 50%;
            background: rgba(15, 23, 42, 0.85); color: #ffffff; cursor: pointer;
            display: inline-flex; align-items: center; justify-content: center;
        }
        .modal-ev-nav:hover { background: rgba(15, 23, 42, 0.98); }
        .modal-ev-prev { left: 16px; }
        .modal-ev-next { right: 16px; }
        .modal-ev-contador {
            position: absolute; right: 10px; bottom: 10px;
            background: rgba(15, 23, 42, 0.82); padding: 3px 10px; border-radius: 999px; font-size: 0.78rem;
        }
        .modal-ev-thumbs { display: flex; gap: 8px; overflow-x: auto; margin-top: 10px; max-width: 88vw; flex-shrink: 0; }
        .modal-ev-thumb {
            flex: 0 0 64px; height: 44px; padding: 0; border: 2px solid transparent; border-radius: 6px;
            overflow: hidden; background: #1e293b; cursor: pointer; opacity: 0.65;
        }
        .modal-ev-thumb.activa, .modal-ev-thumb:hover { opacity: 1; border-color: #38bdf8; }
        .modal-ev-thumb img { width: 100%; height: 100%; object-fit: cover; }
        @media (max-width: 640px) {
            .modal-ev-overlay { padding: 12px; }
            .modal-ev-nav { width: 36px; height: 36px; }
            .modal-ev-prev { left: 8px; }
            .modal-ev-next { right: 8px; }
        }
    </style>
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="incidencias" />
    <jsp:param name="titulo" value="Incidencias" />
</jsp:include>

<div class="contenedor contenedor-amplio">
    <div class="encabezado">
        <div>
            <h1>Incidencias y Penalidades</h1>
        </div>
        <div class="acciones">
            <a class="btn" href="${ctx}/incidencias?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nueva Incidencia</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <!-- ===== Filtros ===== -->
    <div class="filtros">
        <div class="filtros-barra">
            <select id="filtroGravedad" aria-label="Filtrar por gravedad">
                <option value="TODOS">Todas las gravedades</option>
                <c:forEach var="g" items="${gravedades}">
                    <option value="${fn:escapeXml(g.nombre)}"><c:out value="${g.nombre}" /> (${g.porcentajePenalidad}%)</option>
                </c:forEach>
            </select>

            <select id="filtroPago" aria-label="Filtrar por estado de pago">
                <option value="TODOS">Todos los estados de pago</option>
                <c:forEach var="ep" items="${estadosPago}">
                    <option value="${fn:escapeXml(ep.nombre)}"><c:out value="${ep.nombre}" /></option>
                </c:forEach>
            </select>

            <div class="buscador">
                <input type="search" id="buscador"
                       placeholder="Buscar por #reserva, cliente, placa, VIN o descripción..."
                       autocomplete="off">
            </div>

            <button type="button" id="btnLimpiar" class="btn btn-sm btn-secundario">Limpiar</button>
        </div>
    </div>

    <p class="contador">
        Mostrando <strong id="rangoFilas">0</strong> de <strong id="contadorFilas">0</strong> incidencias
        <span style="color:#64748b;">(total: ${fn:length(incidencias)})</span>
    </p>

    <div class="tabla-contenedor">
        <table class="tabla" id="tablaIncidencias">
            <thead>
                <tr>
                    <th>ID / Reserva</th>
                    <th>Vehículo</th>
                    <th>Gravedad</th>
                    <th>Penalidad</th>
                    <th>Estado Pago</th>
                    <th>Descripción</th>
                    <th>Evidencia</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="inc" items="${incidencias}">
                    <c:set var="gravLow" value="${fn:toLowerCase(inc.nombreGravedad)}" />
                    <c:set var="claseGrav" value="${fn:contains(gravLow, 'grave') ? 'badge-grave' : (fn:contains(gravLow, 'moder') ? 'badge-moderado' : 'badge-leve')}" />
                    <tr data-gravedad="${fn:escapeXml(inc.nombreGravedad)}"
                        data-pago="${fn:escapeXml(inc.nombreEstadoPago)}"
                        data-texto="res-${inc.reservaId} ${inc.reservaId} ${fn:escapeXml(fn:toLowerCase(inc.nombreCliente))} ${fn:escapeXml(fn:toLowerCase(inc.placaVehiculo))} ${fn:escapeXml(fn:toLowerCase(inc.identificadorVehiculo))} ${fn:escapeXml(fn:toLowerCase(inc.vehiculoDescripcion))} ${fn:escapeXml(fn:toLowerCase(inc.descripcion))}">
                        <td>
                            <span class="celda-principal">#${inc.incidenciaId} · Reserva #${inc.reservaId}</span>
                            <span class="celda-secundaria"><c:out value="${inc.nombreCliente}" /></span>
                            <span class="celda-secundaria">Resp.: <c:out value="${inc.nombreTrabajador}" /></span>
                        </td>
                        <td>
                            <span class="celda-principal"><c:out value="${inc.vehiculoDescripcion}" /></span>
                            <span class="celda-secundaria">
                                <c:out value="${not empty inc.placaVehiculo ? inc.placaVehiculo : 'Sin placa'}" />
                                · <c:out value="${inc.identificadorVehiculo}" />
                            </span>
                        </td>
                        <td>
                            <span class="badge ${claseGrav}"><c:out value="${inc.nombreGravedad}" /></span>
                        </td>
                        <td>
                            <span class="celda-principal">
                                S/ <fmt:formatNumber value="${inc.costoPenalidad}" minFractionDigits="2" maxFractionDigits="2" />
                            </span>
                            <span class="celda-secundaria">
                                Base: S/ <fmt:formatNumber value="${inc.subtotalVehiculo}" minFractionDigits="2" maxFractionDigits="2" />
                            </span>
                        </td>
                        <td>
                            <span class="badge ${inc.pagada ? 'badge-pagado' : 'badge-pendiente'}">
                                <c:out value="${inc.nombreEstadoPago}" />
                            </span>
                        </td>
                        <td class="desc-celda"><c:out value="${inc.descripcion}" /></td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty inc.evidenciaUrl}">
                                    <button type="button" class="btn-evidencia"
                                            onclick="abrirVisorEvidencia(${inc.incidenciaId}, 'Incidencia #${inc.incidenciaId} · Reserva #${inc.reservaId}')">
                                        <img src="${fn:escapeXml(inc.evidenciaUrl)}" alt="Evidencia">
                                        <span>${inc.totalEvidencias > 1 ? inc.totalEvidencias : 1} foto${inc.totalEvidencias > 1 ? 's' : ''}</span>
                                    </button>
                                </c:when>
                                <c:otherwise>
                                    <span style="color:#94a3b8; font-size:0.8rem;">Sin fotos</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <div class="acciones-celda">
                                <c:choose>
                                    <c:when test="${inc.pagada}">
                                        <span style="font-size:0.76rem; color:#64748b; font-style:italic; text-align:center;">
                                            Cerrada (Pagada)
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <a class="btn btn-sm btn-secundario"
                                           href="${ctx}/incidencias?accion=editar&id=${inc.incidenciaId}">Editar</a>
                                        <c:if test="${idPagado > 0}">
                                            <form method="post" action="${ctx}/incidencias" style="margin:0;"
                                                  onsubmit="return confirm('¿Marcar la penalidad de la incidencia #${inc.incidenciaId} como pagada? Una vez pagada no podrá modificarse.');">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                <input type="hidden" name="accion" value="estadoPago">
                                                <input type="hidden" name="id" value="${inc.incidenciaId}">
                                                <input type="hidden" name="estadoPagoId" value="${idPagado}">
                                                <button type="submit" class="btn btn-sm">Marcar pagada</button>
                                            </form>
                                        </c:if>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty incidencias and empty error}">
                    <tr><td colspan="8" class="vacio">No hay incidencias registradas aún.</td></tr>
                </c:if>
                <tr id="filaSinResultados" style="display:none;">
                    <td colspan="8" class="vacio">Ninguna incidencia coincide con los filtros.</td>
                </tr>
            </tbody>
        </table>
    </div>

    <nav class="paginacion" id="paginacion" aria-label="Paginación de incidencias"></nav>
</div>

<!-- ===== MODAL VISOR DE EVIDENCIAS ===== -->
<div class="modal-ev-overlay" id="modalEvidencia" data-ctx="${ctx}" aria-hidden="true">
    <button type="button" class="modal-ev-nav modal-ev-prev" id="modalEvPrev" aria-label="Anterior"><svg width="18" height="18" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-left"/></svg></button>
    <div class="modal-ev-caja" role="dialog" aria-modal="true">
        <div class="modal-ev-header">
            <h3 id="modalEvTitulo">Evidencias fotográficas</h3>
            <button type="button" class="modal-ev-cerrar" id="modalEvCerrar" aria-label="Cerrar"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-x"/></svg></button>
        </div>
        <div class="modal-ev-visor">
            <img id="modalEvImg" src="" alt="Evidencia fotográfica">
            <span class="modal-ev-contador" id="modalEvContador">1 / 1</span>
        </div>
        <div class="modal-ev-thumbs" id="modalEvThumbs"></div>
    </div>
    <button type="button" class="modal-ev-nav modal-ev-next" id="modalEvNext" aria-label="Siguiente"><svg width="18" height="18" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-right"/></svg></button>
</div>

<script>
(function () {
    // 1. Filtros + paginado de 10 en 10
    const POR_PAGINA = 10;
    const filas = Array.from(document.querySelectorAll('#tablaIncidencias tbody tr[data-gravedad]'));
    const selGrav = document.getElementById('filtroGravedad');
    const selPago = document.getElementById('filtroPago');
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
        const btn = (txt, p, dis, act) => {
            const b = document.createElement('button');
            b.type = 'button'; b.textContent = txt; b.disabled = dis;
            if (act) b.className = 'activa';
            b.addEventListener('click', () => { pagina = p; render(); });
            return b;
        };
        navPag.appendChild(btn('Anterior', pagina - 1, pagina === 1, false));
        for (let p = 1; p <= totalPag; p++) navPag.appendChild(btn(String(p), p, false, p === pagina));
        navPag.appendChild(btn('Siguiente', pagina + 1, pagina === totalPag, false));
    }

    function filtrar() {
        const g = selGrav.value;
        const p = selPago.value;
        const q = buscador.value.trim().toLowerCase();
        filtradas = filas.filter(tr =>
            (g === 'TODOS' || tr.dataset.gravedad === g) &&
            (p === 'TODOS' || tr.dataset.pago === p) &&
            (q === '' || tr.dataset.texto.includes(q))
        );
        pagina = 1;
        render();
    }

    selGrav.addEventListener('change', filtrar);
    selPago.addEventListener('change', filtrar);
    buscador.addEventListener('input', filtrar);
    btnLimpiar.addEventListener('click', () => {
        selGrav.value = 'TODOS';
        selPago.value = 'TODOS';
        buscador.value = '';
        filtrar();
    });
    filtrar();

    // 2. Modal visor carrusel de evidencias
    const overlay = document.getElementById('modalEvidencia');
    const ctx = overlay.dataset.ctx || '';
    const elTitulo = document.getElementById('modalEvTitulo');
    const elImg = document.getElementById('modalEvImg');
    const btnPrev = document.getElementById('modalEvPrev');
    const btnNext = document.getElementById('modalEvNext');
    const elCont = document.getElementById('modalEvContador');
    const elThumbs = document.getElementById('modalEvThumbs');
    const btnCerrar = document.getElementById('modalEvCerrar');

    let fotos = [];
    let idx = 0;

    function mostrar(i) {
        if (fotos.length === 0) return;
        idx = (i + fotos.length) % fotos.length;
        elImg.src = fotos[idx].url;
        const varias = fotos.length > 1;
        btnPrev.style.display = varias ? 'inline-flex' : 'none';
        btnNext.style.display = varias ? 'inline-flex' : 'none';
        elCont.style.display = varias ? 'inline-block' : 'none';
        elCont.textContent = (idx + 1) + ' / ' + fotos.length;
        elThumbs.style.display = varias ? 'flex' : 'none';

        elThumbs.innerHTML = '';
        if (varias) {
            fotos.forEach((f, k) => {
                const b = document.createElement('button');
                b.type = 'button';
                b.className = 'modal-ev-thumb' + (k === idx ? ' activa' : '');
                const im = document.createElement('img');
                im.src = f.url; im.alt = 'Evidencia ' + (k + 1);
                b.appendChild(im);
                b.addEventListener('click', () => mostrar(k));
                elThumbs.appendChild(b);
            });
        }
    }

    function cerrar() {
        overlay.classList.remove('abierto');
        overlay.setAttribute('aria-hidden', 'true');
        document.body.style.overflow = '';
    }

    window.abrirVisorEvidencia = async function (incidenciaId, titulo) {
        elTitulo.textContent = titulo;
        fotos = [];
        try {
            const resp = await fetch(ctx + '/incidencias?accion=evidencias&id=' + encodeURIComponent(incidenciaId));
            if (resp.ok) fotos = await resp.json();
        } catch (ignored) {}
        if (!Array.isArray(fotos) || fotos.length === 0) return;
        mostrar(0);
        overlay.classList.add('abierto');
        overlay.setAttribute('aria-hidden', 'false');
        document.body.style.overflow = 'hidden';
    };

    btnPrev.addEventListener('click', () => mostrar(idx - 1));
    btnNext.addEventListener('click', () => mostrar(idx + 1));
    btnCerrar.addEventListener('click', cerrar);
    overlay.addEventListener('click', e => { if (e.target === overlay) cerrar(); });
    document.addEventListener('keydown', e => {
        if (!overlay.classList.contains('abierto')) return;
        if (e.key === 'Escape') cerrar();
        else if (e.key === 'ArrowLeft') mostrar(idx - 1);
        else if (e.key === 'ArrowRight') mostrar(idx + 1);
    });
})();
</script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
