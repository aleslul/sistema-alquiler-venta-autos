<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%-- Resolvemos dinámicamente los IDs de 'Disponible' e 'Inactivo' desde la BD --%>
<c:set var="idDisponible" value="1" />
<c:set var="idInactivo" value="6" />
<c:forEach var="ev" items="${estadosVehiculo}">
    <c:if test="${ev.nombre == 'Disponible'}"><c:set var="idDisponible" value="${ev.estadoVehiculoId}" /></c:if>
    <c:if test="${ev.nombre == 'Inactivo'}"><c:set var="idInactivo" value="${ev.estadoVehiculoId}" /></c:if>
</c:forEach>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Flota de Vehículos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <style>
        .contenedor-flota {
            max-width: 1320px;
        }
        .filtros-flota {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 10px;
        }
        .filtros-flota select {
            height: 38px;
            padding: 0 10px;
            border: 1px solid var(--color-borde, #cbd5e1);
            border-radius: 8px;
            background: #ffffff;
            color: var(--color-texto, #0f172a);
            font-family: inherit;
            font-size: 0.85rem;
        }
        .filtros-flota .buscador {
            flex: 1 1 220px;
            min-width: 200px;
        }
        #tablaVehiculos {
            width: 100%;
            font-size: 0.86rem;
        }
        #tablaVehiculos th,
        #tablaVehiculos td {
            padding: 10px 10px;
            vertical-align: middle;
        }
        .thumb-vehiculo {
            width: 64px;
            height: 44px;
            border-radius: 8px;
            object-fit: cover;
            display: block;
            border: 1px solid #e2e8f0;
            background: #f1f5f9;
        }
        .thumb-placeholder {
            width: 64px;
            height: 44px;
            border-radius: 8px;
            border: 1px dashed #cbd5e1;
            background: #f8fafc;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #94a3b8;
            font-size: 0.68rem;
            text-align: center;
        }
        .codigo-vin {
            font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
            font-size: 0.78rem;
            font-weight: 700;
            color: #0f172a;
            display: block;
            letter-spacing: 0.02em;
        }
        .placa-tag {
            display: inline-block;
            margin-top: 2px;
            font-size: 0.78rem;
            color: #475569;
        }
        .acciones-celda {
            display: flex;
            flex-direction: column;
            gap: 5px;
            min-width: 92px;
        }
        .acciones-celda .btn {
            width: 100%;
            text-align: center;
            padding: 5px 8px;
            font-size: 0.78rem;
            box-sizing: border-box;
        }
        .estado-bloqueado {
            font-size: 0.76rem;
            color: #94a3b8;
            font-style: italic;
        }
        .barra-resumen-paginado {
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            align-items: center;
            gap: 10px;
            margin-bottom: 10px;
        }
        .paginacion {
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            align-items: center;
            gap: 6px;
            margin-top: 16px;
        }
        .paginacion button {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 4px;
            min-width: 34px;
            height: 34px;
            padding: 0 10px;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            background: #ffffff;
            color: #1e293b;
            font-family: inherit;
            font-size: 0.84rem;
            font-weight: 600;
            cursor: pointer;
            transition: background-color 0.15s ease, color 0.15s ease, border-color 0.15s ease;
        }
        .paginacion button:hover:not(:disabled) {
            border-color: #2563eb;
            color: #2563eb;
        }
        .paginacion button.activa {
            background: #1d4ed8;
            border-color: #1d4ed8;
            color: #ffffff;
        }
        .paginacion button:disabled {
            opacity: 0.45;
            cursor: not-allowed;
        }
    </style>
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="vehiculos" />
    <jsp:param name="titulo" value="Vehículos" />
</jsp:include>

<div class="contenedor contenedor-flota">
    <div class="encabezado">
        <div>
            <h1>Flota de Vehículos</h1>
        </div>
        <div class="acciones">
            <a class="btn" href="${ctx}/vehiculos?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nuevo Vehículo</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <!-- ===== Filtros en tiempo real ===== -->
    <div class="filtros">
        <div class="filtros-flota">
            <div class="segmento" id="filtroModalidad">
                <button type="button" class="activo" data-valor="TODOS">Todos</button>
                <button type="button" data-valor="Alquiler">Alquiler</button>
                <button type="button" data-valor="Venta">Venta</button>
            </div>

            <select id="filtroEstado" aria-label="Filtrar por estado">
                <option value="TODOS">Todos los estados</option>
                <c:forEach var="ev" items="${estadosVehiculo}">
                    <option value="${fn:escapeXml(ev.nombre)}"><c:out value="${ev.nombre}" /></option>
                </c:forEach>
            </select>

            <select id="filtroCategoria" aria-label="Filtrar por categoría">
                <option value="TODOS">Todas las categorías</option>
                <c:forEach var="cat" items="${categorias}">
                    <option value="${fn:escapeXml(cat.nombre)}"><c:out value="${cat.nombre}" /></option>
                </c:forEach>
            </select>

            <select id="filtroSucursal" aria-label="Filtrar por sucursal">
                <option value="TODOS">Todas las sucursales</option>
                <c:forEach var="suc" items="${sucursales}">
                    <option value="${fn:escapeXml(suc.nombre)}"><c:out value="${suc.nombre}" /></option>
                </c:forEach>
            </select>

            <div class="buscador">
                <input type="search" id="buscador"
                       placeholder="Buscar por VIN, placa, marca, modelo o año..."
                       autocomplete="off">
            </div>

            <button type="button" id="btnLimpiarFiltros" class="btn btn-sm btn-secundario">Limpiar</button>
        </div>
    </div>

    <div class="barra-resumen-paginado">
        <p class="contador" style="margin:0;">
            Mostrando <strong id="rangoFilas">0</strong> de <strong id="contadorFilas">0</strong> vehículos
            <span style="color:#64748b;">(total registrados: ${fn:length(vehiculos)})</span>
        </p>
    </div>

    <!-- ===== Tabla compacta (sin desbordamiento horizontal) ===== -->
    <div class="tabla-contenedor">
        <table class="tabla" id="tablaVehiculos">
            <thead>
                <tr>
                    <th>Foto</th>
                    <th>VIN / Placa</th>
                    <th>Vehículo</th>
                    <th>Especificaciones</th>
                    <th>Sucursal</th>
                    <th>Modalidad y Detalle</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="v" items="${vehiculos}">
                    <tr data-modalidad="${fn:escapeXml(v.modalidad)}"
                        data-estado="${fn:escapeXml(v.nombreEstado)}"
                        data-categoria="${fn:escapeXml(v.nombreCategoria)}"
                        data-sucursal="${fn:escapeXml(v.nombreSucursal)}"
                        data-texto="${fn:escapeXml(fn:toLowerCase(v.identificador))} ${fn:escapeXml(fn:toLowerCase(v.placa))} ${fn:escapeXml(fn:toLowerCase(v.nombreMarca))} ${fn:escapeXml(fn:toLowerCase(v.nombreModelo))} ${v.anio} ${fn:escapeXml(fn:toLowerCase(v.nombreCategoria))} ${fn:escapeXml(fn:toLowerCase(v.nombreSucursal))} ${fn:escapeXml(fn:toLowerCase(v.nombreEstado))}">
                        <td>
                            <c:choose>
                                <c:when test="${not empty v.imagenPrincipalUrl}">
                                    <img class="thumb-vehiculo" src="${fn:escapeXml(v.imagenPrincipalUrl)}"
                                         alt="${fn:escapeXml(v.nombreMarca)} ${fn:escapeXml(v.nombreModelo)}">
                                </c:when>
                                <c:otherwise>
                                    <div class="thumb-placeholder">Sin foto</div>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <span class="codigo-vin" title="Código VIN"><c:out value="${v.identificador}" /></span>
                            <span class="placa-tag">
                                <c:choose>
                                    <c:when test="${not empty v.placa}">Placa: <strong><c:out value="${v.placa}" /></strong></c:when>
                                    <c:otherwise><em>Sin placa</em></c:otherwise>
                                </c:choose>
                            </span>
                        </td>
                        <td>
                            <span class="celda-principal"><c:out value="${v.nombreMarca}" /> <c:out value="${v.nombreModelo}" /></span>
                            <span class="celda-secundaria">${v.anio} · <c:out value="${v.nombreCategoria}" /></span>
                        </td>
                        <td>
                            <c:out value="${v.nombreTransmision}" /> · <c:out value="${v.nombreCombustible}" />
                            <span class="celda-secundaria">
                                ${v.numPasajeros} pas. · ${v.numPuertas} ptas. · ${v.capacidadMaleteroLitros} L
                            </span>
                        </td>
                        <td><c:out value="${v.nombreSucursal}" /></td>
                        <td>
                            <span class="celda-principal"><c:out value="${v.modalidad}" /></span>
                            <span class="celda-secundaria">
                                <fmt:formatNumber value="${v.kilometrajeActual}" groupingUsed="true" /> km
                            </span>
                            <c:if test="${v.venta and v.precioVenta != null}">
                                <span class="celda-secundaria">
                                    S/ <fmt:formatNumber value="${v.precioVenta}" minFractionDigits="2" maxFractionDigits="2" />
                                    <c:if test="${not empty v.nombreCondicion}"> · <c:out value="${v.nombreCondicion}" /></c:if>
                                </span>
                            </c:if>
                            <c:if test="${v.alquiler and v.depositoGarantiaBase != null}">
                                <span class="celda-secundaria">
                                    Garantía: S/ <fmt:formatNumber value="${v.depositoGarantiaBase}" minFractionDigits="2" maxFractionDigits="2" />
                                </span>
                            </c:if>
                        </td>
                        <td>
                            <span class="badge ${v.nombreEstado == 'Disponible' ? 'badge-activo' : 'badge-inactivo'}">
                                <c:out value="${v.nombreEstado}" />
                            </span>
                        </td>
                        <td>
                            <div class="acciones-celda">
                                <c:choose>
                                    <c:when test="${v.editable}">
                                        <a class="btn btn-sm btn-secundario"
                                           href="${ctx}/vehiculos?accion=editar&id=${v.vehiculoId}">Editar</a>
                                        <form method="post" action="${ctx}/vehiculos" style="margin:0;"
                                              onsubmit="return confirm('¿Desactivar el vehículo con VIN ${fn:escapeXml(v.identificador)}?');">
                                            <input type="hidden" name="csrfToken" value="${csrfToken}">
                                            <input type="hidden" name="accion" value="estado">
                                            <input type="hidden" name="id" value="${v.vehiculoId}">
                                            <input type="hidden" name="estadoVehiculoId" value="${idInactivo}">
                                            <button type="submit" class="btn btn-sm btn-peligro">Desactivar</button>
                                        </form>
                                    </c:when>
                                    <c:when test="${v.inactivo}">
                                        <form method="post" action="${ctx}/vehiculos" style="margin:0;"
                                              onsubmit="return confirm('¿Reactivar el vehículo con VIN ${fn:escapeXml(v.identificador)} a estado Disponible?');">
                                            <input type="hidden" name="csrfToken" value="${csrfToken}">
                                            <input type="hidden" name="accion" value="estado">
                                            <input type="hidden" name="id" value="${v.vehiculoId}">
                                            <input type="hidden" name="estadoVehiculoId" value="${idDisponible}">
                                            <button type="submit" class="btn btn-sm btn-secundario">Reactivar</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="estado-bloqueado">No editable</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty vehiculos and empty error}">
                    <tr><td colspan="8" class="vacio">No hay vehículos registrados.</td></tr>
                </c:if>
                <tr id="filaSinResultados" style="display:none;">
                    <td colspan="8" class="vacio">Ningún vehículo coincide con los filtros.</td>
                </tr>
            </tbody>
        </table>
    </div>

    <!-- ===== Paginado (10 por página) ===== -->
    <nav class="paginacion" id="paginacionVehiculos" aria-label="Paginación de vehículos"></nav>
</div>

<script>
(function () {
    const POR_PAGINA = 10;
    const filas = Array.from(document.querySelectorAll('#tablaVehiculos tbody tr[data-modalidad]'));
    const botonesMod = document.querySelectorAll('#filtroModalidad button');
    const selEstado = document.getElementById('filtroEstado');
    const selCategoria = document.getElementById('filtroCategoria');
    const selSucursal = document.getElementById('filtroSucursal');
    const buscador = document.getElementById('buscador');
    const btnLimpiar = document.getElementById('btnLimpiarFiltros');

    const elRango = document.getElementById('rangoFilas');
    const elContador = document.getElementById('contadorFilas');
    const sinResultados = document.getElementById('filaSinResultados');
    const navPaginacion = document.getElementById('paginacionVehiculos');

    let modalidadActual = 'TODOS';
    let paginaActual = 1;
    let filasFiltradas = [];

    function renderPagina() {
        const total = filasFiltradas.length;
        const totalPaginas = Math.max(1, Math.ceil(total / POR_PAGINA));
        if (paginaActual > totalPaginas) paginaActual = totalPaginas;

        const inicio = (paginaActual - 1) * POR_PAGINA;
        const fin = inicio + POR_PAGINA;

        filas.forEach(tr => tr.style.display = 'none');
        filasFiltradas.slice(inicio, fin).forEach(tr => tr.style.display = '');

        elContador.textContent = total;
        if (total === 0) {
            elRango.textContent = '0';
        } else {
            elRango.textContent = (inicio + 1) + '–' + Math.min(fin, total);
        }
        sinResultados.style.display = (filas.length > 0 && total === 0) ? '' : 'none';

        navPaginacion.innerHTML = '';
        if (totalPaginas <= 1) return;

        const crearBtn = (html, pagina, deshabilitado, activa) => {
            const b = document.createElement('button');
            b.type = 'button';
            b.innerHTML = html;
            b.disabled = deshabilitado;
            if (activa) b.className = 'activa';
            b.addEventListener('click', () => {
                paginaActual = pagina;
                renderPagina();
            });
            return b;
        };

        navPaginacion.appendChild(crearBtn('<svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-left"/></svg> Anterior', paginaActual - 1, paginaActual === 1, false));
        for (let p = 1; p <= totalPaginas; p++) {
            navPaginacion.appendChild(crearBtn(String(p), p, false, p === paginaActual));
        }
        navPaginacion.appendChild(crearBtn('Siguiente <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-right"/></svg>', paginaActual + 1, paginaActual === totalPaginas, false));
    }

    function aplicarFiltros() {
        const texto = buscador.value.trim().toLowerCase();
        const estado = selEstado.value;
        const categoria = selCategoria.value;
        const sucursal = selSucursal.value;

        filasFiltradas = filas.filter(tr => {
            const okMod = modalidadActual === 'TODOS' || tr.dataset.modalidad === modalidadActual;
            const okEst = estado === 'TODOS' || tr.dataset.estado === estado;
            const okCat = categoria === 'TODOS' || tr.dataset.categoria === categoria;
            const okSuc = sucursal === 'TODOS' || tr.dataset.sucursal === sucursal;
            const okTxt = texto === '' || tr.dataset.texto.includes(texto);
            return okMod && okEst && okCat && okSuc && okTxt;
        });

        paginaActual = 1;
        renderPagina();
    }

    botonesMod.forEach(btn => {
        btn.addEventListener('click', () => {
            botonesMod.forEach(b => b.classList.remove('activo'));
            btn.classList.add('activo');
            modalidadActual = btn.dataset.valor;
            aplicarFiltros();
        });
    });

    selEstado.addEventListener('change', aplicarFiltros);
    selCategoria.addEventListener('change', aplicarFiltros);
    selSucursal.addEventListener('change', aplicarFiltros);
    buscador.addEventListener('input', aplicarFiltros);

    btnLimpiar.addEventListener('click', () => {
        modalidadActual = 'TODOS';
        botonesMod.forEach(b => b.classList.toggle('activo', b.dataset.valor === 'TODOS'));
        selEstado.value = 'TODOS';
        selCategoria.value = 'TODOS';
        selSucursal.value = 'TODOS';
        buscador.value = '';
        aplicarFiltros();
    });

    aplicarFiltros();
})();
</script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
