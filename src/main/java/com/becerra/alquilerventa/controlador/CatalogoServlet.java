package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.CatalogoDAO;
import com.becerra.alquilerventa.dao.CategoriaDAO;
import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.VehiculoDAO;
import com.becerra.alquilerventa.dao.impl.CatalogoDAOImpl;
import com.becerra.alquilerventa.dao.impl.CategoriaDAOImpl;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.dao.impl.VehiculoDAOImpl;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;

@WebServlet("/catalogo")
public class CatalogoServlet extends HttpServlet {

    private static final String VISTA_CATALOGO = "/WEB-INF/views/catalogo/catalogo.jsp";

    private final CatalogoDAO catalogoDAO   = new CatalogoDAOImpl();
    private final VehiculoDAO vehiculoDAO   = new VehiculoDAOImpl();
    private final CategoriaDAO categoriaDAO = new CategoriaDAOImpl();
    private final MarcaDAO marcaDAO         = new MarcaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String modo = req.getParameter("modo");
        if (!"venta".equalsIgnoreCase(modo)) {
            modo = "alquiler";
        } else {
            modo = "venta";
        }
        req.setAttribute("modo", modo);

        // 1. Cargar combos de filtros (solo registros activos)
        try {
            req.setAttribute("sucursales", vehiculoDAO.listarSucursalesActivas());
            req.setAttribute("categorias", categoriaDAO.listarActivas());
            req.setAttribute("tiposTransmision", vehiculoDAO.listarTiposTransmision());
            req.setAttribute("tiposCombustible", vehiculoDAO.listarTiposCombustible());
            if ("venta".equals(modo)) {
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

        // 3. Ejecutar búsqueda según la pestaña activa
        if ("venta".equals(modo)) {
            buscarVenta(req, sucursalId, categoriaId, tipoTransmisionId, tipoCombustibleId);
        } else {
            buscarAlquiler(req, sucursalId, categoriaId, tipoTransmisionId, tipoCombustibleId);
        }

        req.getRequestDispatcher(VISTA_CATALOGO).forward(req, res);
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

    private String causaRaiz(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.getMessage();
    }
}