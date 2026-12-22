package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.AutoservicioDAO;
import com.becerra.alquilerventa.dao.CatalogoDAO;
import com.becerra.alquilerventa.dao.CategoriaDAO;
import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.ReservaAlquilerDAO;
import com.becerra.alquilerventa.dao.SeguroDAO;
import com.becerra.alquilerventa.dao.VehiculoDAO;
import com.becerra.alquilerventa.dao.impl.AutoservicioDAOImpl;
import com.becerra.alquilerventa.dao.impl.CatalogoDAOImpl;
import com.becerra.alquilerventa.dao.impl.CategoriaDAOImpl;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.dao.impl.ReservaAlquilerDAOImpl;
import com.becerra.alquilerventa.dao.impl.SeguroDAOImpl;
import com.becerra.alquilerventa.dao.impl.VehiculoDAOImpl;
import com.becerra.alquilerventa.modelo.AccesorioDisponible;
import com.becerra.alquilerventa.modelo.Vehiculo;
import com.becerra.alquilerventa.modelo.VehiculoImagen;
import com.becerra.alquilerventa.servicio.CheckoutCalculoServicio;
import com.becerra.alquilerventa.servicio.CheckoutValidacionServicio;
import com.becerra.alquilerventa.util.IntegracionModulos;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

@WebServlet({"/catalogo", "/catalogo/alquiler", "/catalogo/venta", "/catalogo/vehiculo/*"})
public class CatalogoServlet extends HttpServlet {

    private static final String VISTA_ALQUILER = "/WEB-INF/views/catalogo/alquiler.jsp";
    private static final String VISTA_VENTA    = "/WEB-INF/views/catalogo/venta.jsp";
    private static final String VISTA_DETALLE  = "/WEB-INF/views/catalogo/detalle.jsp";
    private static final ObjectMapper JSON     = new ObjectMapper();

    private final CatalogoDAO catalogoDAO         = new CatalogoDAOImpl();
    private final VehiculoDAO vehiculoDAO         = new VehiculoDAOImpl();
    private final CategoriaDAO categoriaDAO       = new CategoriaDAOImpl();
    private final MarcaDAO marcaDAO               = new MarcaDAOImpl();
    private final SeguroDAO seguroDAO             = new SeguroDAOImpl();
    private final ReservaAlquilerDAO alquilerDAO  = new ReservaAlquilerDAOImpl();
    private final AutoservicioDAO autoservicioDAO = new AutoservicioDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String accion = req.getParameter("accion");
        if ("imagenes".equalsIgnoreCase(accion)) {
            responderImagenesJson(req, res);
            return;
        }
        if ("accesorios".equalsIgnoreCase(accion)) {
            responderAccesoriosJson(req, res);
            return;
        }

        String path = req.getServletPath();
        if ("/catalogo/vehiculo".equals(path)) {
            mostrarDetalleVehiculo(req, res);
            return;
        }
        String modoParam = req.getParameter("modo");
        boolean esVenta = "/catalogo/venta".equals(path) || "venta".equalsIgnoreCase(modoParam);
        String modo = esVenta ? "venta" : "alquiler";
        req.setAttribute("modo", modo);
        if ("salida".equalsIgnoreCase(req.getParameter("motivo"))) {
            req.setAttribute("aviso", "Cerraste sesión correctamente.");
        }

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

    private void responderAccesoriosJson(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");

        Integer sucId = enteroOpcional(req, "sucursalId");
        LocalDateTime rec = parseFechaHoraOpcional(req, "fechaRecogida");
        LocalDateTime dev = parseFechaHoraOpcional(req, "fechaDevolucion");
        if (rec == null || dev == null || !dev.isAfter(rec)) {
            rec = LocalDate.now().plusDays(1).atTime(10, 0);
            dev = rec.plusDays(2);
        }

        List<AccesorioDisponible> lista = Collections.emptyList();
        if (sucId != null && sucId > 0) {
            try {
                lista = alquilerDAO.accesoriosDisponibles(sucId, rec, dev);
            } catch (RuntimeException ignored) {
                lista = Collections.emptyList();
            }
        }
        try (PrintWriter out = res.getWriter()) {
            out.write(JSON.writeValueAsString(lista));
        }
    }

    private void mostrarDetalleVehiculo(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        String token = (pathInfo != null && pathInfo.length() > 1) ? pathInfo.substring(1).trim() : texto(req, "v");
        Integer vehiculoId = CheckoutValidacionServicio.resolverVehiculoId(token);
        if (vehiculoId == null || vehiculoId <= 0) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Vehiculo v;
        List<VehiculoImagen> imagenes = Collections.emptyList();
        try {
            v = vehiculoDAO.obtenerPorId(vehiculoId);
            if (v == null) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            // Nunca exponer VIN/Identificador privado en la vista pública
            v.setIdentificador(null);
            imagenes = vehiculoDAO.listarImagenes(vehiculoId);
        } catch (RuntimeException e) {
            req.setAttribute("error", "No se pudo cargar el detalle del vehículo: " + causaRaiz(e));
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        req.setAttribute("vehiculo", v);
        req.setAttribute("vehiculoToken", v.getToken());
        req.setAttribute("imagenes", imagenes);
        req.setAttribute("esDisponible", "Disponible".equalsIgnoreCase(v.getNombreEstado()));

        if (v.isAlquiler()) {
            LocalDateTime defaultRec = LocalDate.now().plusDays(1).atTime(10, 0);
            LocalDateTime defaultDev = defaultRec.plusDays(2);
            LocalDateTime rec = parseFechaHoraOpcional(req, "fechaRecogida");
            LocalDateTime dev = parseFechaHoraOpcional(req, "fechaDevolucion");
            if (rec == null || dev == null || !dev.isAfter(rec)) {
                rec = defaultRec;
                dev = defaultDev;
            }

            Integer sucParam = enteroOpcional(req, "sucursalRecogidaId");
            int sucursalRecogidaId = (sucParam != null && sucParam > 0) ? sucParam : v.getSucursalActualId();
            long dias = CheckoutCalculoServicio.calcularDiasAlquiler(rec, dev);

            BigDecimal tarifaEfectiva = v.getTarifaDiariaEspecifica();
            BigDecimal deposito = v.getDepositoGarantiaBase();
            try {
                AutoservicioDAO.VehiculoAlquilerCheckout chk = autoservicioDAO.obtenerVehiculoAlquilerDisponible(vehiculoId);
                if (chk != null) {
                    if (chk.tarifaDiaria() != null) tarifaEfectiva = chk.tarifaDiaria();
                    if (chk.depositoGarantia() != null) deposito = chk.depositoGarantia();
                }
                req.setAttribute("sucursales", alquilerDAO.listarSucursales());
                req.setAttribute("seguros", seguroDAO.listar());
                req.setAttribute("accesorios", alquilerDAO.accesoriosDisponibles(sucursalRecogidaId, rec, dev));
            } catch (RuntimeException e) {
                req.setAttribute("error", "Algunos complementos no pudieron cargarse: " + causaRaiz(e));
                req.setAttribute("sucursales", Collections.emptyList());
                req.setAttribute("seguros", Collections.emptyList());
                req.setAttribute("accesorios", Collections.emptyList());
            }

            req.setAttribute("tarifaDiariaEfectiva", tarifaEfectiva != null ? tarifaEfectiva : BigDecimal.ZERO);
            req.setAttribute("depositoGarantia", deposito != null ? deposito : BigDecimal.ZERO);
            req.setAttribute("fFechaRecogida", rec.toString());
            req.setAttribute("fFechaDevolucion", dev.toString());
            req.setAttribute("fSucursalRecogidaId", sucursalRecogidaId);
            req.setAttribute("diasEstimados", dias);
        } else if (v.isVenta()) {
            BigDecimal precio = v.getPrecioVenta() != null ? v.getPrecioVenta() : BigDecimal.ZERO;
            BigDecimal separacion = CheckoutCalculoServicio.calcularCuotaSeparacionVenta(precio);
            BigDecimal saldo = CheckoutCalculoServicio.calcularSaldoVenta(precio, separacion);
            req.setAttribute("porcentajeSeparacion",
                    IntegracionModulos.PORCENTAJE_SEPARACION_VENTA_WEB.multiply(new BigDecimal("100")).intValue());
            req.setAttribute("minimoSeparacion", IntegracionModulos.MONTO_MINIMO_SEPARACION_VENTA_WEB);
            req.setAttribute("cuotaSeparacion", separacion);
            req.setAttribute("saldoPendiente", saldo);
        }

        req.getRequestDispatcher(VISTA_DETALLE).forward(req, res);
    }

    private LocalDateTime parseFechaHoraOpcional(HttpServletRequest req, String nombre) {
        String txt = texto(req, nombre);
        if (txt.isEmpty()) return null;
        try {
            return LocalDateTime.parse(txt);
        } catch (DateTimeParseException e) {
            return null;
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
        req.setAttribute("porcentajeSeparacion",
                IntegracionModulos.PORCENTAJE_SEPARACION_VENTA_WEB.multiply(new java.math.BigDecimal("100")).intValue());
        req.setAttribute("minimoSeparacion", IntegracionModulos.MONTO_MINIMO_SEPARACION_VENTA_WEB);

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
