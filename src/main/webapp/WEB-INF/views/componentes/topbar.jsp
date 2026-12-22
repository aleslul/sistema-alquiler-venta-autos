<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="_activo" value="${param.activo}" />
<c:set var="_angosto" value="${param.angosto == 'true'}" />
<c:set var="_esPersonal" value="${not empty usuarioActual and fn:toUpperCase(usuarioActual.rol) != 'CLIENTE'}" />
<c:set var="_esCliente" value="${not empty usuarioActual and fn:toUpperCase(usuarioActual.rol) == 'CLIENTE'}" />
<header class="ui-topbar ${_angosto ? 'angosto' : ''}">
    <a class="ui-brand" href="${ctx}${_esPersonal ? '/panel' : '/catalogo'}">
        <span class="ui-brand-marca" aria-hidden="true">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                <circle cx="7.5" cy="17.5" r="1.5"></circle>
                <circle cx="16.5" cy="17.5" r="1.5"></circle>
            </svg>
        </span>
        <span>Becerra Autos</span>
    </a>

    <c:if test="${_esPersonal}">
        <nav class="ui-nav" aria-label="Navegación principal">
            <a href="${ctx}/panel" class="${_activo == 'inicio' ? 'activo' : ''}">Panel</a>
            <a href="${ctx}/catalogo/alquiler" class="${_activo == 'catalogo-alquiler' or _activo == 'alquiler-web' ? 'activo' : ''}">Alquiler</a>
            <a href="${ctx}/catalogo/venta" class="${_activo == 'catalogo-venta' or _activo == 'venta-web' ? 'activo' : ''}">Venta</a>
            <a href="${ctx}/faq" class="${_activo == 'faq' ? 'activo' : ''}">FAQ</a>
            <a href="${ctx}/soporte" class="${_activo == 'soporte' ? 'activo' : ''}">Soporte</a>
        </nav>
    </c:if>

    <c:if test="${_esCliente}">
        <nav class="ui-nav" aria-label="Navegación cliente">
            <a href="${ctx}/catalogo/alquiler" class="${_activo == 'catalogo-alquiler' or _activo == 'alquiler-web' ? 'activo' : ''}">Alquiler</a>
            <a href="${ctx}/catalogo/venta" class="${_activo == 'catalogo-venta' or _activo == 'venta-web' ? 'activo' : ''}">Venta</a>
            <a href="${ctx}/mis-reservas" class="${_activo == 'mis-reservas' ? 'activo' : ''}">Mis Reservas</a>
            <a href="${ctx}/faq" class="${_activo == 'faq' ? 'activo' : ''}">FAQ</a>
            <a href="${ctx}/soporte" class="${_activo == 'soporte' ? 'activo' : ''}">Soporte</a>
        </nav>
    </c:if>

    <c:if test="${empty usuarioActual}">
        <nav class="ui-nav" aria-label="Navegación pública">
            <a href="${ctx}/catalogo/alquiler" class="${_activo == 'catalogo-alquiler' or _activo == 'alquiler-web' ? 'activo' : ''}">Alquiler</a>
            <a href="${ctx}/catalogo/venta" class="${_activo == 'catalogo-venta' or _activo == 'venta-web' ? 'activo' : ''}">Venta</a>
            <a href="${ctx}/mi-reserva" class="${_activo == 'mi-reserva' ? 'activo' : ''}">Consultar reserva</a>
            <a href="${ctx}/faq" class="${_activo == 'faq' ? 'activo' : ''}">FAQ</a>
            <a href="${ctx}/soporte" class="${_activo == 'soporte' ? 'activo' : ''}">Soporte</a>
        </nav>
        <div class="ui-user">
            <a class="ui-auth-btn-sec" href="${ctx}/registro">Crear cuenta</a>
            <a class="ui-auth-btn-pri" href="${ctx}/login">Iniciar sesión</a>
        </div>
    </c:if>

    <c:if test="${not empty usuarioActual}">
        <div class="ui-account-menu" data-account-menu>
            <button type="button" class="ui-account-trigger" aria-haspopup="menu" aria-expanded="false" data-account-trigger>
                <span class="ui-user-avatar" aria-hidden="true"><c:out value="${fn:substring(usuarioActual.nombre, 0, 1)}" /></span>
                <span class="ui-user-nombre" title="${fn:escapeXml(usuarioActual.nombre)}"><c:out value="${usuarioActual.nombre}" /></span>
                <svg class="ui-account-chevron" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <polyline points="6 9 12 15 18 9"></polyline>
                </svg>
            </button>

            <div class="ui-account-dropdown" role="menu" data-account-dropdown>
                <div class="ui-account-head">
                    <strong><c:out value="${usuarioActual.nombre}" /></strong>
                    <span><c:out value="${usuarioActual.correo}" /></span>
                </div>

                <div class="ui-account-links">
                    <c:if test="${_esCliente}">
                        <a class="ui-account-item ${_activo == 'mi-perfil' ? 'activo' : ''}" href="${ctx}/mi-perfil" role="menuitem">
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                                <circle cx="12" cy="7" r="4"></circle>
                            </svg>
                            Mi Perfil y Documentos
                        </a>
                        <a class="ui-account-item ${_activo == 'mis-reservas' ? 'activo' : ''}" href="${ctx}/mis-reservas" role="menuitem">
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <rect x="3" y="4" width="18" height="18" rx="2"></rect>
                                <line x1="16" y1="2" x2="16" y2="6"></line>
                                <line x1="8" y1="2" x2="8" y2="6"></line>
                                <line x1="3" y1="10" x2="21" y2="10"></line>
                            </svg>
                            Mis Reservas
                        </a>
                    </c:if>

                    <c:if test="${_esPersonal}">
                        <a class="ui-account-item" href="${ctx}/panel" role="menuitem">
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <rect x="3" y="3" width="7" height="9" rx="1"></rect>
                                <rect x="14" y="3" width="7" height="5" rx="1"></rect>
                                <rect x="14" y="12" width="7" height="9" rx="1"></rect>
                                <rect x="3" y="16" width="7" height="5" rx="1"></rect>
                            </svg>
                            Panel Administrativo
                        </a>
                    </c:if>

                    <a class="ui-account-item ${_activo == 'soporte' ? 'activo' : ''}" href="${ctx}/soporte" role="menuitem">
                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path>
                        </svg>
                        Soporte Técnico
                    </a>
                </div>

                <div class="ui-account-sep"></div>

                <div class="ui-account-links">
                    <a class="ui-account-item peligro" href="${ctx}/logout" role="menuitem">
                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                            <polyline points="16 17 21 12 16 7"></polyline>
                            <line x1="21" y1="12" x2="9" y2="12"></line>
                        </svg>
                        Cerrar sesión
                    </a>
                </div>
            </div>
        </div>
    </c:if>
</header>
<script>
if (!window.__uiAccountMenuInit) {
    window.__uiAccountMenuInit = true;
    document.addEventListener('click', function (e) {
        var trigger = e.target.closest('[data-account-trigger]');
        var menus = document.querySelectorAll('[data-account-menu]');
        if (trigger) {
            var menu = trigger.closest('[data-account-menu]');
            var abierto = menu.classList.toggle('abierto');
            trigger.setAttribute('aria-expanded', abierto ? 'true' : 'false');
            menus.forEach(function (m) {
                if (m !== menu) {
                    m.classList.remove('abierto');
                    var t = m.querySelector('[data-account-trigger]');
                    if (t) t.setAttribute('aria-expanded', 'false');
                }
            });
            return;
        }
        if (!e.target.closest('[data-account-dropdown]')) {
            menus.forEach(function (m) {
                m.classList.remove('abierto');
                var t = m.querySelector('[data-account-trigger]');
                if (t) t.setAttribute('aria-expanded', 'false');
            });
        }
    });
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') {
            document.querySelectorAll('[data-account-menu].abierto').forEach(function (m) {
                m.classList.remove('abierto');
                var t = m.querySelector('[data-account-trigger]');
                if (t) t.setAttribute('aria-expanded', 'false');
            });
        }
    });
}
</script>
<script src="${ctx}/assets/js/ui-componentes.js"></script>
