<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Registrar Movimiento de Caja | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/buscador-select.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="caja" />
    <jsp:param name="titulo" value="Registrar Movimiento" />
</jsp:include>

<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />

<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>Registrar Movimiento de Caja</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/transacciones">Volver a Caja</a>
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

    <form class="formulario" method="post" action="${ctx}/transacciones">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="registrar">

        <div class="seccion-tipo" style="display:block;">
            <h3>Datos del Movimiento</h3>

            <jsp:include page="/WEB-INF/views/componentes/buscador-select.jsp">
                <jsp:param name="id" value="buscadorReservaCaja" />
                <jsp:param name="name" value="reservaToken" />
                <jsp:param name="label" value="Reserva Asociada (Alquiler o Venta)" />
                <jsp:param name="endpoint" value="${ctx}/api/reservas" />
                <jsp:param name="placeholder" value="Buscar por código (RA-/RV-), cliente o DNI/RUC..." />
                <jsp:param name="required" value="true" />
                <jsp:param name="valorToken" value="${reservaInicial != null ? reservaInicial.id() : ''}" />
                <jsp:param name="valorTexto" value="${reservaInicial != null ? reservaInicial.texto() : ''}" />
                <jsp:param name="valorDetalle" value="${reservaInicial != null ? reservaInicial.detalle() : ''}" />
                <jsp:param name="ayuda" value="Escribe al menos 2 caracteres para localizar la reserva." />
            </jsp:include>

            <div class="grid-2">
                <div class="campo">
                    <label for="tipoTransaccionId">Concepto / Tipo de Transacción</label>
                    <select id="tipoTransaccionId" name="tipoTransaccionId" required>
                        <option value="">-- Seleccione --</option>
                        <c:forEach var="t" items="${tiposTransaccion}">
                            <option value="${t.id()}" ${t.id() == tipoSeleccionado ? 'selected' : ''}><c:out value="${t.nombre()}" /></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="campo">
                    <label for="estadoPagoId">Estado de Pago</label>
                    <select id="estadoPagoId" name="estadoPagoId" required>
                        <option value="">-- Seleccione --</option>
                        <c:forEach var="e" items="${estadosPago}">
                            <option value="${e.id()}" ${e.id() == estadoSeleccionado ? 'selected' : ''}><c:out value="${e.nombre()}" /></option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="grid-2">
                <div class="campo">
                    <label for="monto">Monto (S/)</label>
                    <input type="number" id="monto" name="monto" step="0.01" min="0.01" required value="${montoValor}" placeholder="0.00">
                </div>
                <div class="campo">
                    <label>Responsable de Caja</label>
                    <input type="text" readonly value="<c:out value='${usuarioActual.nombre}' />">
                </div>
            </div>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/transacciones">Cancelar</a>
            <button type="submit" class="btn btn-exito" data-texto-carga="Registrando...">Registrar en Caja</button>
        </div>
    </form>
</div>

<script src="${ctx}/assets/js/buscador-select.js"></script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
