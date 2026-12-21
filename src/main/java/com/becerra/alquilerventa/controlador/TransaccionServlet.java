package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.TransaccionDAO;
import com.becerra.alquilerventa.dao.impl.TransaccionDAOImpl;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IdInvalidoException;
import com.becerra.alquilerventa.util.Pagina;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {"/transacciones", "/transacciones/*"})
public class TransaccionServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/transaccion/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/transaccion/formulario.jsp";
    private static final int TAMANO_PAGINA = 20;

    private final TransaccionDAO transaccionDAO = new TransaccionDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();

        if (path == null || path.equals("/")) {
            listar(request, response);
            return;
        }
        if (path.equals("/nuevo") || path.equals("/nuevo/")) {
            mostrarFormulario(request, response, 0, 0, 0, null, null);
            return;
        }
        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = texto(request, "accion");

        if ("registrar".equals(accion)) {
            registrar(request, response);
        } else if ("cobrar".equals(accion)) {
            cobrar(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/transacciones");
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        FlashUtil.mover(request);
        String q = texto(request, "q");
        String tipo = texto(request, "tipo");
        String estado = texto(request, "estado");
        LocalDate desde = parseFecha(request.getParameter("desde"));
        LocalDate hasta = parseFecha(request.getParameter("hasta"));
        int paginaNum = parsePagina(request.getParameter("pagina"));

        request.setAttribute("filtroQ", q);
        request.setAttribute("filtroTipo", tipo);
        request.setAttribute("filtroEstado", estado);
        request.setAttribute("filtroDesde", desde != null ? desde.toString() : "");
        request.setAttribute("filtroHasta", hasta != null ? hasta.toString() : "");

        try {
            Pagina<TransaccionDAO.TransaccionFila> pagina = transaccionDAO.listarPaginado(
                    q, tipo, estado, desde, hasta, paginaNum, TAMANO_PAGINA);
            request.setAttribute("pagina", pagina);
            request.setAttribute("transacciones", pagina.elementos());
            request.setAttribute("resumen", transaccionDAO.obtenerResumenCaja(q, tipo, estado, desde, hasta));
            request.setAttribute("tiposTransaccion", transaccionDAO.listarTiposTransaccion());
            request.setAttribute("estadosPago", transaccionDAO.listarEstadosPago());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudo cargar el historial de caja."));
            request.setAttribute("pagina", Pagina.of(List.of(), 1, TAMANO_PAGINA, 0));
            request.setAttribute("transacciones", List.of());
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   int reservaId, int tipoId, int estadoId, BigDecimal monto, List<String> errores)
            throws ServletException, IOException {
        request.setAttribute("errores", errores);
        request.setAttribute("tipoSeleccionado", tipoId);
        request.setAttribute("estadoSeleccionado", estadoId);
        request.setAttribute("montoValor", monto);

        try {
            request.setAttribute("tiposTransaccion", transaccionDAO.listarTiposTransaccion());
            request.setAttribute("estadosPago", transaccionDAO.listarEstadosPago());
            if (reservaId > 0) {
                request.setAttribute("reservaInicial", transaccionDAO.obtenerReservaOpcionPorId(reservaId));
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los catálogos de caja."));
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private void registrar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        int reservaId = 0;
        int tipoId = 0;
        int estadoId = 0;
        BigDecimal monto = null;

        try {
            reservaId = IdCodec.decode("reserva_caja", texto(request, "reservaToken"));
            if (transaccionDAO.obtenerReservaOpcionPorId(reservaId) == null) {
                errores.add("La reserva seleccionada no existe.");
                reservaId = 0;
            }
        } catch (IdInvalidoException e) {
            errores.add("Seleccione una reserva válida.");
        }

        try {
            tipoId = Integer.parseInt(texto(request, "tipoTransaccionId"));
            if (tipoId <= 0) errores.add("Seleccione el concepto de transacción.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione el concepto de transacción.");
        }

        try {
            estadoId = Integer.parseInt(texto(request, "estadoPagoId"));
            if (estadoId <= 0) errores.add("Seleccione el estado de pago.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione el estado de pago.");
        }

        try {
            monto = new BigDecimal(texto(request, "monto"));
            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                errores.add("El monto debe ser mayor a S/ 0.00.");
            }
        } catch (Exception e) {
            errores.add("Ingrese un monto válido.");
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, reservaId, tipoId, estadoId, monto, errores);
            return;
        }

        try {
            UsuarioSesion usuario = (UsuarioSesion) request.getAttribute("usuarioActual");
            transaccionDAO.registrarManual(reservaId, tipoId, estadoId, monto, usuario.getId());
            FlashUtil.guardarMensaje(request, "Movimiento de caja registrado correctamente a nombre de " + usuario.getNombre() + ".");
            response.sendRedirect(request.getContextPath() + "/transacciones");
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo registrar el movimiento en caja."));
            mostrarFormulario(request, response, reservaId, tipoId, estadoId, monto, errores);
        }
    }

    private void cobrar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int txId;
        try {
            txId = IdCodec.decode("transaccion", texto(request, "token"));
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            UsuarioSesion usuario = (UsuarioSesion) request.getAttribute("usuarioActual");
            transaccionDAO.marcarComoPagada(txId, usuario.getId());
            FlashUtil.guardarMensaje(request, "Saldo pendiente cobrado y registrado en caja correctamente.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo cobrar la transacción pendiente."));
        }
        response.sendRedirect(request.getContextPath() + "/transacciones");
    }

    private LocalDate parseFecha(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private int parsePagina(String raw) {
        if (raw == null || raw.isBlank()) return 1;
        try {
            return Math.max(1, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }
}
