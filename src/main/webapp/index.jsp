<%@ page contentType="text/html;charset=UTF-8" %>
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
    <style>
        .tarjeta-inicio {
            max-width: 620px;
        }
        .grupo-menu {
            text-align: left;
            margin-bottom: 16px;
        }
        .grupo-titulo {
            font-size: 0.76rem;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.06em;
            color: var(--texto-suave, #64748b);
            margin: 0 0 8px;
        }
        .grid-menu {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 10px;
        }
        .grid-menu .btn {
            padding: 11px 14px;
            font-size: 0.92rem;
            text-align: center;
        }
        @media (max-width: 520px) {
            .grid-menu {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
<body class="pagina-inicio">
    <div class="tarjeta-inicio">
        <h1>Sistema de Alquiler y Venta de Autos</h1>
        <p class="descripcion">Panel principal de acceso a catálogos públicos y gestión interna</p>

        <div class="grupo-menu">
            <p class="grupo-titulo">Catálogos Públicos</p>
            <div class="grid-menu">
                <a class="btn" href="${pageContext.request.contextPath}/catalogo/alquiler">Catálogo de Alquiler</a>
                <a class="btn" href="${pageContext.request.contextPath}/catalogo/venta">Catálogo de Venta</a>
            </div>
        </div>

        <div class="grupo-menu">
            <p class="grupo-titulo">Gestión de Vehículos y Operaciones</p>
            <div class="grid-menu">
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/vehiculos">Flota de Vehículos</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/inspecciones">Inspecciones</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/incidencias">Incidencias y Penalidades</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/categorias">Categorías</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/marcas">Marcas</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/modelos">Modelos</a>
            </div>
        </div>

        <div class="grupo-menu" style="margin-bottom:0;">
            <p class="grupo-titulo">Administración y Sistema</p>
            <div class="grid-menu">
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/sucursales">Sucursales</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/personas">Personas</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/TestJPA.jsp" style="grid-column: 1 / -1;">Probar conexión JPA</a>
            </div>
        </div>

        <p class="nota">
            <strong>Nota:</strong> desde cualquier módulo puedes moverte al resto usando la barra de navegación superior.
        </p>
    </div>
</body>
</html>
