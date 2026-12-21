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
    <title>Separar Vehículo en Venta | Becerra Autos</title>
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
    <jsp:param name="activo" value="venta-web" />
</jsp:include>

<main class="checkout-shell">
    <div class="checkout-header">
        <div>
            <h1>Separación online de vehículo</h1>
            <p>Bloquea la unidad con la cuota oficial de separación (${porcentajeSeparacion}%, mínimo S/ <fmt:formatNumber value="${minimoSeparacion}" minFractionDigits="2" />) y liquida el saldo en concesionario.</p>
        </div>
        <div style="display: flex; gap: 10px; flex-wrap: wrap;">
            <c:if test="${not empty vehiculo}">
                <a class="btn btn-secundario btn-sm" href="${ctx}/checkout/venta">Cambiar vehículo</a>
            </c:if>
            <a class="btn btn-secundario btn-sm" href="${ctx}/mis-reservas">Mis Reservas</a>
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
                <h2><span class="checkout-paso">1</span> Selecciona un vehículo disponible para venta</h2>
                <c:choose>
                    <c:when test="${empty vehiculosDisponibles}">
                        <p class="subtitulo">Actualmente no hay vehículos disponibles en venta.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="vehiculos-picker-grid">
                            <c:forEach var="v" items="${vehiculosDisponibles}">
                                <article class="vehiculo-mini-card">
                                    <div>
                                        <span class="opcion-badge"><c:out value="${v.condicion}" /></span>
                                        <h3 style="margin: 8px 0 4px; color: var(--marino); font-family: 'Fraunces', serif;">
                                            <c:out value="${v.titulo}" />
                                        </h3>
                                        <p style="margin: 0; font-size: 0.84rem; color: var(--texto-suave);">
                                            <c:out value="${v.transmision}" /> · <c:out value="${v.combustible}" /> · ${v.mesesGarantia} meses garantía<br>
                                            Sede: <c:out value="${v.sucursalActualNombre}" /> · <c:out value="${v.identificador}" />
                                        </p>
                                    </div>
                                    <div>
                                        <div class="vehiculo-mini-precio">
                                            S/ <fmt:formatNumber value="${v.precioVenta}" minFractionDigits="2" />
                                        </div>
                                        <p style="margin: 2px 0 12px; font-size: 0.8rem; color: var(--texto-suave);">
                                            Separación online del ${porcentajeSeparacion}% (mín. S/ 1,000)
                                        </p>
                                        <a class="btn btn-sm" style="width: 100%; text-align: center;"
                                           href="${ctx}/checkout/venta?vehiculo=${v.token}">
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
                <input type="hidden" name="vehiculoToken" value="${vehiculo.token}">

                <div class="checkout-grid">
                    <div>
                        <!-- Paso 1: Datos de la compra -->
                        <section class="checkout-card">
                            <h2><span class="checkout-paso">1</span> Condiciones de compra y entrega</h2>
                            <c:if test="${not empty perfilCliente}">
                                <div class="comprador-banner">
                                    <span>Comprador registrado:</span>
                                    <strong><c:out value="${perfilCliente.nombreMostrar}" /></strong>
                                    <span>· Doc. <c:out value="${perfilCliente.numeroDocumento}" /></span>
                                    <span>· <c:out value="${perfilCliente.correo}" /></span>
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
                                                ${(not empty param.sucursalEntregaId ? param.sucursalEntregaId == s[0] : vehiculo.sucursalActualId == s[0]) ? 'selected' : ''}>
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

                        <!-- Paso 2: Pago de separación online -->
                        <section class="checkout-card">
                            <h2><span class="checkout-paso">2</span> Pago de cuota de separación</h2>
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
                                    Solo abonas hoy la cuota de separación para bloquear el vehículo en inventario. El saldo restante se liquida en el concesionario al firmar la transferencia.
                                </p>
                                <div class="campo">
                                    <label for="pago_titular">Nombre del titular de la tarjeta</label>
                                    <input type="text" id="pago_titular" name="pago_titular" maxlength="80" required
                                           placeholder="Ej. Alessandro Becerra"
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

                            <div class="clausula-box">
                                <label class="clausula-check">
                                    <input type="checkbox" name="aceptaNoReembolsable" value="1" required>
                                    <span>Acepto que la cuota de separación bloquea inmediatamente este vehículo del catálogo y <strong>no es reembolsable</strong> en caso de desistimiento (Regla RN-19).</span>
                                </label>
                            </div>
                        </section>
                    </div>

                    <!-- Resumen lateral oficial -->
                    <aside class="resumen-sticky">
                        <div class="checkout-card" style="padding: 20px;">
                            <div class="vehiculo-resumen-box">
                                <span class="etiqueta"><c:out value="${vehiculo.condicion}" /> · <c:out value="${vehiculo.identificador}" /></span>
                                <h3><c:out value="${vehiculo.titulo}" /></h3>
                                <div class="vehiculo-specs-chips">
                                    <span class="vehiculo-spec-chip"><c:out value="${vehiculo.transmision}" /></span>
                                    <span class="vehiculo-spec-chip"><c:out value="${vehiculo.combustible}" /></span>
                                    <span class="vehiculo-spec-chip">${vehiculo.mesesGarantia} meses garantía</span>
                                    <span class="vehiculo-spec-chip"><fmt:formatNumber value="${vehiculo.kilometraje}" /> km</span>
                                </div>
                            </div>

                            <div class="desglose-lista">
                                <div class="desglose-fila">
                                    <span>Precio oficial del vehículo</span>
                                    <strong>S/ <fmt:formatNumber value="${vehiculo.precioVenta}" minFractionDigits="2" /></strong>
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

                            <p style="font-size: 0.78rem; color: var(--texto-suave); margin: 0 0 16px;">
                                Al confirmar se bloqueará la unidad y podrás descargar tu <strong>Proforma Comercial en PDF</strong> inmediatamente.
                            </p>

                            <button type="submit" class="btn" style="width: 100%;" data-texto-carga="Separando vehículo...">
                                Pagar separación y reservar unidad
                            </button>
                        </div>
                    </aside>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</main>

<script src="${ctx}/assets/js/ui-componentes.js"></script>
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
})();
</script>
</body>
</html>
