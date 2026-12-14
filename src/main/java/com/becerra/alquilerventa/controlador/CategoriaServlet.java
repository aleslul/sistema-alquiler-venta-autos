package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.CategoriaDAO;
import com.becerra.alquilerventa.dao.impl.CategoriaDAOImpl;
import com.becerra.alquilerventa.modelo.Categoria;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/categorias")
public class CategoriaServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/categoria/listar.jsp";
    private static final String VISTA_FORM   = "/WEB-INF/views/categoria/formulario.jsp";

    private final CategoriaDAO categoriaDAO = new CategoriaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo"  -> mostrarFormulario(req, res, new Categoria(), null);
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
            req.setAttribute("categorias", categoriaDAO.listar());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar las categorías: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Categoria c = categoriaDAO.obtenerPorId(id);
            if (c == null) {
                guardarFlash(req, "error", "La categoría solicitada no existe.");
                redirigir(req, res);
                return;
            }
            mostrarFormulario(req, res, c, null);
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "ID de categoría no válido.");
            redirigir(req, res);
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "Error al obtener la categoría: " + causaRaiz(e));
            redirigir(req, res);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Categoria c = leerFormulario(req, errores);

        try {
            if (!c.getNombre().isEmpty() && categoriaDAO.existeNombre(c.getNombre(), c.getCategoriaId())) {
                errores.add("Ya existe una categoría registrada con el nombre '" + c.getNombre() + "'.");
            }
        } catch (PersistenceException e) {
            errores.add("No se pudo validar el nombre en la base de datos: " + causaRaiz(e));
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, c, errores);
            return;
        }

        try {
            if (c.getCategoriaId() > 0) {
                categoriaDAO.actualizar(c);
                guardarFlash(req, "mensaje", "Categoría actualizada correctamente.");
            } else {
                categoriaDAO.insertar(c);
                guardarFlash(req, "mensaje", "Categoría registrada correctamente.");
            }
            redirigir(req, res);
        } catch (PersistenceException e) {
            errores.add("No se pudo guardar la categoría: " + causaRaiz(e));
            mostrarFormulario(req, res, c, errores);
        }
    }

    private void cambiarEstado(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            int nuevoEstadoId = Integer.parseInt(req.getParameter("estadoCategoriaId"));
            categoriaDAO.cambiarEstado(id, nuevoEstadoId);
            guardarFlash(req, "mensaje", nuevoEstadoId == 1 ? "Categoría activada correctamente." : "Categoría desactivada correctamente.");
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "Parámetros de estado no válidos.");
        } catch (PersistenceException e) {
            // Muestra limpio el mensaje del trigger trg_Categoria_ValidarDesactivacion
            guardarFlash(req, "error", causaRaiz(e));
        }
        redirigir(req, res);
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   Categoria categoria, List<String> errores)
            throws ServletException, IOException {
        req.setAttribute("categoria", categoria);
        req.setAttribute("errores", errores);
        try {
            req.setAttribute("estadosCategoria", categoriaDAO.listarEstados());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar los estados: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_FORM).forward(req, res);
    }

    private Categoria leerFormulario(HttpServletRequest req, List<String> errores) {
        Categoria c = new Categoria();

        String id = req.getParameter("categoriaId");
        if (id != null && !id.isBlank()) {
            try {
                c.setCategoriaId(Integer.parseInt(id));
            } catch (NumberFormatException e) {
                errores.add("ID de categoría inválido.");
            }
        }

        c.setNombre(texto(req, "nombre"));
        if (c.getNombre().isEmpty()) {
            errores.add("El nombre de la categoría es obligatorio.");
        } else if (c.getNombre().length() > 100) {
            errores.add("El nombre no debe superar los 100 caracteres.");
        }

        try {
            c.setEstadoCategoriaId(Integer.parseInt(texto(req, "estadoCategoriaId")));
            if (c.getEstadoCategoriaId() <= 0) errores.add("Seleccione un estado.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un estado válido.");
        }

        try {
            c.setTarifaDiariaBase(new BigDecimal(texto(req, "tarifaDiariaBase")));
            if (c.getTarifaDiariaBase().compareTo(BigDecimal.ZERO) <= 0) {
                errores.add("La tarifa diaria base debe ser mayor que 0.");
            }
        } catch (NumberFormatException e) {
            errores.add("Ingrese una tarifa diaria base válida.");
        }

        try {
            c.setCapacidadMaletas(Integer.parseInt(texto(req, "capacidadMaletas")));
            if (c.getCapacidadMaletas() < 0) {
                errores.add("La capacidad de maletas no puede ser negativa.");
            }
        } catch (NumberFormatException e) {
            errores.add("La capacidad de maletas debe ser un número entero.");
        }

        return c;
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
        res.sendRedirect(req.getContextPath() + "/categorias");
    }
}