<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Detalle de Reserva <c:out value="${reserva.codigoFormateado}"/></title>
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
</head>
<body>
<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Detalle de Reserva <c:out value="${reserva.codigoFormateado}"/></h1>
            <p class="subtitulo">Información completa de alquiler y pagos</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/reservas-alquiler">&larr; Volver al listado</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}"><div class="alerta alerta-exito"><c:out value="${mensaje}"/></div></c:if>

    <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--marino);">
        <h3>Información General</h3>
        <div class="grid-2" style="margin-bottom: 15px;">
            <div><span class="celda-secundaria">Cliente Titular</span><span class="celda-principal"><c:out value="${reserva.nombreCliente}"/></span></div>
            <div><span class="celda-secundaria">Estado Actual</span><span class="badge ${reserva.nombreEstado == 'Confirmada' ? 'badge-activo' : 'badge-inactivo'}"><c:out value="${reserva.nombreEstado}"/></span></div>
            <div><span class="celda-secundaria">Fecha Creación</span><span>${reserva.creacionTexto}</span></div>
            <div><span class="celda-secundaria">Total Alquiler</span><strong style="color:var(--marino);">S/ ${reserva.montoTotal}</strong> (Garantía: S/ ${reserva.depositoGarantia})</div>
        </div>
        <div class="grid-2">
            <div><span class="celda-secundaria">Recogida</span><span>${reserva.recogidaTexto} <br> <c:out value="${reserva.nombreSucursalRecogida}"/></span></div>
            <div><span class="celda-secundaria">Devolución Prevista</span><span>${reserva.devPrevistaTexto} <br> <c:out value="${reserva.nombreSucursalDevolucion}"/></span></div>
        </div>
    </div>

    <div class="seccion-tipo" style="display:block;">
        <h3>Vehículos y Conductores</h3>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead><tr><th><c:out value="${not empty etiquetaIdentificador ? etiquetaIdentificador : 'Placa / Identificador'}"/></th><th>Vehículo</th><th>Conductor Asignado</th><th>Licencia</th><th>Vence</th><th>Tarifa/día</th><th>Subtotal</th></tr></thead>
                <tbody>
                <c:forEach var="v" items="${vehiculos}">
                    <tr>
                        <td><strong><c:out value="${v[0]}"/></strong></td><td><c:out value="${v[1]}"/></td><td><c:out value="${v[2]}"/></td>
                        <td><c:out value="${v[3]}"/></td><td><c:out value="${v[4]}"/></td>
                        <td>S/ ${v[5]}</td><td style="font-weight:600; color:var(--marino);">S/ ${v[6]}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <div class="grid-2">
        <div class="seccion-tipo" style="display:block;">
            <h3>Accesorios Extras</h3>
            <c:choose>
                <c:when test="${empty accesorios}"><p class="celda-secundaria">Sin accesorios añadidos.</p></c:when>
                <c:otherwise>
                    <div class="tabla-contenedor">
                        <table class="tabla">
                            <thead><tr><th>Accesorio</th><th>Cant.</th><th>Unit.</th><th>Subtotal</th></tr></thead>
                            <tbody>
                            <c:forEach var="a" items="${accesorios}">
                                <tr><td><c:out value="${a[0]}"/></td><td>${a[1]}</td><td>S/ ${a[2]}</td><td>S/ ${a[3]}</td></tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="seccion-tipo" style="display:block;">
            <h3>Cobertura de Seguro</h3>
            <c:choose>
                <c:when test="${empty seguro}"><p class="celda-secundaria">Sin seguro contratado.</p></c:when>
                <c:otherwise>
                    <div class="tabla-contenedor">
                        <table class="tabla">
                            <thead><tr><th>Seguro</th><th>Costo/día</th><th>Costo Total</th></tr></thead>
                            <tbody>
                            <c:forEach var="s" items="${seguro}">
                                <tr><td><c:out value="${s[0]}"/></td><td>S/ ${s[1]}</td><td>S/ ${s[2]}</td></tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="seccion-tipo" style="display:block; border-left: 4px solid #27ae60; background: #ebf7f0;">
        <h3 style="color: #1e8449;">Movimientos Financieros</h3>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead style="background-color: #27ae60;">
                    <tr><th>Concepto</th><th>Monto</th><th>Fecha</th><th>Estado</th><th>Cajero / Responsable</th></tr>
                </thead>
                <tbody>
                <c:forEach var="t" items="${transacciones}">
                    <tr>
                        <td><c:out value="${t[0]}"/></td><td style="font-weight:600; color: #1e8449;">S/ ${t[1]}</td><td>${t[2]}</td>
                        <td><span class="badge ${t[3] == 'Cancelado' ? 'badge-activo' : 'badge-inactivo'}"><c:out value="${t[3]}"/></span></td>
                        <td><c:out value="${t[4]}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>