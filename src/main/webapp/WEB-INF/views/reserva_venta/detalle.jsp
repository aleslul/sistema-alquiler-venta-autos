<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Detalle de Venta <c:out value="${reserva.codigoFormateado}" /></title>
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
</head>
<body>
<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Detalle de Venta <c:out value="${reserva.codigoFormateado}" /></h1>
            <p class="subtitulo">Información de separación, condiciones económicas y movimientos de caja</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/reservas-venta">&larr; Volver al listado</a>
            <c:if test="${reserva.nombreEstado != 'Cancelada'}">
                <a class="btn" href="${ctx}/reservas-venta/${reserva.token}/proforma.pdf" target="_blank" rel="noopener">Proforma PDF</a>
            </c:if>
        </div>
    </div>

    <c:if test="${not empty mensaje}"><div class="alerta alerta-exito"><c:out value="${mensaje}" /></div></c:if>
    <c:if test="${not empty error}"><div class="alerta alerta-error"><c:out value="${error}" /></div></c:if>

    <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--marino);">
        <h3>Información General</h3>
        <div class="grid-2" style="margin-bottom: 14px;">
            <div>
                <span class="celda-secundaria">Cliente Comprador</span>
                <span class="celda-principal"><c:out value="${reserva.nombreCliente}" /></span>
                <span class="celda-secundaria"><c:out value="${reserva.documentoCliente}" /></span>
            </div>
            <div>
                <span class="celda-secundaria">Estado Actual</span>
                <span class="badge ${reserva.nombreEstado == 'Confirmada' ? 'badge-activo' : (reserva.nombreEstado == 'Finalizada' ? 'tipo-juridico' : 'badge-inactivo')}">
                    <c:out value="${reserva.nombreEstado}" />
                </span>
            </div>
            <div>
                <span class="celda-secundaria">Vehículo (<c:out value="${not empty etiquetaIdentificador ? etiquetaIdentificador : 'Placa / Identificador'}" />)</span>
                <span class="celda-principal"><c:out value="${reserva.descripcionVehiculo}" /></span>
                <span class="celda-secundaria"><c:out value="${reserva.identificadorVehiculo}" /></span>
            </div>
            <div>
                <span class="celda-secundaria">Sucursal de Entrega y Modalidad</span>
                <span><c:out value="${reserva.nombreSucursalEntrega}" /></span>
                <span class="celda-secundaria"><c:out value="${reserva.nombreModalidad}" /></span>
            </div>
            <div>
                <span class="celda-secundaria">Fecha de Registro</span>
                <span><c:out value="${reserva.creacionTexto}" /></span>
            </div>
            <div>
                <span class="celda-secundaria">Entrega Pactada / Real</span>
                <span>Pactada: <c:out value="${reserva.entregaPactadaTexto}" /></span>
                <span class="celda-secundaria">Real: <c:out value="${reserva.entregaRealTexto}" /></span>
            </div>
        </div>
    </div>

    <div class="seccion-tipo" style="display:block; border-left: 4px solid #27ae60; background: #ebf7f0;">
        <h3 style="color: #1e8449;">Resumen Económico</h3>
        <div class="grid-2">
            <div>
                <span class="celda-secundaria">Precio Acordado</span>
                <strong style="font-size: 18px; color: var(--marino);">S/ ${reserva.precioAcordado}</strong>
            </div>
            <div>
                <span class="celda-secundaria">Monto de Separación (No reembolsable)</span>
                <strong style="font-size: 18px; color: #1e8449;">S/ ${reserva.montoSeparacion}</strong>
            </div>
            <div>
                <span class="celda-secundaria">Saldo Pendiente</span>
                <strong style="font-size: 18px; color: var(--azul);">S/ ${reserva.saldoPendiente}</strong>
            </div>
        </div>

        <c:if test="${reserva.nombreEstado == 'Confirmada'}">
            <div class="acciones" style="margin-top: 18px;">
                <form method="post" action="${ctx}/reservas-venta" onsubmit="return confirm('¿Confirmar pago del saldo y entregar el vehículo?');" style="margin:0;">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <input type="hidden" name="accion" value="liquidar">
                    <input type="hidden" name="token" value="${reserva.token}">
                    <button type="submit" class="btn" style="background-color: #27ae60; border-color: #27ae60;">Liquidar y Entregar</button>
                </form>
                <form method="post" action="${ctx}/reservas-venta" onsubmit="return confirm('¿Cancelar la reserva? El monto de separación NO será reembolsado y el auto se liberará.');" style="margin:0;">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <input type="hidden" name="accion" value="cancelar">
                    <input type="hidden" name="token" value="${reserva.token}">
                    <button type="submit" class="btn btn-peligro">Cancelar Separación</button>
                </form>
            </div>
        </c:if>
    </div>

    <div class="seccion-tipo" style="display:block;">
        <h3>Movimientos Financieros</h3>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>Concepto</th>
                        <th>Monto</th>
                        <th>Fecha</th>
                        <th>Estado</th>
                        <th>Responsable</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="t" items="${transacciones}">
                    <tr>
                        <td><c:out value="${t[0]}" /></td>
                        <td style="font-weight:600; color: var(--marino);">S/ ${t[1]}</td>
                        <td><c:out value="${t[2]}" /></td>
                        <td><span class="badge ${t[3] == 'Cancelado' || t[3] == 'Pagado' ? 'badge-activo' : 'badge-inactivo'}"><c:out value="${t[3]}" /></span></td>
                        <td><c:out value="${t[4]}" /></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty transacciones}">
                    <tr><td colspan="5" class="vacio">No hay movimientos registrados para esta venta.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>
