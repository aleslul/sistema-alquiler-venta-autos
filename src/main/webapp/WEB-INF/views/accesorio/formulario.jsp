<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esEdicion" value="${accesorio.accesorioId > 0}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${esEdicion ? 'Editar' : 'Nuevo'} Accesorio</title>
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
</head>
<body>
<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>${esEdicion ? 'Editar Accesorio' : 'Nuevo Accesorio'}</h1>
            <p class="subtitulo">Catálogo de extras opcionales para reservas de alquiler</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/accesorios">Volver</a>
        </div>
    </div>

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

    <form class="formulario" method="post" action="${ctx}/accesorios">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="accesorioId" value="${esEdicion ? accesorio.accesorioId : ''}">

        <div class="campo">
            <label for="nombre">Nombre del Accesorio</label>
            <input type="text" id="nombre" name="nombre" maxlength="100" required
                   placeholder="Ej. GPS, Silla de bebé, Conductor adicional"
                   value="${fn:escapeXml(accesorio.nombre)}">
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="tipoCobroId">Tipo de Cobro</label>
                <select id="tipoCobroId" name="tipoCobroId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="tc" items="${tiposCobro}">
                        <option value="${tc.tipoCobroId}" ${tc.tipoCobroId == accesorio.tipoCobroId ? 'selected' : ''}>
                            <c:out value="${tc.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="campo">
                <label for="costo">Costo</label>
                <input type="number" id="costo" name="costo" step="0.01" min="0" required
                       value="${accesorio.costo != null ? accesorio.costo : '0.00'}">
            </div>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/accesorios">Cancelar</a>
            <button type="submit" class="btn">${esEdicion ? 'Actualizar' : 'Registrar'}</button>
        </div>
    </form>
</div>
</body>
</html>