<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="navCtx" value="${pageContext.request.contextPath}" />
<c:set var="navActivo" value="${param.activo}" />
<c:set var="navEsPersonal" value="${not empty usuarioActual and fn:toUpperCase(usuarioActual.rol) != 'CLIENTE'}" />

<style>
    .nav-principal {
        background: #0f172a;
        color: #f8fafc;
        border-bottom: 1px solid rgba(255, 255, 255, 0.08);
        position: sticky;
        top: 0;
        z-index: 200;
        font-family: 'Plus Jakarta Sans', system-ui, -apple-system, sans-serif;
    }
    .nav-principal-inner {
        max-width: 1320px;
        margin: 0 auto;
        padding: 10px 20px;
        display: flex;
        flex-wrap: wrap;
        align-items: center;
        justify-content: space-between;
        gap: 12px;
    }
    .nav-marca {
        font-family: 'Plus Jakarta Sans', system-ui, -apple-system, sans-serif;
        font-size: 1.05rem;
        font-weight: 700;
        color: #ffffff;
        text-decoration: none;
        letter-spacing: -0.01em;
        white-space: nowrap;
    }
    .nav-marca:hover {
        color: #93c5fd;
    }
    .nav-enlaces {
        display: flex;
        flex-wrap: wrap;
        align-items: center;
        gap: 4px;
    }
    .nav-enlace {
        display: inline-block;
        padding: 6px 12px;
        border-radius: 8px;
        color: #cbd5e1;
        text-decoration: none;
        font-size: 0.85rem;
        font-weight: 500;
        transition: background-color 0.15s ease, color 0.15s ease;
        white-space: nowrap;
    }
    .nav-enlace:hover {
        background: rgba(255, 255, 255, 0.1);
        color: #ffffff;
    }
    .nav-enlace.activo {
        background: #2563eb;
        color: #ffffff;
        font-weight: 600;
    }
    .nav-separador {
        width: 1px;
        height: 18px;
        background: rgba(255, 255, 255, 0.18);
        margin: 0 4px;
    }
</style>

<nav class="nav-principal" aria-label="Navegación principal">
    <div class="nav-principal-inner">
        <a class="nav-marca" href="${navCtx}${navEsPersonal ? '/index.jsp' : '/catalogo'}">Becerra Autos</a>
        <div class="nav-enlaces">
            <c:if test="${navEsPersonal}">
                <a class="nav-enlace" href="${navCtx}/index.jsp">Panel</a>
                <span class="nav-separador" aria-hidden="true"></span>
            </c:if>
            <a class="nav-enlace ${navActivo == 'alquiler' ? 'activo' : ''}" href="${navCtx}/catalogo/alquiler">Catálogo Alquiler</a>
            <a class="nav-enlace ${navActivo == 'venta' ? 'activo' : ''}" href="${navCtx}/catalogo/venta">Catálogo Venta</a>
            <c:if test="${navEsPersonal}">
                <span class="nav-separador" aria-hidden="true"></span>
                <a class="nav-enlace ${navActivo == 'vehiculos' ? 'activo' : ''}" href="${navCtx}/vehiculos">Flota</a>
                <a class="nav-enlace ${navActivo == 'inspecciones' ? 'activo' : ''}" href="${navCtx}/inspecciones">Inspecciones</a>
                <a class="nav-enlace ${navActivo == 'incidencias' ? 'activo' : ''}" href="${navCtx}/incidencias">Incidencias</a>
                <c:if test="${usuarioActual.admin}">
                    <a class="nav-enlace ${navActivo == 'categorias' ? 'activo' : ''}" href="${navCtx}/categorias">Categorías</a>
                    <a class="nav-enlace ${navActivo == 'marcas' ? 'activo' : ''}" href="${navCtx}/marcas">Marcas</a>
                    <a class="nav-enlace ${navActivo == 'modelos' ? 'activo' : ''}" href="${navCtx}/modelos">Modelos</a>
                </c:if>
                <span class="nav-separador" aria-hidden="true"></span>
                <a class="nav-enlace ${navActivo == 'sucursales' ? 'activo' : ''}" href="${navCtx}/sucursales">Sucursales</a>
                <a class="nav-enlace ${navActivo == 'personas' ? 'activo' : ''}" href="${navCtx}/personas">Personas</a>
                <c:if test="${usuarioActual.admin}">
                    <a class="nav-enlace ${navActivo == 'permisos' ? 'activo' : ''}" href="${navCtx}/permisos">Permisos</a>
                </c:if>
            </c:if>
            <c:if test="${empty usuarioActual}">
                <span class="nav-separador" aria-hidden="true"></span>
                <a class="nav-enlace" href="${navCtx}/registro">Crear cuenta</a>
                <a class="nav-enlace activo" href="${navCtx}/login">Iniciar sesión</a>
            </c:if>
        </div>
    </div>
</nav>
