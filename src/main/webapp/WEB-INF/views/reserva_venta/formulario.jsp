<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Nueva Reserva de Venta</title>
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
    <jsp:param name="activo" value="venta" />
    <jsp:param name="angosto" value="true" />
</jsp:include>
<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />
<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>Separación de Vehículo (Venta)</h1>
            <p class="subtitulo">Bloqueo comercial de inventario mediante pago inicial no reembolsable.</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/reservas-venta">&larr; Volver</a>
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

    <form class="formulario" id="formReservaVenta" method="post" action="${ctx}/reservas-venta">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="guardar">

        <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--marino);">
            <h3>1. Datos del Cliente y Vehículo</h3>

            <jsp:include page="/WEB-INF/views/componentes/buscador-select.jsp">
                <jsp:param name="id" value="buscadorClienteVenta" />
                <jsp:param name="name" value="clienteToken" />
                <jsp:param name="label" value="Cliente Comprador (Natural o Jurídico)" />
                <jsp:param name="endpoint" value="${ctx}/api/clientes" />
                <jsp:param name="placeholder" value="Buscar por DNI, RUC, nombres o razón social..." />
                <jsp:param name="required" value="true" />
                <jsp:param name="valorToken" value="${clienteInicial != null ? clienteInicial.id() : ''}" />
                <jsp:param name="valorTexto" value="${clienteInicial != null ? clienteInicial.texto() : ''}" />
                <jsp:param name="valorDetalle" value="${clienteInicial != null ? clienteInicial.detalle() : ''}" />
                <jsp:param name="ayuda" value="Solo se muestran clientes en estado Activo (mínimo 2 caracteres)." />
            </jsp:include>

            <jsp:include page="/WEB-INF/views/componentes/buscador-select.jsp">
                <jsp:param name="id" value="buscadorVehiculoVenta" />
                <jsp:param name="name" value="vehiculoToken" />
                <jsp:param name="label" value="Vehículo Disponible para Venta" />
                <jsp:param name="endpoint" value="${ctx}/api/vehiculos-venta" />
                <jsp:param name="placeholder" value="Buscar por marca, modelo, año o identificador..." />
                <jsp:param name="required" value="true" />
                <jsp:param name="valorToken" value="${vehiculoInicial != null ? vehiculoInicial.id() : ''}" />
                <jsp:param name="valorTexto" value="${vehiculoInicial != null ? vehiculoInicial.texto() : ''}" />
                <jsp:param name="valorDetalle" value="${vehiculoInicial != null ? vehiculoInicial.detalle() : ''}" />
                <jsp:param name="ayuda" value="Solo vehículos en modalidad Venta y estado Disponible." />
            </jsp:include>

            <div class="resumen-vehiculo" id="resumenVehiculo" ${vehiculoInicial == null ? 'hidden' : ''}>
                <div class="resumen-vehiculo-titulo">
                    <strong id="rvTitulo">
                        <c:if test="${vehiculoInicial != null}">
                            <c:out value="${vehiculoInicial.marca()} ${vehiculoInicial.modelo()} (${vehiculoInicial.anio()})" />
                        </c:if>
                    </strong>
                    <span class="resumen-vehiculo-precio" id="rvPrecioLista">
                        <c:if test="${vehiculoInicial != null}">
                            Precio lista: S/ ${vehiculoInicial.precioVenta()}
                        </c:if>
                    </span>
                </div>
                <div class="resumen-vehiculo-grid">
                    <div class="resumen-vehiculo-dato">
                        <span><c:out value="${etiquetaIdentificador}" /></span>
                        <strong id="rvIdentificador">${vehiculoInicial != null ? fn:escapeXml(vehiculoInicial.identificador()) : '—'}</strong>
                    </div>
                    <div class="resumen-vehiculo-dato">
                        <span>Condición</span>
                        <strong id="rvCondicion">${vehiculoInicial != null ? fn:escapeXml(vehiculoInicial.condicion()) : '—'}</strong>
                    </div>
                    <div class="resumen-vehiculo-dato">
                        <span>Kilometraje</span>
                        <strong id="rvKilometraje">${vehiculoInicial != null ? vehiculoInicial.kilometraje() : 0} km</strong>
                    </div>
                    <div class="resumen-vehiculo-dato">
                        <span>Combustible</span>
                        <strong id="rvCombustible">${vehiculoInicial != null ? fn:escapeXml(vehiculoInicial.combustible()) : '—'}</strong>
                    </div>
                    <div class="resumen-vehiculo-dato">
                        <span>Transmisión</span>
                        <strong id="rvTransmision">${vehiculoInicial != null ? fn:escapeXml(vehiculoInicial.transmision()) : '—'}</strong>
                    </div>
                    <div class="resumen-vehiculo-dato">
                        <span>Garantía</span>
                        <strong id="rvGarantia">${vehiculoInicial != null ? vehiculoInicial.garantiaMeses() : 0} meses</strong>
                    </div>
                </div>
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="sucursalEntregaId">Sucursal de Entrega</label>
                <select id="sucursalEntregaId" name="sucursalEntregaId" required>
                    <option value="">-- Seleccione Punto de Entrega --</option>
                    <c:forEach var="s" items="${sucursales}">
                        <option value="${s[0]}" ${s[0] == reserva.sucursalEntregaId ? 'selected' : ''}><c:out value="${s[1]}" /></option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="fechaEntregaPactada">Fecha Pactada de Entrega</label>
                <input type="date" id="fechaEntregaPactada" name="fechaEntregaPactada" required value="${reserva.fechaEntregaPactada}">
            </div>
        </div>

        <div class="seccion-tipo" style="display:block; border-left: 4px solid #27ae60; background: #ebf7f0;">
            <h3 style="color: #1e8449;">2. Condiciones Económicas (Caja)</h3>
            <div class="campo">
                <label for="modalidadCompraId">Modalidad de Compra</label>
                <select id="modalidadCompraId" name="modalidadCompraId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="m" items="${modalidades}">
                        <option value="${m[0]}" ${m[0] == reserva.modalidadCompraId ? 'selected' : ''}><c:out value="${m[1]}" /></option>
                    </c:forEach>
                </select>
            </div>
            <div class="grid-2">
                <div class="campo">
                    <label for="precioAcordado">Precio Final Acordado (S/)</label>
                    <input type="number" step="0.01" min="1" id="precioAcordado" name="precioAcordado" required value="${reserva.precioAcordado}">
                </div>
                <div class="campo">
                    <label for="montoSeparacion">Monto de Separación (S/)</label>
                    <input type="number" step="0.01" min="1" id="montoSeparacion" name="montoSeparacion" required value="${reserva.montoSeparacion}"
                           title="Este monto es estrictamente NO reembolsable.">
                </div>
            </div>

            <div class="resumen-saldo" aria-live="polite">
                <div class="resumen-saldo-item">
                    <span>Precio acordado</span>
                    <strong id="calcPrecio">S/ 0.00</strong>
                </div>
                <div class="resumen-saldo-item">
                    <span>Separación (no reembolsable)</span>
                    <strong id="calcSeparacion">S/ 0.00</strong>
                </div>
                <div class="resumen-saldo-item destacado" id="calcSaldoBox">
                    <span>Saldo estimado a pagar</span>
                    <strong id="calcSaldo">S/ 0.00</strong>
                </div>
            </div>

            <p style="font-size: 12px; color: #7a5a1c; margin: 0;">
                <strong>Atención:</strong> El resumen es referencial; el cálculo oficial y el bloqueo del vehículo se realizan en el servidor. El monto de separación es estrictamente <strong>no reembolsable</strong>.
            </p>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/reservas-venta">Cancelar</a>
            <button type="button" id="btnVistaPreviaProforma" class="btn btn-proforma">Vista previa de proforma</button>
            <button type="submit" class="btn btn-exito" data-texto-carga="Registrando...">Confirmar Separación y Cobrar</button>
        </div>
    </form>
</div>

<script src="${ctx}/assets/js/ui-componentes.js"></script>
<script src="${ctx}/assets/js/buscador-select.js"></script>
<script>
(function () {
    var fechaInput = document.getElementById('fechaEntregaPactada');
    if (fechaInput) {
        fechaInput.setAttribute('min', new Date().toISOString().split('T')[0]);
    }

    var buscadorVeh = document.getElementById('buscadorVehiculoVenta');
    var resumen = document.getElementById('resumenVehiculo');
    var inputPrecio = document.getElementById('precioAcordado');
    var inputSep = document.getElementById('montoSeparacion');

    function fmtMoneda(n) {
        var val = isNaN(n) ? 0 : n;
        return 'S/ ' + val.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }

    function fmtEntero(n) {
        var val = parseInt(n, 10) || 0;
        return val.toLocaleString('en-US');
    }

    function recalcularSaldo() {
        var precio = parseFloat(inputPrecio.value) || 0;
        var sep = parseFloat(inputSep.value) || 0;
        var saldo = precio - sep;
        var saldoBox = document.getElementById('calcSaldoBox');

        document.getElementById('calcPrecio').textContent = fmtMoneda(precio);
        document.getElementById('calcSeparacion').textContent = fmtMoneda(sep);
        document.getElementById('calcSaldo').textContent = fmtMoneda(saldo);

        if (saldoBox) {
            saldoBox.classList.toggle('alerta', saldo < 0);
            saldoBox.classList.toggle('destacado', saldo >= 0);
        }
    }

    if (buscadorVeh) {
        buscadorVeh.addEventListener('buscador:seleccion', function (ev) {
            var item = ev.detail && ev.detail.item;
            if (!item) return;

            if (item.precioVenta != null) {
                inputPrecio.value = Number(item.precioVenta).toFixed(2);
            }

            document.getElementById('rvTitulo').textContent = (item.marca || '') + ' ' + (item.modelo || '') + ' (' + (item.anio || '') + ')';
            document.getElementById('rvPrecioLista').textContent = 'Precio lista: ' + fmtMoneda(Number(item.precioVenta || 0));
            document.getElementById('rvIdentificador').textContent = item.identificador || '—';
            document.getElementById('rvCondicion').textContent = item.condicion || '—';
            document.getElementById('rvKilometraje').textContent = fmtEntero(item.kilometraje) + ' km';
            document.getElementById('rvCombustible').textContent = item.combustible || '—';
            document.getElementById('rvTransmision').textContent = item.transmision || '—';
            document.getElementById('rvGarantia').textContent = (item.garantiaMeses || 0) + ' meses';
            resumen.hidden = false;

            recalcularSaldo();
        });

        buscadorVeh.addEventListener('buscador:limpiar', function () {
            resumen.hidden = true;
            inputPrecio.value = '';
            recalcularSaldo();
        });
    }

    inputPrecio.addEventListener('input', recalcularSaldo);
    inputSep.addEventListener('input', recalcularSaldo);
    recalcularSaldo();

    var btnVistaPrevia = document.getElementById('btnVistaPreviaProforma');
    var formVenta = document.getElementById('formReservaVenta');
    if (btnVistaPrevia && formVenta) {
        btnVistaPrevia.addEventListener('click', function () {
            var cliToken = formVenta.querySelector('input[name="clienteToken"]');
            var vehToken = formVenta.querySelector('input[name="vehiculoToken"]');
            if (!cliToken || !cliToken.value || !vehToken || !vehToken.value) {
                if (typeof formVenta.reportValidity === 'function') {
                    formVenta.reportValidity();
                }
                if (window.UiComponentes) {
                    window.UiComponentes.mostrarToast('error', 'Seleccione el cliente y el vehículo antes de ver la proforma.');
                }
                return;
            }
            var actionOriginal = formVenta.getAttribute('action');
            var targetOriginal = formVenta.getAttribute('target') || '';

            formVenta.setAttribute('action', '${ctx}/reservas-venta/proforma/vista-previa');
            formVenta.setAttribute('target', '_blank');
            formVenta.submit();

            setTimeout(function () {
                formVenta.setAttribute('action', actionOriginal);
                if (targetOriginal) {
                    formVenta.setAttribute('target', targetOriginal);
                } else {
                    formVenta.removeAttribute('target');
                }
            }, 150);
        });
    }
})();
</script>
</body>
</html>
