package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.AutoservicioDAO;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ClientePerfilCheckout;
import com.becerra.alquilerventa.dao.AutoservicioDAO.VehiculoVentaCheckout;
import com.becerra.alquilerventa.dao.ReservaAlquilerDAO;
import com.becerra.alquilerventa.dao.ReservaVentaDAO;
import com.becerra.alquilerventa.dao.impl.AutoservicioDAOImpl;
import com.becerra.alquilerventa.dao.impl.ReservaAlquilerDAOImpl;
import com.becerra.alquilerventa.dao.impl.ReservaVentaDAOImpl;
import com.becerra.alquilerventa.modelo.ReservaVenta;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.servicio.CheckoutCalculoServicio;
import com.becerra.alquilerventa.servicio.CheckoutValidacionServicio;
import com.becerra.alquilerventa.servicio.CorreoServicio;
import com.becerra.alquilerventa.servicio.CorreoServicio.ResultadoCorreo;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IdInvalidoException;
import com.becerra.alquilerventa.util.IntegracionModulos;
import com.becerra.alquilerventa.util.UrlSeguraUtil;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Autoservicio de separación / compra de vehículo para clientes autenticados.
 * Delega validaciones de pago simulado y resolución de vehículo a CheckoutValidacionServicio.
 */
@WebServlet("/checkout/venta/*")
public class CheckoutVentaServlet extends HttpServlet {

    private static final String VISTA_OPCIONES = "/WEB-INF/views/checkout/venta-opciones.jsp";
    private static final String VISTA_FORM = "/WEB-INF/views/checkout/venta-formulario.jsp";
    private static final String VISTA_CONFIRMACION = "/WEB-INF/views/checkout/confirmacion.jsp";

    private final AutoservicioDAO autoservicioDAO = new AutoservicioDAOImpl();
    private final ReservaAlquilerDAO alquilerDAO = new ReservaAlquilerDAOImpl();
    private final ReservaVentaDAO ventaDAO = new ReservaVentaDAOImpl();
    private final CorreoServicio correoServicio = new CorreoServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/confirmacion".equals(path)) {
            mostrarConfirmacion(req, res);
            return;
        }
        if (path != null && !path.isEmpty() && !"/".equals(path)) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        VehiculoVentaCheckout vehiculo = resolverVehiculoVenta(texto(req, "vehiculo"));
        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        boolean esClienteLogueado = usuario != null && "CLIENTE".equalsIgnoreCase(usuario.getRol());

        if (!esClienteLogueado) {
            String urlActual = "/checkout/venta" + (vehiculo != null ? "?vehiculo=" + vehiculo.token() : "");
            req.setAttribute("vehiculo", vehiculo);
            req.setAttribute("porcentajeSeparacion", IntegracionModulos.PORCENTAJE_SEPARACION_VENTA_WEB.multiply(new BigDecimal("100")).intValue());
            req.setAttribute("minimoSeparacion", IntegracionModulos.MONTO_MINIMO_SEPARACION_VENTA_WEB);
            if (vehiculo != null) {
                BigDecimal sep = CheckoutCalculoServicio.calcularCuotaSeparacionVenta(vehiculo.precioVenta());
                BigDecimal saldo = CheckoutCalculoServicio.calcularSaldoVenta(vehiculo.precioVenta(), sep);
                req.setAttribute("cuotaSeparacion", sep);
                req.setAttribute("saldoPendiente", saldo);
            }
            req.setAttribute("siguienteCodificado", UrlSeguraUtil.codificarParametro(urlActual));
            req.setAttribute("esTrabajador", usuario != null && !esClienteLogueado);
            req.getRequestDispatcher(VISTA_OPCIONES).forward(req, res);
            return;
        }

        mostrarFormulario(req, res, vehiculo, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        if (usuario == null || !"CLIENTE".equalsIgnoreCase(usuario.getRol())) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        List<String> errores = new ArrayList<>();
        VehiculoVentaCheckout vehiculo = resolverVehiculoVenta(texto(req, "vehiculoToken"));
        if (vehiculo == null) {
            errores.add("El vehículo seleccionado ya no se encuentra disponible para venta.");
        }

        int modalidadId = entero(req, "modalidadCompraId");
        int sucursalEntregaId = entero(req, "sucursalEntregaId");
        LocalDate fechaEntrega = parseFecha(req, "fechaEntregaPactada");
        boolean aceptaRn19 = "1".equals(texto(req, "aceptaNoReembolsable"));

        if (modalidadId <= 0) errores.add("Seleccione la modalidad de compra.");
        if (sucursalEntregaId <= 0) errores.add("Seleccione la sucursal de entrega.");
        if (fechaEntrega == null) {
            errores.add("Indique la fecha estimada para la firma y entrega en sucursal.");
        } else if (fechaEntrega.isBefore(LocalDate.now())) {
            errores.add("La fecha de entrega no puede ser anterior a hoy.");
        }
        if (!aceptaRn19) {
            errores.add("Debe aceptar expresamente que la cuota de separación no es reembolsable (RN-19).");
        }

        CheckoutValidacionServicio.validarPagoSimulado(
                texto(req, "pago_titular"),
                texto(req, "pago_numero"),
                texto(req, "pago_exp"),
                texto(req, "pago_cvv"),
                errores
        );

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, vehiculo, errores);
            return;
        }

        try {
            BigDecimal precioOficial = vehiculo.precioVenta();
            BigDecimal separacionOficial = CheckoutCalculoServicio.calcularCuotaSeparacionVenta(precioOficial);
            BigDecimal saldoPendiente = CheckoutCalculoServicio.calcularSaldoVenta(precioOficial, separacionOficial);
            int trabajadorWebId = autoservicioDAO.resolverTrabajadorCanalWeb();

            int reservaId = autoservicioDAO.registrarVentaOnline(
                    usuario.getId(),
                    vehiculo.vehiculoId(),
                    sucursalEntregaId,
                    modalidadId,
                    precioOficial,
                    separacionOficial,
                    fechaEntrega,
                    trabajadorWebId
            );

            ReservaVenta rv = ventaDAO.obtenerPorId(reservaId);
            String codigo = rv != null ? rv.getCodigoFormateado() : CodigoFormato.reservaVenta(reservaId, LocalDateTime.now());
            String sucursalNombre = rv != null ? rv.getNombreSucursalEntrega() : vehiculo.sucursalActualNombre();

            ClientePerfilCheckout perfil = autoservicioDAO.obtenerPerfilCliente(usuario.getId());
            String correoCliente = perfil != null ? perfil.correo() : autoservicioDAO.obtenerCorreoClienteDeReserva(reservaId);
            String nombreCliente = perfil != null ? perfil.nombreMostrar() : usuario.getNombre();

            ResultadoCorreo resCorreo = correoServicio.enviarConfirmacionVenta(
                    correoCliente, nombreCliente, codigo,
                    vehiculo.titulo() + " (" + vehiculo.identificador() + ")",
                    sucursalNombre, precioOficial, separacionOficial, saldoPendiente
            );

            HttpSession ses = req.getSession(true);
            ses.setAttribute("checkoutCorreoEnviado", resCorreo.enviado());
            ses.setAttribute("checkoutCorreoMensaje", resCorreo.mensaje());

            String tokenComp = IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_VENTA, reservaId);
            res.sendRedirect(req.getContextPath() + "/checkout/venta/confirmacion?token=" + tokenComp);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo completar la separación del vehículo. Verifique disponibilidad e intente nuevamente."));
            mostrarFormulario(req, res, vehiculo, errores);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   VehiculoVentaCheckout vehiculo, List<String> errores)
            throws ServletException, IOException {
        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        req.setAttribute("errores", errores);
        req.setAttribute("vehiculo", vehiculo);
        req.setAttribute("etiquetaIdentificador", VehiculoIdentificador.ETIQUETA_UI_PUBLICA);
        req.setAttribute("porcentajeSeparacion", IntegracionModulos.PORCENTAJE_SEPARACION_VENTA_WEB.multiply(new BigDecimal("100")).intValue());
        req.setAttribute("minimoSeparacion", IntegracionModulos.MONTO_MINIMO_SEPARACION_VENTA_WEB);

        if (vehiculo != null) {
            BigDecimal sep = CheckoutCalculoServicio.calcularCuotaSeparacionVenta(vehiculo.precioVenta());
            BigDecimal saldo = CheckoutCalculoServicio.calcularSaldoVenta(vehiculo.precioVenta(), sep);
            req.setAttribute("cuotaSeparacion", sep);
            req.setAttribute("saldoPendiente", saldo);
        }

        try {
            if (vehiculo == null) {
                req.setAttribute("vehiculosDisponibles", autoservicioDAO.listarVehiculosVentaDisponibles());
            }
            req.setAttribute("sucursales", alquilerDAO.listarSucursales());
            req.setAttribute("modalidades", autoservicioDAO.listarModalidadesCompra());
            if (usuario != null) {
                req.setAttribute("perfilCliente", autoservicioDAO.obtenerPerfilCliente(usuario.getId()));
            }
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los datos para la separación."));
        }

        req.setAttribute("fechaEntregaSugerida", LocalDate.now().plusDays(5).toString());
        req.setAttribute("hoy", LocalDate.now().toString());
        req.getRequestDispatcher(VISTA_FORM).forward(req, res);
    }

    private void mostrarConfirmacion(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String token = texto(req, "token");
        int reservaId;
        try {
            reservaId = IdCodec.decode(IdCodec.ENTIDAD_COMPROBANTE_VENTA, token);
        } catch (IdInvalidoException e) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        ReservaVenta rv = ventaDAO.obtenerPorId(reservaId);
        if (rv == null) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        HttpSession ses = req.getSession(false);
        if (ses != null) {
            req.setAttribute("correoEnviado", ses.getAttribute("checkoutCorreoEnviado"));
            req.setAttribute("correoMensaje", ses.getAttribute("checkoutCorreoMensaje"));
            ses.removeAttribute("checkoutCorreoEnviado");
            ses.removeAttribute("checkoutCorreoMensaje");
        }

        req.setAttribute("tipoOperacion", "VENTA");
        req.setAttribute("reservaVenta", rv);
        req.setAttribute("tokenPdf", token);
        req.setAttribute("urlPdf", req.getContextPath() + "/mi-reserva/comprobante.pdf?tipo=venta&token=" + token);
        req.getRequestDispatcher(VISTA_CONFIRMACION).forward(req, res);
    }

    private VehiculoVentaCheckout resolverVehiculoVenta(String param) {
        Integer id = CheckoutValidacionServicio.resolverVehiculoId(param);
        return id == null ? null : autoservicioDAO.obtenerVehiculoVentaDisponible(id);
    }

    private LocalDate parseFecha(HttpServletRequest req, String nombre) {
        String v = texto(req, nombre);
        if (v.isEmpty()) return null;
        try { return LocalDate.parse(v); } catch (DateTimeParseException e) { return null; }
    }

    private int entero(HttpServletRequest req, String nombre) {
        try { return Integer.parseInt(texto(req, nombre)); } catch (NumberFormatException e) { return 0; }
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }
}
