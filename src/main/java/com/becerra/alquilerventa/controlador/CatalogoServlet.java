package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.CatalogoDAO;
import com.becerra.alquilerventa.dao.CategoriaDAO;
import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.VehiculoDAO;
import com.becerra.alquilerventa.dao.impl.CatalogoDAOImpl;
import com.becerra.alquilerventa.dao.impl.CategoriaDAOImpl;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.dao.impl.VehiculoDAOImpl;
import com.becerra.alquilerventa.modelo.VehiculoImagen;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

@WebServlet({"/catalogo", "/catalogo/alquiler", "/catalogo/venta"})
public class CatalogoServlet extends HttpServlet {

    private static final String VISTA_ALQUILER = "/WEB-INF/views/catalogo/alquiler.jsp";
    private static final String VISTA_VENTA    = "/WEB-INF/views/catalogo/venta.jsp";

    private final CatalogoDAO catalogoDAO   = new CatalogoDAOImpl();
    private final VehiculoDAO vehiculoDAO   = new VehiculoDAOImpl();
    private final CategoriaDAO categoriaDAO = new CategoriaDAOImpl();
    private final MarcaDAO marcaDAO         = new MarcaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // Endpoint JSON para el carrusel del modal de detalle del vehículo
        if ("imagenes".equalsIgnoreCase(req.getParameter("accion"))) {
            responderImagenesJson(req, res);
            return;
        }

        String path = req.getServletPath();
        String modoParam = req.getParameter("modo");
        boolean esVenta = "/catalogo/venta".equals(path) || "venta".equalsIgnoreCase(modoParam);
        String modo = esVenta ? "venta" : "alquiler";
        req.setAttribute("modo", modo);

        // 1. Cargar combos de filtros (solo registros activos)
        try {
            req.setAttribute("sucursales", vehiculoDAO.listarSucursalesActivas());
            req.setAttribute("categorias", categoriaDAO.listarActivas());
            req.setAttribute("tiposTransmision", vehiculoDAO.listarTiposTransmision());
            req.setAttribute("tiposCombustible", vehiculoDAO.listarTiposCombustible());
            if (esVenta) {
                req.setAttribute("marcas", marcaDAO.listarActivas());
                req.setAttribute("condicionesVehiculo", vehiculoDAO.listarCondicionesVehiculo());
            }
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar los filtros del catálogo: " + causaRaiz(e));
        }

        // 2. Leer filtros comunes y conservarlos en la vista
        Integer sucursalId        = enteroOpcional(req, "sucursalId");
        Integer categoriaId       = enteroOpcional(req, "categoriaId");
        Integer tipoTransmisionId = enteroOpcional(req, "tipoTransmisionId");
        Integer tipoCombustibleId = enteroOpcional(req, "tipoCombustibleId");

        req.setAttribute("fSucursalId", sucursalId);
        req.setAttribute("fCategoriaId", categoriaId);
        req.setAttribute("fTipoTransmisionId", tipoTransmisionId);
        req.setAttribute("fTipoCombustibleId", tipoCombustibleId);

        // 3. Ejecutar búsqueda y despachar a la vista dedicada de cada modalidad
        if (esVenta) {
            buscarVenta(req, sucursalId, categoriaId, tipoTransmisionId, tipoCombustibleId);
            req.getRequestDispatcher(VISTA_VENTA).forward(req, res);
        } else {
            buscarAlquiler(req, sucursalId, categoriaId, tipoTransmisionId, tipoCombustibleId);
            req.getRequestDispatcher(VISTA_ALQUILER).forward(req, res);
        }
    }

    private void responderImagenesJson(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");

        Integer vehiculoId = enteroOpcional(req, "id");
        List<VehiculoImagen> imagenes = Collections.emptyList();
        if (vehiculoId != null) {
            try {
                imagenes = vehiculoDAO.listarImagenes(vehiculoId);
            } catch (PersistenceException ignored) {
                imagenes = Collections.emptyList();
            }
        }

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < imagenes.size(); i++) {
            VehiculoImagen img = imagenes.get(i);
            if (i > 0) json.append(',');
            json.append("{\"id\":").append(img.getVehiculoImagenId())
                .append(",\"url\":\"").append(escaparJson(img.getUrl())).append('"')
                .append(",\"esPrincipal\":").append(img.isEsPrincipal())
                .append('}');
        }
        json.append(']');

        try (PrintWriter out = res.getWriter()) {
            out.write(json.toString());
        }
    }

    private void buscarAlquiler(HttpServletRequest req,
                                Integer sucursalId,
                                Integer categoriaId,
                                Integer tipoTransmisionId,
                                Integer tipoCombustibleId) {

        String fRecogidaTxt   = texto(req, "fechaRecogida");
        String fDevolucionTxt = texto(req, "fechaDevolucion");
        req.setAttribute("fFechaRecogida", fRecogidaTxt);
        req.setAttribute("fFechaDevolucion", fDevolucionTxt);

        LocalDateTime fechaRecogida   = null;
        LocalDateTime fechaDevolucion = null;

        boolean tieneRecogida   = !fRecogidaTxt.isEmpty();
        boolean tieneDevolucion = !fDevolucionTxt.isEmpty();

        if (tieneRecogida ^ tieneDevolucion) {
            req.setAttribute("error", "Para verificar disponibilidad por fechas, ingrese tanto la fecha de recogida como la de devolución.");
            req.setAttribute("vehiculosAlquiler", Collections.emptyList());
            return;
        }

        if (tieneRecogida && tieneDevolucion) {
            try {
                fechaRecogida   = LocalDateTime.parse(fRecogidaTxt);
                fechaDevolucion = LocalDateTime.parse(fDevolucionTxt);
            } catch (DateTimeParseException e) {
                req.setAttribute("error", "El formato de las fechas seleccionadas no es válido.");
                req.setAttribute("vehiculosAlquiler", Collections.emptyList());
                return;
            }

            if (!fechaDevolucion.isAfter(fechaRecogida)) {
                req.setAttribute("error", "La fecha de devolución debe ser posterior a la fecha de recogida.");
                req.setAttribute("vehiculosAlquiler", Collections.emptyList());
                return;
            }

            // Calcula días estimados (redondeando hacia arriba bloques de 24 h, mínimo 1 día)
            long minutos = Duration.between(fechaRecogida, fechaDevolucion).toMinutes();
            long diasEstimados = Math.max(1L, (long) Math.ceil(minutos / 1440.0));
            req.setAttribute("diasEstimados", diasEstimados);
        }

        try {
            req.setAttribute("vehiculosAlquiler", catalogoDAO.buscarAlquiler(
                    sucursalId, fechaRecogida, fechaDevolucion,
                    categoriaId, tipoTransmisionId, tipoCombustibleId
            ));
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudo consultar la disponibilidad de alquiler: " + causaRaiz(e));
            req.setAttribute("vehiculosAlquiler", Collections.emptyList());
        }
    }

    private void buscarVenta(HttpServletRequest req,
                             Integer sucursalId,
                             Integer categoriaId,
                             Integer tipoTransmisionId,
                             Integer tipoCombustibleId) {

        Integer marcaId             = enteroOpcional(req, "marcaId");
        Integer condicionVehiculoId = enteroOpcional(req, "condicionVehiculoId");

        req.setAttribute("fMarcaId", marcaId);
        req.setAttribute("fCondicionVehiculoId", condicionVehiculoId);

        try {
            req.setAttribute("vehiculosVenta", catalogoDAO.buscarVenta(
                    sucursalId, categoriaId, marcaId,
                    condicionVehiculoId, tipoTransmisionId, tipoCombustibleId
            ));
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudo cargar el catálogo de venta: " + causaRaiz(e));
            req.setAttribute("vehiculosVenta", Collections.emptyList());
        }
    }

    // ===================== MÉTODOS DE APOYO =====================

    private Integer enteroOpcional(HttpServletRequest req, String nombre) {
        String v = texto(req, nombre);
        if (v.isEmpty()) return null;
        try {
            int n = Integer.parseInt(v);
            return n > 0 ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private String escaparJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "");
    }

    private String causaRaiz(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.getMessage();
    }
}
