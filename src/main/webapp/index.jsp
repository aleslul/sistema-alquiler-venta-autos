<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Inicio - Alquiler y Venta de Autos</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/estilos.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/inicio.css">
</head>
<body class="pagina-inicio">
    <div class="tarjeta-inicio">
        <h1>Sistema de Alquiler y Venta de Autos</h1>
        <p class="descripcion">Panel Administrativo Central</p>

        <div class="menu-inicio">
            <!-- Solo trabajadores ven el panel de administración -->
            <c:if test="${fn:toUpperCase(usuarioActual.rol) != 'CLIENTE'}">
                <a class="btn" href="${pageContext.request.contextPath}/personas">Gestión de Personas y Usuarios</a>
                <a class="btn" href="${pageContext.request.contextPath}/sucursales" style="background-color: #d35400; border-color: #d35400;">Directorio de Sucursales</a>
                <a class="btn" href="${pageContext.request.contextPath}/reservas-venta" style="background-color: #1abc9c; border-color: #1abc9c;">Gestión de Ventas</a>
                <a class="btn" href="${pageContext.request.contextPath}/reservas-alquiler">Reservas de alquiler</a>
                
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/TestJPA.jsp" style="margin-top: 15px;">Probar conexión JPA</a>
            </c:if>

            <!-- Vista exclusiva para clientes -->
            <c:if test="${fn:toUpperCase(usuarioActual.rol) == 'CLIENTE'}">
                <div class="alerta alerta-exito" style="text-align: left; margin-bottom: 15px;">
                    ¡Bienvenido, <strong>${usuarioActual.nombre}</strong>! El catálogo de vehículos y reservas estará disponible próximamente.
                </div>
            </c:if>

            <a class="btn btn-peligro" href="${pageContext.request.contextPath}/logout" style="margin-top: 15px;">Cerrar Sesión</a>
        </div>
    </div>
</body>
</html>