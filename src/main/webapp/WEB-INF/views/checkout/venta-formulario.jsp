<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="tipoCliSel" value="${param.inv_tipoCliente == 'JURIDICO' ? 'JURIDICO' : 'NATURAL'}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Separar Vehículo en Venta | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/checkout-moderno.css">
    <style>
        .tipo-comprador-toggle {
            display: inline-flex;
            gap: 6px;
            padding: 4px;
            background: #f1f5f9;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            margin-bottom: 16px;
        }
        .tipo-comprador-opcion {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 7px 14px;
            border-radius: 6px;
            font-size: 0.86rem;
            font-weight: 600;
            color: #475569;
            cursor: pointer;
            margin: 0;
        }
        .tipo-comprador-opcion input {
            margin: 0;
            width: auto;
        }
        .tipo-comprador-opcion.activo {
            background: #ffffff;
            color: #0f172a;
            box-shadow: 0 1px 2px rgba(15, 23, 42, 0.08);
        }
    </style>
</head>
<body class="checkout-body">

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="venta-web" />
</jsp:include>

<main class="checkout-shell">
    <div class="checkout-header">
        <div>
            <h1>Separación de vehículo</h1>
        </div>
        <div style="display: flex; gap: 8px; flex-wrap: wrap;">
            <a class="btn btn-secundario btn-sm" href="${ctx}/catalogo/venta">Volver al catálogo</a>
            <c:choose>
                <c:when test="${not esInvitado}">
                    <a class="btn btn-secundario btn-sm" href="${ctx}/mis-reservas">Mis reservas</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-secundario btn-sm" href="${ctx}/mi-reserva">Consultar reserva</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <c:if test="${esTrabajador}">
        <div class="alerta alerta-aviso-correo">
            Sesión de personal activa. Para registrar ventas en mostrador usa
            <a href="${ctx}/reservas-venta/nuevo" style="font-weight: 700;">Reservas de Venta</a>.
        </div>
    </c:if>
    <c:if test="${esInvitado and not esTrabajador}">
        <div class="comprador-banner" style="margin-bottom: 16px; justify-content: space-between; flex-wrap: wrap;">
            <span>Puedes separar tu vehículo directamente sin crear cuenta. ¿Ya tienes cuenta?</span>
            <span style="display: inline-flex; gap: 12px;">
                <a href="${ctx}/login?siguiente=${siguienteCodificado}" style="font-weight: 600;">Iniciar sesión</a>
                <a href="${ctx}/registro?siguiente=${siguienteCodificado}" style="font-weight: 600;">Crear cuenta</a>
            </span>
        </div>
    </c:if>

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
                <h2>Selecciona un vehículo disponible</h2>
                <c:choose>
                    <c:when test="${empty vehiculosDisponibles}">
                        <p class="subtitulo">Actualmente no hay vehículos disponibles en venta.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="vehiculos-picker-grid">
                            <c:forEach var="v" items="${vehiculosDisponibles}">
                                <article class="vehiculo-mini-card">
                                    <div>
                                        <span class="opcion-badge"><c:out value="${v.condicion()}" /></span>
                                        <h3 style="margin: 8px 0 4px; color: var(--texto);">
                                            <c:out value="${v.titulo()}" />
                                        </h3>
                                        <p style="margin: 0; font-size: 0.84rem; color: var(--texto-suave);">
                                            <c:out value="${v.transmision()}" /> · <c:out value="${v.combustible()}" /> · ${v.mesesGarantia()} meses garantía<br>
                                            Sede: <c:out value="${v.sucursalActualNombre()}" /> · <c:out value="${v.identificador()}" />
                                        </p>
                                    </div>
                                    <div>
                                        <div class="vehiculo-mini-precio">
                                            S/ <fmt:formatNumber value="${v.precioVenta()}" minFractionDigits="2" />
                                        </div>
                                        <p style="margin: 2px 0 12px; font-size: 0.8rem; color: var(--texto-suave);">
                                            Separación online del ${porcentajeSeparacion}% (mín. S/ 1,000)
                                        </p>
                                        <a class="btn btn-sm" style="width: 100%; text-align: center;"
                                           href="${ctx}/checkout/venta?vehiculo=${v.token()}">
                                            Separar esta unidad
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
            <form class="formulario" method="post" action="${ctx}/checkout/venta" id="formCheckoutVenta" autocomplete="off">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="vehiculoToken" value="${vehiculo.token()}">

                <div class="checkout-grid">
                    <div>
                        <section class="checkout-card">
                            <h2>Condiciones de compra y entrega</h2>
                            <c:if test="${not empty perfilCliente}">
                                <div class="comprador-banner">
                                    <span>Comprador registrado:</span>
                                    <strong><c:out value="${perfilCliente.nombreMostrar()}" /></strong>
                                    <span>· Doc. <c:out value="${perfilCliente.numeroDocumento()}" /></span>
                                    <span>· <c:out value="${perfilCliente.correo()}" /></span>
                                </div>
                            </c:if>

                            <div class="grid-2">
                                <div class="campo">
                                    <label for="modalidadCompraId">Modalidad de compra</label>
                                    <select id="modalidadCompraId" name="modalidadCompraId" required>
                                        <option value="">-- Seleccione --</option>
                                        <c:forEach var="m" items="${modalidades}">
                                            <option value="${m[0]}" ${param.modalidadCompraId == m[0] ? 'selected' : ''}>
                                                <c:out value="${m[1]}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="campo">
                                    <label for="sucursalEntregaId">Sucursal de entrega y firma</label>
                                    <select id="sucursalEntregaId" name="sucursalEntregaId" required>
                                        <c:forEach var="s" items="${sucursales}">
                                            <option value="${s[0]}"
                                                ${(not empty param.sucursalEntregaId ? param.sucursalEntregaId == s[0] : vehiculo.sucursalActualId() == s[0]) ? 'selected' : ''}>
                                                <c:out value="${s[1]}" />
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </div>

                            <div class="campo">
                                <label for="fechaEntregaPactada">Fecha estimada de cita en sucursal (firma y entrega)</label>
                                <input type="date" id="fechaEntregaPactada" name="fechaEntregaPactada" required
                                       min="${hoy}"
                                       value="${not empty param.fechaEntregaPactada ? fn:escapeXml(param.fechaEntregaPactada) : fechaEntregaSugerida}">
                            </div>
                        </section>

                        <c:if test="${esInvitado}">
                            <section class="checkout-card">
                                <h2>Datos del comprador</h2>
                                <div class="tipo-comprador-toggle" role="radiogroup" aria-label="Tipo de comprador">
                                    <label class="tipo-comprador-opcion ${tipoCliSel == 'NATURAL' ? 'activo' : ''}" id="lblTipoNatural">
                                        <input type="radio" name="inv_tipoCliente" value="NATURAL" ${tipoCliSel == 'NATURAL' ? 'checked' : ''}>
                                        Persona Natural
                                    </label>
                                    <label class="tipo-comprador-opcion ${tipoCliSel == 'JURIDICO' ? 'activo' : ''}" id="lblTipoJuridico">
                                        <input type="radio" name="inv_tipoCliente" value="JURIDICO" ${tipoCliSel == 'JURIDICO' ? 'checked' : ''}>
                                        Empresa / Jurídico
                                    </label>
                                </div>

                                <!-- Bloque Persona Natural -->
                                <div id="bloqueNatural">
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="inv_nombres">Nombres</label>
                                            <input type="text" id="inv_nombres" name="inv_nombres" maxlength="100"
                                                   value="${fn:escapeXml(param.inv_nombres)}">
                                        </div>
                                        <div class="campo">
                                            <label for="inv_apellidos">Apellidos</label>
                                            <input type="text" id="inv_apellidos" name="inv_apellidos" maxlength="100"
                                                   value="${fn:escapeXml(param.inv_apellidos)}">
                                        </div>
                                    </div>
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="inv_tipoDocumentoId">Tipo de documento</label>
                                            <select id="inv_tipoDocumentoId" name="inv_tipoDocumentoId">
                                                <option value="">-- Seleccione --</option>
                                                <c:forEach var="td" items="${tiposDocumento}">
                                                    <c:if test="${fn:toUpperCase(td.nombre) != 'RUC'}">
                                                        <option value="${td.tipoDocumentoId}" ${param.inv_tipoDocumentoId == td.tipoDocumentoId ? 'selected' : ''}>
                                                            <c:out value="${td.nombre}" />
                                                        </option>
                                                    </c:if>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <div class="campo">
                                            <label for="inv_numeroDocumento">Número de documento</label>
                                            <input type="text" id="inv_numeroDocumento" name="inv_numeroDocumento" maxlength="15"
                                                   placeholder="Ej. 74581234"
                                                   value="${fn:escapeXml(param.inv_numeroDocumento)}">
                                        </div>
                                    </div>
                                    <div class="campo">
                                        <label for="inv_fechaNacimiento">Fecha de nacimiento (mayor de 18 años)</label>
                                        <input type="date" id="inv_fechaNacimiento" name="inv_fechaNacimiento"
                                               value="${fn:escapeXml(param.inv_fechaNacimiento)}">
                                    </div>
                                </div>

                                <!-- Bloque Empresa / Jurídico -->
                                <div id="bloqueJuridico" style="display: none;">
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="inv_ruc">RUC (11 dígitos)</label>
                                            <input type="text" id="inv_ruc" name="inv_ruc" maxlength="11" inputmode="numeric"
                                                   placeholder="Ej. 20601234567"
                                                   value="${fn:escapeXml(param.inv_ruc)}">
                                        </div>
                                        <div class="campo">
                                            <label for="inv_razonSocial">Razón social</label>
                                            <input type="text" id="inv_razonSocial" name="inv_razonSocial" maxlength="150"
                                                   placeholder="Ej. Comercial Andes S.A.C."
                                                   value="${fn:escapeXml(param.inv_razonSocial)}">
                                        </div>
                                    </div>
                                    <div class="grid-2">
                                        <div class="campo">
                                            <label for="inv_representanteLegal">Representante legal</label>
                                            <input type="text" id="inv_representanteLegal" name="inv_representanteLegal" maxlength="150"
                                                   placeholder="Nombres y apellidos"
                                                   value="${fn:escapeXml(param.inv_representanteLegal)}">
                                        </div>
                                        <div class="campo">
                                            <label for="inv_giroNegocio">Giro de negocio (opcional)</label>
                                            <input type="text" id="inv_giroNegocio" name="inv_giroNegocio" maxlength="100"
                                                   placeholder="Ej. Transporte y logística"
                                                   value="${fn:escapeXml(param.inv_giroNegocio)}">
                                        </div>
                                    </div>
                                </div>

                                <!-- Datos de contacto comunes -->
                                <div class="grid-2">
                                    <div class="campo">
                                        <label for="inv_correo">Correo electrónico</label>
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
                                        <label for="inv_telefono">Teléfono</label>
                                        <input type="tel" id="inv_telefono" name="inv_telefono" maxlength="15"
                                               placeholder="Ej. 987654321"
                                               value="${fn:escapeXml(param.inv_telefono)}">
                                    </div>
                                    <div class="campo">
                                        <label for="inv_direccion">Dirección (opcional)</label>
                                        <input type="text" id="inv_direccion" name="inv_direccion" maxlength="200"
                                               value="${fn:escapeXml(param.inv_direccion)}">
                                    </div>
                                </div>
                            </section>
                        </c:if>

                        <section class="checkout-card">
                            <h2>Pago de cuota de separación</h2>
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

                            <div class="clausula-box">
                                <label class="clausula-check">
                                    <input type="checkbox" name="aceptaNoReembolsable" value="1" required>
                                    <span>Acepto que la cuota de separación bloquea este vehículo y <strong>no es reembolsable</strong> en caso de desistimiento.</span>
                                </label>
                            </div>
                        </section>
                    </div>

                    <!-- Resumen lateral oficial -->
                    <aside class="resumen-sticky">
                        <div class="checkout-card" style="padding: 20px;">
                            <div class="vehiculo-resumen-box">
                                <span class="etiqueta"><c:out value="${vehiculo.condicion()}" /> · <c:out value="${vehiculo.identificador()}" /></span>
                                <h3><c:out value="${vehiculo.titulo()}" /></h3>
                                <div class="vehiculo-specs-chips">
                                    <span class="vehiculo-spec-chip"><c:out value="${vehiculo.transmision()}" /></span>
                                    <span class="vehiculo-spec-chip"><c:out value="${vehiculo.combustible()}" /></span>
                                    <span class="vehiculo-spec-chip">${vehiculo.mesesGarantia()} meses garantía</span>
                                    <span class="vehiculo-spec-chip"><fmt:formatNumber value="${vehiculo.kilometraje()}" /> km</span>
                                </div>
                            </div>

                            <div class="desglose-lista">
                                <div class="desglose-fila">
                                    <span>Precio oficial del vehículo</span>
                                    <strong>S/ <fmt:formatNumber value="${vehiculo.precioVenta()}" minFractionDigits="2" /></strong>
                                </div>
                                <div class="desglose-fila destacado">
                                    <span>Pagas hoy (separación ${porcentajeSeparacion}%)</span>
                                    <span>S/ <fmt:formatNumber value="${cuotaSeparacion}" minFractionDigits="2" /></span>
                                </div>
                                <div class="desglose-fila total">
                                    <span>Saldo a pagar en concesionario</span>
                                    <span>S/ <fmt:formatNumber value="${saldoPendiente}" minFractionDigits="2" /></span>
                                </div>
                            </div>

                            <button type="submit" class="btn" style="width: 100%;" data-texto-carga="Separando vehículo...">
                                Pagar separación
                            </button>
                        </div>
                    </aside>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</main>

<script>
(function () {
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

    var radios = document.querySelectorAll('input[name="inv_tipoCliente"]');
    var bloqueNat = document.getElementById('bloqueNatural');
    var bloqueJur = document.getElementById('bloqueJuridico');
    var lblNat = document.getElementById('lblTipoNatural');
    var lblJur = document.getElementById('lblTipoJuridico');

    if (radios.length && bloqueNat && bloqueJur) {
        var reqNat = ['inv_nombres', 'inv_apellidos', 'inv_tipoDocumentoId', 'inv_numeroDocumento', 'inv_fechaNacimiento'];
        var reqJur = ['inv_ruc', 'inv_razonSocial', 'inv_representanteLegal'];

        function syncTipo() {
            var sel = document.querySelector('input[name="inv_tipoCliente"]:checked');
            var esJur = sel && sel.value === 'JURIDICO';
            bloqueNat.style.display = esJur ? 'none' : 'block';
            bloqueJur.style.display = esJur ? 'block' : 'none';
            if (lblNat) lblNat.classList.toggle('activo', !esJur);
            if (lblJur) lblJur.classList.toggle('activo', esJur);

            bloqueNat.querySelectorAll('input, select').forEach(function (el) {
                el.disabled = esJur;
                el.required = !esJur && reqNat.indexOf(el.id) !== -1;
            });
            bloqueJur.querySelectorAll('input, select').forEach(function (el) {
                el.disabled = !esJur;
                el.required = esJur && reqJur.indexOf(el.id) !== -1;
            });
        }

        radios.forEach(function (r) { r.addEventListener('change', syncTipo); });
        syncTipo();
    }
})();
</script>
</body>
</html>
