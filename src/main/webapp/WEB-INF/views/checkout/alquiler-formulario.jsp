<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reservar Alquiler | Becerra Autos</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/checkout-moderno.css">
</head>
<body class="checkout-body">

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="alquiler-web" />
</jsp:include>

<main class="checkout-shell">
    <div class="checkout-header">
        <div>
            <h1>${esInvitado ? 'Reserva de alquiler como invitado' : 'Reserva tu vehículo de alquiler'}</h1>
            <p>${esInvitado ? 'Completa tus datos una sola vez: al confirmar recibirás tu comprobante PDF y podrás consultarlo en línea.' : 'Tus datos de cliente ya están vinculados a tu cuenta.'}</p>
        </div>
        <div style="display: flex; gap: 10px; flex-wrap: wrap;">
            <c:if test="${not empty vehiculo}">
                <a class="btn btn-secundario btn-sm" href="${ctx}/checkout/alquiler${esInvitado ? '?modo=invitado' : ''}">Cambiar vehículo</a>
            </c:if>
            <a class="btn btn-secundario btn-sm" href="${ctx}/mi-reserva">Consultar mi reserva</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>
    <c:if test="${not empty errores}">
        <div class="alerta alerta-error">
            <strong>Revisa los siguientes puntos:</strong>
            <ul class="lista-errores">
                <c:forEach var="e" items="${errores}">
                    <li><c:out value="${e}" /></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty vehiculo}">
            <section class="checkout-card">
                <h2><span class="checkout-paso">1</span> Selecciona un vehículo disponible para alquiler</h2>
                <c:choose>
                    <c:when test="${empty vehiculosDisponibles}">
                        <p class="subtitulo">Actualmente no hay vehículos disponibles para alquiler.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="vehiculos-picker-grid">
                            <c:forEach var="v" items="${vehiculosDisponibles}">
                                <article class="vehiculo-mini-card">
                                    <div>
                                        <span class="opcion-badge"><c:out value="${v.categoria}" /></span>
                                        <h3 style="margin: 8px 0 4px; color: var(--marino); font-family: 'Fraunces', serif;">
                                            <c:out value="${v.titulo}" />
                                        </h3>
                                        <p style="margin: 0; font-size: 0.84rem; color: var(--texto-suave);">
                                            <c:out value="${v.transmision}" /> · <c:out value="${v.combustible}" /> · ${v.numPasajeros} pas.<br>
                                            Sede: <c:out value="${v.sucursalActualNombre}" /> · <c:out value="${v.identificador}" />
                                        </p>
                                    </div>
                                    <div>
                                        <div class="vehiculo-mini-precio">
                                            S/ <fmt:formatNumber value="${v.tarifaDiaria}" minFractionDigits="2" />
                                            <span style="font-size: 0.8rem; font-weight: 500; color: var(--texto-suave);">/ día</span>
                                        </div>
                                        <p style="margin: 2px 0 12px; font-size: 0.8rem; color: var(--texto-suave);">
                                            Garantía reembolsable: S/ <fmt:formatNumber value="${v.depositoGarantia}" minFractionDigits="2" />
                                        </p>
                                        <a class="btn btn-sm" style="width: 100%; text-align: center;"
                                           href="${ctx}/checkout/alquiler?vehiculo=${v.token}${esInvitado ? '&amp;modo=invitado' : ''}">
                                            Elegir este vehículo
                                        </a>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </c:when>

        <c:otherwise>
            <form class="formulario" method="post" action="${ctx}/checkout/alquiler" id="formCheckoutAlquiler" autocomplete="off">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="vehiculoToken" value="${vehiculo.token}">

                <div class="checkout-grid">
                    <div>
                        <!-- Paso 1: Fechas, sedes y seguro -->
                        <section class="checkout-card">
                            <h2><span class="checkout-paso">1</span> Periodo, sedes y seguro</h2>
                            <div class="grid-2">
                                <div class="campo">
                                    <label for="fechaRecogida">Fecha y hora de recogida</label>
                                    <input type="datetime-local" id="fechaRecogida" name="fechaRecogida" required
                                           value="${not empty param.fechaRecogida ? fn:escapeXml(param.fechaRecogida) : fechaRecogidaSugerida}">
                                </div>
                                <div class="campo">
                                    <label for="fechaDevolucion">Fecha y hora de devolución</label>
                                    <input type="datetime-local" id="fechaDevolucion" name="fechaDevolucion" required
                                           value="${not empty param.fechaDevolucion ? fn:escapeXml(param.fechaDevolucion) : fechaDevolucionSugerida}">
                                </div>
                            </div>
                            <div class="grid-2">
                                <div class="campo">
                                    <label for="sucursalRecogidaId">Sucursal de recogida</label>
                                    <select id="sucursalRecogidaId" name="sucursalRecogidaId" required>
                                        <c:forEach var="s" items="${sucursales}">
                                            <option value="${s[0]}"
                                                ${(not empty param.sucursalRecogidaId ? param.sucursalRecogidaId == s[0] : vehiculo.sucursalActualId == s[0]) ? 'selected' : ''}>
                                                <c:out value="${s[1]}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="campo">
                                    <label for="sucursalDevolucionId">Sucursal de devolución</label>
                                    <select id="sucursalDevolucionId" name="sucursalDevolucionId" required>
                                        <c:forEach var="s" items="${sucursales}">
                                            <option value="${s[0]}"
                                                ${(not empty param.sucursalDevolucionId ? param.sucursalDevolucionId == s[0] : vehiculo.sucursalActualId == s[0]) ? 'selected' : ''}>
                                                <c:out value="${s[1]}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </div>
                            <div class="campo">
                                <label for="seguroId">Plan de seguro</label>
                                <select id="seguroId" name="seguroId" required>
                                    <c:forEach var="seg" items="${seguros}">
                                        <option value="${seg[0]}" data-costo="${seg[2]}"
                                            ${param.seguroId == seg[0] ? 'selected' : ''}>
                                            <c:out value="${seg[1]}" /> · S/ <fmt:formatNumber value="${seg[2]}" minFractionDigits="2" /> / día
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                        </section>

                        <!-- Paso 2: Datos del cliente (si invitado) o conductor -->
                        <c:choose>
                            <c:when test="${esInvitado}">
                                <section class="checkout-card">
                                    <h2><span class="checkout-paso">2</span> Tus datos personales y licencia</h2>
                                    <p style="margin: -6px 0 16px; font-size: 0.86rem; color: var(--texto-suave);">
                                        Edad mínima 21 años para alquilar (RN-21). No necesitas crear contraseña.
                                    </p>
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="inv_nombres">Nombres</label>
                                            <input type="text" id="inv_nombres" name="inv_nombres" maxlength="100" required
                                                   value="${fn:escapeXml(param.inv_nombres)}">
                                        </div>
                                        <div class="campo">
                                            <label for="inv_apellidos">Apellidos</label>
                                            <input type="text" id="inv_apellidos" name="inv_apellidos" maxlength="100" required
                                                   value="${fn:escapeXml(param.inv_apellidos)}">
                                        </div>
                                    </div>
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="inv_tipoDocumentoId">Tipo de documento</label>
                                            <select id="inv_tipoDocumentoId" name="inv_tipoDocumentoId" required>
                                                <option value="">-- Seleccione --</option>
                                                <c:forEach var="td" items="${tiposDocumento}">
                                                    <option value="${td.tipoDocumentoId}" ${param.inv_tipoDocumentoId == td.tipoDocumentoId ? 'selected' : ''}>
                                                        <c:out value="${td.nombre}" />
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <div class="campo">
                                            <label for="inv_numeroDocumento">Número de documento</label>
                                            <input type="text" id="inv_numeroDocumento" name="inv_numeroDocumento" maxlength="15" required
                                                   value="${fn:escapeXml(param.inv_numeroDocumento)}">
                                        </div>
                                    </div>
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="inv_fechaNacimiento">Fecha de nacimiento</label>
                                            <input type="date" id="inv_fechaNacimiento" name="inv_fechaNacimiento" required
                                                   value="${fn:escapeXml(param.inv_fechaNacimiento)}">
                                        </div>
                                        <div class="campo">
                                            <label for="inv_telefono">Teléfono</label>
                                            <input type="tel" id="inv_telefono" name="inv_telefono" maxlength="15"
                                                   placeholder="Ej. 987654321"
                                                   value="${fn:escapeXml(param.inv_telefono)}">
                                        </div>
                                    </div>
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="inv_correo">Correo electrónico (para tu resumen)</label>
                                            <input type="email" id="inv_correo" name="inv_correo" maxlength="100" required
                                                   placeholder="tu@correo.com"
                                                   value="${fn:escapeXml(param.inv_correo)}">
                                        </div>
                                        <div class="campo">
                                            <label for="inv_confirmarCorreo">Confirmar correo electrónico</label>
                                            <input type="email" id="inv_confirmarCorreo" name="inv_confirmarCorreo" maxlength="100" required
                                                   placeholder="Repite tu correo"
                                                   value="${fn:escapeXml(param.inv_confirmarCorreo)}">
                                        </div>
                                    </div>
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="inv_licencia">Licencia de conducir</label>
                                            <input type="text" id="inv_licencia" name="inv_licencia" maxlength="9" required
                                                   placeholder="Ej. Q12345678"
                                                   value="${fn:escapeXml(param.inv_licencia)}">
                                        </div>
                                        <div class="campo">
                                            <label for="inv_fechaVencLicencia">Vencimiento de licencia</label>
                                            <input type="date" id="inv_fechaVencLicencia" name="inv_fechaVencLicencia" required
                                                   value="${fn:escapeXml(param.inv_fechaVencLicencia)}">
                                        </div>
                                    </div>
                                    <div class="campo">
                                        <label for="inv_direccion">Dirección (opcional)</label>
                                        <input type="text" id="inv_direccion" name="inv_direccion" maxlength="200"
                                               value="${fn:escapeXml(param.inv_direccion)}">
                                    </div>
                                </section>
                            </c:when>

                            <c:otherwise>
                                <section class="checkout-card">
                                    <h2><span class="checkout-paso">2</span> Datos del conductor</h2>
                                    <c:if test="${not empty perfilCliente}">
                                        <div class="comprador-banner">
                                            <span>Titular:</span>
                                            <strong><c:out value="${perfilCliente.nombreMostrar}" /></strong>
                                            <span>· <c:out value="${perfilCliente.correo}" /></span>
                                        </div>
                                    </c:if>
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="cond_nombres">Nombres del conductor</label>
                                            <input type="text" id="cond_nombres" name="cond_nombres" maxlength="100" required
                                                   value="${not empty param.cond_nombres ? fn:escapeXml(param.cond_nombres) : fn:escapeXml(perfilCliente.nombres)}">
                                        </div>
                                        <div class="campo">
                                            <label for="cond_apellidos">Apellidos del conductor</label>
                                            <input type="text" id="cond_apellidos" name="cond_apellidos" maxlength="100" required
                                                   value="${not empty param.cond_apellidos ? fn:escapeXml(param.cond_apellidos) : fn:escapeXml(perfilCliente.apellidos)}">
                                        </div>
                                    </div>
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="cond_licencia">Licencia de conducir</label>
                                            <input type="text" id="cond_licencia" name="cond_licencia" maxlength="9" required
                                                   placeholder="Ej. Q12345678"
                                                   value="${not empty param.cond_licencia ? fn:escapeXml(param.cond_licencia) : fn:escapeXml(perfilCliente.licenciaConducir)}">
                                        </div>
                                        <div class="campo">
                                            <label for="cond_vencimiento">Vencimiento de licencia</label>
                                            <input type="date" id="cond_vencimiento" name="cond_vencimiento" required
                                                   value="${not empty param.cond_vencimiento ? fn:escapeXml(param.cond_vencimiento) : perfilCliente.fechaVencimientoLicencia}">
                                        </div>
                                    </div>
                                </section>
                            </c:otherwise>
                        </c:choose>

                        <!-- Paso 3: Pasarela de pago simulada -->
                        <section class="checkout-card">
                            <h2><span class="checkout-paso">3</span> Pago seguro en línea</h2>
                            <div class="pago-panel">
                                <div class="pago-panel-header">
                                    <span class="pago-panel-titulo">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                            <rect x="2" y="5" width="20" height="14" rx="2"></rect>
                                            <line x1="2" y1="10" x2="22" y2="10"></line>
                                        </svg>
                                        Tarjeta de crédito o débito
                                    </span>
                                    <div class="pago-marcas">
                                        <span class="pago-marca-chip">VISA</span>
                                        <span class="pago-marca-chip">MC</span>
                                        <span class="pago-marca-chip prueba">Modo prueba</span>
                                    </div>
                                </div>
                                <p class="pago-panel-nota">
                                    Los datos de tarjeta solo validan el formato en esta pasarela de prueba y nunca se almacenan en la base de datos.
                                </p>
                                <div class="campo">
                                    <label for="pago_titular">Nombre del titular de la tarjeta</label>
                                    <input type="text" id="pago_titular" name="pago_titular" maxlength="80" required
                                           placeholder="Como figura en la tarjeta"
                                           value="${fn:escapeXml(param.pago_titular)}">
                                </div>
                                <div class="pago-fila-tarjeta">
                                    <div class="campo">
                                        <label for="pago_numero">Número de tarjeta</label>
                                        <input type="text" id="pago_numero" name="pago_numero" maxlength="19" required
                                               placeholder="4532 1234 5678 9010" inputmode="numeric">
                                    </div>
                                    <div class="campo">
                                        <label for="pago_exp">Vencimiento</label>
                                        <input type="text" id="pago_exp" name="pago_exp" maxlength="5" required
                                               placeholder="MM/AA" inputmode="numeric">
                                    </div>
                                    <div class="campo">
                                        <label for="pago_cvv">CVV</label>
                                        <input type="password" id="pago_cvv" name="pago_cvv" maxlength="4" required
                                               placeholder="123" inputmode="numeric">
                                    </div>
                                </div>
                            </div>
                        </section>
                    </div>

                    <!-- Resumen lateral -->
                    <aside class="resumen-sticky">
                        <div class="checkout-card" style="padding: 20px;">
                            <div class="vehiculo-resumen-box">
                                <span class="etiqueta"><c:out value="${vehiculo.categoria}" /> · <c:out value="${vehiculo.identificador}" /></span>
                                <h3><c:out value="${vehiculo.titulo}" /></h3>
                                <div class="vehiculo-specs-chips">
                                    <span class="vehiculo-spec-chip"><c:out value="${vehiculo.transmision}" /></span>
                                    <span class="vehiculo-spec-chip"><c:out value="${vehiculo.combustible}" /></span>
                                    <span class="vehiculo-spec-chip">${vehiculo.numPasajeros} pas.</span>
                                </div>
                            </div>

                            <div class="desglose-lista">
                                <div class="desglose-fila suave">
                                    <span>Días estimados</span>
                                    <strong id="resDias">2 días</strong>
                                </div>
                                <div class="desglose-fila">
                                    <span>Alquiler vehículo</span>
                                    <span id="resVehiculo">S/ 0.00</span>
                                </div>
                                <div class="desglose-fila">
                                    <span>Plan de seguro</span>
                                    <span id="resSeguro">S/ 0.00</span>
                                </div>
                                <div class="desglose-fila">
                                    <span>Depósito de garantía (reembolsable)</span>
                                    <span id="resDeposito">S/ <fmt:formatNumber value="${vehiculo.depositoGarantia}" minFractionDigits="2" /></span>
                                </div>
                                <div class="desglose-fila total">
                                    <span>Total estimado a pagar</span>
                                    <span id="resTotal">S/ 0.00</span>
                                </div>
                            </div>

                            <p style="font-size: 0.78rem; color: var(--texto-suave); margin: 0 0 16px;">
                                El cálculo oficial se valida en el servidor al confirmar la reserva. Al finalizar recibirás tu comprobante en PDF.
                            </p>

                            <button type="submit" class="btn" style="width: 100%;" data-texto-carga="Procesando reserva...">
                                Confirmar y pagar alquiler
                            </button>
                        </div>
                    </aside>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</main>

<script src="${ctx}/assets/js/ui-componentes.js"></script>
<c:if test="${not empty vehiculo}">
<script>
(function () {
    var tarifaDiaria = Number('${vehiculo.tarifaDiaria}') || 0;
    var deposito = Number('${vehiculo.depositoGarantia}') || 0;
    var fRec = document.getElementById('fechaRecogida');
    var fDev = document.getElementById('fechaDevolucion');
    var selSeg = document.getElementById('seguroId');

    function fmt(n) {
        return 'S/ ' + n.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }

    function recalcular() {
        var dias = 1;
        if (fRec && fDev && fRec.value && fDev.value) {
            var ms = new Date(fDev.value) - new Date(fRec.value);
            if (ms > 0) {
                dias = Math.max(1, Math.ceil(ms / (1000 * 60 * 60 * 24)));
            }
        }
        var costoSegDia = 0;
        if (selSeg && selSeg.selectedIndex >= 0) {
            costoSegDia = Number(selSeg.options[selSeg.selectedIndex].getAttribute('data-costo')) || 0;
        }
        var subVeh = tarifaDiaria * dias;
        var subSeg = costoSegDia * dias;
        var total = subVeh + subSeg + deposito;

        document.getElementById('resDias').textContent = dias + (dias === 1 ? ' día' : ' días');
        document.getElementById('resVehiculo').textContent = fmt(subVeh);
        document.getElementById('resSeguro').textContent = fmt(subSeg);
        document.getElementById('resDeposito').textContent = fmt(deposito);
        document.getElementById('resTotal').textContent = fmt(total);
    }

    if (fRec) fRec.addEventListener('change', recalcular);
    if (fDev) fDev.addEventListener('change', recalcular);
    if (selSeg) selSeg.addEventListener('change', recalcular);
    recalcular();

    var num = document.getElementById('pago_numero');
    var exp = document.getElementById('pago_exp');
    if (num) {
        num.addEventListener('input', function () {
            var d = num.value.replace(/\D/g, '').slice(0, 16);
            num.value = d.replace(/(\d{4})(?=\d)/g, '$1 ');
        });
    }
    if (exp) {
        exp.addEventListener('input', function () {
            var d = exp.value.replace(/\D/g, '').slice(0, 4);
            exp.value = d.length > 2 ? d.slice(0, 2) + '/' + d.slice(2) : d;
        });
    }
})();
</script>
</c:if>
</body>
</html>
