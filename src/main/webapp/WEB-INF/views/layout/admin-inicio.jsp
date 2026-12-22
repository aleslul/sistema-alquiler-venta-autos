<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="_ctx" value="${pageContext.request.contextPath}" />
<c:set var="_act" value="${param.activo}" />
<c:set var="_tit" value="${not empty param.titulo ? param.titulo : 'Dashboard'}" />
<c:set var="_esAdmin" value="${not empty usuarioActual and usuarioActual.admin}" />

<div class="adm-shell">
    <aside class="adm-sidebar" aria-label="Menú lateral">
        <div class="adm-sidebar-header">
            <a class="adm-brand" href="${_ctx}/panel">
                <span class="adm-brand-logo" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                        <circle cx="7.5" cy="17.5" r="1.5"></circle>
                        <circle cx="16.5" cy="17.5" r="1.5"></circle>
                    </svg>
                </span>
                <span class="adm-brand-texto">Becerra Autos</span>
            </a>
            <button type="button" class="adm-collapse-btn" id="admCollapseBtn" title="Contraer o expandir menú" aria-label="Contraer menú">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="3" y="3" width="18" height="18" rx="2"></rect>
                    <line x1="9" y1="3" x2="9" y2="21"></line>
                </svg>
            </button>
        </div>

        <nav class="adm-nav" aria-label="Navegación administrativa">
            <a class="adm-item ${_act == 'dashboard' or _act == 'inicio' ? 'activo' : ''}" href="${_ctx}/panel" title="Dashboard">
                <span class="adm-ico" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <rect x="3" y="3" width="7" height="9" rx="1"></rect>
                        <rect x="14" y="3" width="7" height="5" rx="1"></rect>
                        <rect x="14" y="12" width="7" height="9" rx="1"></rect>
                        <rect x="3" y="16" width="7" height="5" rx="1"></rect>
                    </svg>
                </span>
                <span class="adm-label">Dashboard</span>
            </a>

            <!-- Grupo: Operaciones -->
            <div class="adm-tree-group abierto" data-group="operaciones">
                <button type="button" class="adm-tree-toggle" aria-expanded="true" title="Operaciones">
                    <span class="adm-ico" aria-hidden="true">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <rect x="3" y="4" width="18" height="18" rx="2"></rect>
                            <line x1="16" y1="2" x2="16" y2="6"></line>
                            <line x1="8" y1="2" x2="8" y2="6"></line>
                            <line x1="3" y1="10" x2="21" y2="10"></line>
                        </svg>
                    </span>
                    <span class="adm-label">Operaciones</span>
                    <svg class="adm-chevron" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"></polyline></svg>
                </button>
                <div class="adm-tree-children">
                    <a class="adm-subitem ${_act == 'alquiler' ? 'activo' : ''}" href="${_ctx}/reservas-alquiler">Alquileres</a>
                    <a class="adm-subitem ${_act == 'venta' ? 'activo' : ''}" href="${_ctx}/reservas-venta">Ventas</a>
                    <a class="adm-subitem ${_act == 'caja' ? 'activo' : ''}" href="${_ctx}/transacciones">Caja</a>
                </div>
            </div>

            <!-- Grupo: Flota -->
            <div class="adm-tree-group abierto" data-group="flota">
                <button type="button" class="adm-tree-toggle" aria-expanded="true" title="Flota">
                    <span class="adm-ico" aria-hidden="true">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                            <circle cx="7.5" cy="17.5" r="1.5"></circle>
                            <circle cx="16.5" cy="17.5" r="1.5"></circle>
                        </svg>
                    </span>
                    <span class="adm-label">Flota</span>
                    <svg class="adm-chevron" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"></polyline></svg>
                </button>
                <div class="adm-tree-children">
                    <a class="adm-subitem ${_act == 'vehiculos' ? 'activo' : ''}" href="${_ctx}/vehiculos">Vehículos</a>
                    <a class="adm-subitem ${_act == 'movimientos' ? 'activo' : ''}" href="${_ctx}/movimientos-flota">Movimientos</a>
                    <a class="adm-subitem ${_act == 'inspecciones' ? 'activo' : ''}" href="${_ctx}/inspecciones">Inspecciones</a>
                    <a class="adm-subitem ${_act == 'incidencias' ? 'activo' : ''}" href="${_ctx}/incidencias">Incidencias</a>
                </div>
            </div>

            <!-- Grupo: Catálogos (Admin) -->
            <c:if test="${_esAdmin}">
                <div class="adm-tree-group" data-group="catalogos">
                    <button type="button" class="adm-tree-toggle" aria-expanded="false" title="Catálogos">
                        <span class="adm-ico" aria-hidden="true">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <polygon points="12 2 2 7 12 12 22 7 12 2"></polygon>
                                <polyline points="2 17 12 22 22 17"></polyline>
                                <polyline points="2 12 12 17 22 12"></polyline>
                            </svg>
                        </span>
                        <span class="adm-label">Catálogos</span>
                        <svg class="adm-chevron" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"></polyline></svg>
                    </button>
                    <div class="adm-tree-children">
                        <a class="adm-subitem ${_act == 'categorias' ? 'activo' : ''}" href="${_ctx}/categorias">Categorías</a>
                        <a class="adm-subitem ${_act == 'marcas' ? 'activo' : ''}" href="${_ctx}/marcas">Marcas</a>
                        <a class="adm-subitem ${_act == 'modelos' ? 'activo' : ''}" href="${_ctx}/modelos">Modelos</a>
                        <a class="adm-subitem ${_act == 'accesorios' ? 'activo' : ''}" href="${_ctx}/accesorios">Accesorios</a>
                        <a class="adm-subitem ${_act == 'seguros' ? 'activo' : ''}" href="${_ctx}/seguros">Seguros</a>
                    </div>
                </div>
            </c:if>

            <!-- Grupo: Directorio -->
            <div class="adm-tree-group" data-group="directorio">
                <button type="button" class="adm-tree-toggle" aria-expanded="false" title="Directorio">
                    <span class="adm-ico" aria-hidden="true">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                            <circle cx="9" cy="7" r="4"></circle>
                            <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                            <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                        </svg>
                    </span>
                    <span class="adm-label">Directorio</span>
                    <svg class="adm-chevron" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"></polyline></svg>
                </button>
                <div class="adm-tree-children">
                    <a class="adm-subitem ${_act == 'personas' ? 'activo' : ''}" href="${_ctx}/personas">Personas</a>
                    <a class="adm-subitem ${_act == 'sucursales' ? 'activo' : ''}" href="${_ctx}/sucursales">Sucursales</a>
                    <c:if test="${_esAdmin}">
                        <a class="adm-subitem ${_act == 'empresas' ? 'activo' : ''}" href="${_ctx}/empresas">Empresas</a>
                    </c:if>
                </div>
            </div>

            <!-- Grupo: Administración (Admin) -->
            <c:if test="${_esAdmin}">
                <div class="adm-tree-group" data-group="administracion">
                    <button type="button" class="adm-tree-toggle" aria-expanded="false" title="Sistema">
                        <span class="adm-ico" aria-hidden="true">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <line x1="18" y1="20" x2="18" y2="10"></line>
                                <line x1="12" y1="20" x2="12" y2="4"></line>
                                <line x1="6" y1="20" x2="6" y2="14"></line>
                            </svg>
                        </span>
                        <span class="adm-label">Sistema</span>
                        <svg class="adm-chevron" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"></polyline></svg>
                    </button>
                    <div class="adm-tree-children">
                        <a class="adm-subitem ${_act == 'reportes' ? 'activo' : ''}" href="${_ctx}/reportes">Reportes</a>
                        <a class="adm-subitem ${_act == 'permisos' ? 'activo' : ''}" href="${_ctx}/permisos">Permisos</a>
                    </div>
                </div>
            </c:if>
        </nav>

        <div class="adm-sidebar-footer">
            <a class="adm-catalogo-link" href="${_ctx}/catalogo" title="Ver Catálogo Público">
                <span class="adm-ico" aria-hidden="true">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="12" cy="12" r="10"></circle>
                        <line x1="2" y1="12" x2="22" y2="12"></line>
                        <path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"></path>
                    </svg>
                </span>
                <span class="adm-label">Catálogo público</span>
            </a>

            <c:if test="${not empty usuarioActual}">
                <div class="adm-account">
                    <div class="adm-account-info">
                        <span class="adm-avatar" aria-hidden="true"><c:out value="${fn:substring(usuarioActual.nombre, 0, 1)}" /></span>
                        <span class="adm-account-name" title="${fn:escapeXml(usuarioActual.nombre)}"><c:out value="${usuarioActual.nombre}" /></span>
                    </div>
                    <a class="adm-logout-ico" href="${_ctx}/logout" title="Cerrar sesión" aria-label="Cerrar sesión">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                            <polyline points="16 17 21 12 16 7"></polyline>
                            <line x1="21" y1="12" x2="9" y2="12"></line>
                        </svg>
                    </a>
                </div>
            </c:if>
        </div>
    </aside>

    <div class="adm-backdrop" id="admBackdrop" aria-hidden="true"></div>

    <div class="adm-main">
        <header class="adm-topbar">
            <div class="adm-topbar-left">
                <button type="button" class="adm-mobile-trigger" id="admMobileTrigger" aria-label="Abrir menú">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                        <line x1="3" y1="6" x2="21" y2="6"></line>
                        <line x1="3" y1="12" x2="21" y2="12"></line>
                        <line x1="3" y1="18" x2="21" y2="18"></line>
                    </svg>
                </button>
                <span class="adm-topbar-title"><c:out value="${_tit}" /></span>
            </div>
            <div class="adm-topbar-actions">
                <a class="adm-quick-pill" href="${_ctx}/reservas-alquiler/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${_ctx}/assets/icons/icons.svg#ico-plus"/></svg>Alquiler</a>
                <a class="adm-quick-pill primario" href="${_ctx}/reservas-venta/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${_ctx}/assets/icons/icons.svg#ico-plus"/></svg>Venta</a>
            </div>
        </header>

        <main class="adm-content">
