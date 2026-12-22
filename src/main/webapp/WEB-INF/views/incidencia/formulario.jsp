<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esEdicion" value="${incidencia.incidenciaId > 0}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${esEdicion ? 'Editar' : 'Nueva'} Incidencia</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <style>
        .panel-penalidad {
            margin: 14px 0 18px;
            padding: 14px 16px;
            border-radius: 8px;
            background: #f8fafc;
            border: 1px solid #cbd5e1;
            display: flex;
            flex-direction: column;
            gap: 10px;
        }
        .panel-penalidad-head {
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            align-items: center;
            gap: 10px;
        }
        .panel-penalidad .etiqueta {
            font-size: 0.84rem;
            color: #475569;
        }
        .panel-penalidad .monto-sugerido {
            font-size: 0.92rem;
            font-weight: 700;
            color: #1e3a8a;
        }
        .penalidad-input-fila {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 10px;
        }
        .penalidad-input-fila input[type="number"] {
            max-width: 220px;
            font-weight: 700;
        }
        textarea {
            width: 100%;
            padding: 10px 12px;
            border: 1px solid var(--color-borde, #cbd5e1);
            border-radius: 8px;
            font-family: inherit;
            font-size: 0.92rem;
            box-sizing: border-box;
            resize: vertical;
        }
        .galeria-seccion {
            margin-top: 14px;
            padding: 16px;
            border: 1px solid var(--color-borde, #e2e8f0);
            border-radius: 8px;
            background: #ffffff;
        }
        .galeria-seccion h3 { margin: 0 0 6px; font-size: 1rem; }
        .galeria-ayuda { margin: 0 0 12px; font-size: 0.84rem; color: #64748b; }
        .galeria-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(145px, 1fr));
            gap: 12px;
            margin-top: 12px;
        }
        .galeria-item {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 6px;
            overflow: hidden;
            display: flex;
            flex-direction: column;
        }
        .galeria-item img {
            width: 100%;
            height: 100px;
            object-fit: cover;
            display: block;
            background: #e2e8f0;
        }
        .galeria-acciones { padding: 8px; }
        .galeria-acciones button { width: 100%; font-size: 0.74rem; padding: 4px 6px; }
        .preview-nombre {
            font-size: 0.72rem; color: #475569; padding: 6px 8px;
            white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
        }
    </style>
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="incidencias" />
    <jsp:param name="titulo" value="Incidencia" />
</jsp:include>

<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>${esEdicion ? 'Editar Incidencia' : 'Registrar Incidencia'}</h1>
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

    <c:if test="${empty detallesAlquiler}">
        <div class="alerta alerta-error">
            No existen alquileres activos con vehículos registrados para asociar una incidencia.
        </div>
    </c:if>

    <form class="formulario" method="post" action="${ctx}/incidencias" enctype="multipart/form-data">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="incidenciaId" value="${esEdicion ? incidencia.incidenciaId : ''}">

        <div class="campo">
            <label for="detalleAlquilerId">Alquiler y Vehículo Afectado</label>
            <select id="detalleAlquilerId" name="detalleAlquilerId" required>
                <option value="">-- Seleccione una reserva de alquiler y vehículo --</option>
                <c:forEach var="d" items="${detallesAlquiler}">
                    <option value="${d.detalleAlquilerId}"
                            data-subtotal="${d.subtotalVehiculo}"
                            ${d.detalleAlquilerId == incidencia.detalleAlquilerId ? 'selected' : ''}>
                        Reserva #${d.reservaId} (<c:out value="${d.estadoReserva}" />) — <c:out value="${d.nombreCliente}" /> — <c:out value="${d.vehiculoDesc}" /> [<c:out value="${not empty d.placa ? d.placa : d.identificador}" />] · Base S/ <fmt:formatNumber value="${d.subtotalVehiculo}" minFractionDigits="2" maxFractionDigits="2" />
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="gravedadId">Gravedad de la Incidencia</label>
                <select id="gravedadId" name="gravedadId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="g" items="${gravedades}">
                        <option value="${g.gravedadIncidenciaId}"
                                data-porcentaje="${g.porcentajePenalidad}"
                                ${g.gravedadIncidenciaId == incidencia.gravedadId ? 'selected' : ''}>
                            <c:out value="${g.nombre}" /> (${g.porcentajePenalidad}%)
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="campo">
                <label for="estadoPagoId">Estado de Pago de Penalidad</label>
                <c:choose>
                    <c:when test="${esEdicion}">
                        <select id="estadoPagoId" name="estadoPagoId" required>
                            <option value="">-- Seleccione --</option>
                            <c:forEach var="ep" items="${estadosPago}">
                                <option value="${ep.estadoPagoId}"
                                        ${ep.estadoPagoId == incidencia.estadoPagoId ? 'selected' : ''}>
                                    <c:out value="${ep.nombre}" />
                                </option>
                            </c:forEach>
                        </select>
                    </c:when>
                    <c:otherwise>
                        <input type="text" value="Pendiente (se cobra en Caja / Liquidación)" readonly disabled>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="campo">
            <label for="trabajadorId">Trabajador que Registra</label>
            <select id="trabajadorId" name="trabajadorId" required>
                <option value="">-- Seleccione --</option>
                <c:forEach var="tr" items="${trabajadores}">
                    <option value="${tr.trabajadorId}" ${tr.trabajadorId == incidencia.trabajadorId ? 'selected' : ''}>
                        <c:out value="${tr.nombreCompleto}" /> (<c:out value="${tr.codigoEmpleado}" /> · <c:out value="${tr.rol}" />)
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="panel-penalidad">
            <div class="panel-penalidad-head">
                <div>
                    <label for="costoPenalidad" style="display:block; font-weight:700; color:#0f172a; margin-bottom:2px;">
                        Monto de Penalidad (S/)
                    </label>
                    <div class="etiqueta" id="detalleCalculo">
                        Seleccione un alquiler y la gravedad para ver el monto sugerido. Puedes ajustarlo libremente a cualquier monto mayor o igual a S/ 0.00.
                    </div>
                </div>
                <div class="monto-sugerido" id="montoPenalidadPreview">Sugerido: S/ 0.00</div>
            </div>
            <div class="penalidad-input-fila">
                <input type="number" id="costoPenalidad" name="costoPenalidad"
                       step="0.01" min="0" required
                       placeholder="0.00"
                       value="${incidencia.costoPenalidad != null ? incidencia.costoPenalidad : ''}">
                <button type="button" id="btnUsarSugerido" class="btn btn-sm btn-secundario">Usar monto sugerido</button>
            </div>
        </div>

        <div class="campo">
            <label for="descripcion">Descripción del Daño o Retraso</label>
            <textarea id="descripcion" name="descripcion" rows="3" required
                      placeholder="Ej. Rayón profundo en puerta delantera derecha detectado en inspección de devolución..."><c:out value="${incidencia.descripcion}" /></textarea>
        </div>

        <!-- ===== EVIDENCIAS FOTOGRÁFICAS (Cloudinary) ===== -->
        <div class="galeria-seccion" data-existentes="${esEdicion ? fn:length(incidencia.evidencias) : 0}" id="seccionEvidencias">
            <h3>
                Evidencias Fotográficas
                <span id="badgeEvidenciaReq" style="font-size:0.75rem; font-weight:600; margin-left:6px; color:#64748b;">(Opcional en Leve)</span>
            </h3>
            <p class="galeria-ayuda">
                Sube una o varias fotos del daño o incidencia (JPG, PNG o WebP, máx. 5 MB c/u). <strong>Obligatorio al menos 1 foto para gravedad Moderada (30%) o Grave (60%).</strong>
            </p>
            <div class="campo" style="margin-bottom:0;">
                <label for="evidencias">Adjuntar fotografías de evidencia</label>
                <input type="file" id="evidencias" name="evidencias"
                       accept="image/jpeg,image/png,image/webp" multiple>
            </div>
            <div id="previewEvidencias" class="galeria-grid" style="display:none;"></div>

            <c:if test="${esEdicion and not empty incidencia.evidencias}">
                <p class="galeria-ayuda" style="margin-top:14px; margin-bottom:4px;">
                    <strong>Evidencias guardadas (${fn:length(incidencia.evidencias)}):</strong>
                </p>
                <div class="galeria-grid">
                    <c:forEach var="ev" items="${incidencia.evidencias}">
                        <div class="galeria-item">
                            <img src="${fn:escapeXml(ev.url)}" alt="Evidencia fotográfica"
                                 class="ui-img-ampliable"
                                 data-lightbox-grupo="incidencia-evidencias"
                                 data-lightbox-src="${fn:escapeXml(ev.url)}"
                                 title="Clic para ampliar">
                            <div class="galeria-acciones">
                                <button type="button" class="btn btn-sm btn-peligro"
                                        onclick="if(confirm('¿Eliminar esta evidencia?')) eliminarEvidencia(${ev.incidenciaEvidenciaId})">
                                    Eliminar
                                </button>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:if>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/incidencias">Cancelar</a>
            <button type="submit" class="btn">${esEdicion ? 'Actualizar Incidencia' : 'Registrar Incidencia'}</button>
        </div>
    </form>

    <c:if test="${esEdicion}">
        <form id="formEliminarEvidencia" method="post" action="${ctx}/incidencias" style="display:none;">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <input type="hidden" name="accion" value="eliminarEvidencia">
            <input type="hidden" name="incidenciaId" value="${incidencia.incidenciaId}">
            <input type="hidden" name="evidenciaId" id="evidenciaIdEliminar" value="">
        </form>
    </c:if>
</div>

<script>
(function () {
    const selDetalle = document.getElementById('detalleAlquilerId');
    const selGravedad = document.getElementById('gravedadId');
    const elDetalle = document.getElementById('detalleCalculo');
    const elMonto = document.getElementById('montoPenalidadPreview');
    const inputCosto = document.getElementById('costoPenalidad');
    const btnUsarSugerido = document.getElementById('btnUsarSugerido');
    const badgeEvReq = document.getElementById('badgeEvidenciaReq');
    const secEv = document.getElementById('seccionEvidencias');
    const inputEv = document.getElementById('evidencias');
    const existentes = parseInt((secEv && secEv.dataset.existentes) || '0', 10);

    let ultimoSugerido = null;
    let editadoManual = inputCosto && inputCosto.value.trim() !== '';

    function calcularPenalidad(forzarSugerido) {
        const optD = selDetalle.options[selDetalle.selectedIndex];
        const optG = selGravedad.options[selGravedad.selectedIndex];
        const subtotal = optD && optD.dataset.subtotal ? parseFloat(optD.dataset.subtotal) : NaN;
        const pct = optG && optG.dataset.porcentaje ? parseInt(optG.dataset.porcentaje, 10) : NaN;

        const reqFoto = !isNaN(pct) && pct >= 30;
        if (badgeEvReq) {
            badgeEvReq.textContent = reqFoto ? '(Obligatorio · mín. 1 foto)' : '(Opcional en Leve)';
            badgeEvReq.style.color = reqFoto ? '#b91c1c' : '#64748b';
        }
        if (inputEv) {
            inputEv.required = reqFoto && existentes === 0;
        }

        if (isNaN(subtotal) || isNaN(pct)) {
            ultimoSugerido = null;
            elDetalle.textContent = 'Seleccione un alquiler y la gravedad para ver el monto sugerido. Puedes ajustarlo libremente a cualquier monto mayor o igual a S/ 0.00.';
            elMonto.textContent = 'Sugerido: S/ 0.00';
            return;
        }

        const penalidad = Math.round(subtotal * pct) / 100;
        ultimoSugerido = penalidad.toFixed(2);
        let notaEstado = '';
        if (pct >= 60) notaEstado = ' · El vehículo pasará a Mantenimiento.';
        else if (pct >= 30) notaEstado = ' · Si estaba Disponible, pasará a En revisión.';

        elDetalle.textContent = 'Base del vehículo: S/ ' + subtotal.toFixed(2) + ' × ' + pct + '%' + notaEstado + ' (editable libremente >= S/ 0.00).';
        elMonto.textContent = 'Sugerido: S/ ' + ultimoSugerido;

        if (inputCosto && (forzarSugerido || !editadoManual || inputCosto.value.trim() === '')) {
            inputCosto.value = ultimoSugerido;
            if (forzarSugerido) editadoManual = false;
        }
    }

    if (inputCosto) {
        inputCosto.addEventListener('input', () => {
            editadoManual = inputCosto.value.trim() !== '';
        });
    }
    if (btnUsarSugerido) {
        btnUsarSugerido.addEventListener('click', () => {
            if (ultimoSugerido !== null && inputCosto) {
                inputCosto.value = ultimoSugerido;
                editadoManual = false;
            } else {
                calcularPenalidad(true);
            }
        });
    }

    selDetalle.addEventListener('change', () => calcularPenalidad(false));
    selGravedad.addEventListener('change', () => calcularPenalidad(false));
    calcularPenalidad(false);

    // Vista previa de nuevas evidencias antes de subir
    const preview = document.getElementById('previewEvidencias');
    if (inputEv && preview) {
        inputEv.addEventListener('change', () => {
            preview.innerHTML = '';
            const files = Array.from(inputEv.files || []);
            if (files.length === 0) {
                preview.style.display = 'none';
                return;
            }
            preview.style.display = 'grid';
            files.forEach(f => {
                if (!f.type.startsWith('image/')) return;
                const card = document.createElement('div');
                card.className = 'galeria-item';
                const img = document.createElement('img');
                const blobUrl = URL.createObjectURL(f);
                img.src = blobUrl;
                img.alt = f.name;
                img.className = 'ui-img-ampliable';
                img.setAttribute('data-lightbox-grupo', 'incidencia-nuevas');
                img.setAttribute('data-lightbox-src', blobUrl);
                img.title = 'Clic para ampliar';
                const lbl = document.createElement('div');
                lbl.className = 'preview-nombre';
                lbl.textContent = f.name;
                card.appendChild(img);
                card.appendChild(lbl);
                preview.appendChild(card);
            });
        });
    }
})();

function eliminarEvidencia(evidenciaId) {
    const form = document.getElementById('formEliminarEvidencia');
    if (!form) return;
    document.getElementById('evidenciaIdEliminar').value = evidenciaId;
    form.submit();
}
</script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
