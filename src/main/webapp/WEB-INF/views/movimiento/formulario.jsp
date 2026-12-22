<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Registrar Movimiento de Flota</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="movimientos" />
    <jsp:param name="titulo" value="Registrar Movimiento" />
</jsp:include>

<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>Registrar Movimiento de Flota</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/movimientos-flota">Volver al Kardex</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>
    <c:if test="${not empty errores}">
        <div class="alerta alerta-error">
            <strong>Revise los siguientes datos:</strong>
            <ul class="lista-errores">
                <c:forEach var="err" items="${errores}">
                    <li><c:out value="${err}" /></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <form class="formulario" method="post" action="${ctx}/movimientos-flota">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="registrar">

        <div class="grid-2">
            <div class="campo">
                <label for="vehiculoId">Vehículo</label>
                <select id="vehiculoId" name="vehiculoId" required>
                    <option value="">-- Seleccione vehículo --</option>
                    <c:forEach var="v" items="${vehiculosCombo}">
                        <option value="${v.id()}" ${v.id() == movimiento.vehiculoId ? 'selected' : ''}>
                            <c:out value="${v.etiqueta()}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="campo">
                <label for="tipoMovimientoId">Tipo de Movimiento</label>
                <select id="tipoMovimientoId" name="tipoMovimientoId" required>
                    <option value="">-- Seleccione tipo --</option>
                    <c:forEach var="tm" items="${tiposMovimiento}">
                        <option value="${tm.tipoMovimientoId}" ${tm.tipoMovimientoId == movimiento.tipoMovimientoId ? 'selected' : ''}>
                            <c:out value="${tm.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="sucursalId">Sucursal del Movimiento</label>
                <select id="sucursalId" name="sucursalId" required>
                    <option value="">-- Seleccione sucursal --</option>
                    <c:forEach var="s" items="${sucursales}">
                        <option value="${s.sucursalId}" ${s.sucursalId == movimiento.sucursalId ? 'selected' : ''}>
                            <c:out value="${s.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="campo">
                <label for="trabajadorId">Trabajador Responsable</label>
                <select id="trabajadorId" name="trabajadorId" required>
                    <option value="">-- Seleccione trabajador --</option>
                    <c:forEach var="tr" items="${trabajadoresCombo}">
                        <option value="${tr.id()}" ${tr.id() == movimiento.trabajadorId ? 'selected' : ''}>
                            <c:out value="${tr.etiqueta()}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="reservaId">ID de Reserva Asociada (opcional)</label>
                <input type="number" id="reservaId" name="reservaId" min="1"
                       placeholder="Dejar vacío si no aplica"
                       value="${movimiento.reservaId != null ? movimiento.reservaId : ''}">
            </div>

            <div class="campo">
                <label for="motivo">Motivo</label>
                <input type="text" id="motivo" name="motivo" maxlength="100" required
                       placeholder="Ej. Traslado por demanda en sede aeropuerto"
                       value="${fn:escapeXml(movimiento.motivo)}">
            </div>
        </div>

        <div class="campo">
            <label style="display:flex; align-items:center; gap:8px; cursor:pointer;">
                <input type="checkbox" name="actualizarSucursal" value="true" ${actualizarSucursal ? 'checked' : ''} style="width:auto;">
                Actualizar Sucursal_Actual_ID del vehículo con esta sucursal
            </label>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/movimientos-flota">Cancelar</a>
            <button type="submit" class="btn">Registrar Movimiento</button>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>