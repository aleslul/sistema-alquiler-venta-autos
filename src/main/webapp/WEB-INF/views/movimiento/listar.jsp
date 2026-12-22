<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Kardex de Movimientos de Flota</title>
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
    <jsp:param name="titulo" value="Movimientos de Flota" />
</jsp:include>

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Kardex de Movimientos de Flota</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/sucursales">Sucursales</a>
            <a class="btn" href="${ctx}/movimientos-flota?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nuevo Movimiento</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <form method="get" action="${ctx}/movimientos-flota" class="filtros" style="flex-direction: row; flex-wrap: wrap; align-items: center;">
        <label for="filtroSucursal" class="filtros-etiqueta">Sucursal:</label>
        <select id="filtroSucursal" name="sucursalId" style="padding: 8px 12px; border-radius: 8px; border: 1px solid var(--borde);">
            <option value="0">-- Todas --</option>
            <c:forEach var="s" items="${sucursales}">
                <option value="${s.sucursalId}" ${s.sucursalId == sucursalFiltro ? 'selected' : ''}>
                    <c:out value="${s.nombre}" />
                </option>
            </c:forEach>
        </select>

        <label for="filtroVehiculo" class="filtros-etiqueta">Vehículo:</label>
        <select id="filtroVehiculo" name="vehiculoId" style="padding: 8px 12px; border-radius: 8px; border: 1px solid var(--borde);">
            <option value="0">-- Todos --</option>
            <c:forEach var="v" items="${vehiculosCombo}">
                <option value="${v.id()}" ${v.id() == vehiculoFiltro ? 'selected' : ''}>
                    <c:out value="${v.etiqueta()}" />
                </option>
            </c:forEach>
        </select>

        <button type="submit" class="btn btn-sm">Filtrar</button>
        <a class="btn btn-sm btn-secundario" href="${ctx}/movimientos-flota">Limpiar</a>
    </form>

    <div class="tabla-contenedor">
        <table class="tabla">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Fecha / Hora</th>
                    <th>Vehículo</th>
                    <th>Tipo Movimiento</th>
                    <th>Sucursal</th>
                    <th>Reserva</th>
                    <th>Motivo</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="m" items="${movimientos}">
                    <tr>
                        <td class="celda-id">${m.movimientoId}</td>
                        <td><c:out value="${m.fechaHoraMovimiento}" /></td>
                        <td><span class="celda-principal"><c:out value="${m.placaVehiculo}" /></span></td>
                        <td><span class="badge badge-activo"><c:out value="${m.nombreTipoMovimiento}" /></span></td>
                        <td><c:out value="${m.nombreSucursal}" /></td>
                        <td>${m.reservaId != null ? '#'.concat(m.reservaId) : '-'}</td>
                        <td><c:out value="${m.motivo}" /></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty movimientos}">
                    <tr><td colspan="7" class="vacio">No hay movimientos de flota registrados con los filtros actuales.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>