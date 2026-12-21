package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.ModeloDAO;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.dao.impl.ModeloDAOImpl;
import com.becerra.alquilerventa.modelo.Modelo;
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

@WebServlet("/modelos")
public class ModeloServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/modelo/listar.jsp";
    private static final String VISTA_FORM   = "/WEB-INF/views/modelo/formulario.jsp";

    private final ModeloDAO modeloDAO = new ModeloDAOImpl();
    private final MarcaDAO marcaDAO   = new MarcaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo"  -> mostrarFormulario(req, res, new Modelo(), null);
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
            req.setAttribute("modelos", modeloDAO.listar());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar los modelos: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Modelo m = modeloDAO.obtenerPorId(id);
            if (m == null) {
                guardarFlash(req, "error", "El modelo solicitado no existe.");
                redirigir(req, res);
                return;
            }
            mostrarFormulario(req, res, m, null);
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "ID de modelo no válido.");
            redirigir(req, res);
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "Error al obtener el modelo: " + causaRaiz(e));
            redirigir(req, res);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Modelo m = leerFormulario(req, errores);

        if (m.getMarcaId() > 0 && !m.getNombre().isEmpty()) {
            try {
                if (modeloDAO.existeNombre(m.getMarcaId(), m.getNombre(), m.getModeloId())) {
                    errores.add("Ya existe el modelo '" + m.getNombre() + "' registrado para la marca seleccionada.");
                }
            } catch (PersistenceException e) {
                errores.add("No se pudo validar el modelo en la base de datos: " + causaRaiz(e));
            }
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, m, errores);
            return;
        }

        try {
            if (m.getModeloId() > 0) {
                modeloDAO.actualizar(m);
                guardarFlash(req, "mensaje", "Modelo actualizado correctamente.");
            } else {
                modeloDAO.insertar(m);
                guardarFlash(req, "mensaje", "Modelo registrado correctamente.");
            }
            redirigir(req, res);
        } catch (PersistenceException e) {
            errores.add("No se pudo guardar el modelo: " + causaRaiz(e));
            mostrarFormulario(req, res, m, errores);
        }
    }

    private void cambiarEstado(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean activo = Boolean.parseBoolean(req.getParameter("activo"));
            modeloDAO.cambiarEstado(id, activo);
            guardarFlash(req, "mensaje", activo ? "Modelo activado correctamente." : "Modelo desactivado correctamente.");
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "ID de modelo no válido.");
        } catch (PersistenceException e) {
            // Muestra limpio el mensaje del trigger trg_Modelo_ValidarDesactivacion
            guardarFlash(req, "error", causaRaiz(e));
        }
        redirigir(req, res);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   Modelo modelo, List<String> errores)
            throws ServletException, IOException {
        req.setAttribute("modelo", modelo);
        req.setAttribute("errores", errores);
        try {
            req.setAttribute("marcas", marcaDAO.listarActivas());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar las marcas activas: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_FORM).forward(req, res);
    }

    private Modelo leerFormulario(HttpServletRequest req, List<String> errores) {
        Modelo m = new Modelo();

        String id = req.getParameter("modeloId");
        if (id != null && !id.isBlank()) {
            try {
                m.setModeloId(Integer.parseInt(id));
            } catch (NumberFormatException e) {
                errores.add("ID de modelo inválido.");
            }
        }

        try {
            m.setMarcaId(Integer.parseInt(texto(req, "marcaId")));
            if (m.getMarcaId() <= 0) errores.add("Seleccione una marca.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una marca válida.");
        }

        m.setNombre(texto(req, "nombre"));
        if (m.getNombre().isEmpty()) {
            errores.add("El nombre del modelo es obligatorio.");
        } else if (m.getNombre().length() > 50) {
            errores.add("El nombre del modelo no debe superar los 50 caracteres.");
        }

        return m;
    }

    private String causaRaiz(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.getMessage();
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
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
        res.sendRedirect(req.getContextPath() + "/modelos");
    }
}