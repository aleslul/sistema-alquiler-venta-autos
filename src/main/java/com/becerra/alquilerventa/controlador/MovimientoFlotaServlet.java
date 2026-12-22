package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.MovimientoFlotaDAO;
import com.becerra.alquilerventa.dao.impl.MovimientoFlotaDAOImpl;
import com.becerra.alquilerventa.modelo.MovimientoFlota;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/movimientos-flota")
public class MovimientoFlotaServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/movimiento/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/movimiento/formulario.jsp";

    private final MovimientoFlotaDAO movimientoDAO = new MovimientoFlotaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if ("nuevo".equals(accion)) {
            mostrarFormulario(request, response, new MovimientoFlota(), true, null);
        } else {
            listar(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");

        if ("registrar".equals(accion)) {
            registrar(request, response);
        } else {
            redirigirAlListado(request, response);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FlashUtil.mover(request);
        int sucursalId = parseEnteroSeguro(request.getParameter("sucursalId"));
        int vehiculoId = parseEnteroSeguro(request.getParameter("vehiculoId"));

        try {
            request.setAttribute("sucursalFiltro", sucursalId);
            request.setAttribute("vehiculoFiltro", vehiculoId);
            request.setAttribute("movimientos", movimientoDAO.listar(sucursalId, vehiculoId));
            request.setAttribute("sucursales", movimientoDAO.listarSucursales());
            request.setAttribute("vehiculosCombo", movimientoDAO.listarVehiculosCombo());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudo cargar el kardex de movimientos."));
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void registrar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        boolean actualizarSucursal = "true".equals(request.getParameter("actualizarSucursal"))
                || "on".equals(request.getParameter("actualizarSucursal"));

        MovimientoFlota m = leerFormulario(request, errores);
        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, m, actualizarSucursal, errores);
            return;
        }

        try {
            movimientoDAO.registrar(m, actualizarSucursal);
            FlashUtil.guardarMensaje(request, "Movimiento de flota registrado correctamente.");
            redirigirAlListado(request, response);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "Error al registrar movimiento de flota."));
            mostrarFormulario(request, response, m, actualizarSucursal, errores);
        }
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   MovimientoFlota movimiento, boolean actualizarSucursal,
                                   List<String> errores)
            throws ServletException, IOException {
        request.setAttribute("movimiento", movimiento);
        request.setAttribute("actualizarSucursal", actualizarSucursal);
        request.setAttribute("errores", errores);
        try {
            request.setAttribute("vehiculosCombo", movimientoDAO.listarVehiculosCombo());
            request.setAttribute("sucursales", movimientoDAO.listarSucursales());
            request.setAttribute("tiposMovimiento", movimientoDAO.listarTiposMovimiento());
            request.setAttribute("trabajadoresCombo", movimientoDAO.listarTrabajadoresCombo());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "Error al cargar catálogos del movimiento."));
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private MovimientoFlota leerFormulario(HttpServletRequest request, List<String> errores) {
        MovimientoFlota m = new MovimientoFlota();

        try {
            m.setVehiculoId(Integer.parseInt(texto(request, "vehiculoId")));
            if (m.getVehiculoId() <= 0) errores.add("Seleccione un vehículo.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un vehículo.");
        }

        try {
            m.setSucursalId(Integer.parseInt(texto(request, "sucursalId")));
            if (m.getSucursalId() <= 0) errores.add("Seleccione la sucursal del movimiento.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione la sucursal del movimiento.");
        }

        try {
            m.setTipoMovimientoId(Integer.parseInt(texto(request, "tipoMovimientoId")));
            if (m.getTipoMovimientoId() <= 0) errores.add("Seleccione el tipo de movimiento.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione el tipo de movimiento.");
        }

        try {
            m.setTrabajadorId(Integer.parseInt(texto(request, "trabajadorId")));
            if (m.getTrabajadorId() <= 0) errores.add("Seleccione el trabajador responsable.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione el trabajador responsable.");
        }

        String reservaStr = texto(request, "reservaId");
        if (!reservaStr.isEmpty()) {
            try {
                int resId = Integer.parseInt(reservaStr);
                if (resId <= 0) errores.add("El ID de reserva debe ser mayor a 0.");
                else m.setReservaId(resId);
            } catch (NumberFormatException e) {
                errores.add("El ID de reserva no es válido.");
            }
        }

        m.setMotivo(texto(request, "motivo"));
        if (m.getMotivo().isEmpty()) {
            errores.add("El motivo del movimiento es obligatorio.");
        }

        m.setFechaHoraMovimiento(LocalDateTime.now());
        return m;
    }

    private int parseEnteroSeguro(String valor) {
        if (valor == null || valor.isBlank()) return 0;
        try { return Integer.parseInt(valor.trim()); } catch (NumberFormatException e) { return 0; }
    }

    private String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    private void redirigirAlListado(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/movimientos-flota");
    }
}
