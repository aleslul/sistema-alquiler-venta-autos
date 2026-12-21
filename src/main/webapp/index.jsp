<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.becerra.alquilerventa.seguridad.UsuarioSesion" %>
<%@ page import="com.becerra.alquilerventa.util.IntegracionModulos" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%
    if (IntegracionModulos.USAR_CATALOGO_COMO_INICIO) {
        UsuarioSesion us = (UsuarioSesion) request.getAttribute("usuarioActual");
        if (us == null || "CLIENTE".equalsIgnoreCase(us.getRol())) {
            response.sendRedirect(request.getContextPath() + IntegracionModulos.RUTA_CATALOGO_PUBLICO);
            return;
        }
    }
%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esCliente" value="${fn:toUpperCase(usuarioActual.rol) == 'CLIENTE'}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Inicio | Becerra Autos</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/inicio-moderno.css">
</head>
<body class="dashboard-body">

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="inicio" />
</jsp:include>

<main class="dashboard-shell">
    <c:choose>
        <c:when test="${not esCliente}">
            <section class="dash-hero">
                <div class="dash-hero-texto">
                    <span class="dash-hero-chip">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <circle cx="12" cy="12" r="10"></circle>
                            <polyline points="12 6 12 12 16 14"></polyline>
                        </svg>
                        Panel Operativo · <c:out value="${fn:replace(usuarioActual.rol, '_', ' ')}" />
                    </span>
                    <h1>Hola, <c:out value="${usuarioActual.nombre}" /></h1>
                    <p>Administra clientes, reservas de alquiler multi-vehículo, separaciones de venta y proformas comerciales desde un entorno unificado.</p>
                </div>
                <div class="dash-hero-acciones">
                    <a class="btn-hero-primario" href="${ctx}/reservas-venta/nuevo">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <line x1="12" y1="5" x2="12" y2="19"></line>
                            <line x1="5" y1="12" x2="19" y2="12"></line>
                        </svg>
                        Nueva Venta
                    </a>
                    <a class="btn-hero-suave" href="${ctx}/reservas-alquiler/nuevo">
                        + Nuevo Alquiler
                    </a>
                </div>
            </section>

            <div class="dash-seccion-titulo">
                <h2>Módulos del Sistema</h2>
                <span>Selecciona un área de trabajo para comenzar</span>
            </div>

            <section class="dash-grid" aria-label="Módulos principales">
                <a class="modulo-card" href="${ctx}/personas">
                    <div class="modulo-card-top">
                        <span class="modulo-icono azul" aria-hidden="true">
                            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                                <circle cx="9" cy="7" r="4"></circle>
                                <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                                <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                            </svg>
                        </span>
                        <span class="modulo-tag">${usuarioActual.admin ? 'Gestión completa' : 'Solo lectura'}</span>
                    </div>
                    <h3>Personas y Usuarios</h3>
                    <p>Directorio centralizado de clientes naturales, empresas jurídicas y trabajadores con búsqueda rápida y control de estados.</p>
                    <span class="modulo-cta">
                        Abrir módulo
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
                    </span>
                </a>

                <a class="modulo-card" href="${ctx}/reservas-venta">
                    <div class="modulo-card-top">
                        <span class="modulo-icono verde" aria-hidden="true">
                            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                                <polyline points="14 2 14 8 20 8"></polyline>
                                <line x1="16" y1="13" x2="8" y2="13"></line>
                                <line x1="16" y1="17" x2="8" y2="17"></line>
                            </svg>
                        </span>
                        <span class="modulo-tag">Ventas &amp; PDF</span>
                    </div>
                    <h3>Reservas de Venta</h3>
                    <p>Registro de separaciones no reembolsables, generación de proformas en PDF, vista previa borrador y liquidación de entregas.</p>
                    <span class="modulo-cta">
                        Abrir módulo
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
                    </span>
                </a>

                <a class="modulo-card" href="${ctx}/reservas-alquiler">
                    <div class="modulo-card-top">
                        <span class="modulo-icono marino" aria-hidden="true">
                            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                                <line x1="16" y1="2" x2="16" y2="6"></line>
                                <line x1="8" y1="2" x2="8" y2="6"></line>
                                <line x1="3" y1="10" x2="21" y2="10"></line>
                            </svg>
                        </span>
                        <span class="modulo-tag">Multi-vehículo</span>
                    </div>
                    <h3>Reservas de Alquiler</h3>
                    <p>Consulta de disponibilidad por sede y periodo, asignación de conductores, accesorios, seguros y seguimiento de garantías.</p>
                    <span class="modulo-cta">
                        Abrir módulo
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
                    </span>
                </a>

                <a class="modulo-card" href="${ctx}/transacciones">
                    <div class="modulo-card-top">
                        <span class="modulo-icono verde" aria-hidden="true">
                            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="2" y="5" width="20" height="14" rx="2"></rect>
                                <line x1="2" y1="10" x2="22" y2="10"></line>
                            </svg>
                        </span>
                        <span class="modulo-tag">Finanzas · RN-14</span>
                    </div>
                    <h3>Caja y Transacciones</h3>
                    <p>Historial de cobros, depósitos de garantía, devoluciones, penalidades y liquidación de saldos pendientes.</p>
                    <span class="modulo-cta">
                        Abrir módulo
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
                    </span>
                </a>

                <a class="modulo-card" href="${ctx}/sucursales">
                    <div class="modulo-card-top">
                        <span class="modulo-icono crema" aria-hidden="true">
                            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                                <circle cx="12" cy="10" r="3"></circle>
                            </svg>
                        </span>
                        <span class="modulo-tag">Sedes</span>
                    </div>
                    <h3>Directorio de Sucursales</h3>
                    <p>Consulta de sedes activas, direcciones de atención, horarios y puntos habilitados para recojo y entrega.</p>
                    <span class="modulo-cta">
                        Abrir módulo
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
                    </span>
                </a>

                <a class="modulo-card" href="${ctx}/vehiculos">
                    <div class="modulo-card-top">
                        <span class="modulo-icono violeta" aria-hidden="true">
                            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                                <circle cx="7.5" cy="17.5" r="1.5"></circle>
                                <circle cx="16.5" cy="17.5" r="1.5"></circle>
                            </svg>
                        </span>
                        <span class="modulo-tag">Inventario</span>
                    </div>
                    <h3>Flota de Vehículos</h3>
                    <p>Catálogo de unidades de alquiler y venta, estados operativos, kilometraje y especificaciones técnicas.</p>
                    <span class="modulo-cta">
                        Abrir módulo
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
                    </span>
                </a>
            </section>

            <footer class="dash-footer">
                <span>Becerra Autos · Sistema Integral de Alquiler y Venta</span>
                <div class="dash-footer-links">
                    <c:if test="${usuarioActual.admin}">
                        <a href="${ctx}/TestJPA.jsp">Diagnóstico JPA</a>
                    </c:if>
                    <a href="${ctx}/logout?todas=1">Cerrar todas las sesiones</a>
                </div>
            </footer>
        </c:when>

        <c:otherwise>
            <section class="cliente-panel">
                <div class="ui-vacio-icono" style="width: 58px; height: 58px; margin-bottom: 16px;" aria-hidden="true">
                    <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                        <circle cx="7.5" cy="17.5" r="1.5"></circle>
                        <circle cx="16.5" cy="17.5" r="1.5"></circle>
                    </svg>
                </div>
                <h2>Bienvenido, <c:out value="${usuarioActual.nombre}" /></h2>
                <p>Tu cuenta de cliente está activa. Puedes alquilar un vehículo, separar tu próximo auto con proforma oficial o revisar tu historial de reservas.</p>
                <div style="margin-top: 24px; display: flex; justify-content: center; gap: 10px; flex-wrap: wrap;">
                    <a class="btn" href="${ctx}/checkout/alquiler">Alquilar un Vehículo</a>
                    <a class="btn" href="${ctx}/checkout/venta">Comprar / Separar Vehículo</a>
                    <a class="btn btn-secundario" href="${ctx}/mis-reservas">Ver Mis Reservas</a>
                    <a class="btn btn-peligro" href="${ctx}/logout">Cerrar Sesión</a>
                </div>
            </section>
        </c:otherwise>
    </c:choose>
</main>

</body>
</html>
