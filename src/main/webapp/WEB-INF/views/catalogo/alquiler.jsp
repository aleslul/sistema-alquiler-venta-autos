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
    <title>Catálogo de Alquiler | Becerra Autos</title>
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
    <jsp:param name="activo" value="catalogo-alquiler" />
</jsp:include>

<main class="catalogo-shell">
    <div class="catalogo-header-bar">
        <div>
            <h1>Catálogo de Alquiler</h1>
        </div>
        <div class="catalogo-switcher" role="tablist" aria-label="Modalidad del catálogo">
            <a class="activo" href="${ctx}/catalogo/alquiler" role="tab" aria-selected="true">Alquiler</a>
            <a href="${ctx}/catalogo/venta" role="tab" aria-selected="false">Venta</a>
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
        <aside class="catalogo-aside" aria-label="Filtros de alquiler">
            <div class="catalogo-aside-head">
                <h2>Filtros</h2>
                <a class="catalogo-aside-limpiar" href="${ctx}/catalogo/alquiler">Limpiar</a>
            </div>

            <form class="catalogo-aside-form" method="get" action="${ctx}/catalogo/alquiler">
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
                    <label for="fechaRecogida">Recogida</label>
                    <input type="datetime-local" id="fechaRecogida" name="fechaRecogida"
                           value="${fn:escapeXml(fFechaRecogida)}">
                </div>

                <div class="campo">
                    <label for="fechaDevolucion">Devolución</label>
                    <input type="datetime-local" id="fechaDevolucion" name="fechaDevolucion"
                           value="${fn:escapeXml(fFechaDevolucion)}">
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

                <button type="submit" class="btn catalogo-aside-submit">Buscar disponibilidad</button>
            </form>
        </aside>

        <!-- ===== DERECHA: GRID DE VEHÍCULOS ===== -->
        <section class="catalogo-resultados" aria-label="Vehículos disponibles">
            <div class="catalogo-resumen">
                <p class="contador">
                    <strong>${fn:length(vehiculosAlquiler)}</strong> vehículos disponibles para alquiler
                </p>
                <c:if test="${not empty diasEstimados}">
                    <span class="badge badge-activo">
                        Periodo: ${diasEstimados} ${diasEstimados == 1 ? 'día' : 'días'}
                    </span>
                </c:if>
            </div>

            <c:choose>
                <c:when test="${empty vehiculosAlquiler}">
                    <div class="catalogo-vacio">
                        No hay vehículos disponibles para alquiler con los filtros seleccionados.
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="catalogo-grid">
                        <c:forEach var="va" items="${vehiculosAlquiler}">
                            <fmt:formatNumber var="tarifaFmt" value="${va.tarifaDiariaEspecifica}" minFractionDigits="2" maxFractionDigits="2" />
                            <fmt:formatNumber var="depositoFmt" value="${va.depositoGarantiaBase}" minFractionDigits="2" maxFractionDigits="2" />
                            <c:if test="${not empty diasEstimados}">
                                <fmt:formatNumber var="subtotalFmt" value="${va.tarifaDiariaEspecifica * diasEstimados}" minFractionDigits="2" maxFractionDigits="2" />
                            </c:if>
                            <c:url var="urlDetalle" value="/catalogo/vehiculo/${va.token}">
                                <c:if test="${not empty fFechaRecogida}">
                                    <c:param name="fechaRecogida" value="${fFechaRecogida}" />
                                </c:if>
                                <c:if test="${not empty fFechaDevolucion}">
                                    <c:param name="fechaDevolucion" value="${fFechaDevolucion}" />
                                </c:if>
                                <c:if test="${not empty fSucursalId}">
                                    <c:param name="sucursalRecogidaId" value="${fSucursalId}" />
                                </c:if>
                            </c:url>

                            <article class="vehiculo-card">
                                <a class="card-media" href="${fn:escapeXml(urlDetalle)}">
                                    <c:choose>
                                        <c:when test="${not empty va.imagenPrincipalUrl}">
                                            <img src="${fn:escapeXml(va.imagenPrincipalTarjetaUrl)}"
                                                 alt="${fn:escapeXml(va.nombreMarca)} ${fn:escapeXml(va.nombreModelo)}"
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
                                        <span class="badge badge-activo"><c:out value="${va.nombreCategoria}" /></span>
                                        <span class="card-anio">${va.anio}</span>
                                    </div>

                                    <h2 class="card-titulo">
                                        <a href="${fn:escapeXml(urlDetalle)}">
                                            <c:out value="${va.nombreMarca}" /> <c:out value="${va.nombreModelo}" />
                                        </a>
                                    </h2>
                                    <p class="card-sucursal">
                                        Sede: <strong><c:out value="${va.nombreSucursal}" /></strong>
                                    </p>

                                    <ul class="card-specs">
                                        <li><span>Transmisión</span><strong><c:out value="${va.nombreTransmision}" /></strong></li>
                                        <li><span>Combustible</span><strong><c:out value="${va.nombreCombustible}" /></strong></li>
                                        <li><span>Pasajeros</span><strong>${va.numPasajeros}</strong></li>
                                        <li><span>Maletero</span><strong>${va.capacidadMaleteroLitros} L</strong></li>
                                    </ul>

                                    <div class="card-precio">
                                        <div>
                                            <span class="precio-etiqueta">Tarifa diaria</span>
                                            <div class="precio-monto">
                                                S/ ${tarifaFmt}
                                                <small>/ día</small>
                                            </div>
                                        </div>
                                        <div class="precio-extra">
                                            Garantía: <strong>S/ ${depositoFmt}</strong>
                                        </div>
                                    </div>

                                    <c:if test="${not empty diasEstimados}">
                                        <div class="card-subtotal">
                                            <span>Estimado (${diasEstimados} ${diasEstimados == 1 ? 'día' : 'días'})</span>
                                            <strong>S/ ${subtotalFmt}</strong>
                                        </div>
                                    </c:if>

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
