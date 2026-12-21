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
    <title>Catálogo de Venta</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/catalogo.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/layout/navbar.jsp">
    <jsp:param name="activo" value="venta" />
</jsp:include>
<div class="contenedor">
    <!-- ===== Encabezado ===== -->
    <div class="encabezado">
        <div>
            <h1>Catálogo de Venta</h1>
            <p class="subtitulo">Explora nuestras unidades disponibles para compra con garantía</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/catalogo/alquiler">Ir a Catálogo de Alquiler</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <!-- ===== Buscador / Filtros de Venta ===== -->
    <form class="filtros catalogo-filtros" method="get" action="${ctx}/catalogo/venta">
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
        </div>

        <div class="catalogo-filtros-acciones">
            <a class="btn btn-secundario" href="${ctx}/catalogo/venta">Limpiar</a>
            <button type="submit" class="btn">Filtrar catálogo</button>
        </div>
    </form>

    <!-- ===================== RESULTADOS: VENTA ===================== -->
    <div class="catalogo-resumen">
        <p class="contador">
            Se encontraron <strong>${fn:length(vehiculosVenta)}</strong> vehículos disponibles en venta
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

                    <article class="vehiculo-card" tabindex="0" role="button"
                             data-id="${vv.vehiculoId}"
                             data-portada="${fn:escapeXml(vv.imagenPrincipalUrl)}"
                             data-badge="${fn:escapeXml(vv.nombreCondicion)}"
                             data-anio-texto="${vv.anio} · ${fn:escapeXml(vv.nombreCategoria)}"
                             data-titulo="${fn:escapeXml(vv.nombreMarca)} ${fn:escapeXml(vv.nombreModelo)}"
                             data-sucursal="${fn:escapeXml(vv.nombreSucursal)}"
                             data-placa="${not empty vv.placa ? fn:escapeXml(vv.placa) : 'Sin placa'}"
                             data-categoria="${fn:escapeXml(vv.nombreCategoria)}"
                             data-condicion="${fn:escapeXml(vv.nombreCondicion)}"
                             data-transmision="${fn:escapeXml(vv.nombreTransmision)}"
                             data-combustible="${fn:escapeXml(vv.nombreCombustible)}"
                             data-kilometraje="${kmFmt} km"
                             data-pasajeros="${vv.numPasajeros}"
                             data-puertas="${vv.numPuertas}"
                             data-maletero="${vv.capacidadMaleteroLitros} L"
                             data-aire="${vv.aireAcondicionado ? 'Sí' : 'No'}"
                             data-precio-etiqueta="Precio de venta"
                             data-precio-monto="S/ ${precioFmt}"
                             data-precio-extra="Garantía: ${vv.mesesGarantia} meses">

                        <div class="card-media">
                            <c:choose>
                                <c:when test="${not empty vv.imagenPrincipalUrl}">
                                    <img src="${fn:escapeXml(vv.imagenPrincipalUrl)}"
                                         alt="${fn:escapeXml(vv.nombreMarca)} ${fn:escapeXml(vv.nombreModelo)}"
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
                                <span class="badge badge-activo"><c:out value="${vv.nombreCondicion}" /></span>
                                <span class="card-anio">${vv.anio} · <c:out value="${vv.nombreCategoria}" /></span>
                            </div>

                            <h2 class="card-titulo">
                                <c:out value="${vv.nombreMarca}" /> <c:out value="${vv.nombreModelo}" />
                            </h2>
                            <p class="card-sucursal">
                                Sede: <strong><c:out value="${vv.nombreSucursal}" /></strong> · Placa:
                                <c:out value="${not empty vv.placa ? vv.placa : 'Sin placa'}" />
                            </p>

                            <ul class="card-specs">
                                <li><span>Kilometraje</span><strong>${kmFmt} km</strong></li>
                                <li><span>Transmisión</span><strong><c:out value="${vv.nombreTransmision}" /></strong></li>
                                <li><span>Combustible</span><strong><c:out value="${vv.nombreCombustible}" /></strong></li>
                                <li><span>Pasajeros</span><strong>${vv.numPasajeros}</strong></li>
                                <li><span>Maletero</span><strong>${vv.capacidadMaleteroLitros} L</strong></li>
                                <li><span>Aire Acond.</span><strong>${vv.aireAcondicionado ? 'Sí' : 'No'}</strong></li>
                            </ul>

                            <div class="card-precio">
                                <div>
                                    <span class="precio-etiqueta">Precio de venta</span>
                                    <div class="precio-monto">
                                        S/ ${precioFmt}
                                    </div>
                                </div>
                                <div class="precio-extra">
                                    Garantía: <strong>${vv.mesesGarantia} meses</strong>
                                </div>
                            </div>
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
