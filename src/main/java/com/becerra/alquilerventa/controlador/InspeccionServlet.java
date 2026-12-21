package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.InspeccionDAO;
import com.becerra.alquilerventa.dao.impl.InspeccionDAOImpl;
import com.becerra.alquilerventa.modelo.Inspeccion;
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

@WebServlet("/inspecciones")
public class InspeccionServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/inspeccion/listar.jsp";
    private static final String VISTA_FORM   = "/WEB-INF/views/inspeccion/formulario.jsp";

    private final InspeccionDAO inspeccionDAO = new InspeccionDAOImpl();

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
        moverFlash(req);
        try {
            req.setAttribute("inspecciones", inspeccionDAO.listar());
            req.setAttribute("tiposInspeccion", inspeccionDAO.listarTiposInspeccion());
            req.setAttribute("resultadosInspeccion", inspeccionDAO.listarResultadosInspeccion());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar las inspecciones: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Inspeccion ins = leerFormulario(req, errores);

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, ins, errores);
            return;
        }

        try {
            inspeccionDAO.insertar(ins);
            Inspeccion creada = inspeccionDAO.obtenerPorId(ins.getInspeccionId());
            if (creada != null && creada.isSugiereIncidencia()) {
                guardarFlash(req, "sugerirIncidenciaDetalleId", creada.getDetalleAlquilerId());
                guardarFlash(req, "mensaje",
                        "Inspección #" + ins.getInspeccionId()
                        + " registrada. Como hubo observaciones o rechazo en la devolución, puedes registrar la incidencia correspondiente ahora.");
            } else {
                guardarFlash(req, "mensaje",
                        "Inspección #" + ins.getInspeccionId()
                        + " registrada correctamente. Kilometraje, estado del vehículo y movimiento de flota actualizados.");
            }
            redirigir(req, res);
        } catch (PersistenceException e) {
            errores.add(causaRaiz(e));
            mostrarFormulario(req, res, ins, errores);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   Inspeccion inspeccion, List<String> errores)
            throws ServletException, IOException {
        req.setAttribute("inspeccion", inspeccion);
        req.setAttribute("errores", errores);
        try {
            req.setAttribute("reservasVehiculos", inspeccionDAO.listarReservasVehiculosElegibles());
            req.setAttribute("trabajadores", inspeccionDAO.listarTrabajadoresActivos());
            req.setAttribute("tiposInspeccion", inspeccionDAO.listarTiposInspeccion());
            req.setAttribute("nivelesCombustible", inspeccionDAO.listarNivelesCombustible());
            req.setAttribute("resultadosInspeccion", inspeccionDAO.listarResultadosInspeccion());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar los catálogos del formulario: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_FORM).forward(req, res);
    }

    private Inspeccion leerFormulario(HttpServletRequest req, List<String> errores) {
        Inspeccion ins = new Inspeccion();

        String par = texto(req, "reservaVehiculo");
        if (par.contains(":")) {
            String[] partes = par.split(":", 2);
            try {
                ins.setReservaId(Integer.parseInt(partes[0]));
                ins.setVehiculoId(Integer.parseInt(partes[1]));
            } catch (NumberFormatException e) {
                errores.add("Seleccione una reserva y vehículo válidos.");
            }
        } else {
            errores.add("Seleccione la reserva y el vehículo a inspeccionar.");
        }

        try {
            ins.setTrabajadorId(Integer.parseInt(texto(req, "trabajadorId")));
            if (ins.getTrabajadorId() <= 0) errores.add("Seleccione el trabajador responsable.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un trabajador válido.");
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

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private String causaRaiz(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return c.getMessage();
    }

    private void guardarFlash(HttpServletRequest req, String tipo, Object valor) {
        req.getSession().setAttribute(tipo, valor);
    }

    private void moverFlash(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return;
        for (String k : new String[]{"mensaje", "error", "sugerirIncidenciaDetalleId"}) {
            Object v = s.getAttribute(k);
            if (v != null) {
                req.setAttribute(k, v);
                s.removeAttribute(k);
            }
        }
    }

    private void redirigir(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/inspecciones");
    }
}
