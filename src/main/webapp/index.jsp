<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.becerra.alquilerventa.seguridad.UsuarioSesion" %>
<%@ page import="com.becerra.alquilerventa.util.IntegracionModulos" %>
<%
    UsuarioSesion us = (UsuarioSesion) request.getAttribute("usuarioActual");
    if (us != null && !"CLIENTE".equalsIgnoreCase(us.getRol())) {
        response.sendRedirect(request.getContextPath() + "/panel");
        return;
    }
    if (IntegracionModulos.USAR_CATALOGO_COMO_INICIO) {
        response.sendRedirect(request.getContextPath() + IntegracionModulos.RUTA_CATALOGO_PUBLICO);
        return;
    }
    response.sendRedirect(request.getContextPath() + "/login");
%>
