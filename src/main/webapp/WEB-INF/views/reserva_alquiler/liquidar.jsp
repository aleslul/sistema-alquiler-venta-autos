<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Liquidar Alquiler <c:out value="${reserva.codigoFormateado}" /> | Becerra Autos</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/buscador-select.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
</head>
<body>

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="alquiler" />
</jsp:include>

<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Liquidación de Alquiler <span class="codigo-pill" style="font-size: 16px; vertical-align: middle;"><c:out value="${reserva.codigoFormateado}" /></span></h1>
            <p class="subtitulo">Devolución de vehículos, contraste de depósito de garantía vs. incidencias y cierre financiero (RF-10)</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/reservas-alquiler/${reserva.token}">&larr; Volver al detalle</a>
        </div>
    </div>

    <c:if test="${not empty errores}">
        <div class="alerta alerta-error">
            <strong>Revise los siguientes datos:</strong>
            <ul class="lista-errores">
                <c:forEach var="e" items="${errores}"><li><c:out value="${e}" /></li></c:forEach>
            </ul>
        </div>
    </c:if>

    <c:if test="${not tieneInspeccionDev}">
        <div class="alerta ${exigeInspeccionDev ? 'alerta-error' : 'alerta-exito'}">
            <strong>Inspección de devolución:</strong>
            <c:choose>
                <c:when test="${exigeInspeccionDev}">
                    Aún no se ha registrado la inspección de <em>Devolución de Alquiler</em> para esta reserva (RN-08). Debe registrarse antes de cerrar.
                </c:when>
                <c:otherwise>
                    No se detectan inspecciones de devolución registradas aún. El sistema permite liquidar y enlazará automáticamente las inspecciones en cuanto se registren en el módulo de Flota.
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <div class="ui-kpi-grid">
        <div class="ui-kpi-card destacado">
            <span class="ui-kpi-etiqueta">Cliente Titular</span>
            <span class="ui-kpi-valor" style="font-size: 17px;"><c:out value="${reserva.nombreCliente}" /></span>
            <span class="celda-secundaria">Devolución prevista: <c:out value="${reserva.devPrevistaTexto}" /></span>
        </div>
        <div class="ui-kpi-card verde">
            <span class="ui-kpi-etiqueta">Depósito en Garantía</span>
            <span class="ui-kpi-valor" style="color: #18794b;">S/ ${reserva.depositoGarantia}</span>
            <span class="celda-secundaria">Sucursal devolución: <c:out value="${reserva.nombreSucursalDevolucion}" /></span>
        </div>
        <div class="ui-kpi-card">
            <span class="ui-kpi-etiqueta">Incidencias Registradas</span>
            <span class="ui-kpi-valor" style="color: ${totalIncidencias > 0 ? '#a6342c' : 'var(--marino)'};">S/ ${totalIncidencias}</span>
            <span class="celda-secundaria">${fn:length(incidencias)} incidencia(s) vinculada(s)</span>
        </div>
    </div>

    <!-- Incidencias leídas automáticamente de la tabla Incidencia (módulo del compañero) -->
    <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--marino);">
        <h3>1. Incidencias y Penalidades Registradas</h3>
        <c:choose>
            <c:when test="${empty incidencias}">
                <p class="celda-secundaria" style="margin: 4px 0 8px;">No hay incidencias registradas para este alquiler (S/ 0.00 en daños).</p>
            </c:when>
            <c:otherwise>
                <div class="tabla-contenedor">
                    <table class="tabla">
                        <thead>
                            <tr>
                                <th><c:out value="${etiquetaIdentificador}" /></th>
                                <th>Gravedad</th>
                                <th>Descripción</th>
                                <th>Penalidad</th>
                                <th>Estado</th>
                                <th>Evidencia</th>
                            </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="inc" items="${incidencias}">
                            <tr>
                                <td><strong><c:out value="${inc.identificadorVehiculo}" /></strong></td>
                                <td><span class="badge-estado ${inc.gravedad == 'Grave' ? 'badge-cancelada' : 'badge-pendiente'}"><c:out value="${inc.gravedad}" /></span></td>
                                <td><c:out value="${inc.descripcion}" /></td>
                                <td style="font-weight: 700; color: #a6342c;">S/ ${inc.costoPenalidad}</td>
                                <td><c:out value="${inc.estadoPago}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty inc.evidenciaUrl}">
                                            <a href="${fn:escapeXml(inc.evidenciaUrl)}" target="_blank" rel="noopener">Ver evidencia</a>
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- Inspecciones registradas (si existen) -->
    <c:if test="${not empty inspecciones}">
        <div class="seccion-tipo" style="display:block;">
            <h3>Inspecciones Técnicas Asociadas</h3>
            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>Tipo</th>
                            <th><c:out value="${etiquetaIdentificador}" /></th>
                            <th>Resultado</th>
                            <th>Kilometraje</th>
                            <th>Combustible</th>
                            <th>Fecha</th>
                        </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="ins" items="${inspecciones}">
                        <tr>
                            <td><c:out value="${ins.tipoInspeccion}" /></td>
                            <td><strong><c:out value="${ins.identificadorVehiculo}" /></strong></td>
                            <td>
                                <span class="badge-estado ${ins.resultado == 'Aprobada' ? 'badge-activo' : (ins.resultado == 'Rechazada' ? 'badge-cancelada' : 'badge-pendiente')}">
                                    <c:out value="${ins.resultado}" />
                                </span>
                            </td>
                            <td>${ins.kilometraje} km</td>
                            <td><c:out value="${ins.nivelCombustible}" /></td>
                            <td><c:out value="${ins.fechaTexto}" /></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </c:if>

    <form class="formulario" id="formLiquidarAlquiler" method="post" action="${ctx}/reservas-alquiler"
          data-confirmar="¿Confirmar el cierre del alquiler ${fn:escapeXml(reserva.codigoFormateado)}, registrar los movimientos de liquidación en caja y actualizar el estado de la flota?"
          data-confirmar-titulo="Confirmar liquidación y cierre"
          data-confirmar-boton="Liquidar y finalizar"
          data-confirmar-tipo="exito">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="liquidar">
        <input type="hidden" name="token" value="${reserva.token}">

        <div class="seccion-tipo" style="display:block; border-left: 4px solid #1e8e5a; background: #eff9f3;">
            <h3 style="color: #18794b;">2. Datos de Devolución y Cálculo de Liquidación</h3>

            <div class="grid-2">
                <div class="campo">
                    <label for="fechaDevolucionReal">Fecha y Hora Real de Devolución</label>
                    <input type="datetime-local" id="fechaDevolucionReal" name="fechaDevolucionReal"
                           value="${not empty param.fechaDevolucionReal ? fn:escapeXml(param.fechaDevolucionReal) : ahoraIso}" required>
                </div>
                <div class="campo">
                    <label for="cargoAdicional">Cargo Adicional por Retraso / Otros (S/) — RN-09</label>
                    <input type="number" id="cargoAdicional" name="cargoAdicional" step="0.01" min="0"
                           value="${not empty param.cargoAdicional ? fn:escapeXml(param.cargoAdicional) : '0.00'}">
                </div>
            </div>

            <div class="grid-2">
                <div class="campo">
                    <label for="estadoVehiculoFinal">Estado final del vehículo al ingresar a sucursal</label>
                    <select id="estadoVehiculoFinal" name="estadoVehiculoFinal" required>
                        <option value="Disponible" ${not sugiereMantenimiento ? 'selected' : ''}>Disponible (apto para nuevo alquiler)</option>
                        <option value="Mantenimiento" ${sugiereMantenimiento ? 'selected' : ''}>Mantenimiento (requiere reparación / revisión)</option>
                    </select>
                </div>
                <div class="campo">
                    <label for="observacionesCierre">Observaciones del cierre / movimiento de flota (opcional)</label>
                    <input type="text" id="observacionesCierre" name="observacionesCierre" maxlength="80"
                           placeholder="Ej. Devuelto a tiempo sin novedades"
                           value="${fn:escapeXml(param.observacionesCierre)}">
                </div>
            </div>

            <div class="resumen-saldo" aria-live="polite" style="grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));">
                <div class="resumen-saldo-item">
                    <span>Depósito inicial</span>
                    <strong id="liqDeposito">S/ ${reserva.depositoGarantia}</strong>
                </div>
                <div class="resumen-saldo-item">
                    <span>Total cargos (incid. + retraso)</span>
                    <strong id="liqCargos">S/ ${calculoBase.totalCargos}</strong>
                </div>
                <div class="resumen-saldo-item">
                    <span>Depósito aplicado</span>
                    <strong id="liqAplicado">S/ ${calculoBase.depositoAplicado}</strong>
                </div>
                <div class="resumen-saldo-item destacado">
                    <span>A devolver al cliente</span>
                    <strong id="liqDevolver" style="color: #18794b;">S/ ${calculoBase.devolucionCliente}</strong>
                </div>
                <div class="resumen-saldo-item alerta" id="liqSaldoBox">
                    <span>Saldo a cobrar al cliente</span>
                    <strong id="liqSaldo">S/ ${calculoBase.saldoPendiente}</strong>
                </div>
            </div>

            <div class="campo" id="bloqueCobroSaldo" ${calculoBase.saldoPendiente <= 0 ? 'hidden' : ''} style="margin-top: 10px;">
                <label style="display:flex; align-items:center; gap:8px; cursor:pointer;">
                    <input type="checkbox" name="cobrarSaldoAhora" value="1" checked style="width:18px; height:18px;">
                    <span>El cliente paga el saldo excedente en este momento (si se desmarca, quedará registrado como <strong>Pendiente</strong> en Caja — RN-12)</span>
                </label>
            </div>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/reservas-alquiler/${reserva.token}">Cancelar</a>
            <button type="submit" class="btn btn-exito" ${exigeInspeccionDev and not tieneInspeccionDev ? 'disabled' : ''}>
                Confirmar Liquidación y Cerrar Alquiler
            </button>
        </div>
    </form>
</div>

<script src="${ctx}/assets/js/ui-componentes.js"></script>
<script>
(function () {
    var deposito = parseFloat('${reserva.depositoGarantia}') || 0;
    var incidencias = parseFloat('${totalIncidencias}') || 0;
    var inputExtra = document.getElementById('cargoAdicional');
    var bloqueCobro = document.getElementById('bloqueCobroSaldo');

    function fmt(n) {
        return 'S/ ' + (isNaN(n) ? 0 : n).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }

    function recalcular() {
        var extra = Math.max(0, parseFloat(inputExtra.value) || 0);
        var cargos = incidencias + extra;
        var aplicado = Math.min(deposito, cargos);
        var devolver = Math.max(0, deposito - aplicado);
        var saldo = Math.max(0, cargos - aplicado);

        document.getElementById('liqDeposito').textContent = fmt(deposito);
        document.getElementById('liqCargos').textContent = fmt(cargos);
        document.getElementById('liqAplicado').textContent = fmt(aplicado);
        document.getElementById('liqDevolver').textContent = fmt(devolver);
        document.getElementById('liqSaldo').textContent = fmt(saldo);
        if (bloqueCobro) bloqueCobro.hidden = saldo <= 0;
    }

    if (inputExtra) {
        inputExtra.addEventListener('input', recalcular);
        recalcular();
    }
})();
</script>
</body>
</html>
