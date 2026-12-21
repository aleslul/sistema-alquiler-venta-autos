package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.modelo.Marca;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/marcas")
public class MarcaServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/marca/listar.jsp";
    private static final String VISTA_FORM   = "/WEB-INF/views/marca/formulario.jsp";

    private final MarcaDAO marcaDAO = new MarcaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo"  -> mostrarFormulario(req, res, new Marca(), null);
            case "editar" -> editar(req, res);
            default       -> listar(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");

        if ("guardar".equals(accion)) {
            guardar(req, res);
        } else if ("estado".equals(accion)) {
            cambiarEstado(req, res);
        } else {
            redirigir(req, res);
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        moverFlash(req);
        try {
            req.setAttribute("marcas", marcaDAO.listar());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar las marcas: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Marca m = marcaDAO.obtenerPorId(id);
            if (m == null) {
                guardarFlash(req, "error", "La marca solicitada no existe.");
                redirigir(req, res);
                return;
            }
            mostrarFormulario(req, res, m, null);
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "ID de marca no válido.");
            redirigir(req, res);
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "Error al obtener la marca: " + causaRaiz(e));
            redirigir(req, res);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Marca m = new Marca();

        String id = req.getParameter("marcaId");
        if (id != null && !id.isBlank()) {
            try {
                m.setMarcaId(Integer.parseInt(id));
            } catch (NumberFormatException e) {
                errores.add("ID de marca inválido.");
            }
        }

        String nombre = req.getParameter("nombre");
        m.setNombre(nombre == null ? "" : nombre.trim());

        if (m.getNombre().isEmpty()) {
            errores.add("El nombre de la marca es obligatorio.");
        } else if (m.getNombre().length() > 50) {
            errores.add("El nombre no debe superar los 50 caracteres.");
        } else {
            try {
                if (marcaDAO.existeNombre(m.getNombre(), m.getMarcaId())) {
                    errores.add("Ya existe una marca registrada con el nombre '" + m.getNombre() + "'.");
                }
            } catch (PersistenceException e) {
                errores.add("No se pudo validar el nombre en la base de datos: " + causaRaiz(e));
            }
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, m, errores);
            return;
        }

        try {
            if (m.getMarcaId() > 0) {
                marcaDAO.actualizar(m);
                guardarFlash(req, "mensaje", "Marca actualizada correctamente.");
            } else {
                marcaDAO.insertar(m);
                guardarFlash(req, "mensaje", "Marca registrada correctamente.");
            }
            redirigir(req, res);
        } catch (PersistenceException e) {
            errores.add("No se pudo guardar la marca: " + causaRaiz(e));
            mostrarFormulario(req, res, m, errores);
        }
    }

    private void cambiarEstado(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean activo = Boolean.parseBoolean(req.getParameter("activo"));
            marcaDAO.cambiarEstado(id, activo);
            guardarFlash(req, "mensaje", activo ? "Marca activada correctamente." : "Marca desactivada correctamente.");
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "ID de marca no válido.");
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "No se pudo cambiar el estado: " + causaRaiz(e));
        }
        redirigir(req, res);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   Marca marca, List<String> errores)
            throws ServletException, IOException {
        req.setAttribute("marca", marca);
        req.setAttribute("errores", errores);
        req.getRequestDispatcher(VISTA_FORM).forward(req, res);
    }

    private String causaRaiz(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.getMessage();
    }

    private void guardarFlash(HttpServletRequest req, String tipo, String msg) {
        req.getSession().setAttribute(tipo, msg);
    }

    private void moverFlash(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return;
        for (String k : new String[]{"mensaje", "error"}) {
            Object v = s.getAttribute(k);
            if (v != null) {
                req.setAttribute(k, v);
                s.removeAttribute(k);
            }
        }
    }

    private void redirigir(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/marcas");
    }
}