<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esEdicion" value="${seguro.seguroId > 0}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${esEdicion ? 'Editar' : 'Nuevo'} Seguro de Alquiler</title>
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
    <jsp:param name="titulo" value="Plan de Seguro" />
</jsp:include>

<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>${esEdicion ? 'Editar Plan de Seguro' : 'Nuevo Plan de Seguro'}</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/seguros">Volver</a>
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

    <form class="formulario" method="post" action="${ctx}/seguros">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="seguroId" value="${esEdicion ? seguro.seguroId : ''}">

        <div class="campo">
            <label for="nombre">Nombre del Plan</label>
            <input type="text" id="nombre" name="nombre" maxlength="100" required
                   placeholder="Ej. Cobertura Básica, Todo Riesgo"
                   value="${fn:escapeXml(seguro.nombre)}">
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="costoDiario">Costo Diario</label>
                <input type="number" id="costoDiario" name="costoDiario" step="0.01" min="0" required
                       value="${seguro.costoDiario != null ? seguro.costoDiario : '0.00'}">
            </div>
            <div class="campo">
                <label for="responsabilidadDanios">Responsabilidad por Daños</label>
                <input type="number" id="responsabilidadDanios" name="responsabilidadDanios" step="0.01" min="0" required
                       value="${seguro.responsabilidadDanios != null ? seguro.responsabilidadDanios : '0.00'}">
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="limiteKilometraje">Límite de Kilometraje (0 = ilimitado)</label>
                <input type="number" id="limiteKilometraje" name="limiteKilometraje" min="0" required
                       value="${seguro.limiteKilometraje >= 0 ? seguro.limiteKilometraje : 0}">
            </div>
            <div class="campo">
                <label for="costoKmExtra">Costo por Km Extra</label>
                <input type="number" id="costoKmExtra" name="costoKmExtra" step="0.01" min="0" required
                       value="${seguro.costoKmExtra != null ? seguro.costoKmExtra : '0.00'}">
            </div>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/seguros">Cancelar</a>
            <button type="submit" class="btn">${esEdicion ? 'Actualizar Plan' : 'Registrar Plan'}</button>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>