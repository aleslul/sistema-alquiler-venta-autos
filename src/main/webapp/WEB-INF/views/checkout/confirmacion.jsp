<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Operación Confirmada | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/checkout-moderno.css">
</head>
<body class="checkout-body">

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="mis-reservas" />
</jsp:include>

<main class="checkin-shell">
    <c:choose>
        <c:when test="${tipoOperacion == 'ALQUILER'}">
            <section class="confirmacion-hero">
                <div>
                    <h1>Alquiler confirmado</h1>
                </div>
                <div class="confirmacion-codigo">
                    <span>Código de reserva</span>
                    <strong><c:out value="${comprobanteAlquiler.codigo()}" /></strong>
                </div>
            </section>

            <c:if test="${not empty correoMensaje}">
                <div class="${correoEnviado ? 'alerta-ok-correo' : 'alerta-aviso-correo'}">
                    <c:out value="${correoMensaje}" />
                </div>
            </c:if>

            <section class="checkout-card">
                <h2>Resumen de tu reserva</h2>
                <div class="desglose-lista">
                    <div class="desglose-fila">
                        <span>Titular</span>
                        <strong><c:out value="${comprobanteAlquiler.clienteNombre()}" /> (<c:out value="${comprobanteAlquiler.clienteDocumento()}" />)</strong>
                    </div>
                    <div class="desglose-fila">
                        <span>Sucursal de recojo</span>
                        <span><c:out value="${comprobanteAlquiler.sucursalRecogida()}" /></span>
                    </div>
                    <div class="desglose-fila">
                        <span>Sucursal de devolución</span>
                        <span><c:out value="${comprobanteAlquiler.sucursalDevolucion()}" /></span>
                    </div>
                    <div class="desglose-fila">
                        <span>Importe de alquiler</span>
                        <span>S/ <fmt:formatNumber value="${comprobanteAlquiler.montoAlquiler()}" minFractionDigits="2" /></span>
                    </div>
                    <div class="desglose-fila">
                        <span>Depósito de garantía (reembolsable)</span>
                        <span>S/ <fmt:formatNumber value="${comprobanteAlquiler.depositoGarantia()}" minFractionDigits="2" /></span>
                    </div>
                    <div class="desglose-fila total">
                        <span>Total registrado</span>
                        <span>S/ <fmt:formatNumber value="${comprobanteAlquiler.totalPagado()}" minFractionDigits="2" /></span>
                    </div>
                </div>

                <div style="display: flex; gap: 12px; flex-wrap: wrap; margin-top: 22px;">
                    <a class="btn" href="${urlPdf}" target="_blank" rel="noopener">
                        <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-download"/></svg>Descargar Comprobante PDF
                    </a>
                    <c:choose>
                        <c:when test="${not empty usuarioActual}">
                            <a class="btn btn-secundario" href="${ctx}/mis-reservas">Ir a Mis Reservas</a>
                        </c:when>
                        <c:otherwise>
                            <a class="btn btn-secundario" href="${ctx}/mi-reserva">Consultar reserva</a>
                            <a class="btn btn-secundario" href="${ctx}/registro">Crear cuenta</a>
                        </c:otherwise>
                    </c:choose>
                    <a class="btn btn-secundario" href="${ctx}/catalogo">Catálogo</a>
                </div>
            </section>
        </c:when>

        <c:otherwise>
            <section class="confirmacion-hero">
                <div>
                    <h1>Vehículo separado</h1>
                </div>
                <div class="confirmacion-codigo">
                    <span>Código de separación</span>
                    <strong><c:out value="${reservaVenta.codigoFormateado}" /></strong>
                </div>
            </section>

            <c:if test="${not empty correoMensaje}">
                <div class="${correoEnviado ? 'alerta-ok-correo' : 'alerta-aviso-correo'}">
                    <c:out value="${correoMensaje}" />
                </div>
            </c:if>

            <section class="checkout-card">
                <h2>Resumen comercial</h2>
                <div class="desglose-lista">
                    <div class="desglose-fila">
                        <span>Vehículo</span>
                        <strong><c:out value="${reservaVenta.descripcionVehiculo}" /> · <c:out value="${reservaVenta.identificadorVehiculo}" /></strong>
                    </div>
                    <div class="desglose-fila">
                        <span>Sucursal de entrega</span>
                        <span><c:out value="${reservaVenta.nombreSucursalEntrega}" /></span>
                    </div>
                    <div class="desglose-fila">
                        <span>Modalidad</span>
                        <span><c:out value="${reservaVenta.nombreModalidad}" /></span>
                    </div>
                    <div class="desglose-fila">
                        <span>Fecha estimada en concesionario</span>
                        <span><c:out value="${reservaVenta.fechaEntregaPactada}" /></span>
                    </div>
                    <div class="desglose-fila">
                        <span>Precio oficial</span>
                        <span>S/ <fmt:formatNumber value="${reservaVenta.precioAcordado}" minFractionDigits="2" /></span>
                    </div>
                    <div class="desglose-fila destacado">
                        <span>Cuota de separación pagada (no reembolsable)</span>
                        <span>S/ <fmt:formatNumber value="${reservaVenta.montoSeparacion}" minFractionDigits="2" /></span>
                    </div>
                    <div class="desglose-fila total">
                        <span>Saldo pendiente a cancelar en sucursal</span>
                        <span>S/ <fmt:formatNumber value="${reservaVenta.precioAcordado - reservaVenta.montoSeparacion}" minFractionDigits="2" /></span>
                    </div>
                </div>

                <div style="display: flex; gap: 12px; flex-wrap: wrap; margin-top: 22px;">
                    <a class="btn" href="${urlPdf}" target="_blank" rel="noopener">
                        <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-download"/></svg>Descargar Proforma PDF
                    </a>
                    <c:choose>
                        <c:when test="${not empty usuarioActual and usuarioActual.rol == 'CLIENTE'}">
                            <a class="btn btn-secundario" href="${ctx}/mis-reservas">Mis reservas</a>
                        </c:when>
                        <c:otherwise>
                            <a class="btn btn-secundario" href="${ctx}/mi-reserva">Consultar reserva</a>
                            <a class="btn btn-secundario" href="${ctx}/registro">Crear cuenta</a>
                        </c:otherwise>
                    </c:choose>
                    <a class="btn btn-secundario" href="${ctx}/catalogo/venta">Catálogo de venta</a>
                </div>
            </section>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
