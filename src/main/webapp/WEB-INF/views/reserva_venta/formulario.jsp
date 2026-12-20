<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Nueva Reserva de Venta</title>
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
</head>
<body>
<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>Separación de Vehículo (Venta)</h1>
            <p class="subtitulo">Bloqueo comercial de inventario mediante pago inicial no reembolsable.</p>
        </div>
    </div>

    <c:if test="${not empty errores}">
        <div class="alerta alerta-error">
            <strong>Revise los siguientes datos:</strong>
            <ul class="lista-errores">
                <c:forEach var="e" items="${errores}">
                    <li><c:out value="${e}" /></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <form class="formulario" method="post" action="${ctx}/reservas-venta">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="guardar">

        <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--marino);">
            <h3>Datos del Cliente y Vehículo</h3>
            <div class="campo">
                <label for="clienteToken">Cliente (Natural o Jurídico)</label>
                <select id="clienteToken" name="clienteToken" required>
                    <option value="">-- Seleccione el Cliente Comprador --</option>
                    <c:forEach var="c" items="${clientes}">
                        <option value="${c[0]}" ${c[2] == reserva.clienteId ? 'selected' : ''}><c:out value="${c[1]}" /></option>
                    </c:forEach>
                </select>
            </div>

            <div class="campo">
                <label for="vehiculoToken">Vehículo Disponible (Catálogo de Venta)</label>
                <select id="vehiculoToken" name="vehiculoToken" required>
                    <option value="">-- Seleccione un Vehículo para Separar --</option>
                    <c:forEach var="v" items="${vehiculos}">
                        <option value="${v[0]}" ${v[2] == reserva.vehiculoId ? 'selected' : ''}><c:out value="${v[1]}" /></option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="sucursalEntregaId">Sucursal de Entrega</label>
                <select id="sucursalEntregaId" name="sucursalEntregaId" required>
                    <option value="">-- Seleccione Punto de Entrega --</option>
                    <c:forEach var="s" items="${sucursales}">
                        <option value="${s[0]}" ${s[0] == reserva.sucursalEntregaId ? 'selected' : ''}><c:out value="${s[1]}" /></option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="fechaEntregaPactada">Fecha Pactada de Entrega</label>
                <input type="date" id="fechaEntregaPactada" name="fechaEntregaPactada" required value="${reserva.fechaEntregaPactada}">
            </div>
        </div>

        <div class="seccion-tipo" style="display:block; border-left: 4px solid #27ae60; background: #ebf7f0;">
            <h3 style="color: #1e8449;">Datos Financieros (Caja)</h3>
            <div class="campo">
                <label for="modalidadCompraId">Modalidad de Compra</label>
                <select id="modalidadCompraId" name="modalidadCompraId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="m" items="${modalidades}">
                        <option value="${m[0]}" ${m[0] == reserva.modalidadCompraId ? 'selected' : ''}><c:out value="${m[1]}" /></option>
                    </c:forEach>
                </select>
            </div>
            <div class="grid-2">
                <div class="campo">
                    <label for="precioAcordado">Precio Final Acordado (S/)</label>
                    <input type="number" step="0.01" min="1" id="precioAcordado" name="precioAcordado" required value="${reserva.precioAcordado}">
                </div>
                <div class="campo">
                    <label for="montoSeparacion">Monto de Separación (S/)</label>
                    <input type="number" step="0.01" min="1" id="montoSeparacion" name="montoSeparacion" required value="${reserva.montoSeparacion}" 
                           title="Este monto es estrictamente NO reembolsable.">
                </div>
            </div>
            <p style="font-size: 12px; color: #7a5a1c; margin-top: 0;"><strong>Atención:</strong> Al registrarse, el vehículo pasará al estado "Reservado" en la flota y se generará una transacción de ingreso a caja a su nombre.</p>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/reservas-venta">Cancelar</a>
            <button type="submit" class="btn" style="background-color: #27ae60; border-color: #27ae60;">Confirmar Separación y Cobrar</button>
        </div>
    </form>
</div>
<script>
    // Validar que fechas pasadas no sean seleccionables
    var hoy = new Date().toISOString().split('T')[0];
    document.getElementById('fechaEntregaPactada').setAttribute('min', hoy);
</script>
</body>
</html>