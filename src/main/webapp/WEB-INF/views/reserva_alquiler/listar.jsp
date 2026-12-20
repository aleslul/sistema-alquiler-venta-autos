<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Reservas de Alquiler</title>
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
</head>
<body>
<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Reservas de Alquiler</h1>
            <p class="subtitulo">Seguimiento de alquileres, vehículos y garantías</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/index.jsp">Inicio</a>
            <a class="btn" href="${ctx}/reservas-alquiler/nuevo">+ Nueva Reserva</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}"><div class="alerta alerta-exito"><c:out value="${mensaje}"/></div></c:if>
    <c:if test="${not empty error}"><div class="alerta alerta-error"><c:out value="${error}"/></div></c:if>

    <div class="tabla-contenedor">
        <table class="tabla">
            <thead>
                <tr>
                    <th>N°</th>
                    <th>Cliente</th>
                    <th>Recogida</th>
                    <th>Devolución</th>
                    <th>Sucursales</th>
                    <th><c:out value="${not empty etiquetaColumnaIdentificador ? etiquetaColumnaIdentificador : 'Vehículo / Identificador'}" /></th>
                    <th>Total</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="r" items="${reservas}">
                    <tr>
                        <td class="celda-id"><c:out value="${r.codigoFormateado}"/></td>
                        <td><span class="celda-principal"><c:out value="${r.nombreCliente}"/></span></td>
                        <td>${r.recogidaTexto}</td>
                        <td>${r.devPrevistaTexto}</td>
                        <td><c:out value="${r.nombreSucursalRecogida}"/> <br> <span class="celda-secundaria"><c:out value="${r.nombreSucursalDevolucion}"/></span></td>
                        <td>${r.cantidadVehiculos} <span class="celda-secundaria"><c:out value="${r.identificadoresVehiculos}"/></span></td>
                        <td style="color: var(--marino); font-weight: 600;">S/ ${r.montoTotal} <br><span class="celda-secundaria" style="color:#27ae60;">Garantía: S/ ${r.depositoGarantia}</span></td>
                        <td><span class="badge ${r.nombreEstado == 'Confirmada' ? 'badge-activo' : (r.nombreEstado == 'Finalizada' ? 'tipo-juridico' : 'badge-inactivo')}"><c:out value="${r.nombreEstado}"/></span></td>
                        <td>
                            <div class="acciones" style="display: flex; gap: 8px;">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/reservas-alquiler/${r.token}">Detalle</a>
                                
                                <c:if test="${r.nombreEstado == 'Confirmada'}">
                                    <form method="post" action="${ctx}/reservas-alquiler" onsubmit="return confirm('¿Cancelar esta reserva de alquiler? Los vehículos volverán al estado Disponible.');" style="margin:0;">
                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                        <input type="hidden" name="accion" value="cancelar">
                                        <input type="hidden" name="token" value="${r.token}">
                                        <button type="submit" class="btn btn-sm btn-peligro">Cancelar</button>
                                    </form>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty reservas}">
                    <tr><td colspan="9" class="vacio">No hay reservas de alquiler registradas.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>