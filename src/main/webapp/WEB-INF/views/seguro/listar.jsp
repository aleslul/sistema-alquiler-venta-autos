<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Seguros de Alquiler</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="seguros" />
    <jsp:param name="titulo" value="Seguros" />
</jsp:include>

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Seguros de Alquiler</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/accesorios">Accesorios</a>
            <a class="btn" href="${ctx}/seguros?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nuevo Seguro</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <div class="tabla-contenedor" style="margin-bottom: 28px;">
        <table class="tabla">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Plan de Seguro</th>
                    <th>Costo Diario</th>
                    <th>Resp. por Daños</th>
                    <th>Límite Km</th>
                    <th>Costo Km Extra</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="s" items="${seguros}">
                    <tr>
                        <td class="celda-id">${s.seguroId}</td>
                        <td><span class="celda-principal"><c:out value="${s.nombre}" /></span></td>
                        <td>${s.costoDiario}</td>
                        <td>${s.responsabilidadDanios}</td>
                        <td>${s.limiteKilometraje}</td>
                        <td>${s.costoKmExtra}</td>
                        <td>
                            <div class="acciones">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/seguros?accion=editar&id=${s.seguroId}">Editar</a>
                                <form method="post" action="${ctx}/seguros" onsubmit="return confirm('¿Eliminar el plan ${s.nombre}?');">
                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                    <input type="hidden" name="accion" value="eliminar">
                                    <input type="hidden" name="id" value="${s.seguroId}">
                                    <button type="submit" class="btn btn-sm btn-peligro">Eliminar</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty seguros}">
                    <tr><td colspan="7" class="vacio">No hay planes de seguro registrados.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <!-- Consulta de seguros asignados a una reserva (Reserva_Seguro) -->
    <div class="seccion-tipo">
        <h3>Consultar Seguros Aplicados en una Reserva</h3>
        <form method="get" action="${ctx}/seguros" class="formulario" style="display:flex; gap:12px; align-items:flex-end; flex-wrap:wrap;">
            <div class="campo" style="margin-bottom:0; min-width:200px;">
                <label for="reservaId">ID de Reserva</label>
                <input type="number" id="reservaId" name="reservaId" min="1" value="${reservaIdFiltro}" placeholder="Ej. 1" required>
            </div>
            <button type="submit" class="btn">Consultar</button>
            <c:if test="${not empty reservaIdFiltro}">
                <a class="btn btn-secundario" href="${ctx}/seguros">Limpiar</a>
            </c:if>
        </form>

        <c:if test="${not empty reservaIdFiltro}">
            <div class="tabla-contenedor" style="margin-top:16px; background:#fff;">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th>Reserva ID</th>
                            <th>Seguro</th>
                            <th>Costo Aplicado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="rs" items="${asignacionesReserva}">
                            <tr>
                                <td>${rs.reservaId}</td>
                                <td><c:out value="${rs.nombreSeguro}" /></td>
                                <td>${rs.costoAplicado}</td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty asignacionesReserva}">
                            <tr><td colspan="3" class="vacio">La reserva #${reservaIdFiltro} no tiene seguros registrados.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </c:if>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>