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
    <title>Consultar Mi Reserva | Becerra Autos</title>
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
    <jsp:param name="activo" value="mi-reserva" />
</jsp:include>

<main class="checkin-shell">
    <div class="checkout-header">
        <div>
            <h1>Consultar mi reserva</h1>
            <p>Ingresa el código de tu operación y tu número de documento para revisar el estado y descargar tu PDF.</p>
        </div>
        <a class="btn btn-secundario btn-sm" href="${ctx}/checkout/alquiler">Nuevo alquiler</a>
    </div>

    <section class="checkout-card">
        <c:if test="${not empty error}">
            <div class="alerta alerta-error"><c:out value="${error}" /></div>
        </c:if>

        <form class="formulario" method="post" action="${ctx}/mi-reserva" autocomplete="off">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <div class="grid-2">
                <div class="campo">
                    <label for="codigo">Código de reserva</label>
                    <input type="text" id="codigo" name="codigo" maxlength="20" required
                           placeholder="Ej. RA-2026-000012 o RV-2026-000005"
                           value="${fn:escapeXml(codigoBuscado)}">
                </div>
                <div class="campo">
                    <label for="documento">Número de documento (DNI / RUC / CE)</label>
                    <input type="text" id="documento" name="documento" maxlength="15" required
                           placeholder="Ej. 74581234"
                           value="${fn:escapeXml(documentoBuscado)}">
                </div>
            </div>
            <div style="margin-top: 14px;">
                <button type="submit" class="btn" data-texto-carga="Buscando...">Buscar mi reserva</button>
            </div>
        </form>
    </section>

    <c:if test="${not empty reserva}">
        <section class="checkout-card">
            <div style="display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap; margin-bottom: 14px;">
                <div>
                    <span class="opcion-badge primaria"><c:out value="${reserva.tipoReserva}" /></span>
                    <h2 style="margin: 6px 0 0;"><c:out value="${reserva.codigo}" /></h2>
                </div>
                <span class="badge badge-${fn:toLowerCase(fn:replace(reserva.estado, ' ', '-'))}">
                    <c:out value="${reserva.estado}" />
                </span>
            </div>

            <div class="desglose-lista">
                <div class="desglose-fila">
                    <span>Titular</span>
                    <strong><c:out value="${reserva.clienteNombre}" /> (<c:out value="${reserva.documentoCliente}" />)</strong>
                </div>
                <div class="desglose-fila">
                    <span>Vehículo(s)</span>
                    <span><c:out value="${reserva.resumenVehiculo}" /></span>
                </div>
                <div class="desglose-fila">
                    <span>Sucursal</span>
                    <span><c:out value="${reserva.sucursalPrincipal}" /></span>
                </div>
                <div class="desglose-fila">
                    <span>Fechas</span>
                    <span><c:out value="${reserva.detalleFechas}" /></span>
                </div>
                <c:choose>
                    <c:when test="${reserva.esAlquiler}">
                        <div class="desglose-fila">
                            <span>Importe alquiler</span>
                            <strong>S/ <fmt:formatNumber value="${reserva.montoPrincipal}" minFractionDigits="2" /></strong>
                        </div>
                        <div class="desglose-fila">
                            <span>Depósito de garantía</span>
                            <span>S/ <fmt:formatNumber value="${reserva.montoSecundario}" minFractionDigits="2" /></span>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="desglose-fila">
                            <span>Precio oficial</span>
                            <span>S/ <fmt:formatNumber value="${reserva.montoPrincipal}" minFractionDigits="2" /></span>
                        </div>
                        <div class="desglose-fila">
                            <span>Separación abonada</span>
                            <strong>S/ <fmt:formatNumber value="${reserva.montoSecundario}" minFractionDigits="2" /></strong>
                        </div>
                        <div class="desglose-fila total">
                            <span>Saldo en concesionario</span>
                            <span>S/ <fmt:formatNumber value="${reserva.montoPrincipal - reserva.montoSecundario}" minFractionDigits="2" /></span>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <c:if test="${reserva.permitePdf}">
                <div style="margin-top: 20px; display: flex; gap: 10px; flex-wrap: wrap;">
                    <a class="btn" href="${urlPdf}" target="_blank" rel="noopener">
                        ${reserva.esAlquiler ? 'Descargar Comprobante PDF' : 'Descargar Proforma PDF'}
                    </a>
                </div>
            </c:if>
        </section>
    </c:if>
</main>

<script src="${ctx}/assets/js/ui-componentes.js"></script>
</body>
</html>
