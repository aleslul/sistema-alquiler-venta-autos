<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="claveSel" value="${inspeccion.reservaId > 0 ? inspeccion.reservaId : ''}${inspeccion.reservaId > 0 ? ':' : ''}${inspeccion.vehiculoId > 0 ? inspeccion.vehiculoId : ''}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Nueva Inspección</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <style>
        .resumen-regla {
            margin: 12px 0 16px;
            padding: 12px 14px;
            border-radius: 6px;
            background: #eff6ff;
            border: 1px solid #bfdbfe;
            color: #1e3a8a;
            font-size: 0.85rem;
            line-height: 1.45;
        }
        .panel-comparativa {
            display: none;
            margin: 10px 0 16px;
            padding: 12px 14px;
            border-radius: 6px;
            background: #f8fafc;
            border: 1px solid #e2e8f0;
            font-size: 0.85rem;
            color: #1e293b;
            line-height: 1.5;
        }
        .alerta-retraso {
            display: none;
            margin: 10px 0 16px;
            padding: 12px 14px;
            border-radius: 6px;
            background: #fef2f2;
            border: 1px solid #fecaca;
            color: #991b1b;
            font-size: 0.86rem;
            font-weight: 600;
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
    </style>
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="inspecciones" />
    <jsp:param name="titulo" value="Registrar Inspección" />
</jsp:include>

<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>Registrar Inspección</h1>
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

    <c:if test="${empty reservasVehiculos}">
        <div class="alerta alerta-error">
            No existen reservas activas con vehículos asociados para inspeccionar en este momento.
        </div>
    </c:if>

    <form class="formulario" method="post" action="${ctx}/inspecciones">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="guardar">

        <div class="campo">
            <label for="reservaVehiculo">Reserva y Vehículo</label>
            <select id="reservaVehiculo" name="reservaVehiculo" required>
                <option value="">-- Seleccione una reserva y vehículo --</option>
                <c:forEach var="rv" items="${reservasVehiculos}">
                    <option value="${rv.clave}"
                            data-tipo-reserva="${fn:escapeXml(fn:toLowerCase(rv.tipoReserva))}"
                            data-km="${rv.kilometrajeActual}"
                            data-estado-veh="${fn:escapeXml(rv.estadoVehiculo)}"
                            data-tiene-entrega="${rv.tieneEntrega}"
                            data-km-entrega="${rv.kmEntrega != null ? rv.kmEntrega : ''}"
                            data-comb-entrega="${fn:escapeXml(rv.combustibleEntrega)}"
                            data-fecha-entrega="${fn:escapeXml(rv.fechaEntregaFormateada)}"
                            data-fecha-prevista="${fn:escapeXml(rv.fechaDevPrevistaFormateada)}"
                            data-en-retraso="${rv.enRetraso}"
                            ${rv.clave == claveSel ? 'selected' : ''}>
                        Reserva #${rv.reservaId} (${rv.tipoReserva} · ${rv.tieneEntrega ? 'Pendiente Devolución' : (rv.tipoReserva == 'Venta' ? 'Pendiente Pre-Entrega' : 'Pendiente Entrega')}) — ${rv.nombreCliente} — ${rv.vehiculoDesc} [${not empty rv.placa ? rv.placa : rv.identificador}]
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="panel-comparativa" id="panelComparativa"></div>
        <div class="alerta-retraso" id="alertaRetraso"></div>

        <div class="grid-2">
            <div class="campo">
                <label for="tipoInspeccionId">Tipo de Inspección</label>
                <select id="tipoInspeccionId" name="tipoInspeccionId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="t" items="${tiposInspeccion}">
                        <option value="${t.tipoInspeccionId}"
                                data-nombre="${fn:escapeXml(fn:toLowerCase(t.nombre))}"
                                ${t.tipoInspeccionId == inspeccion.tipoInspeccionId ? 'selected' : ''}>
                            <c:out value="${t.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="campo">
                <label for="trabajadorId">Trabajador Inspector</label>
                <select id="trabajadorId" name="trabajadorId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="tr" items="${trabajadores}">
                        <option value="${tr.trabajadorId}" ${tr.trabajadorId == inspeccion.trabajadorId ? 'selected' : ''}>
                            <c:out value="${tr.nombreCompleto}" /> (<c:out value="${tr.codigoEmpleado}" /> · <c:out value="${tr.rol}" />)
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="kilometraje">
                    Kilometraje Verificado (km)
                    <span id="notaKm" style="font-weight:400; color:#64748b; font-size:0.8rem;"></span>
                </label>
                <input type="number" id="kilometraje" name="kilometraje" min="0" required
                       value="${inspeccion.kilometraje > 0 ? inspeccion.kilometraje : ''}">
            </div>

            <div class="campo">
                <label for="nivelCombustibleId">Nivel de Combustible</label>
                <select id="nivelCombustibleId" name="nivelCombustibleId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="nc" items="${nivelesCombustible}">
                        <option value="${nc.nivelCombustibleId}" ${nc.nivelCombustibleId == inspeccion.nivelCombustibleId ? 'selected' : ''}>
                            <c:out value="${nc.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="campo">
            <label for="resultadoInspeccionId">Resultado de la Inspección</label>
            <select id="resultadoInspeccionId" name="resultadoInspeccionId" required>
                <option value="">-- Seleccione --</option>
                <c:forEach var="ri" items="${resultadosInspeccion}">
                    <option value="${ri.resultadoInspeccionId}"
                            data-nombre="${fn:escapeXml(fn:toLowerCase(ri.nombre))}"
                            ${ri.resultadoInspeccionId == inspeccion.resultadoInspeccionId ? 'selected' : ''}>
                        <c:out value="${ri.nombre}" />
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="resumen-regla" id="efectoEstado">
            <strong>Efecto automático:</strong> seleccione la reserva, el tipo y el resultado para previsualizar cómo cambiará el estado del vehículo.
        </div>

        <div class="campo">
            <label for="observaciones">Observaciones (Opcional)</label>
            <textarea id="observaciones" name="observaciones" rows="3"
                      placeholder="Detalles de carrocería, llantas, limpieza interior, accesorios revisados..."><c:out value="${inspeccion.observaciones}" /></textarea>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/inspecciones">Cancelar</a>
            <button type="submit" class="btn">Registrar Inspección</button>
        </div>
    </form>
</div>

<script>
(function () {
    const selRV = document.getElementById('reservaVehiculo');
    const selTipo = document.getElementById('tipoInspeccionId');
    const selRes = document.getElementById('resultadoInspeccionId');
    const inputKm = document.getElementById('kilometraje');
    const notaKm = document.getElementById('notaKm');
    const boxEfecto = document.getElementById('efectoEstado');
    const panelComp = document.getElementById('panelComparativa');
    const alertaRet = document.getElementById('alertaRetraso');
    const opcionesTipo = Array.from(selTipo.querySelectorAll('option[data-nombre]'));

    function actualizarComparativa() {
        const opt = selRV.options[selRV.selectedIndex];
        if (!opt || !opt.value || opt.dataset.tieneEntrega !== 'true') {
            panelComp.style.display = 'none';
            alertaRet.style.display = 'none';
            return;
        }
        const kmEnt = parseInt(opt.dataset.kmEntrega || opt.dataset.km || '0', 10);
        const kmAct = parseInt(inputKm.value || kmEnt, 10);
        const diff = Math.max(0, kmAct - kmEnt);
        const combEnt = opt.dataset.combEntrega || '—';
        const fechaEnt = opt.dataset.fechaEntrega || '—';
        const fechaPrev = opt.dataset.fechaPrevista || '—';

        panelComp.innerHTML =
            '<strong>Comparativa Entrega vs. Devolución:</strong><br>' +
            'Salió el <strong>' + fechaEnt + '</strong> con <strong>' + kmEnt.toLocaleString('es-PE') + ' km</strong> ' +
            '· Combustible de salida: <strong>' + combEnt + '</strong><br>' +
            'Devolución prevista: <strong>' + fechaPrev + '</strong> ' +
            '· Recorrido en este alquiler: <strong>+' + diff.toLocaleString('es-PE') + ' km</strong>';
        panelComp.style.display = 'block';

        if (opt.dataset.enRetraso === 'true') {
            alertaRet.innerHTML = 'Devolución fuera de plazo: la fecha prevista (' + fechaPrev + ') ya venció. Registra la incidencia correspondiente tras guardar.';
            alertaRet.style.display = 'block';
        } else {
            alertaRet.style.display = 'none';
        }
    }

    function sincronizarPorReserva(preservarKm) {
        const opt = selRV.options[selRV.selectedIndex];
        if (!opt || !opt.value) {
            notaKm.textContent = '';
            inputKm.min = 0;
            opcionesTipo.forEach(o => { o.hidden = false; o.disabled = false; });
            actualizarComparativa();
            actualizarEfecto();
            return;
        }

        const kmActual = parseInt(opt.dataset.km || '0', 10);
        const tipoRes = opt.dataset.tipoReserva || '';
        const tieneEntrega = opt.dataset.tieneEntrega === 'true';

        inputKm.min = kmActual;
        notaKm.textContent = '(Mínimo actual: ' + kmActual.toLocaleString('es-PE') + ' km)';
        if (!preservarKm || !inputKm.value || parseInt(inputKm.value, 10) < kmActual) {
            inputKm.value = kmActual;
        }

        // Filtrar y autoseleccionar el único tipo de inspección válido para el paso actual del ciclo
        let opcionUnica = null;
        let seleccionValida = false;
        opcionesTipo.forEach(o => {
            const nom = o.dataset.nombre || '';
            const esVentaOpt = nom.includes('venta') || nom.includes('pre');
            const esDevOpt = nom.includes('devoluc');
            const esEntOpt = nom.includes('entrega') && !esVentaOpt;

            let compatible = false;
            if (tipoRes === 'venta') {
                compatible = esVentaOpt;
            } else {
                compatible = tieneEntrega ? esDevOpt : esEntOpt;
            }

            o.hidden = !compatible;
            o.disabled = !compatible;
            if (compatible) {
                opcionUnica = o.value;
                if (o.value === selTipo.value) seleccionValida = true;
            }
        });
        if (!seleccionValida) {
            selTipo.value = opcionUnica || '';
        }
        actualizarComparativa();
        actualizarEfecto();
    }

    function actualizarEfecto() {
        const optTipo = selTipo.options[selTipo.selectedIndex];
        const optRes = selRes.options[selRes.selectedIndex];
        const nomTipo = optTipo ? (optTipo.dataset.nombre || '') : '';
        const nomRes = optRes ? (optRes.dataset.nombre || '') : '';

        if (!nomTipo || !nomRes) {
            boxEfecto.innerHTML = '<strong>Efecto automático:</strong> se actualizará el kilometraje, el estado operativo y el movimiento de flota según el tipo y resultado elegido.';
            return;
        }

        let destino = '';
        if (nomRes.includes('rechaz')) {
            destino = nomTipo.includes('devoluc')
                ? 'Se registrará el <strong>Ingreso por Devolución</strong> en flota y el vehículo pasará a <strong>Mantenimiento</strong>.'
                : 'La operación queda bloqueada y el vehículo pasará a estado <strong>Mantenimiento</strong>.';
        } else if (nomTipo.includes('devoluc')) {
            destino = nomRes.includes('observ')
                ? 'Se registrará <strong>Ingreso por Devolución</strong> en flota y el vehículo pasará a <strong>En revisión</strong> (podrás reportar incidencia de inmediato).'
                : 'Se registrará <strong>Ingreso por Devolución</strong> en flota y el vehículo volverá a estado <strong>Disponible</strong>.';
        } else if (nomTipo.includes('entrega') && !nomTipo.includes('pre') && !nomTipo.includes('venta')) {
            destino = 'Se registrará <strong>Salida por Alquiler</strong> en flota, el vehículo pasará a <strong>Alquilado</strong> y la reserva a <strong>En curso</strong>.';
        } else {
            destino = nomRes.includes('observ')
                ? 'El vehículo pasará a <strong>En revisión</strong> hasta subsanar las observaciones y aprobar una nueva Pre-Entrega.'
                : 'Pre-entrega aprobada: el vehículo permanece <strong>Reservado</strong> y habilitado para liquidación final de venta.';
        }
        boxEfecto.innerHTML = '<strong>Efecto automático:</strong> ' + destino;
    }

    selRV.addEventListener('change', () => sincronizarPorReserva(false));
    selTipo.addEventListener('change', actualizarEfecto);
    selRes.addEventListener('change', actualizarEfecto);
    inputKm.addEventListener('input', actualizarComparativa);
    sincronizarPorReserva(true);
})();
</script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
