<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esEdicion" value="${categoria.categoriaId > 0}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${esEdicion ? 'Editar' : 'Nueva'} Categoría</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
</head>
<body>
<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>${esEdicion ? 'Editar Categoría' : 'Nueva Categoría'}</h1>
            <p class="subtitulo">Defina la tarifa diaria base y la capacidad de equipaje</p>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>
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

    <form class="formulario" method="post" action="${ctx}/categorias">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="categoriaId" value="${esEdicion ? categoria.categoriaId : ''}">

        <div class="grid-2">
            <div class="campo">
                <label for="nombre">Nombre de Categoría</label>
                <input type="text" id="nombre" name="nombre" maxlength="100" required
                       placeholder="Ej. Sedán, SUV, Pick-up"
                       value="${fn:escapeXml(categoria.nombre)}">
            </div>
            <div class="campo">
                <label for="estadoCategoriaId">Estado</label>
                <select id="estadoCategoriaId" name="estadoCategoriaId" required>
                    <option value="">-- Seleccione --</option>
                    <c:forEach var="est" items="${estadosCategoria}">
                        <option value="${est.estadoCategoriaId}"
                                ${est.estadoCategoriaId == categoria.estadoCategoriaId ? 'selected' : ''}>
                            <c:out value="${est.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="tarifaDiariaBase">Tarifa Diaria Base (S/)</label>
                <input type="number" id="tarifaDiariaBase" name="tarifaDiariaBase"
                       step="0.01" min="0.01" required
                       placeholder="0.00"
                       value="${categoria.tarifaDiariaBase}">
            </div>
            <div class="campo">
                <label for="capacidadMaletas">Capacidad de Maletas</label>
                <input type="number" id="capacidadMaletas" name="capacidadMaletas"
                       min="0" max="20" required
                       value="${categoria.capacidadMaletas}">
            </div>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/categorias">Cancelar</a>
            <button type="submit" class="btn">${esEdicion ? 'Actualizar' : 'Registrar'}</button>
        </div>
    </form>
</div>
</body>
</html>