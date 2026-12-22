<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Empresas y Directorio</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="empresas" />
    <jsp:param name="titulo" value="Empresas" />
</jsp:include>

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Empresas y Directorio</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/sucursales">Sucursales</a>
            <a class="btn" href="${ctx}/empresas?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nueva Empresa</a>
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
                    <th>ID</th>
                    <th>Razón Social</th>
                    <th>RUC</th>
                    <th>Descripción</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="e" items="${empresas}">
                    <tr>
                        <td class="celda-id">${e.empresaId}</td>
                        <td>
                            <span class="celda-principal"><c:out value="${e.razonSocial}" /></span>
                            <c:if test="${not empty e.logoUrl}">
                                <span class="celda-secundaria">Logo: <c:out value="${e.logoUrl}" /></span>
                            </c:if>
                        </td>
                        <td><c:out value="${e.ruc}" /></td>
                        <td><c:out value="${e.descripcionNosotros}" /></td>
                        <td>
                            <div class="acciones">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/empresas?accion=editar&id=${e.empresaId}">Editar / Directorio</a>
                                <form method="post" action="${ctx}/empresas" onsubmit="return confirm('¿Eliminar la empresa ${e.razonSocial}?');">
                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                    <input type="hidden" name="accion" value="eliminar">
                                    <input type="hidden" name="id" value="${e.empresaId}">
                                    <button type="submit" class="btn btn-sm btn-peligro">Eliminar</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty empresas and empty error}">
                    <tr><td colspan="5" class="vacio">No hay empresas registradas.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>