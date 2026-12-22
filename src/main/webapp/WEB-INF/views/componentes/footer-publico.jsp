<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="_fCtx" value="${pageContext.request.contextPath}" />
<footer class="ui-footer-publico">
    <div class="ui-footer-grid">
        <div class="ui-footer-col">
            <a class="ui-brand" href="${_fCtx}/catalogo">
                <span class="ui-brand-marca" aria-hidden="true">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                        <circle cx="7.5" cy="17.5" r="1.5"></circle>
                        <circle cx="16.5" cy="17.5" r="1.5"></circle>
                    </svg>
                </span>
                <span>Becerra Autos</span>
            </a>
            <p>Alquiler flexible por días y venta de vehículos certificados con garantía y proforma comercial inmediata.</p>
        </div>

        <div class="ui-footer-col">
            <h4>Catálogo</h4>
            <ul>
                <li><a href="${_fCtx}/catalogo/alquiler">Autos en Alquiler</a></li>
                <li><a href="${_fCtx}/catalogo/venta">Autos en Venta</a></li>
                <li><a href="${_fCtx}/mi-reserva">Consultar mi reserva</a></li>
            </ul>
        </div>

        <div class="ui-footer-col">
            <h4>Ayuda</h4>
            <ul>
                <li><a href="${_fCtx}/faq">Preguntas Frecuentes (FAQ)</a></li>
                <li><a href="${_fCtx}/soporte">Soporte Técnico</a></li>
                <li><a href="${_fCtx}/soporte#sedes">Nuestras Sucursales</a></li>
            </ul>
        </div>

        <div class="ui-footer-col">
            <h4>Mi Cuenta</h4>
            <ul>
                <c:choose>
                    <c:when test="${not empty usuarioActual and fn:toUpperCase(usuarioActual.rol) == 'CLIENTE'}">
                        <li><a href="${_fCtx}/mi-perfil">Mi Perfil y Documentos</a></li>
                        <li><a href="${_fCtx}/mis-reservas">Mis Reservas</a></li>
                        <li><a href="${_fCtx}/logout">Cerrar sesión</a></li>
                    </c:when>
                    <c:when test="${not empty usuarioActual}">
                        <li><a href="${_fCtx}/panel">Panel Administrativo</a></li>
                        <li><a href="${_fCtx}/logout">Cerrar sesión</a></li>
                    </c:when>
                    <c:otherwise>
                        <li><a href="${_fCtx}/login">Iniciar sesión</a></li>
                        <li><a href="${_fCtx}/registro">Crear cuenta</a></li>
                        <li><a href="${_fCtx}/registro?tipo=empresa">Cuenta Empresa (RUC)</a></li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>

    <div class="ui-footer-bottom">
        <span>&copy; 2026 Becerra Autos. Todos los derechos reservados.</span>
        <span>Atención al cliente: soporte@becerraautos.pe · (01) 480-2500</span>
    </div>
</footer>
