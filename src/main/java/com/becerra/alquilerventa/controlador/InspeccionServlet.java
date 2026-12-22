package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.InspeccionDAO;
import com.becerra.alquilerventa.dao.InspeccionDAO.InspeccionPendienteOpcion;
import com.becerra.alquilerventa.dao.InspeccionDAO.TrabajadorContexto;
import com.becerra.alquilerventa.dao.SucursalDAO;
import com.becerra.alquilerventa.dao.impl.InspeccionDAOImpl;
import com.becerra.alquilerventa.dao.impl.SucursalDAOImpl;
import com.becerra.alquilerventa.modelo.Inspeccion;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import com.becerra.alquilerventa.util.Pagina;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/inspecciones")
public class InspeccionServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/inspeccion/listar.jsp";
    private static final String VISTA_FORM   = "/WEB-INF/views/inspeccion/formulario.jsp";
    private static final String FLASH_SUGERIR_INCIDENCIA = "sugerirIncidenciaDetalleId";
    private static final int TAMANO_PAGINA = 15;

    private final InspeccionDAO inspeccionDAO = new InspeccionDAOImpl();
    private final SucursalDAO sucursalDAO     = new SucursalDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if (accion == null) accion = "listar";

        if ("nuevo".equals(accion)) {
            mostrarFormulario(req, res, new Inspeccion(), null);
        } else {
            listar(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");

        if ("guardar".equals(accion)) {
            guardar(req, res);
        } else {
            redirigir(req, res);
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        FlashUtil.mover(req, FLASH_SUGERIR_INCIDENCIA);

        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        boolean esAdmin = usuario != null && usuario.isAdmin();

        String q = texto(req, "q");
        Integer tipoId = enteroOpcional(req, "tipoId");
        Integer resultadoId = enteroOpcional(req, "resultadoId");
        LocalDate desde = fechaOpcional(req, "desde");
        LocalDate hasta = fechaOpcional(req, "hasta");
        int paginaNum = Math.max(1, entero(req, "pagina"));

        Integer sucursalFiltro = null;
        String sucursalUsuarioNombre = null;

        try {
            if (esAdmin) {
                sucursalFiltro = enteroOpcional(req, "sucursalId");
                req.setAttribute("sucursales", sucursalDAO.listar());
            } else {
                TrabajadorContexto ctx = (usuario != null && usuario.getId() != null)
                        ? inspeccionDAO.obtenerContextoTrabajador(usuario.getId())
                        : null;
                if (ctx == null || ctx.sucursalId() <= 0) {
                    req.setAttribute("error", "No se pudo verificar la sucursal asignada a tu cuenta de trabajador.");
                    req.setAttribute("pagina", Pagina.of(List.of(), 1, TAMANO_PAGINA, 0));
                    req.setAttribute("inspecciones", List.of());
                    req.setAttribute("esAdmin", false);
                    req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
                    return;
                }
                sucursalFiltro = ctx.sucursalId();
                sucursalUsuarioNombre = ctx.nombreSucursal();
            }

            Pagina<Inspeccion> pagina = inspeccionDAO.listarPaginado(
                    q, tipoId, resultadoId, desde, hasta, sucursalFiltro, paginaNum, TAMANO_PAGINA
            );

            req.setAttribute("pagina", pagina);
            req.setAttribute("inspecciones", pagina.elementos());
            req.setAttribute("tiposInspeccion", inspeccionDAO.listarTiposInspeccion());
            req.setAttribute("resultadosInspeccion", inspeccionDAO.listarResultadosInspeccion());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar las inspecciones."));
            req.setAttribute("pagina", Pagina.of(List.of(), 1, TAMANO_PAGINA, 0));
            req.setAttribute("inspecciones", List.of());
        }

        req.setAttribute("esAdmin", esAdmin);
        req.setAttribute("sucursalUsuarioNombre", sucursalUsuarioNombre);
        req.setAttribute("filtroQ", q);
        req.setAttribute("filtroTipoId", tipoId);
        req.setAttribute("filtroResultadoId", resultadoId);
        req.setAttribute("filtroDesde", desde != null ? desde.toString() : "");
        req.setAttribute("filtroHasta", hasta != null ? hasta.toString() : "");
        req.setAttribute("filtroSucursalId", esAdmin ? sucursalFiltro : null);

        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        boolean esAdmin = usuario != null && usuario.isAdmin();

        List<String> errores = new ArrayList<>();
        Inspeccion ins = leerFormulario(req, esAdmin, usuario, errores);

        if (!esAdmin) {
            if (usuario == null || usuario.getId() == null) {
                errores.add("No se pudo identificar al inspector autenticado.");
            } else {
                TrabajadorContexto ctx = inspeccionDAO.obtenerContextoTrabajador(usuario.getId());
                if (ctx == null || ctx.sucursalId() <= 0) {
                    errores.add("No se pudo verificar la sucursal asignada a tu cuenta.");
                } else {
                    ins.setTrabajadorId(usuario.getId());
                }
            }
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, ins, errores);
            return;
        }

        try {
            inspeccionDAO.insertar(ins);
            Inspeccion creada = inspeccionDAO.obtenerPorId(ins.getInspeccionId());
            if (creada != null && creada.isSugiereIncidencia()) {
                FlashUtil.guardarAtributo(req, FLASH_SUGERIR_INCIDENCIA, creada.getDetalleAlquilerId());
                FlashUtil.guardarMensaje(req,
                        "Inspección #" + ins.getInspeccionId()
                        + " registrada. Como hubo observaciones o rechazo en la devolución, puedes registrar la incidencia correspondiente ahora.");
            } else {
                FlashUtil.guardarMensaje(req,
                        "Inspección #" + ins.getInspeccionId()
                        + " registrada correctamente. Kilometraje, estado del vehículo y movimiento de flota actualizados.");
            }
            redirigir(req, res);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo registrar la inspección."));
            mostrarFormulario(req, res, ins, errores);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   Inspeccion inspeccion, List<String> errores)
            throws ServletException, IOException {
        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        boolean esAdmin = usuario != null && usuario.isAdmin();

        req.setAttribute("inspeccion", inspeccion);
        req.setAttribute("errores", errores);
        req.setAttribute("esAdmin", esAdmin);

        try {
            Integer sucursalRestringida = null;
            if (esAdmin) {
                req.setAttribute("trabajadores", inspeccionDAO.listarTrabajadoresActivos());
            } else if (usuario != null && usuario.getId() != null) {
                TrabajadorContexto ctx = inspeccionDAO.obtenerContextoTrabajador(usuario.getId());
                if (ctx == null || ctx.sucursalId() <= 0) {
                    req.setAttribute("error", "No se pudo verificar la sucursal asignada a tu cuenta de trabajador.");
                } else {
                    sucursalRestringida = ctx.sucursalId();
                    inspeccion.setTrabajadorId(ctx.trabajadorId());
                    req.setAttribute("trabajadorFijo", ctx);
                }
            }

            if (inspeccion.getReservaId() > 0 && inspeccion.getVehiculoId() > 0) {
                InspeccionPendienteOpcion inicial = inspeccionDAO.obtenerPendientePorClave(
                        inspeccion.getReservaId(), inspeccion.getVehiculoId(), sucursalRestringida
                );
                req.setAttribute("pendienteInicial", inicial);
            }

            req.setAttribute("tiposInspeccion", inspeccionDAO.listarTiposInspeccion());
            req.setAttribute("nivelesCombustible", inspeccionDAO.listarNivelesCombustible());
            req.setAttribute("resultadosInspeccion", inspeccionDAO.listarResultadosInspeccion());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los catálogos del formulario."));
        }
        req.getRequestDispatcher(VISTA_FORM).forward(req, res);
    }

    private Inspeccion leerFormulario(HttpServletRequest req, boolean esAdmin, UsuarioSesion usuario, List<String> errores) {
        Inspeccion ins = new Inspeccion();

        String par = texto(req, "reservaVehiculo");
        if (par.contains(":")) {
            String[] partes = par.split(":", 2);
            try {
                int rid = Integer.parseInt(partes[0]);
                int vid = Integer.parseInt(partes[1]);
                if (rid <= 0 || vid <= 0) {
                    errores.add("Seleccione una reserva y vehículo válidos.");
                } else {
                    ins.setReservaId(rid);
                    ins.setVehiculoId(vid);
                }
            } catch (NumberFormatException e) {
                errores.add("Seleccione una reserva y vehículo válidos.");
            }
        } else {
            errores.add("Seleccione la reserva y el vehículo a inspeccionar.");
        }

        if (esAdmin) {
            try {
                ins.setTrabajadorId(Integer.parseInt(texto(req, "trabajadorId")));
                if (ins.getTrabajadorId() <= 0) errores.add("Seleccione el trabajador responsable.");
            } catch (NumberFormatException e) {
                errores.add("Seleccione un trabajador válido.");
            }
        } else if (usuario != null && usuario.getId() != null) {
            ins.setTrabajadorId(usuario.getId());
        }

        try {
            ins.setTipoInspeccionId(Integer.parseInt(texto(req, "tipoInspeccionId")));
            if (ins.getTipoInspeccionId() <= 0) errores.add("Seleccione el tipo de inspección.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un tipo de inspección válido.");
        }

        try {
            ins.setNivelCombustibleId(Integer.parseInt(texto(req, "nivelCombustibleId")));
            if (ins.getNivelCombustibleId() <= 0) errores.add("Seleccione el nivel de combustible.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un nivel de combustible válido.");
        }

        try {
            ins.setResultadoInspeccionId(Integer.parseInt(texto(req, "resultadoInspeccionId")));
            if (ins.getResultadoInspeccionId() <= 0) errores.add("Seleccione el resultado de la inspección.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un resultado de inspección válido.");
        }

        try {
            int km = Integer.parseInt(texto(req, "kilometraje"));
            if (km < 0) {
                errores.add("El kilometraje verificado no puede ser negativo.");
            } else {
                ins.setKilometraje(km);
            }
        } catch (NumberFormatException e) {
            errores.add("El kilometraje verificado es obligatorio y debe ser un número entero.");
        }

        ins.setObservaciones(texto(req, "observaciones"));
        return ins;
    }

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

    private int entero(HttpServletRequest req, String nombre) {
        try { return Integer.parseInt(texto(req, nombre)); } catch (NumberFormatException e) { return 0; }
    }

    private LocalDate fechaOpcional(HttpServletRequest req, String nombre) {
        String v = texto(req, nombre);
        if (v.isEmpty()) return null;
        try { return LocalDate.parse(v); } catch (DateTimeParseException e) { return null; }
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private void redirigir(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/inspecciones");
    }
}
