<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Historial de Ventas y Separaciones</title>
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
</head>
<body>
<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Reservas de Venta</h1>
            <p class="subtitulo">Seguimiento de separaciones, entregas y liquidaciones</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/index.jsp">Inicio</a>
            <a class="btn" href="${ctx}/reservas-venta/nuevo" style="background-color: #27ae60; border-color: #27ae60;">+ Registrar Separación</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <div class="tabla-contenedor">
        <table class="tabla">
            <thead>
                <tr>
                    <th>N° Reserva</th>
                    <th>Cliente Comprador</th>
                    <th><c:out value="${not empty etiquetaColumnaIdentificador ? etiquetaColumnaIdentificador : 'Vehículo / Identificador'}" /></th>
                    <th>Modalidad</th>
                    <th>Precio Pactado</th>
                    <th>Abonado (Caja)</th>
                    <th>F. Entrega</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="r" items="${reservas}">
                    <tr>
                        <td class="celda-id"><c:out value="${r.codigoFormateado}" /></td>
                        <td><span class="celda-principal"><c:out value="${r.nombreCliente}" /></span></td>
                        <td><strong><c:out value="${r.identificadorVehiculo}" /></strong></td>
                        <td><c:out value="${r.nombreModalidad}" /></td>
                        <td style="color: var(--marino); font-weight: 600;">S/ ${r.precioAcordado}</td>
                        <td style="color: #27ae60; font-weight: 600;">S/ ${r.montoSeparacion}</td>
                        <td><c:out value="${r.entregaPactadaTexto}" />
                            <span class="celda-secundaria"><c:out value="${r.nombreSucursalEntrega}" /></span>
                        </td>
                        <td>
                            <span class="badge ${r.nombreEstado == 'Confirmada' ? 'badge-activo' : (r.nombreEstado == 'Finalizada' ? 'tipo-juridico' : 'badge-inactivo')}">
                                <c:out value="${r.nombreEstado}" />
                            </span>
                        </td>
                        <td>
                            <div class="acciones">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/reservas-venta/${r.token}">Detalle</a>
                                <c:if test="${r.nombreEstado != 'Cancelada'}">
                                    <a class="btn btn-sm" href="${ctx}/reservas-venta/${r.token}/proforma.pdf" target="_blank" rel="noopener">Proforma</a>
                                </c:if>
                                <c:if test="${r.nombreEstado == 'Confirmada'}">
                                    <form method="post" action="${ctx}/reservas-venta" onsubmit="return confirm('¿Confirmar pago del saldo y entregar el vehículo?');" style="margin:0;">
                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                        <input type="hidden" name="accion" value="liquidar">
                                        <input type="hidden" name="token" value="${r.token}">
                                        <button type="submit" class="btn btn-sm" style="background-color: #27ae60; border-color: #27ae60;">Liquidar</button>
                                    </form>
                                    <form method="post" action="${ctx}/reservas-venta" onsubmit="return confirm('¿Cancelar la reserva? El monto de separación NO será reembolsado y el auto se liberará.');" style="margin:0;">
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
                <c:if test="${empty reservas and empty error}">
                    <tr><td colspan="9" class="vacio">No hay separaciones de venta registradas.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>
