<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esEdicion" value="${vehiculo.vehiculoId > 0}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${esEdicion ? 'Editar' : 'Nuevo'} Vehículo</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
</head>
<body>
<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>${esEdicion ? 'Editar Vehículo' : 'Nuevo Vehículo'}</h1>
            <p class="subtitulo">Complete los datos técnicos y la modalidad comercial (Alquiler o Venta)</p>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>
    <c:if test="${not empty errores}">
        <div class="alerta alerta-error">
            <strong>Revise los siguientes datos:</strong>
            <ul class="lista-errores">
                <c:forEach var="e" items="${errores}">
                    <li><c:out value="${e}" /></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <form class="formulario" method="post" action="${ctx}/vehiculos">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="vehiculoId" value="${esEdicion ? vehiculo.vehiculoId : ''}">

        <!-- ===== Datos de identificación ===== -->
        <div class="grid-2">
            <div class="campo">
                <label for="placa">Placa</label>
                <input type="text" id="placa" name="placa" maxlength="20" required
                       placeholder="Ej. M1A-245"
                       value="${fn:escapeXml(vehiculo.placa)}">
            </div>
            <div class="campo">
                <label for="anio">Año</label>
                <input type="number" id="anio" name="anio" min="1990" max="2028" required
                       value="${vehiculo.anio > 0 ? vehiculo.anio : 2025}">
            </div>
        </div>

        <!-- ===== Marca y Modelo dependiente ===== -->
        <div class="grid-2">
            <div class="campo">
                <label for="marcaId">Marca</label>
                <select id="marcaId" name="marcaId" required>
                    <option value="">-- Seleccione una marca --</option>
                    <c:forEach var="m" items="${marcas}">
                        <option value="${m.marcaId}" ${m.marcaId == vehiculo.marcaId ? 'selected' : ''}>
                            <c:out value="${m.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="modeloId">Modelo</label>
                <select id="modeloId" name="modeloId" required>
                    <option value="">-- Seleccione un modelo --</option>
                    <c:forEach var="mo" items="${modelos}">
                        <option value="${mo.modeloId}"
                                data-marca="${mo.marcaId}"
                                ${mo.modeloId == vehiculo.modeloId ? 'selected' : ''}>
                            <c:out value="${mo.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <!-- ===== Clasificación y ubicación ===== -->
        <div class="grid-2">
            <div class="campo">
                <label for="categoriaId">Categoría</label>
                <select id="categoriaId" name="categoriaId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="cat" items="${categorias}">
                        <option value="${cat.categoriaId}" ${cat.categoriaId == vehiculo.categoriaId ? 'selected' : ''}>
                            <c:out value="${cat.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="sucursalActualId">Sucursal Actual</label>
                <select id="sucursalActualId" name="sucursalActualId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="suc" items="${sucursales}">
                        <option value="${suc.sucursalId}" ${suc.sucursalId == vehiculo.sucursalActualId ? 'selected' : ''}>
                            <c:out value="${suc.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <!-- ===== Mecánica ===== -->
        <div class="grid-2">
            <div class="campo">
                <label for="tipoTransmisionId">Transmisión</label>
                <select id="tipoTransmisionId" name="tipoTransmisionId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="tt" items="${tiposTransmision}">
                        <option value="${tt.tipoTransmisionId}" ${tt.tipoTransmisionId == vehiculo.tipoTransmisionId ? 'selected' : ''}>
                            <c:out value="${tt.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="tipoCombustibleId">Combustible</label>
                <select id="tipoCombustibleId" name="tipoCombustibleId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="tc" items="${tiposCombustible}">
                        <option value="${tc.tipoCombustibleId}" ${tc.tipoCombustibleId == vehiculo.tipoCombustibleId ? 'selected' : ''}>
                            <c:out value="${tc.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <!-- ===== Capacidad y Kilometraje centralizado (RN-23) ===== -->
        <div class="grid-2">
            <div class="campo">
                <label for="numPasajeros">N° de Pasajeros</label>
                <input type="number" id="numPasajeros" name="numPasajeros" min="1" max="20" required
                       value="${vehiculo.numPasajeros > 0 ? vehiculo.numPasajeros : 5}">
            </div>
            <div class="campo">
                <label for="numPuertas">N° de Puertas</label>
                <input type="number" id="numPuertas" name="numPuertas" min="2" max="6" required
                       value="${vehiculo.numPuertas > 0 ? vehiculo.numPuertas : 4}">
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="kilometrajeActual">Kilometraje Actual (km)</label>
                <input type="number" id="kilometrajeActual" name="kilometrajeActual" min="0" required
                       value="${vehiculo.kilometrajeActual}">
            </div>
            <div class="campo">
                <label for="estadoVehiculoId">Estado del Vehículo</label>
                <select id="estadoVehiculoId" name="estadoVehiculoId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="ev" items="${estadosVehiculo}">
                        <option value="${ev.estadoVehiculoId}" ${ev.estadoVehiculoId == vehiculo.estadoVehiculoId ? 'selected' : ''}>
                            <c:out value="${ev.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="campo">
            <label for="modalidad">Modalidad del Vehículo</label>
            <c:choose>
                <c:when test="${esEdicion}">
                    <input type="hidden" id="modalidad" name="modalidad" value="${fn:escapeXml(vehiculo.modalidad)}">
                    <input type="text" value="Para ${fn:escapeXml(vehiculo.modalidad)}" readonly disabled>
                </c:when>
                <c:otherwise>
                    <select id="modalidad" name="modalidad" required>
                        <option value="Alquiler" ${vehiculo.modalidad != 'Venta' ? 'selected' : ''}>Para Alquiler</option>
                        <option value="Venta" ${vehiculo.modalidad == 'Venta' ? 'selected' : ''}>Para Venta</option>
                    </select>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- ===== SECCIÓN DINÁMICA: ALQUILER ===== -->
        <div class="seccion-tipo" id="seccionAlquiler">
            <h3>Datos de Vehículo en Alquiler</h3>
            <div class="grid-2">
                <div class="campo">
                    <label for="depositoGarantiaBase">Depósito de Garantía Base (S/)</label>
                    <input type="number" id="depositoGarantiaBase" name="depositoGarantiaBase"
                           step="0.01" min="0"
                           value="${vehiculo.depositoGarantiaBase != null ? vehiculo.depositoGarantiaBase : '500.00'}">
                </div>
                <div class="campo">
                    <label for="tarifaDiariaEspecifica">Tarifa Diaria Específica (S/) (Opcional)</label>
                    <input type="number" id="tarifaDiariaEspecifica" name="tarifaDiariaEspecifica"
                           step="0.01" min="0.01"
                           placeholder="Si se deja vacío usa la tarifa de la categoría"
                           value="${vehiculo.tarifaDiariaEspecifica}">
                </div>
            </div>
        </div>

        <!-- ===== SECCIÓN DINÁMICA: VENTA ===== -->
        <div class="seccion-tipo" id="seccionVenta" style="display:none;">
            <h3>Datos de Vehículo en Venta</h3>
            <div class="grid-2">
                <div class="campo">
                    <label for="precioVenta">Precio de Venta (S/)</label>
                    <input type="number" id="precioVenta" name="precioVenta"
                           step="0.01" min="0.01"
                           value="${vehiculo.precioVenta}">
                </div>
                <div class="campo">
                    <label for="condicionVehiculoId">Condición del Vehículo</label>
                    <select id="condicionVehiculoId" name="condicionVehiculoId">
                        <option value="">-- Seleccione --</option>
                        <c:forEach var="cv" items="${condicionesVehiculo}">
                            <option value="${cv.condicionVehiculoId}"
                                    ${cv.condicionVehiculoId == vehiculo.condicionVehiculoId ? 'selected' : ''}>
                                <c:out value="${cv.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="campo">
                <label for="mesesGarantia">Meses de Garantía</label>
                <input type="number" id="mesesGarantia" name="mesesGarantia" min="0"
                       value="${vehiculo.mesesGarantia != null ? vehiculo.mesesGarantia : 12}">
            </div>
        </div>

        <div class="campo">
            <label style="display:flex; align-items:center; gap:8px; font-weight:500;">
                <input type="checkbox" name="aireAcondicionado" value="true"
                       ${vehiculo.aireAcondicionado ? 'checked' : ''} style="width:auto;">
                Cuenta con Aire Acondicionado
            </label>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/vehiculos">Cancelar</a>
            <button type="submit" class="btn">${esEdicion ? 'Actualizar' : 'Registrar'}</button>
        </div>
    </form>
</div>

<script>
(function () {
    // 1. Combo dependiente Marca -> Modelo
    const selMarca = document.getElementById('marcaId');
    const selModelo = document.getElementById('modeloId');
    const opcionesModelo = Array.from(selModelo.querySelectorAll('option[data-marca]'));

    function filtrarModelos(mantenerSeleccion) {
        const marcaId = selMarca.value;
        let seleccionValida = false;

        opcionesModelo.forEach(opt => {
            const visible = marcaId !== '' && opt.dataset.marca === marcaId;
            opt.hidden = !visible;
            opt.disabled = !visible;
            if (visible && opt.value === selModelo.value) {
                seleccionValida = true;
            }
        });

        if (!mantenerSeleccion || !seleccionValida) {
            selModelo.value = '';
        }
        selModelo.disabled = marcaId === '';
    }

    selMarca.addEventListener('change', () => filtrarModelos(false));
    filtrarModelos(true);

    // 2. Alternancia dinámica Alquiler <-> Venta
    const selModalidad = document.getElementById('modalidad');
    const secAlquiler = document.getElementById('seccionAlquiler');
    const secVenta = document.getElementById('seccionVenta');

    function cambiarModalidad() {
        const esVenta = selModalidad.value === 'Venta';
        secAlquiler.style.display = esVenta ? 'none' : 'block';
        secVenta.style.display = esVenta ? 'block' : 'none';

        document.getElementById('depositoGarantiaBase').required = !esVenta;
        document.getElementById('precioVenta').required = esVenta;
        document.getElementById('condicionVehiculoId').required = esVenta;
        document.getElementById('mesesGarantia').required = esVenta;
    }

    selModalidad.addEventListener('change', cambiarModalidad);
    cambiarModalidad();
})();
</script>
</body>
</html>