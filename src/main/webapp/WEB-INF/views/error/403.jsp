<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Acceso denegado (403) | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <style>
        .error-box {
            max-width: 520px;
            margin: 48px auto;
            text-align: center;
            padding: 40px 32px;
        }
        .error-codigo {
            display: inline-block;
            padding: 6px 16px;
            border-radius: 999px;
            background: var(--peligro-suave);
            color: var(--peligro);
            font-weight: 700;
            font-size: 13px;
            letter-spacing: 1px;
            margin-bottom: 14px;
            border: 1px solid #f0b8b3;
        }
        .error-box h1 { margin-bottom: 10px; font-size: 28px; }
        .error-box p { color: var(--texto-suave); margin: 0 0 26px; font-size: 15px; }
        .error-acciones { display: flex; justify-content: center; gap: 10px; flex-wrap: wrap; }
    </style>
</head>
<body>
<div class="contenedor error-box">
    <span class="error-codigo">ERROR 403</span>
    <h1>Acceso no autorizado</h1>
    <p>
        <c:choose>
            <c:when test="${not empty requestScope.errorDetalle}">
                <c:out value="${requestScope.errorDetalle}" />
            </c:when>
            <c:otherwise>
                No cuentas con los permisos necesarios para realizar esta acción o acceder a esta sección.
            </c:otherwise>
        </c:choose>
    </p>
    <div class="error-acciones">
        <a class="btn btn-secundario" href="javascript:history.back()">Volver atrás</a>
        <a class="btn" href="${ctx}/index.jsp">Ir al inicio</a>
    </div>
</div>
</body>
</html>
