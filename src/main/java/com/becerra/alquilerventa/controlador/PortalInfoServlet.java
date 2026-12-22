package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.SucursalDAO;
import com.becerra.alquilerventa.dao.impl.SucursalDAOImpl;
import com.becerra.alquilerventa.util.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

/**
 * Páginas públicas informativas del portal: Soporte Técnico y Preguntas Frecuentes (FAQ).
 */
@WebServlet({"/soporte", "/faq"})
public class PortalInfoServlet extends HttpServlet {

    private static final String VISTA_SOPORTE = "/WEB-INF/views/portal/soporte.jsp";
    private static final String VISTA_FAQ = "/WEB-INF/views/portal/faq.jsp";
    private static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final SucursalDAO sucursalDAO = new SucursalDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if ("/faq".equals(req.getServletPath())) {
            req.getRequestDispatcher(VISTA_FAQ).forward(req, res);
            return;
        }

        FlashUtil.mover(req);
        cargarSucursales(req);
        req.getRequestDispatcher(VISTA_SOPORTE).forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!"/soporte".equals(req.getServletPath())) {
            res.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        String nombre = texto(req, "nombre");
        String correo = texto(req, "correo");
        String categoria = texto(req, "categoria");
        String codigoReserva = texto(req, "codigoReserva");
        String mensaje = texto(req, "mensaje");

        List<String> errores = new ArrayList<>();
        if (nombre.length() < 3) errores.add("Ingrese su nombre completo.");
        if (!CORREO.matcher(correo).matches()) errores.add("Ingrese un correo electrónico válido.");
        if (categoria.isEmpty()) errores.add("Seleccione el motivo de su consulta.");
        if (mensaje.length() < 10) errores.add("Describa su consulta con al menos 10 caracteres.");

        if (!errores.isEmpty()) {
            req.setAttribute("errores", errores);
            req.setAttribute("fNombre", nombre);
            req.setAttribute("fCorreo", correo);
            req.setAttribute("fCategoria", categoria);
            req.setAttribute("fCodigoReserva", codigoReserva);
            req.setAttribute("fMensaje", mensaje);
            cargarSucursales(req);
            req.getRequestDispatcher(VISTA_SOPORTE).forward(req, res);
            return;
        }

        String ticket = "SUP-" + LocalDate.now().getYear() + "-" + ThreadLocalRandom.current().nextInt(10000, 99999);
        FlashUtil.guardarMensaje(req, "Solicitud registrada (" + ticket + "). Nuestro equipo responderá a " + correo + " en menos de 2 horas hábiles.");
        res.sendRedirect(req.getContextPath() + "/soporte");
    }

    private void cargarSucursales(HttpServletRequest req) {
        try {
            req.setAttribute("sucursales", sucursalDAO.listar());
        } catch (RuntimeException e) {
            req.setAttribute("sucursales", Collections.emptyList());
        }
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }
}
