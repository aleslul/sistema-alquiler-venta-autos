<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="jakarta.persistence.EntityManager,
                 com.becerra.alquilerventa.config.JPAUtil,
                 java.util.List" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Prueba de JPA General</title>
</head>
<body style="font-family: Segoe UI, sans-serif; padding: 30px;">
<%
    EntityManager em = null;
    try {
        em = JPAUtil.getEntityManager();

        // Pruebas de la rama Sucursales
        List<?> empresas = em.createStoredProcedureQuery("sp_listar_empresas").getResultList();
        List<?> sucursales = em.createStoredProcedureQuery("sp_listar_sucursales_combo").getResultList();
        
        // Pruebas de la rama Personas
        List<?> tiposDoc = em.createStoredProcedureQuery("sp_listar_tipos_documento").getResultList();
        List<?> roles = em.createStoredProcedureQuery("sp_listar_roles_trabajador").getResultList();
        List<?> personas = em.createStoredProcedureQuery("sp_listar_personas").getResultList();

        out.println("<h2 style='color:green'>✓ JPA (Hibernate) y procedimientos funcionando correctamente</h2>");
        out.println("<h3>Módulo Sucursales</h3>");
        out.println("<p><strong>Empresas:</strong> " + empresas.size() + " registradas</p>");
        out.println("<p><strong>Sucursales Activas:</strong> " + sucursales.size() + " registradas</p>");
        
        out.println("<h3>Módulo Personas</h3>");
        out.println("<p><strong>Tipos de documento:</strong> " + tiposDoc.size() + " registrados</p>");
        out.println("<p><strong>Roles de trabajador:</strong> " + roles.size() + " registrados</p>");
        out.println("<p><strong>Personas y Usuarios:</strong> " + personas.size() + " registrados</p>");
        
        out.println("<hr><p><a href='" + request.getContextPath() + "/index.jsp'>Volver al inicio</a></p>");
    } catch (Exception e) {
        out.println("<h2 style='color:red'>✕ Error en JPA: " + e.getMessage() + "</h2>");
        Throwable causa = e.getCause();
        while (causa != null) {
            out.println("<p><strong>Causa:</strong> " + causa.getMessage() + "</p>");
            causa = causa.getCause();
        }
    } finally {
        if (em != null) em.close();
    }
%>
</body>
</html>