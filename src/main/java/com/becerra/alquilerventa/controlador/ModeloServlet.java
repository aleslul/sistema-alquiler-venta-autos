package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.ModeloDAO;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.dao.impl.ModeloDAOImpl;
import com.becerra.alquilerventa.modelo.Modelo;
import com.becerra.alquilerventa.servicio.CatalogoCacheServicio;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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
        FlashUtil.mover(req);
        try {
            req.setAttribute("modelos", modeloDAO.listar());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los modelos."));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Modelo m = modeloDAO.obtenerPorId(id);
            if (m == null) {
                FlashUtil.guardarError(req, "El modelo solicitado no existe.");
                redirigir(req, res);
                return;
            }
            mostrarFormulario(req, res, m, null);
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "ID de modelo no válido.");
            redirigir(req, res);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "Error al obtener el modelo."));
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
            } catch (RuntimeException e) {
                errores.add(ErroresUtil.manejar(e, "No se pudo validar el modelo en la base de datos."));
            }
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, m, errores);
            return;
        }

        try {
            if (m.getModeloId() > 0) {
                modeloDAO.actualizar(m);
                FlashUtil.guardarMensaje(req, "Modelo actualizado correctamente.");
            } else {
                modeloDAO.insertar(m);
                FlashUtil.guardarMensaje(req, "Modelo registrado correctamente.");
            }
            CatalogoCacheServicio.invalidar();
            redirigir(req, res);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo guardar el modelo."));
            mostrarFormulario(req, res, m, errores);
        }
    }

    private void cambiarEstado(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean activo = Boolean.parseBoolean(req.getParameter("activo"));
            modeloDAO.cambiarEstado(id, activo);
            CatalogoCacheServicio.invalidar();
            FlashUtil.guardarMensaje(req, activo ? "Modelo activado correctamente." : "Modelo desactivado correctamente.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "ID de modelo no válido.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "No se pudo cambiar el estado del modelo."));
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
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar las marcas activas."));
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

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private void redirigir(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/modelos");
    }
}
