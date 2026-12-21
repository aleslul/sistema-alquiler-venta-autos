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
    <title>Catálogo de Alquiler</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/catalogo.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/layout/navbar.jsp">
    <jsp:param name="activo" value="alquiler" />
</jsp:include>
<div class="contenedor">
    <!-- ===== Encabezado ===== -->
    <div class="encabezado">
        <div>
            <h1>Catálogo de Alquiler</h1>
            <p class="subtitulo">Consulta disponibilidad real por sucursal y fechas de alquiler</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/catalogo/venta">Ir a Catálogo de Venta</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <!-- ===== Buscador / Filtros de Alquiler ===== -->
    <form class="filtros catalogo-filtros" method="get" action="${ctx}/catalogo/alquiler">
        <div class="catalogo-grid-filtros">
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
                <label for="fechaRecogida">Fecha y hora de recogida</label>
                <input type="datetime-local" id="fechaRecogida" name="fechaRecogida"
                       value="${fn:escapeXml(fFechaRecogida)}">
            </div>

            <div class="campo">
                <label for="fechaDevolucion">Fecha y hora de devolución</label>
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
        </div>

        <div class="catalogo-filtros-acciones">
            <a class="btn btn-secundario" href="${ctx}/catalogo/alquiler">Limpiar</a>
            <button type="submit" class="btn">Buscar disponibilidad</button>
        </div>
    </form>

    <!-- ===================== RESULTADOS: ALQUILER ===================== -->
    <div class="catalogo-resumen">
        <p class="contador">
            Se encontraron <strong>${fn:length(vehiculosAlquiler)}</strong> vehículos disponibles para alquiler
        </p>
        <c:if test="${not empty diasEstimados}">
            <span class="badge badge-activo">
                Periodo consultado: ${diasEstimados} ${diasEstimados == 1 ? 'día' : 'días'}
            </span>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty vehiculosAlquiler}">
            <div class="catalogo-vacio">
                No hay vehículos disponibles para alquiler con los criterios seleccionados.
            </div>
        </c:when>
        <c:otherwise>
            <div class="catalogo-grid">
                <c:forEach var="va" items="${vehiculosAlquiler}">
                    <fmt:formatNumber var="tarifaFmt" value="${va.tarifaDiariaEspecifica}" minFractionDigits="2" maxFractionDigits="2" />
                    <fmt:formatNumber var="depositoFmt" value="${va.depositoGarantiaBase}" minFractionDigits="2" maxFractionDigits="2" />
                    <fmt:formatNumber var="kmFmt" value="${va.kilometrajeActual}" groupingUsed="true" />
                    <c:if test="${not empty diasEstimados}">
                        <fmt:formatNumber var="subtotalFmt" value="${va.tarifaDiariaEspecifica * diasEstimados}" minFractionDigits="2" maxFractionDigits="2" />
                    </c:if>

                    <article class="vehiculo-card" tabindex="0" role="button"
                             data-id="${va.vehiculoId}"
                             data-portada="${fn:escapeXml(va.imagenPrincipalUrl)}"
                             data-badge="${fn:escapeXml(va.nombreCategoria)}"
                             data-anio-texto="${va.anio}"
                             data-titulo="${fn:escapeXml(va.nombreMarca)} ${fn:escapeXml(va.nombreModelo)}"
                             data-sucursal="${fn:escapeXml(va.nombreSucursal)}"
                             data-placa="${not empty va.placa ? fn:escapeXml(va.placa) : 'Sin placa'}"
                             data-categoria="${fn:escapeXml(va.nombreCategoria)}"
                             data-transmision="${fn:escapeXml(va.nombreTransmision)}"
                             data-combustible="${fn:escapeXml(va.nombreCombustible)}"
                             data-kilometraje="${kmFmt} km"
                             data-pasajeros="${va.numPasajeros}"
                             data-puertas="${va.numPuertas}"
                             data-maletero="${va.capacidadMaleteroLitros} L"
                             data-aire="${va.aireAcondicionado ? 'Sí' : 'No'}"
                             data-precio-etiqueta="Tarifa diaria"
                             data-precio-monto="S/ ${tarifaFmt} / día"
                             data-precio-extra="Garantía base: S/ ${depositoFmt}"
                             data-subtotal-label="${not empty diasEstimados ? 'Estimado (' : ''}${not empty diasEstimados ? diasEstimados : ''}${not empty diasEstimados ? (diasEstimados == 1 ? ' día)' : ' días)') : ''}"
                             data-subtotal-valor="${not empty diasEstimados ? 'S/ ' : ''}${not empty diasEstimados ? subtotalFmt : ''}">

                        <div class="card-media">
                            <c:choose>
                                <c:when test="${not empty va.imagenPrincipalUrl}">
                                    <img src="${fn:escapeXml(va.imagenPrincipalUrl)}"
                                         alt="${fn:escapeXml(va.nombreMarca)} ${fn:escapeXml(va.nombreModelo)}"
                                         loading="lazy">
                                </c:when>
                                <c:otherwise>
                                    <div class="card-media-placeholder">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6">
                                            <path d="M5 13l1.5-4.5A2 2 0 0 1 8.4 7h7.2a2 2 0 0 1 1.9 1.5L19 13"/>
                                            <path d="M3 13h18v4a1 1 0 0 1-1 1h-1a1 1 0 0 1-1-1v-1H6v1a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1v-4z"/>
                                            <circle cx="7" cy="15.5" r="1"/><circle cx="17" cy="15.5" r="1"/>
                                        </svg>
                                        <span>Sin imagen registrada</span>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                            <span class="card-media-hint">Ver detalle y fotos</span>
                        </div>

                        <div class="card-body">
                            <div class="card-top">
                                <span class="badge badge-activo"><c:out value="${va.nombreCategoria}" /></span>
                                <span class="card-anio">${va.anio}</span>
                            </div>

                            <h2 class="card-titulo">
                                <c:out value="${va.nombreMarca}" /> <c:out value="${va.nombreModelo}" />
                            </h2>
                            <p class="card-sucursal">
                                Sede: <strong><c:out value="${va.nombreSucursal}" /></strong> · Placa: <c:out value="${not empty va.placa ? va.placa : 'Sin placa'}" />
                            </p>

                            <ul class="card-specs">
                                <li><span>Transmisión</span><strong><c:out value="${va.nombreTransmision}" /></strong></li>
                                <li><span>Combustible</span><strong><c:out value="${va.nombreCombustible}" /></strong></li>
                                <li><span>Pasajeros</span><strong>${va.numPasajeros}</strong></li>
                                <li><span>Puertas</span><strong>${va.numPuertas}</strong></li>
                                <li><span>Maletero</span><strong>${va.capacidadMaleteroLitros} L</strong></li>
                                <li><span>Aire Acond.</span><strong>${va.aireAcondicionado ? 'Sí' : 'No'}</strong></li>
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
                                    Garantía base:
                                    <strong>S/ ${depositoFmt}</strong>
                                </div>
                            </div>

                            <c:if test="${not empty diasEstimados}">
                                <div class="card-subtotal">
                                    <span>Estimado (${diasEstimados} ${diasEstimados == 1 ? 'día' : 'días'})</span>
                                    <strong>S/ ${subtotalFmt}</strong>
                                </div>
                            </c:if>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<!-- ===== MODAL CENTRADO DE DETALLE + CARRUSEL ===== -->
<div class="modal-overlay" id="modalVehiculo" data-ctx="${ctx}" aria-hidden="true">
    <div class="modal-auto" role="dialog" aria-modal="true" aria-labelledby="modalTitulo">
        <button type="button" class="modal-cerrar" aria-label="Cerrar">&times;</button>

        <div class="modal-galeria">
            <div class="carrusel-visor">
                <img id="modalCarruselImg" src="" alt="" style="display:none;">
                <div id="modalCarruselPlaceholder" class="carrusel-placeholder">
                    <span>Este vehículo aún no tiene fotografías</span>
                </div>
                <button type="button" class="carrusel-nav carrusel-prev" id="modalPrev" aria-label="Imagen anterior">&#8249;</button>
                <button type="button" class="carrusel-nav carrusel-next" id="modalNext" aria-label="Imagen siguiente">&#8250;</button>
                <span class="carrusel-contador" id="modalContador" style="display:none;">1 / 1</span>
            </div>
            <div class="carrusel-thumbs" id="modalThumbs"></div>
        </div>

        <div class="modal-detalle">
            <div class="card-top">
                <span class="badge badge-activo" id="modalBadge"></span>
                <span class="card-anio" id="modalAnio"></span>
            </div>
            <h2 class="card-titulo" id="modalTitulo"></h2>
            <p class="card-sucursal" id="modalSubtitulo"></p>

            <ul class="card-specs" id="modalSpecs"></ul>

            <div class="card-precio">
                <div>
                    <span class="precio-etiqueta" id="modalPrecioEtiqueta"></span>
                    <div class="precio-monto" id="modalPrecioMonto"></div>
                </div>
                <div class="precio-extra" id="modalPrecioExtra"></div>
            </div>

            <div class="card-subtotal" id="modalSubtotalBox" style="display:none;">
                <span id="modalSubtotalLabel"></span>
                <strong id="modalSubtotalValor"></strong>
            </div>
        </div>
    </div>
</div>

<script src="${ctx}/assets/js/catalogo-modal.js"></script>
</body>
</html>
