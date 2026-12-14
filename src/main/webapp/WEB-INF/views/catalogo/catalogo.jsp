<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esVenta" value="${modo == 'venta'}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Catálogo de Vehículos — ${esVenta ? 'Venta' : 'Alquiler'}</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/catalogo.css">
</head>
<body>
<div class="contenedor">
    <!-- ===== Encabezado ===== -->
    <div class="encabezado">
        <div>
            <h1>Catálogo de Vehículos</h1>
            <p class="subtitulo">
                ${esVenta ? 'Explora nuestras unidades disponibles para compra con garantía'
                          : 'Consulta disponibilidad real por sucursal y fechas de alquiler'}
            </p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/index.jsp">Inicio</a>
            <a class="btn btn-secundario" href="${ctx}/vehiculos">Gestión de Flota</a>
        </div>
    </div>

    <!-- ===== Pestañas Alquiler / Venta ===== -->
    <div class="catalogo-tabs">
        <div class="segmento">
            <a href="${ctx}/catalogo?modo=alquiler" class="${!esVenta ? 'activo' : ''}">Alquiler</a>
            <a href="${ctx}/catalogo?modo=venta" class="${esVenta ? 'activo' : ''}">Venta</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <!-- ===== Buscador / Filtros ===== -->
    <form class="filtros catalogo-filtros" method="get" action="${ctx}/catalogo">
        <input type="hidden" name="modo" value="${modo}">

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

            <c:if test="${!esVenta}">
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
            </c:if>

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

            <c:if test="${esVenta}">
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
            </c:if>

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
            <a class="btn btn-secundario" href="${ctx}/catalogo?modo=${modo}">Limpiar</a>
            <button type="submit" class="btn">
                ${esVenta ? 'Filtrar catálogo' : 'Buscar disponibilidad'}
            </button>
        </div>
    </form>

    <!-- ===================== RESULTADOS: ALQUILER ===================== -->
    <c:if test="${!esVenta}">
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
                        <article class="vehiculo-card">
                            <div class="card-top">
                                <span class="badge badge-activo"><c:out value="${va.nombreCategoria}" /></span>
                                <span class="card-anio">${va.anio}</span>
                            </div>

                            <h2 class="card-titulo">
                                <c:out value="${va.nombreMarca}" /> <c:out value="${va.nombreModelo}" />
                            </h2>
                            <p class="card-sucursal">
                                Sede: <strong><c:out value="${va.nombreSucursal}" /></strong> · Placa: <c:out value="${va.placa}" />
                            </p>

                            <ul class="card-specs">
                                <li><span>Transmisión</span><strong><c:out value="${va.nombreTransmision}" /></strong></li>
                                <li><span>Combustible</span><strong><c:out value="${va.nombreCombustible}" /></strong></li>
                                <li><span>Pasajeros</span><strong>${va.numPasajeros}</strong></li>
                                <li><span>Puertas</span><strong>${va.numPuertas}</strong></li>
                                <li><span>Maletas</span><strong>${va.capacidadMaletas}</strong></li>
                                <li><span>Aire Acond.</span><strong>${va.aireAcondicionado ? 'Sí' : 'No'}</strong></li>
                            </ul>

                            <div class="card-precio">
                                <div>
                                    <span class="precio-etiqueta">Tarifa diaria</span>
                                    <div class="precio-monto">
                                        S/ <fmt:formatNumber value="${va.tarifaDiariaEspecifica}" minFractionDigits="2" maxFractionDigits="2" />
                                        <small>/ día</small>
                                    </div>
                                </div>
                                <div class="precio-extra">
                                    Garantía base:
                                    <strong>S/ <fmt:formatNumber value="${va.depositoGarantiaBase}" minFractionDigits="2" maxFractionDigits="2" /></strong>
                                </div>
                            </div>

                            <c:if test="${not empty diasEstimados}">
                                <div class="card-subtotal">
                                    <span>Estimado (${diasEstimados} ${diasEstimados == 1 ? 'día' : 'días'})</span>
                                    <strong>
                                        S/ <fmt:formatNumber value="${va.tarifaDiariaEspecifica * diasEstimados}" minFractionDigits="2" maxFractionDigits="2" />
                                    </strong>
                                </div>
                            </c:if>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </c:if>

    <!-- ===================== RESULTADOS: VENTA ===================== -->
    <c:if test="${esVenta}">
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
                        <article class="vehiculo-card">
                            <div class="card-top">
                                <span class="badge badge-activo"><c:out value="${vv.nombreCondicion}" /></span>
                                <span class="card-anio">${vv.anio} · <c:out value="${vv.nombreCategoria}" /></span>
                            </div>

                            <h2 class="card-titulo">
                                <c:out value="${vv.nombreMarca}" /> <c:out value="${vv.nombreModelo}" />
                            </h2>
                            <p class="card-sucursal">
                                Sede: <strong><c:out value="${vv.nombreSucursal}" /></strong> · Placa: <c:out value="${vv.placa}" />
                            </p>

                            <ul class="card-specs">
                                <li><span>Kilometraje</span><strong><fmt:formatNumber value="${vv.kilometrajeActual}" groupingUsed="true" /> km</strong></li>
                                <li><span>Transmisión</span><strong><c:out value="${vv.nombreTransmision}" /></strong></li>
                                <li><span>Combustible</span><strong><c:out value="${vv.nombreCombustible}" /></strong></li>
                                <li><span>Pasajeros</span><strong>${vv.numPasajeros}</strong></li>
                                <li><span>Puertas</span><strong>${vv.numPuertas}</strong></li>
                                <li><span>Aire Acond.</span><strong>${vv.aireAcondicionado ? 'Sí' : 'No'}</strong></li>
                            </ul>

                            <div class="card-precio">
                                <div>
                                    <span class="precio-etiqueta">Precio de venta</span>
                                    <div class="precio-monto">
                                        S/ <fmt:formatNumber value="${vv.precioVenta}" minFractionDigits="2" maxFractionDigits="2" />
                                    </div>
                                </div>
                                <div class="precio-extra">
                                    Garantía: <strong>${vv.mesesGarantia} meses</strong>
                                </div>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </c:if>
</div>
</body>
</html>