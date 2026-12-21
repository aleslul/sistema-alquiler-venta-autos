<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="_activo" value="${param.activo}" />
<c:set var="_angosto" value="${param.angosto == 'true'}" />
<header class="ui-topbar ${_angosto ? 'angosto' : ''}">
    <a class="ui-brand" href="${ctx}/index.jsp">
        <span class="ui-brand-marca" aria-hidden="true">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                <circle cx="7.5" cy="17.5" r="1.5"></circle>
                <circle cx="16.5" cy="17.5" r="1.5"></circle>
            </svg>
        </span>
        <span>Becerra Autos</span>
    </a>

    <c:if test="${not empty usuarioActual and fn:toUpperCase(usuarioActual.rol) != 'CLIENTE'}">
        <nav class="ui-nav" aria-label="Navegación principal">
            <a href="${ctx}/index.jsp" class="${_activo == 'inicio' ? 'activo' : ''}">Inicio</a>
            <a href="${ctx}/personas" class="${_activo == 'personas' ? 'activo' : ''}">Personas</a>
            <a href="${ctx}/reservas-alquiler" class="${_activo == 'alquiler' ? 'activo' : ''}">Alquileres</a>
            <a href="${ctx}/reservas-venta" class="${_activo == 'venta' ? 'activo' : ''}">Ventas</a>
            <a href="${ctx}/transacciones" class="${_activo == 'caja' ? 'activo' : ''}">Caja</a>
            <a href="${ctx}/sucursales" class="${_activo == 'sucursales' ? 'activo' : ''}">Sucursales</a>
        </nav>
    </c:if>

    <c:if test="${not empty usuarioActual and fn:toUpperCase(usuarioActual.rol) == 'CLIENTE'}">
        <nav class="ui-nav" aria-label="Navegación cliente">
            <a href="${ctx}/index.jsp" class="${_activo == 'inicio' ? 'activo' : ''}">Inicio</a>
            <a href="${ctx}/checkout/alquiler" class="${_activo == 'alquiler-web' ? 'activo' : ''}">Alquilar</a>
            <a href="${ctx}/checkout/venta" class="${_activo == 'venta-web' ? 'activo' : ''}">Comprar</a>
            <a href="${ctx}/mis-reservas" class="${_activo == 'mis-reservas' ? 'activo' : ''}">Mis Reservas</a>
        </nav>
    </c:if>

    <c:if test="${empty usuarioActual}">
        <nav class="ui-nav" aria-label="Navegación pública">
            <a href="${ctx}/checkout/alquiler" class="${_activo == 'alquiler-web' ? 'activo' : ''}">Alquilar</a>
            <a href="${ctx}/mi-reserva" class="${_activo == 'mi-reserva' ? 'activo' : ''}">Consultar reserva</a>
        </nav>
        <div class="ui-user">
            <a class="ui-logout-btn" href="${ctx}/login" style="background: rgba(255,255,255,0.16); color: #fff; border-color: rgba(255,255,255,0.3);">Iniciar sesión</a>
        </div>
    </c:if>

    <c:if test="${not empty usuarioActual}">
        <div class="ui-user">
            <div class="ui-user-pill">
                <span class="ui-user-avatar" aria-hidden="true"><c:out value="${fn:substring(usuarioActual.nombre, 0, 1)}" /></span>
                <span class="ui-user-nombre" title="${fn:escapeXml(usuarioActual.nombre)}"><c:out value="${usuarioActual.nombre}" /></span>
                <span class="ui-user-rol"><c:out value="${fn:replace(usuarioActual.rol, '_', ' ')}" /></span>
            </div>
            <a class="ui-logout-btn" href="${ctx}/logout" title="Cerrar sesión">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                    <polyline points="16 17 21 12 16 7"></polyline>
                    <line x1="21" y1="12" x2="9" y2="12"></line>
                </svg>
                <span>Salir</span>
            </a>
        </div>
    </c:if>
</header>
