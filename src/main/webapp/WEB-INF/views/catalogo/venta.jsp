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
    <title>Catálogo de Venta | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/catalogo.css">
</head>
<body class="catalogo-topbar-wrap">

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="catalogo-venta" />
</jsp:include>

<main class="catalogo-shell">
    <div class="catalogo-header-bar">
        <div>
            <h1>Catálogo de Venta</h1>
        </div>
        <div class="catalogo-switcher" role="tablist" aria-label="Modalidad del catálogo">
            <a href="${ctx}/catalogo/alquiler" role="tab" aria-selected="false">Alquiler</a>
            <a class="activo venta" href="${ctx}/catalogo/venta" role="tab" aria-selected="true">Venta</a>
        </div>
    </div>

    <c:if test="${not empty aviso}">
        <div class="alerta alerta-exito"><c:out value="${aviso}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <div class="catalogo-layout">
        <!-- ===== ASIDE IZQUIERDO: FILTROS ===== -->
        <aside class="catalogo-aside" aria-label="Filtros de venta">
            <div class="catalogo-aside-head">
                <h2>Filtros</h2>
                <a class="catalogo-aside-limpiar" href="${ctx}/catalogo/venta">Limpiar</a>
            </div>

            <form class="catalogo-aside-form" method="get" action="${ctx}/catalogo/venta">
                <div class="campo">
                    <label for="sucursalId">Sucursal</label>
                    <select id="sucursalId" name="sucursalId">
                        <option value="">Todas las sucursales</option>
                        <c:forEach var="suc" items="${sucursales}">
                            <option value="${suc.sucursalId}" ${suc.sucursalId == fSucursalId ? 'selected' : ''}>
                                <c:out value="${suc.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="campo">
                    <label for="categoriaId">Categoría</label>
                    <select id="categoriaId" name="categoriaId">
                        <option value="">Todas las categorías</option>
                        <c:forEach var="cat" items="${categorias}">
                            <option value="${cat.categoriaId}" ${cat.categoriaId == fCategoriaId ? 'selected' : ''}>
                                <c:out value="${cat.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="campo">
                    <label for="marcaId">Marca</label>
                    <select id="marcaId" name="marcaId">
                        <option value="">Todas las marcas</option>
                        <c:forEach var="m" items="${marcas}">
                            <option value="${m.marcaId}" ${m.marcaId == fMarcaId ? 'selected' : ''}>
                                <c:out value="${m.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="campo">
                    <label for="condicionVehiculoId">Condición</label>
                    <select id="condicionVehiculoId" name="condicionVehiculoId">
                        <option value="">Todas las condiciones</option>
                        <c:forEach var="cv" items="${condicionesVehiculo}">
                            <option value="${cv.condicionVehiculoId}" ${cv.condicionVehiculoId == fCondicionVehiculoId ? 'selected' : ''}>
                                <c:out value="${cv.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="campo">
                    <label for="tipoTransmisionId">Transmisión</label>
                    <select id="tipoTransmisionId" name="tipoTransmisionId">
                        <option value="">Cualquiera</option>
                        <c:forEach var="tt" items="${tiposTransmision}">
                            <option value="${tt.tipoTransmisionId}" ${tt.tipoTransmisionId == fTipoTransmisionId ? 'selected' : ''}>
                                <c:out value="${tt.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="campo">
                    <label for="tipoCombustibleId">Combustible</label>
                    <select id="tipoCombustibleId" name="tipoCombustibleId">
                        <option value="">Cualquiera</option>
                        <c:forEach var="tc" items="${tiposCombustible}">
                            <option value="${tc.tipoCombustibleId}" ${tc.tipoCombustibleId == fTipoCombustibleId ? 'selected' : ''}>
                                <c:out value="${tc.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <button type="submit" class="btn catalogo-aside-submit">Aplicar filtros</button>
            </form>
        </aside>

        <!-- ===== DERECHA: GRID DE VEHÍCULOS ===== -->
        <section class="catalogo-resultados" aria-label="Vehículos disponibles en venta">
            <div class="catalogo-resumen">
                <p class="contador">
                    <strong>${fn:length(vehiculosVenta)}</strong> vehículos disponibles en venta
                </p>
            </div>

            <c:choose>
                <c:when test="${empty vehiculosVenta}">
                    <div class="catalogo-vacio">
                        No hay vehículos en venta que coincidan con los filtros seleccionados.
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="catalogo-grid">
                        <c:forEach var="vv" items="${vehiculosVenta}">
                            <fmt:formatNumber var="precioFmt" value="${vv.precioVenta}" minFractionDigits="2" maxFractionDigits="2" />
                            <fmt:formatNumber var="kmFmt" value="${vv.kilometrajeActual}" groupingUsed="true" />
                            <c:url var="urlDetalle" value="/catalogo/vehiculo/${vv.token}" />

                            <article class="vehiculo-card">
                                <a class="card-media" href="${fn:escapeXml(urlDetalle)}">
                                    <c:choose>
                                        <c:when test="${not empty vv.imagenPrincipalUrl}">
                                            <img src="${fn:escapeXml(vv.imagenPrincipalTarjetaUrl)}"
                                                 alt="${fn:escapeXml(vv.nombreMarca)} ${fn:escapeXml(vv.nombreModelo)}"
                                                 loading="lazy"
                                                 decoding="async">
                                        </c:when>
                                        <c:otherwise>
                                            <div class="card-media-placeholder">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6">
                                                    <path d="M5 13l1.5-4.5A2 2 0 0 1 8.4 7h7.2a2 2 0 0 1 1.9 1.5L19 13"/>
                                                    <path d="M3 13h18v4a1 1 0 0 1-1 1h-1a1 1 0 0 1-1-1v-1H6v1a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1v-4z"/>
                                                    <circle cx="7" cy="15.5" r="1"/><circle cx="17" cy="15.5" r="1"/>
                                                </svg>
                                                <span>Sin imagen</span>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </a>

                                <div class="card-body">
                                    <div class="card-top">
                                        <span class="badge badge-activo"><c:out value="${vv.nombreCondicion}" /></span>
                                        <span class="card-anio">${vv.anio} · <c:out value="${vv.nombreCategoria}" /></span>
                                    </div>

                                    <h2 class="card-titulo">
                                        <a href="${fn:escapeXml(urlDetalle)}">
                                            <c:out value="${vv.nombreMarca}" /> <c:out value="${vv.nombreModelo}" />
                                        </a>
                                    </h2>
                                    <p class="card-sucursal">
                                        Sede: <strong><c:out value="${vv.nombreSucursal}" /></strong>
                                    </p>

                                    <ul class="card-specs">
                                        <li><span>Kilometraje</span><strong>${kmFmt} km</strong></li>
                                        <li><span>Transmisión</span><strong><c:out value="${vv.nombreTransmision}" /></strong></li>
                                        <li><span>Combustible</span><strong><c:out value="${vv.nombreCombustible}" /></strong></li>
                                        <li><span>Garantía</span><strong>${vv.mesesGarantia} meses</strong></li>
                                    </ul>

                                    <div class="card-precio">
                                        <div>
                                            <span class="precio-etiqueta">Precio de venta</span>
                                            <div class="precio-monto">S/ ${precioFmt}</div>
                                        </div>
                                        <div class="precio-extra">
                                            Separación: <strong>${porcentajeSeparacion}%</strong>
                                        </div>
                                    </div>

                                    <div class="card-acciones">
                                        <a class="btn btn-sm card-cta" href="${fn:escapeXml(urlDetalle)}">Ver detalle</a>
                                    </div>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/componentes/footer-publico.jsp" />
</body>
</html>
