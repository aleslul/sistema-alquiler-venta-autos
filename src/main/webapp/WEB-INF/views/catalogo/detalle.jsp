<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esAlquiler" value="${vehiculo.alquiler}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${vehiculo.nombreMarca}" /> <c:out value="${vehiculo.nombreModelo}" /> | Becerra Autos</title>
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
    <jsp:param name="activo" value="${esAlquiler ? 'catalogo-alquiler' : 'catalogo-venta'}" />
</jsp:include>

<main class="catalogo-shell">
    <nav class="detalle-breadcrumb" aria-label="Ruta de navegación">
        <a href="${ctx}${esAlquiler ? '/catalogo/alquiler' : '/catalogo/venta'}">
            ${esAlquiler ? 'Catálogo de Alquiler' : 'Catálogo de Venta'}
        </a>
        <span>/</span>
        <span><c:out value="${vehiculo.nombreMarca}" /> <c:out value="${vehiculo.nombreModelo}" /> (${vehiculo.anio})</span>
    </nav>

    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <c:choose>
        <c:when test="${esAlquiler}">
            <form id="formConfigAlquiler" method="get" action="${ctx}/checkout/alquiler">
                <input type="hidden" name="vehiculo" value="${fn:escapeXml(vehiculoToken)}">

                <div class="detalle-layout">
                    <!-- ===== COLUMNA PRINCIPAL ===== -->
                    <div class="detalle-main">
                        <!-- 1. Galería de imágenes -->
                        <section class="detalle-card detalle-galeria-card">
                            <div class="detalle-visor" id="detalleVisor">
                                <c:choose>
                                    <c:when test="${not empty imagenes}">
                                        <img id="detalleMainImg" src="${fn:escapeXml(imagenes[0].url)}"
                                             alt="${fn:escapeXml(vehiculo.nombreMarca)} ${fn:escapeXml(vehiculo.nombreModelo)}">
                                        <c:if test="${fn:length(imagenes) > 1}">
                                            <button type="button" class="detalle-gal-nav detalle-gal-prev" id="galPrev" aria-label="Anterior"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-left"/></svg></button>
                                            <button type="button" class="detalle-gal-nav detalle-gal-next" id="galNext" aria-label="Siguiente"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-right"/></svg></button>
                                        </c:if>
                                        <span class="detalle-gal-contador" id="galContador">1 / ${fn:length(imagenes)}</span>
                                    </c:when>
                                    <c:when test="${not empty vehiculo.imagenPrincipalUrl}">
                                        <img id="detalleMainImg" src="${fn:escapeXml(vehiculo.imagenPrincipalUrl)}"
                                             alt="${fn:escapeXml(vehiculo.nombreMarca)} ${fn:escapeXml(vehiculo.nombreModelo)}">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="detalle-visor-placeholder">Este vehículo aún no tiene fotografías registradas.</div>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <c:if test="${fn:length(imagenes) > 1}">
                                <div class="detalle-thumbs" id="detalleThumbs">
                                    <c:forEach var="img" items="${imagenes}" varStatus="st">
                                        <button type="button" class="detalle-thumb ${st.first ? 'activa' : ''}"
                                                data-idx="${st.index}" data-url="${fn:escapeXml(img.url)}"
                                                aria-label="Ver foto ${st.index + 1}">
                                            <img src="${fn:escapeXml(img.url)}" alt="Miniatura ${st.index + 1}">
                                        </button>
                                    </c:forEach>
                                </div>
                            </c:if>
                        </section>

                        <!-- 2. Especificaciones técnicas -->
                        <section class="detalle-card">
                            <div class="detalle-head-meta">
                                <span class="badge badge-activo"><c:out value="${vehiculo.nombreCategoria}" /></span>
                                <span class="badge badge-activo">Alquiler</span>
                                <span class="card-anio">Año ${vehiculo.anio}</span>
                            </div>
                            <h1 class="detalle-titulo">
                                <c:out value="${vehiculo.nombreMarca}" /> <c:out value="${vehiculo.nombreModelo}" />
                            </h1>
                            <p class="detalle-sub">
                                Sede actual: <strong><c:out value="${vehiculo.nombreSucursal}" /></strong>
                                <c:if test="${not empty vehiculo.placa}"> · Placa: <strong><c:out value="${vehiculo.placa}" /></strong></c:if>
                            </p>

                            <div class="detalle-specs-grid">
                                <div class="detalle-spec-item">
                                    <span>Transmisión</span>
                                    <strong><c:out value="${vehiculo.nombreTransmision}" /></strong>
                                </div>
                                <div class="detalle-spec-item">
                                    <span>Combustible</span>
                                    <strong><c:out value="${vehiculo.nombreCombustible}" /></strong>
                                </div>
                                <div class="detalle-spec-item">
                                    <span>Pasajeros</span>
                                    <strong>${vehiculo.numPasajeros}</strong>
                                </div>
                                <div class="detalle-spec-item">
                                    <span>Puertas</span>
                                    <strong>${vehiculo.numPuertas}</strong>
                                </div>
                                <div class="detalle-spec-item">
                                    <span>Maletero</span>
                                    <strong>${vehiculo.capacidadMaleteroLitros} L</strong>
                                </div>
                                <div class="detalle-spec-item">
                                    <span>Aire Acond.</span>
                                    <strong>${vehiculo.aireAcondicionado ? 'Sí' : 'No'}</strong>
                                </div>
                                <div class="detalle-spec-item">
                                    <span>Kilometraje</span>
                                    <strong><fmt:formatNumber value="${vehiculo.kilometrajeActual}" groupingUsed="true" /> km</strong>
                                </div>
                                <div class="detalle-spec-item">
                                    <span>Estado</span>
                                    <strong><c:out value="${vehiculo.nombreEstado}" /></strong>
                                </div>
                            </div>
                        </section>

                        <!-- 3. Periodo y Sucursales -->
                        <section class="detalle-card">
                            <h2>Periodo y sucursales</h2>
                            <div class="grid-2">
                                <div class="campo">
                                    <label for="fechaRecogida">Fecha y hora de recogida</label>
                                    <input type="datetime-local" id="fechaRecogida" name="fechaRecogida" required
                                           value="${fn:escapeXml(fFechaRecogida)}">
                                </div>
                                <div class="campo">
                                    <label for="fechaDevolucion">Fecha y hora de devolución</label>
                                    <input type="datetime-local" id="fechaDevolucion" name="fechaDevolucion" required
                                           value="${fn:escapeXml(fFechaDevolucion)}">
                                </div>
                            </div>
                            <div class="grid-2">
                                <div class="campo">
                                    <label for="sucursalRecogidaId">Sucursal de recogida</label>
                                    <select id="sucursalRecogidaId" name="sucursalRecogidaId" required>
                                        <c:forEach var="s" items="${sucursales}">
                                            <option value="${s[0]}" ${s[0] == fSucursalRecogidaId ? 'selected' : ''}>
                                                <c:out value="${s[1]}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="campo">
                                    <label for="sucursalDevolucionId">Sucursal de devolución</label>
                                    <select id="sucursalDevolucionId" name="sucursalDevolucionId" required>
                                        <c:forEach var="s" items="${sucursales}">
                                            <option value="${s[0]}" ${s[0] == fSucursalRecogidaId ? 'selected' : ''}>
                                                <c:out value="${s[1]}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </div>
                        </section>

                        <!-- 4. Plan de Seguro -->
                        <section class="detalle-card">
                            <h2>Plan de seguro</h2>
                            <c:choose>
                                <c:when test="${empty seguros}">
                                    <p style="margin:0;color:#5c6f94;">No hay planes de seguro disponibles.</p>
                                </c:when>
                                <c:otherwise>
                                    <div class="seguros-grid" id="segurosGrid">
                                        <c:forEach var="seg" items="${seguros}" varStatus="st">
                                            <label class="seguro-opcion ${st.first ? 'seleccionado' : ''}">
                                                <input type="radio" name="seguroId" value="${seg.seguroId}"
                                                       data-nombre="${fn:escapeXml(seg.nombre)}"
                                                       data-costo="${seg.costoDiario}"
                                                       ${st.first ? 'checked' : ''} required>
                                                <div class="seguro-head">
                                                    <span class="seguro-nombre"><c:out value="${seg.nombre}" /></span>
                                                    <span class="seguro-precio">S/ <fmt:formatNumber value="${seg.costoDiario}" minFractionDigits="2" /> / día</span>
                                                </div>
                                                <div class="seguro-detalles">
                                                    <span>Deducible daños: <strong>S/ <fmt:formatNumber value="${seg.responsabilidadDanios}" minFractionDigits="2" /></strong></span>
                                                    <span>Kilometraje incluido: <strong>${seg.limiteKilometraje} km</strong> (extra S/ <fmt:formatNumber value="${seg.costoKmExtra}" minFractionDigits="2" />/km)</span>
                                                </div>
                                            </label>
                                        </c:forEach>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </section>

                        <!-- 5. Accesorios opcionales -->
                        <section class="detalle-card">
                            <h2>Accesorios adicionales</h2>
                            <div class="accesorios-lista" id="accesoriosLista">
                                <c:choose>
                                    <c:when test="${empty accesorios}">
                                        <p style="margin:0;color:#5c6f94;font-size:0.9rem;">No hay accesorios con stock disponible en esta sucursal para el periodo elegido.</p>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="acc" items="${accesorios}">
                                            <div class="accesorio-row" data-acc-id="${acc.accesorioId}"
                                                 data-acc-nombre="${fn:escapeXml(acc.nombre)}"
                                                 data-acc-costo="${acc.costo}"
                                                 data-acc-tipo="${fn:escapeXml(acc.tipoCobro)}"
                                                 data-acc-max="${acc.stockPeriodo}">
                                                <div class="accesorio-info">
                                                    <strong><c:out value="${acc.nombre}" /></strong>
                                                    <span>
                                                        S/ <fmt:formatNumber value="${acc.costo}" minFractionDigits="2" />
                                                        · <c:out value="${acc.tipoCobro}" />
                                                        · Stock: ${acc.stockPeriodo}
                                                    </span>
                                                </div>
                                                <div class="accesorio-stepper">
                                                    <button type="button" class="stepper-btn" data-step="-1" disabled aria-label="Quitar"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></button>
                                                    <span class="stepper-val" data-val>0</span>
                                                    <button type="button" class="stepper-btn" data-step="1" ${acc.stockPeriodo <= 0 ? 'disabled' : ''} aria-label="Agregar"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg></button>
                                                    <input type="hidden" name="acc_${acc.accesorioId}" value="0" disabled>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </section>
                    </div>

                    <!-- ===== ASIDE DERECHO: RESUMEN DE RESERVA ===== -->
                    <aside class="detalle-aside" aria-label="Resumen de reserva">
                        <div class="detalle-aside-head">
                            <h2>Resumen de tu Alquiler</h2>
                            <p><c:out value="${vehiculo.nombreMarca}" /> <c:out value="${vehiculo.nombreModelo}" /> (${vehiculo.anio})</p>
                        </div>

                        <div class="detalle-resumen-lista">
                            <div class="resumen-fila">
                                <span>Duración estimada</span>
                                <strong id="resDias">${diasEstimados} ${diasEstimados == 1 ? 'día' : 'días'}</strong>
                            </div>
                            <div class="resumen-fila">
                                <span>Alquiler vehículo</span>
                                <strong id="resVehiculo">S/ 0.00</strong>
                            </div>
                            <div class="resumen-fila">
                                <span id="resSeguroNombre">Plan de seguro</span>
                                <strong id="resSeguroMonto">S/ 0.00</strong>
                            </div>

                            <div id="resAccesoriosContainer"></div>

                            <div class="resumen-fila">
                                <span>Depósito de garantía (reembolsable)</span>
                                <strong id="resDeposito">S/ <fmt:formatNumber value="${depositoGarantia}" minFractionDigits="2" /></strong>
                            </div>
                            <div class="resumen-fila total">
                                <span>Total estimado</span>
                                <strong id="resTotal">S/ 0.00</strong>
                            </div>
                        </div>

                        <c:choose>
                            <c:when test="${esDisponible}">
                                <button type="submit" class="btn detalle-cta-btn">
                                    Continuar
                                </button>
                            </c:when>
                            <c:otherwise>
                                <div class="alerta alerta-error" style="margin:0;">
                                    Esta unidad no se encuentra disponible actualmente.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </aside>
                </div>
            </form>
        </c:when>

        <c:otherwise>
            <!-- ===== DETALLE DE VENTA ===== -->
            <div class="detalle-layout">
                <div class="detalle-main">
                    <section class="detalle-card detalle-galeria-card">
                        <div class="detalle-visor" id="detalleVisor">
                            <c:choose>
                                <c:when test="${not empty imagenes}">
                                    <img id="detalleMainImg" src="${fn:escapeXml(imagenes[0].url)}"
                                         alt="${fn:escapeXml(vehiculo.nombreMarca)} ${fn:escapeXml(vehiculo.nombreModelo)}">
                                    <c:if test="${fn:length(imagenes) > 1}">
                                        <button type="button" class="detalle-gal-nav detalle-gal-prev" id="galPrev" aria-label="Anterior"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-left"/></svg></button>
                                        <button type="button" class="detalle-gal-nav detalle-gal-next" id="galNext" aria-label="Siguiente"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-chevron-right"/></svg></button>
                                    </c:if>
                                    <span class="detalle-gal-contador" id="galContador">1 / ${fn:length(imagenes)}</span>
                                </c:when>
                                <c:when test="${not empty vehiculo.imagenPrincipalUrl}">
                                    <img id="detalleMainImg" src="${fn:escapeXml(vehiculo.imagenPrincipalUrl)}"
                                         alt="${fn:escapeXml(vehiculo.nombreMarca)} ${fn:escapeXml(vehiculo.nombreModelo)}">
                                </c:when>
                                <c:otherwise>
                                    <div class="detalle-visor-placeholder">Este vehículo aún no tiene fotografías registradas.</div>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <c:if test="${fn:length(imagenes) > 1}">
                            <div class="detalle-thumbs" id="detalleThumbs">
                                <c:forEach var="img" items="${imagenes}" varStatus="st">
                                    <button type="button" class="detalle-thumb ${st.first ? 'activa' : ''}"
                                            data-idx="${st.index}" data-url="${fn:escapeXml(img.url)}"
                                            aria-label="Ver foto ${st.index + 1}">
                                        <img src="${fn:escapeXml(img.url)}" alt="Miniatura ${st.index + 1}">
                                    </button>
                                </c:forEach>
                            </div>
                        </c:if>
                    </section>

                    <section class="detalle-card">
                        <div class="detalle-head-meta">
                            <span class="badge badge-activo"><c:out value="${vehiculo.nombreCondicion}" /></span>
                            <span class="badge badge-activo"><c:out value="${vehiculo.nombreCategoria}" /></span>
                            <span class="card-anio">Año ${vehiculo.anio}</span>
                        </div>
                        <h1 class="detalle-titulo">
                            <c:out value="${vehiculo.nombreMarca}" /> <c:out value="${vehiculo.nombreModelo}" />
                        </h1>
                        <p class="detalle-sub">
                            Sede disponible: <strong><c:out value="${vehiculo.nombreSucursal}" /></strong>
                            <c:if test="${not empty vehiculo.placa}"> · Placa: <strong><c:out value="${vehiculo.placa}" /></strong></c:if>
                        </p>

                        <div class="detalle-specs-grid">
                            <div class="detalle-spec-item">
                                <span>Condición</span>
                                <strong><c:out value="${vehiculo.nombreCondicion}" /></strong>
                            </div>
                            <div class="detalle-spec-item">
                                <span>Garantía</span>
                                <strong>${vehiculo.mesesGarantia} meses</strong>
                            </div>
                            <div class="detalle-spec-item">
                                <span>Kilometraje</span>
                                <strong><fmt:formatNumber value="${vehiculo.kilometrajeActual}" groupingUsed="true" /> km</strong>
                            </div>
                            <div class="detalle-spec-item">
                                <span>Transmisión</span>
                                <strong><c:out value="${vehiculo.nombreTransmision}" /></strong>
                            </div>
                            <div class="detalle-spec-item">
                                <span>Combustible</span>
                                <strong><c:out value="${vehiculo.nombreCombustible}" /></strong>
                            </div>
                            <div class="detalle-spec-item">
                                <span>Pasajeros</span>
                                <strong>${vehiculo.numPasajeros}</strong>
                            </div>
                            <div class="detalle-spec-item">
                                <span>Puertas</span>
                                <strong>${vehiculo.numPuertas}</strong>
                            </div>
                            <div class="detalle-spec-item">
                                <span>Maletero</span>
                                <strong>${vehiculo.capacidadMaleteroLitros} L</strong>
                            </div>
                        </div>
                    </section>
                </div>

                <!-- ===== ASIDE DERECHO: RESUMEN DE COMPRA / SEPARACIÓN ===== -->
                <aside class="detalle-aside" aria-label="Resumen de compra">
                    <div class="detalle-aside-head">
                        <h2>Resumen Comercial</h2>
                        <p><c:out value="${vehiculo.nombreMarca}" /> <c:out value="${vehiculo.nombreModelo}" /> (${vehiculo.anio})</p>
                    </div>

                    <div class="detalle-resumen-lista">
                        <div class="resumen-fila">
                            <span>Precio oficial</span>
                            <strong>S/ <fmt:formatNumber value="${vehiculo.precioVenta}" minFractionDigits="2" /></strong>
                        </div>
                        <div class="resumen-fila destacado">
                            <span>Separación online (${porcentajeSeparacion}%)</span>
                            <strong>S/ <fmt:formatNumber value="${cuotaSeparacion}" minFractionDigits="2" /></strong>
                        </div>
                        <div class="resumen-fila total">
                            <span>Saldo en concesionario</span>
                            <strong>S/ <fmt:formatNumber value="${saldoPendiente}" minFractionDigits="2" /></strong>
                        </div>
                        <div class="resumen-fila">
                            <span>Garantía incluida</span>
                            <strong>${vehiculo.mesesGarantia} meses</strong>
                        </div>
                    </div>

                    <c:choose>
                        <c:when test="${esDisponible}">
                            <a class="btn detalle-cta-btn" href="${ctx}/checkout/venta?vehiculo=${fn:escapeXml(vehiculoToken)}">
                                Separar vehículo
                            </a>
                        </c:when>
                        <c:otherwise>
                            <div class="alerta alerta-error" style="margin:0;">
                                Esta unidad ya no se encuentra disponible para venta.
                            </div>
                        </c:otherwise>
                    </c:choose>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<!-- ===== VISOR FLOTANTE DE IMAGEN AMPLIADA ===== -->
<div class="detalle-lightbox" id="detalleLightbox" role="dialog" aria-modal="true" aria-label="Imagen ampliada del vehículo" hidden>
    <div class="lightbox-frame" id="lightboxFrame">
        <button type="button" class="lightbox-cerrar" id="lightboxCerrar" aria-label="Cerrar imagen ampliada">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
        </button>

        <button type="button" class="lightbox-nav lightbox-prev" id="lightboxPrev" aria-label="Foto anterior" hidden>
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <polyline points="15 18 9 12 15 6"></polyline>
            </svg>
        </button>

        <img class="lightbox-img" id="lightboxImg" src="" alt="">

        <button type="button" class="lightbox-nav lightbox-next" id="lightboxNext" aria-label="Foto siguiente" hidden>
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <polyline points="9 18 15 12 9 6"></polyline>
            </svg>
        </button>

        <span class="lightbox-contador" id="lightboxContador" hidden></span>
    </div>
</div>

<jsp:include page="/WEB-INF/views/componentes/footer-publico.jsp" />

<script>
(function () {
    // ===== 1. Galería de fotos + Visor flotante =====
    const mainImg = document.getElementById('detalleMainImg');
    const thumbs = Array.from(document.querySelectorAll('.detalle-thumb'));
    const btnPrev = document.getElementById('galPrev');
    const btnNext = document.getElementById('galNext');
    const contador = document.getElementById('galContador');

    const lightbox = document.getElementById('detalleLightbox');
    const lightboxImg = document.getElementById('lightboxImg');
    const lightboxContador = document.getElementById('lightboxContador');
    const lightboxPrev = document.getElementById('lightboxPrev');
    const lightboxNext = document.getElementById('lightboxNext');
    const lightboxCerrar = document.getElementById('lightboxCerrar');

    let idxActual = 0;
    let focoAnterior = null;

    function totalFotos() {
        return thumbs.length > 0 ? thumbs.length : (mainImg ? 1 : 0);
    }

    function actualizarLightbox() {
        if (!lightbox || lightbox.hidden || !mainImg) return;
        const total = totalFotos();
        const url = thumbs.length ? thumbs[idxActual].dataset.url : mainImg.src;
        lightboxImg.src = url;
        lightboxImg.alt = mainImg.alt || 'Imagen del vehículo';
        const varias = total > 1;
        lightboxPrev.hidden = !varias;
        lightboxNext.hidden = !varias;
        lightboxContador.hidden = !varias;
        if (varias) {
            lightboxContador.textContent = (idxActual + 1) + ' / ' + total;
        }
    }

    function mostrarFoto(i) {
        if (!thumbs.length || !mainImg) return;
        idxActual = (i + thumbs.length) % thumbs.length;
        mainImg.src = thumbs[idxActual].dataset.url;
        thumbs.forEach((t, pos) => t.classList.toggle('activa', pos === idxActual));
        if (contador) contador.textContent = (idxActual + 1) + ' / ' + thumbs.length;
        actualizarLightbox();
    }

    function abrirLightbox() {
        if (!lightbox || !mainImg || !mainImg.src) return;
        focoAnterior = document.activeElement;
        lightbox.hidden = false;
        document.body.style.overflow = 'hidden';
        actualizarLightbox();
        lightboxCerrar.focus();
    }

    function cerrarLightbox() {
        if (!lightbox || lightbox.hidden) return;
        lightbox.hidden = true;
        document.body.style.overflow = '';
        if (focoAnterior && typeof focoAnterior.focus === 'function') {
            focoAnterior.focus();
        }
        focoAnterior = null;
    }

    thumbs.forEach(t => t.addEventListener('click', () => mostrarFoto(Number(t.dataset.idx))));
    if (btnPrev) btnPrev.addEventListener('click', () => mostrarFoto(idxActual - 1));
    if (btnNext) btnNext.addEventListener('click', () => mostrarFoto(idxActual + 1));
    if (mainImg) mainImg.addEventListener('click', abrirLightbox);

    if (lightbox) {
        lightboxCerrar.addEventListener('click', cerrarLightbox);
        lightboxImg.addEventListener('click', cerrarLightbox);
        lightboxPrev.addEventListener('click', () => mostrarFoto(idxActual - 1));
        lightboxNext.addEventListener('click', () => mostrarFoto(idxActual + 1));
        lightbox.addEventListener('click', (e) => {
            if (e.target === lightbox) cerrarLightbox();
        });
        document.addEventListener('keydown', (e) => {
            if (lightbox.hidden) return;
            if (e.key === 'Escape') {
                e.preventDefault();
                cerrarLightbox();
            } else if (e.key === 'ArrowLeft' && totalFotos() > 1) {
                e.preventDefault();
                mostrarFoto(idxActual - 1);
            } else if (e.key === 'ArrowRight' && totalFotos() > 1) {
                e.preventDefault();
                mostrarFoto(idxActual + 1);
            }
        });
    }

    // ===== 2. Configurador y Resumen en Vivo (solo Alquiler) =====
    const formAlq = document.getElementById('formConfigAlquiler');
    if (!formAlq) return;

    const ctx = '${ctx}';
    const tarifaDiaria = Number('${tarifaDiariaEfectiva}') || 0;
    const deposito = Number('${depositoGarantia}') || 0;
    const fRec = document.getElementById('fechaRecogida');
    const fDev = document.getElementById('fechaDevolucion');
    const selSucRec = document.getElementById('sucursalRecogidaId');
    const accLista = document.getElementById('accesoriosLista');
    const resAccContainer = document.getElementById('resAccesoriosContainer');

    function fmt(n) {
        return 'S/ ' + Number(n || 0).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }

    function calcularDias() {
        if (!fRec || !fDev || !fRec.value || !fDev.value) return 1;
        const ms = new Date(fDev.value) - new Date(fRec.value);
        if (isNaN(ms) || ms <= 0) return 1;
        return Math.max(1, Math.ceil(ms / (1000 * 60 * 60 * 24)));
    }

    function recalcularResumen() {
        const dias = calcularDias();
        const subVeh = tarifaDiaria * dias;

        // Seguro seleccionado
        const radioSeg = formAlq.querySelector('input[name="seguroId"]:checked');
        const costoSegDia = radioSeg ? (Number(radioSeg.dataset.costo) || 0) : 0;
        const nombreSeg = radioSeg ? (radioSeg.dataset.nombre || 'Seguro') : 'Sin seguro';
        const subSeg = costoSegDia * dias;

        // Accesorios seleccionados
        let subAccTotal = 0;
        resAccContainer.innerHTML = '';
        accLista.querySelectorAll('.accesorio-row').forEach(row => {
            const valEl = row.querySelector('[data-val]');
            const qty = valEl ? (Number(valEl.textContent) || 0) : 0;
            if (qty <= 0) return;

            const nombre = row.dataset.accNombre || 'Accesorio';
            const costo = Number(row.dataset.accCosto) || 0;
            const tipo = (row.dataset.accTipo || '').toLowerCase();
            const esPorDia = tipo.includes('d');
            const sub = esPorDia ? costo * qty * dias : costo * qty;
            subAccTotal += sub;

            const div = document.createElement('div');
            div.className = 'resumen-fila subitem';
            const sp = document.createElement('span');
            sp.textContent = nombre + ' (x' + qty + ')';
            const st = document.createElement('strong');
            st.textContent = fmt(sub);
            div.appendChild(sp);
            div.appendChild(st);
            resAccContainer.appendChild(div);
        });

        const total = subVeh + subSeg + subAccTotal + deposito;

        document.getElementById('resDias').textContent = dias + (dias === 1 ? ' día' : ' días');
        document.getElementById('resVehiculo').textContent = fmt(subVeh);
        document.getElementById('resSeguroNombre').textContent = 'Seguro (' + nombreSeg + ')';
        document.getElementById('resSeguroMonto').textContent = fmt(subSeg);
        document.getElementById('resDeposito').textContent = fmt(deposito);
        document.getElementById('resTotal').textContent = fmt(total);
    }

    // Interacción tarjetas de seguro
    document.querySelectorAll('.seguro-opcion').forEach(card => {
        const radio = card.querySelector('input[type="radio"]');
        card.addEventListener('click', () => {
            document.querySelectorAll('.seguro-opcion').forEach(c => c.classList.remove('seleccionado'));
            card.classList.add('seleccionado');
            if (radio) radio.checked = true;
            recalcularResumen();
        });
    });

    // Interacción steppers de accesorios
    function enlazarSteppers() {
        accLista.querySelectorAll('.accesorio-row').forEach(row => {
            const max = Number(row.dataset.accMax) || 0;
            const valEl = row.querySelector('[data-val]');
            const hidden = row.querySelector('input[type="hidden"]');
            const btnMenos = row.querySelector('[data-step="-1"]');
            const btnMas = row.querySelector('[data-step="1"]');

            function actualizar(nueva) {
                const clamped = Math.max(0, Math.min(max, nueva));
                valEl.textContent = clamped;
                hidden.value = clamped;
                hidden.disabled = clamped <= 0;
                btnMenos.disabled = clamped <= 0;
                btnMas.disabled = clamped >= max;
                row.classList.toggle('activo', clamped > 0);
                recalcularResumen();
            }

            btnMenos.addEventListener('click', () => actualizar((Number(valEl.textContent) || 0) - 1));
            btnMas.addEventListener('click', () => actualizar((Number(valEl.textContent) || 0) + 1));
        });
    }

    // Recargar stock de accesorios si cambia la sucursal de recogida o fechas
    async function recargarAccesorios() {
        if (!selSucRec || !selSucRec.value) return;
        const params = new URLSearchParams({
            accion: 'accesorios',
            sucursalId: selSucRec.value,
            fechaRecogida: fRec ? fRec.value : '',
            fechaDevolucion: fDev ? fDev.value : ''
        });
        try {
            const resp = await fetch(ctx + '/catalogo?' + params.toString(), {
                headers: { 'Accept': 'application/json' }
            });
            if (!resp.ok) return;
            const lista = await resp.json();
            accLista.innerHTML = '';
            if (!Array.isArray(lista) || lista.length === 0) {
                const p = document.createElement('p');
                p.style.cssText = 'margin:0;color:#5c6f94;font-size:0.9rem;';
                p.textContent = 'No hay accesorios con stock disponible en esta sucursal para el periodo elegido.';
                accLista.appendChild(p);
                recalcularResumen();
                return;
            }
            lista.forEach(acc => {
                const row = document.createElement('div');
                row.className = 'accesorio-row';
                row.dataset.accId = acc.accesorioId;
                row.dataset.accNombre = acc.nombre;
                row.dataset.accCosto = acc.costo;
                row.dataset.accTipo = acc.tipoCobro;
                row.dataset.accMax = acc.stockPeriodo;

                const info = document.createElement('div');
                info.className = 'accesorio-info';
                const strong = document.createElement('strong');
                strong.textContent = acc.nombre;
                const span = document.createElement('span');
                span.textContent = fmt(acc.costo) + ' · ' + acc.tipoCobro + ' · Stock: ' + acc.stockPeriodo;
                info.appendChild(strong);
                info.appendChild(span);

                const stepper = document.createElement('div');
                stepper.className = 'accesorio-stepper';
                stepper.innerHTML =
                    '<button type="button" class="stepper-btn" data-step="-1" disabled aria-label="Quitar"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></button>' +
                    '<span class="stepper-val" data-val>0</span>' +
                    '<button type="button" class="stepper-btn" data-step="1" ' + (acc.stockPeriodo <= 0 ? 'disabled' : '') + ' aria-label="Agregar"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg></button>' +
                    '<input type="hidden" name="acc_' + acc.accesorioId + '" value="0" disabled>';

                row.appendChild(info);
                row.appendChild(stepper);
                accLista.appendChild(row);
            });
            enlazarSteppers();
            recalcularResumen();
        } catch (ignored) {}
    }

    if (fRec) fRec.addEventListener('change', () => { recalcularResumen(); recargarAccesorios(); });
    if (fDev) fDev.addEventListener('change', () => { recalcularResumen(); recargarAccesorios(); });
    if (selSucRec) selSucRec.addEventListener('change', recargarAccesorios);

    enlazarSteppers();
    recalcularResumen();
})();
</script>
</body>
</html>
