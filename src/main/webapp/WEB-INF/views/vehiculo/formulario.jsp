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
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <style>
        .galeria-seccion {
            margin-top: 16px;
            padding: 16px;
            border: 1px solid var(--color-borde, #e2e8f0);
            border-radius: 8px;
            background: #ffffff;
        }
        .galeria-seccion h3 {
            margin: 0 0 6px;
            font-size: 1rem;
        }
        .galeria-ayuda {
            margin: 0 0 12px;
            font-size: 0.84rem;
            color: #64748b;
        }
        .galeria-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
            gap: 12px;
            margin-top: 12px;
        }
        .galeria-item {
            position: relative;
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 6px;
            overflow: hidden;
            display: flex;
            flex-direction: column;
        }
        .galeria-item.es-principal {
            border-color: #2563eb;
            box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.16);
        }
        .galeria-item img {
            width: 100%;
            height: 105px;
            object-fit: cover;
            display: block;
            background: #e2e8f0;
        }
        .galeria-badge {
            position: absolute;
            top: 6px;
            left: 6px;
            background: #2563eb;
            color: #ffffff;
            font-size: 0.7rem;
            font-weight: 700;
            padding: 2px 7px;
            border-radius: 999px;
        }
        .galeria-acciones {
            display: flex;
            gap: 6px;
            padding: 8px;
            justify-content: space-between;
            flex-wrap: wrap;
        }
        .galeria-acciones button {
            flex: 1;
            font-size: 0.74rem;
            padding: 4px 6px;
        }
        .preview-nombre {
            font-size: 0.72rem;
            color: #475569;
            padding: 6px 8px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }
    </style>
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="vehiculos" />
    <jsp:param name="titulo" value="Vehículo" />
</jsp:include>

<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>${esEdicion ? 'Editar Vehículo' : 'Nuevo Vehículo'}</h1>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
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

    <form class="formulario" method="post" action="${ctx}/vehiculos" enctype="multipart/form-data">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="vehiculoId" value="${esEdicion ? vehiculo.vehiculoId : ''}">

        <!-- ===== Datos de identificación ===== -->
        <div class="grid-2">
            <div class="campo">
                <label for="identificador">
                    Identificador (Código VIN ISO 3779 · 17 caracteres, sin I, O, Q)
                    <span id="contadorVin" style="font-weight:600; color:#64748b; margin-left:6px;">0/17</span>
                </label>
                <input type="text" id="identificador" name="identificador"
                       minlength="17" maxlength="17" required
                       pattern="[A-HJ-NPR-Za-hj-npr-z0-9]{17}"
                       title="Ingrese exactamente 17 caracteres alfanuméricos según ISO 3779 (A-Z, 0-9 sin las letras I, O ni Q)"
                       placeholder="Ej. 1HGCM82633A004352"
                       style="text-transform:uppercase; font-family:monospace; letter-spacing:0.04em;"
                       value="${fn:escapeXml(vehiculo.identificador)}">
            </div>
            <div class="campo">
                <label for="placa">Placa <span id="notaPlaca" style="font-weight:400; color:#64748b; font-size:0.8rem;"></span></label>
                <input type="text" id="placa" name="placa" maxlength="20" required
                       placeholder="Ej. M1A-245"
                       style="text-transform:uppercase;"
                       value="${fn:escapeXml(vehiculo.placa)}">
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="anio">Año (1990 – ${anioActual})</label>
                <input type="number" id="anio" name="anio" min="1990" max="${anioActual}" required
                       value="${vehiculo.anio > 0 ? vehiculo.anio : anioActual}">
            </div>
            <div class="campo">
                <label for="capacidadMaleteroLitros">Capacidad de Maletero (Litros)</label>
                <input type="number" id="capacidadMaleteroLitros" name="capacidadMaleteroLitros"
                       min="1" max="5000" required
                       placeholder="Ej. 450"
                       value="${vehiculo.capacidadMaleteroLitros > 0 ? vehiculo.capacidadMaleteroLitros : 400}">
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

        <!-- ===== Capacidad y Kilometraje ===== -->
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
                                    data-nombre="${fn:escapeXml(fn:toLowerCase(cv.nombre))}"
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

        <!-- ===== GALERÍA DE IMÁGENES (Cloudinary) ===== -->
        <div class="galeria-seccion">
            <h3>Galería de Imágenes del Vehículo</h3>
            <p class="galeria-ayuda">
                Puedes subir una o varias fotos (JPG, PNG o WebP, máx. 5 MB c/u). La primera foto se marcará como portada automáticamente.
            </p>
            <div class="campo" style="margin-bottom:0;">
                <label for="imagenes">Agregar nuevas fotos</label>
                <input type="file" id="imagenes" name="imagenes"
                       accept="image/jpeg,image/png,image/webp" multiple>
            </div>
            <div id="previewNuevas" class="galeria-grid" style="display:none;"></div>

            <c:if test="${esEdicion and not empty vehiculo.imagenes}">
                <p class="galeria-ayuda" style="margin-top:16px; margin-bottom:4px;">
                    <strong>Imágenes guardadas (${fn:length(vehiculo.imagenes)}):</strong>
                </p>
                <div class="galeria-grid">
                    <c:forEach var="img" items="${vehiculo.imagenes}" varStatus="st">
                        <div class="galeria-item ${img.esPrincipal ? 'es-principal' : ''}">
                            <c:if test="${img.esPrincipal}">
                                <span class="galeria-badge">Principal</span>
                            </c:if>
                            <img src="${fn:escapeXml(img.url)}" alt="Foto del vehículo"
                                 class="ui-img-ampliable"
                                 data-lightbox-grupo="vehiculo-guardadas"
                                 data-lightbox-src="${fn:escapeXml(img.url)}"
                                 title="Clic para ampliar">
                            <div class="galeria-acciones">
                                <c:if test="${fn:length(vehiculo.imagenes) > 1}">
                                    <button type="button" class="btn btn-sm btn-secundario"
                                            title="Mover antes"
                                            ${st.first ? 'disabled' : ''}
                                            onclick="ejecutarReordenImagen(${img.vehiculoImagenId}, 'SUBIR')">
                                        Subir
                                    </button>
                                    <button type="button" class="btn btn-sm btn-secundario"
                                            title="Mover después"
                                            ${st.last ? 'disabled' : ''}
                                            onclick="ejecutarReordenImagen(${img.vehiculoImagenId}, 'BAJAR')">
                                        Bajar
                                    </button>
                                </c:if>
                                <c:if test="${!img.esPrincipal}">
                                    <button type="button" class="btn btn-sm btn-secundario"
                                            onclick="ejecutarAccionImagen('imagenPrincipal', ${img.vehiculoImagenId})">
                                        Portada
                                    </button>
                                </c:if>
                                <button type="button" class="btn btn-sm btn-peligro"
                                        onclick="if(confirm('¿Eliminar esta foto de la galería?')) ejecutarAccionImagen('eliminarImagen', ${img.vehiculoImagenId})">
                                    Eliminar
                                </button>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:if>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/vehiculos">Cancelar</a>
            <button type="submit" class="btn">${esEdicion ? 'Actualizar' : 'Registrar'}</button>
        </div>
    </form>

    <c:if test="${esEdicion}">
        <form id="formAccionImagen" method="post" action="${ctx}/vehiculos" style="display:none;">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <input type="hidden" name="accion" id="imgAccion" value="">
            <input type="hidden" name="vehiculoId" value="${vehiculo.vehiculoId}">
            <input type="hidden" name="imagenId" id="imgId" value="">
            <input type="hidden" name="direccion" id="imgDireccion" value="">
        </form>
    </c:if>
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

    // 2. Alternancia dinámica Alquiler <-> Venta + regla Placa en Venta Nuevo
    const selModalidad = document.getElementById('modalidad');
    const secAlquiler = document.getElementById('seccionAlquiler');
    const secVenta = document.getElementById('seccionVenta');
    const selCondicion = document.getElementById('condicionVehiculoId');
    const inputPlaca = document.getElementById('placa');
    const notaPlaca = document.getElementById('notaPlaca');

    function actualizarReglaPlaca() {
        const esVenta = selModalidad.value === 'Venta';
        const optCond = selCondicion.options[selCondicion.selectedIndex];
        const esNuevo = esVenta && optCond && optCond.dataset.nombre === 'nuevo';

        if (esNuevo) {
            inputPlaca.value = '';
            inputPlaca.required = false;
            inputPlaca.disabled = true;
            inputPlaca.placeholder = 'No aplica para vehículos nuevos';
            notaPlaca.textContent = '(No aplica para autos nuevos)';
        } else {
            inputPlaca.disabled = false;
            inputPlaca.required = true;
            inputPlaca.placeholder = 'Ej. M1A-245';
            notaPlaca.textContent = '';
        }
    }

    function cambiarModalidad() {
        const esVenta = selModalidad.value === 'Venta';
        secAlquiler.style.display = esVenta ? 'none' : 'block';
        secVenta.style.display = esVenta ? 'block' : 'none';

        document.getElementById('depositoGarantiaBase').required = !esVenta;
        document.getElementById('precioVenta').required = esVenta;
        selCondicion.required = esVenta;
        document.getElementById('mesesGarantia').required = esVenta;
        actualizarReglaPlaca();
    }

    selModalidad.addEventListener('change', cambiarModalidad);
    selCondicion.addEventListener('change', actualizarReglaPlaca);
    cambiarModalidad();

    // 2b. Contador en vivo de caracteres para el VIN ISO 3779 (17, sin I, O, Q)
    const inputVin = document.getElementById('identificador');
    const contadorVin = document.getElementById('contadorVin');
    function actualizarContadorVin() {
        const limpio = inputVin.value.toUpperCase().replace(/[^A-HJ-NPR-Z0-9]/g, '').slice(0, 17);
        if (inputVin.value !== limpio) inputVin.value = limpio;
        contadorVin.textContent = limpio.length + '/17';
        contadorVin.style.color = limpio.length === 17 ? '#15803d' : '#64748b';
    }
    inputVin.addEventListener('input', actualizarContadorVin);
    actualizarContadorVin();

    // 3. Vista previa de nuevas imágenes antes de subir
    const inputImagenes = document.getElementById('imagenes');
    const contenedorPreview = document.getElementById('previewNuevas');
    if (inputImagenes && contenedorPreview) {
        inputImagenes.addEventListener('change', () => {
            contenedorPreview.innerHTML = '';
            const archivos = Array.from(inputImagenes.files || []);
            if (archivos.length === 0) {
                contenedorPreview.style.display = 'none';
                return;
            }
            contenedorPreview.style.display = 'grid';
            archivos.forEach(file => {
                if (!file.type.startsWith('image/')) return;
                const card = document.createElement('div');
                card.className = 'galeria-item';
                const img = document.createElement('img');
                const blobUrl = URL.createObjectURL(file);
                img.src = blobUrl;
                img.alt = file.name;
                img.className = 'ui-img-ampliable';
                img.setAttribute('data-lightbox-grupo', 'vehiculo-nuevas');
                img.setAttribute('data-lightbox-src', blobUrl);
                img.title = 'Clic para ampliar';
                const lbl = document.createElement('div');
                lbl.className = 'preview-nombre';
                lbl.textContent = file.name;
                card.appendChild(img);
                card.appendChild(lbl);
                contenedorPreview.appendChild(card);
            });
        });
    }
})();

function ejecutarAccionImagen(accion, imagenId) {
    const form = document.getElementById('formAccionImagen');
    if (!form) return;
    document.getElementById('imgAccion').value = accion;
    document.getElementById('imgId').value = imagenId;
    document.getElementById('imgDireccion').value = '';
    form.submit();
}

function ejecutarReordenImagen(imagenId, direccion) {
    const form = document.getElementById('formAccionImagen');
    if (!form) return;
    document.getElementById('imgAccion').value = 'reordenarImagen';
    document.getElementById('imgId').value = imagenId;
    document.getElementById('imgDireccion').value = direccion;
    form.submit();
}
</script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>