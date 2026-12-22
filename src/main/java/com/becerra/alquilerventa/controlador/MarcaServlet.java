package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.modelo.Marca;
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
        FlashUtil.mover(req);
        try {
            req.setAttribute("marcas", marcaDAO.listar());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar las marcas."));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Marca m = marcaDAO.obtenerPorId(id);
            if (m == null) {
                FlashUtil.guardarError(req, "La marca solicitada no existe.");
                redirigir(req, res);
                return;
            }
            mostrarFormulario(req, res, m, null);
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "ID de marca no válido.");
            redirigir(req, res);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "Error al obtener la marca."));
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
            } catch (RuntimeException e) {
                errores.add(ErroresUtil.manejar(e, "No se pudo validar el nombre en la base de datos."));
            }
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, m, errores);
            return;
        }

        try {
            if (m.getMarcaId() > 0) {
                marcaDAO.actualizar(m);
                FlashUtil.guardarMensaje(req, "Marca actualizada correctamente.");
            } else {
                marcaDAO.insertar(m);
                FlashUtil.guardarMensaje(req, "Marca registrada correctamente.");
            }
            CatalogoCacheServicio.invalidar();
            redirigir(req, res);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo guardar la marca."));
            mostrarFormulario(req, res, m, errores);
        }
    }

    private void cambiarEstado(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            boolean activo = Boolean.parseBoolean(req.getParameter("activo"));
            marcaDAO.cambiarEstado(id, activo);
            CatalogoCacheServicio.invalidar();
            FlashUtil.guardarMensaje(req, activo ? "Marca activada correctamente." : "Marca desactivada correctamente.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "ID de marca no válido.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "No se pudo cambiar el estado de la marca."));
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

    private void redirigir(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/marcas");
    }
}
