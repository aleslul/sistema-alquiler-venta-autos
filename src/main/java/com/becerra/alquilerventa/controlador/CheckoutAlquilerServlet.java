package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.AccesorioDAO;
import com.becerra.alquilerventa.dao.AutoservicioDAO;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ClientePerfilCheckout;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteAlquilerDatos;
import com.becerra.alquilerventa.dao.AutoservicioDAO.DatosInvitado;
import com.becerra.alquilerventa.dao.AutoservicioDAO.VehiculoAlquilerCheckout;
import com.becerra.alquilerventa.dao.PersonaDAO;
import com.becerra.alquilerventa.dao.ReservaAlquilerDAO;
import com.becerra.alquilerventa.dao.impl.AccesorioDAOImpl;
import com.becerra.alquilerventa.dao.impl.AutoservicioDAOImpl;
import com.becerra.alquilerventa.dao.impl.PersonaDAOImpl;
import com.becerra.alquilerventa.dao.impl.ReservaAlquilerDAOImpl;
import com.becerra.alquilerventa.modelo.Accesorio;
import com.becerra.alquilerventa.modelo.ReservaAlquiler;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.servicio.CheckoutCalculoServicio;
import com.becerra.alquilerventa.servicio.CheckoutValidacionServicio;
import com.becerra.alquilerventa.servicio.CorreoServicio;
import com.becerra.alquilerventa.servicio.CorreoServicio.ResultadoCorreo;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IdInvalidoException;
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
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Autoservicio público de alquiler:
 * delega validaciones de conductor/invitado/pago simulado y construcción de JSON
 * a CheckoutValidacionServicio.
 */
@WebServlet("/checkout/alquiler/*")
public class CheckoutAlquilerServlet extends HttpServlet {

    private static final String VISTA_OPCIONES = "/WEB-INF/views/checkout/alquiler-opciones.jsp";
    private static final String VISTA_FORM = "/WEB-INF/views/checkout/alquiler-formulario.jsp";
    private static final String VISTA_CONFIRMACION = "/WEB-INF/views/checkout/confirmacion.jsp";
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AutoservicioDAO autoservicioDAO = new AutoservicioDAOImpl();
    private final ReservaAlquilerDAO alquilerDAO = new ReservaAlquilerDAOImpl();
    private final PersonaDAO personaDAO = new PersonaDAOImpl();
    private final AccesorioDAO accesorioDAO = new AccesorioDAOImpl();
    private final CorreoServicio correoServicio = new CorreoServicio();

    public record AccesorioSeleccionado(int accesorioId, String nombre, int cantidad, BigDecimal costo, String tipoCobro) {
        public boolean esPorDia() {
            return tipoCobro != null && tipoCobro.toLowerCase().contains("d");
        }
    }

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

        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        boolean esClienteLogueado = usuario != null && "CLIENTE".equalsIgnoreCase(usuario.getRol());
        boolean modoInvitado = "invitado".equalsIgnoreCase(texto(req, "modo"));

        VehiculoAlquilerCheckout vehiculoSel = resolverVehiculoAlquiler(texto(req, "vehiculo"));

        if (!esClienteLogueado && !modoInvitado) {
            StringBuilder queryBase = new StringBuilder();
            if (vehiculoSel != null) {
                agregarParamQuery(queryBase, "vehiculo", vehiculoSel.token());
            }
            agregarParamQuery(queryBase, "fechaRecogida", texto(req, "fechaRecogida"));
            agregarParamQuery(queryBase, "fechaDevolucion", texto(req, "fechaDevolucion"));
            agregarParamQuery(queryBase, "sucursalRecogidaId", texto(req, "sucursalRecogidaId"));
            agregarParamQuery(queryBase, "sucursalDevolucionId", texto(req, "sucursalDevolucionId"));
            agregarParamQuery(queryBase, "seguroId", texto(req, "seguroId"));
            for (Map.Entry<Integer, Integer> acc : extraerAccesorios(req).entrySet()) {
                agregarParamQuery(queryBase, "acc_" + acc.getKey(), String.valueOf(acc.getValue()));
            }

            String sufijoBase = queryBase.length() > 0 ? "?" + queryBase : "";
            String urlActual = "/checkout/alquiler" + sufijoBase;

            StringBuilder queryInvitado = new StringBuilder("modo=invitado");
            if (queryBase.length() > 0) {
                queryInvitado.append('&').append(queryBase);
            }

            req.setAttribute("vehiculo", vehiculoSel);
            req.setAttribute("vehiculoParam", vehiculoSel != null ? vehiculoSel.token() : "");
            req.setAttribute("urlInvitado", req.getContextPath() + "/checkout/alquiler?" + queryInvitado);
            req.setAttribute("siguienteCodificado", UrlSeguraUtil.codificarParametro(urlActual));
            req.setAttribute("esTrabajador", usuario != null && !esClienteLogueado);
            req.getRequestDispatcher(VISTA_OPCIONES).forward(req, res);
            return;
        }

        mostrarFormulario(req, res, vehiculoSel, esClienteLogueado ? usuario : null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        boolean esClienteLogueado = usuario != null && "CLIENTE".equalsIgnoreCase(usuario.getRol());

        List<String> errores = new ArrayList<>();

        VehiculoAlquilerCheckout vehiculo = resolverVehiculoAlquiler(texto(req, "vehiculoToken"));
        if (vehiculo == null) {
            errores.add("El vehículo seleccionado ya no está disponible para alquiler. Por favor, elige otra unidad.");
        }

        int sucursalRecogidaId = entero(req, "sucursalRecogidaId");
        int sucursalDevolucionId = entero(req, "sucursalDevolucionId");
        if (vehiculo != null && sucursalRecogidaId <= 0) {
            sucursalRecogidaId = vehiculo.sucursalActualId();
        }
        if (sucursalRecogidaId <= 0) errores.add("Seleccione la sucursal de recogida.");
        if (sucursalDevolucionId <= 0) errores.add("Seleccione la sucursal de devolución.");

        LocalDateTime recogida = parseFechaHora(req, "fechaRecogida");
        LocalDateTime devolucion = parseFechaHora(req, "fechaDevolucion");
        CheckoutValidacionServicio.validarPeriodoAlquiler(recogida, devolucion, errores);

        int seguroId = entero(req, "seguroId");
        if (seguroId <= 0) {
            errores.add("Seleccione un plan de seguro para el alquiler.");
        }

        CheckoutValidacionServicio.validarPagoSimulado(
                texto(req, "pago_titular"),
                texto(req, "pago_numero"),
                texto(req, "pago_exp"),
                texto(req, "pago_cvv"),
                errores
        );

        DatosInvitado datosInvitado = null;
        String condNombres;
        String condApellidos;
        String condLicencia;
        LocalDate condVencLic;
        String correoConfirmacion = null;
        String nombreConfirmacion;

        if (!esClienteLogueado) {
            datosInvitado = CheckoutValidacionServicio.validarYConstruirInvitado(
                    entero(req, "inv_tipoDocumentoId"),
                    texto(req, "inv_numeroDocumento"),
                    texto(req, "inv_nombres"),
                    texto(req, "inv_apellidos"),
                    parseFecha(req, "inv_fechaNacimiento"),
                    texto(req, "inv_correo"),
                    texto(req, "inv_confirmarCorreo"),
                    texto(req, "inv_telefono"),
                    texto(req, "inv_direccion"),
                    texto(req, "inv_licencia"),
                    parseFecha(req, "inv_fechaVencLicencia"),
                    recogida,
                    devolucion,
                    errores
            );

            if ("1".equals(texto(req, "conductorDistinto"))) {
                condNombres = texto(req, "cond_nombres");
                condApellidos = texto(req, "cond_apellidos");
                condLicencia = texto(req, "cond_licencia").toUpperCase();
                condVencLic = parseFecha(req, "cond_vencimiento");
                CheckoutValidacionServicio.validarConductor(condNombres, condApellidos, condLicencia, condVencLic, devolucion, errores);
            } else {
                condNombres = datosInvitado.nombres();
                condApellidos = datosInvitado.apellidos();
                condLicencia = datosInvitado.licenciaConducir();
                condVencLic = datosInvitado.fechaVencimientoLicencia();
            }
            correoConfirmacion = datosInvitado.correo();
            nombreConfirmacion = (datosInvitado.nombres() + " " + datosInvitado.apellidos()).trim();
        } else {
            condNombres = texto(req, "cond_nombres");
            condApellidos = texto(req, "cond_apellidos");
            condLicencia = texto(req, "cond_licencia").toUpperCase();
            condVencLic = parseFecha(req, "cond_vencimiento");
            CheckoutValidacionServicio.validarConductor(condNombres, condApellidos, condLicencia, condVencLic, devolucion, errores);
            nombreConfirmacion = usuario.getNombre();
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, vehiculo, esClienteLogueado ? usuario : null, errores);
            return;
        }

        try {
            int clienteId;
            if (esClienteLogueado) {
                clienteId = usuario.getId();
                ClientePerfilCheckout perfil = autoservicioDAO.obtenerPerfilCliente(clienteId);
                if (perfil != null) {
                    correoConfirmacion = perfil.correo();
                    nombreConfirmacion = perfil.nombreMostrar();
                }
            } else {
                clienteId = autoservicioDAO.registrarOObtenerClienteInvitado(datosInvitado);
            }

            int trabajadorWebId = autoservicioDAO.resolverTrabajadorCanalWeb();
            String vehiculosJson = CheckoutValidacionServicio.construirVehiculosAlquilerJson(
                    vehiculo.vehiculoId(), condNombres, condApellidos, condLicencia, condVencLic
            );
            String accesoriosJson = CheckoutValidacionServicio.construirAccesoriosAlquilerJson(extraerAccesorios(req));

            ReservaAlquiler ra = new ReservaAlquiler();
            ra.setClienteId(clienteId);
            ra.setSucursalRecogidaId(sucursalRecogidaId);
            ra.setSucursalDevolucionId(sucursalDevolucionId);
            ra.setFechaHoraRecogida(recogida);
            ra.setFechaHoraDevPrevista(devolucion);

            int reservaId = alquilerDAO.registrar(ra, vehiculosJson, accesoriosJson, seguroId, trabajadorWebId);

            ComprobanteAlquilerDatos comp = autoservicioDAO.obtenerComprobanteAlquiler(reservaId);
            String codigo = comp != null ? comp.codigo() : CodigoFormato.reservaAlquiler(reservaId, LocalDateTime.now());
            String rango = recogida.format(FMT_FECHA_HORA) + " al " + devolucion.format(FMT_FECHA_HORA);
            String sucNom = comp != null ? comp.sucursalRecogida() : vehiculo.sucursalActualNombre();
            BigDecimal totalAlq = comp != null ? comp.montoAlquiler() : BigDecimal.ZERO;
            BigDecimal depGar = comp != null ? comp.depositoGarantia() : vehiculo.depositoGarantia();

            ResultadoCorreo resCorreo = correoServicio.enviarConfirmacionAlquiler(
                    correoConfirmacion, nombreConfirmacion, codigo,
                    vehiculo.titulo() + " (" + vehiculo.identificador() + ")",
                    rango, sucNom, totalAlq, depGar
            );

            HttpSession ses = req.getSession(true);
            ses.setAttribute("checkoutCorreoEnviado", resCorreo.enviado());
            ses.setAttribute("checkoutCorreoMensaje", resCorreo.mensaje());

            String tokenComp = IdCodec.encode(IdCodec.ENTIDAD_COMPROBANTE_ALQUILER, reservaId);
            res.sendRedirect(req.getContextPath() + "/checkout/alquiler/confirmacion?token=" + tokenComp);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo completar tu reserva de alquiler. Verifica fechas, disponibilidad y datos ingresados."));
            mostrarFormulario(req, res, vehiculo, esClienteLogueado ? usuario : null, errores);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   VehiculoAlquilerCheckout vehiculoSel,
                                   UsuarioSesion clienteLogueado,
                                   List<String> errores) throws ServletException, IOException {
        req.setAttribute("errores", errores);
        req.setAttribute("vehiculo", vehiculoSel);
        req.setAttribute("etiquetaIdentificador", VehiculoIdentificador.ETIQUETA_UI_PUBLICA);
        req.setAttribute("esInvitado", clienteLogueado == null);

        try {
            if (vehiculoSel == null) {
                req.setAttribute("vehiculosDisponibles", autoservicioDAO.listarVehiculosAlquilerDisponibles());
            }
            req.setAttribute("sucursales", alquilerDAO.listarSucursales());
            req.setAttribute("seguros", alquilerDAO.listarSeguros());
            req.setAttribute("accesoriosSeleccionados", resolverAccesoriosSeleccionados(extraerAccesorios(req)));
            if (clienteLogueado == null) {
                req.setAttribute("tiposDocumento", personaDAO.listarTiposDocumento());
            } else {
                req.setAttribute("perfilCliente", autoservicioDAO.obtenerPerfilCliente(clienteLogueado.getId()));
            }
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los datos para el alquiler."));
        }

        LocalDateTime manana = LocalDate.now().plusDays(1).atTime(10, 0);
        req.setAttribute("fechaRecogidaSugerida", manana.toString());
        req.setAttribute("fechaDevolucionSugerida", manana.plusDays(2).toString());
        req.setAttribute("diasMinimos", CheckoutCalculoServicio.calcularDiasAlquiler(manana, manana.plusDays(2)));

        req.getRequestDispatcher(VISTA_FORM).forward(req, res);
    }

    private void mostrarConfirmacion(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String token = texto(req, "token");
        int reservaId;
        try {
            reservaId = IdCodec.decode(IdCodec.ENTIDAD_COMPROBANTE_ALQUILER, token);
        } catch (IdInvalidoException e) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        ComprobanteAlquilerDatos comp = autoservicioDAO.obtenerComprobanteAlquiler(reservaId);
        if (comp == null) {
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

        req.setAttribute("tipoOperacion", "ALQUILER");
        req.setAttribute("comprobanteAlquiler", comp);
        req.setAttribute("tokenPdf", token);
        req.setAttribute("urlPdf", req.getContextPath() + "/mi-reserva/comprobante.pdf?tipo=alquiler&token=" + token);
        req.getRequestDispatcher(VISTA_CONFIRMACION).forward(req, res);
    }

    private VehiculoAlquilerCheckout resolverVehiculoAlquiler(String param) {
        Integer id = CheckoutValidacionServicio.resolverVehiculoId(param);
        return id == null ? null : autoservicioDAO.obtenerVehiculoAlquilerDisponible(id);
    }

    private LocalDate parseFecha(HttpServletRequest req, String nombre) {
        String v = texto(req, nombre);
        if (v.isEmpty()) return null;
        try { return LocalDate.parse(v); } catch (DateTimeParseException e) { return null; }
    }

    private LocalDateTime parseFechaHora(HttpServletRequest req, String nombre) {
        String v = texto(req, nombre);
        if (v.isEmpty()) return null;
        try { return LocalDateTime.parse(v); } catch (DateTimeParseException e) { return null; }
    }

    private int entero(HttpServletRequest req, String nombre) {
        try { return Integer.parseInt(texto(req, nombre)); } catch (NumberFormatException e) { return 0; }
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private Map<Integer, Integer> extraerAccesorios(HttpServletRequest req) {
        Map<Integer, Integer> mapa = new LinkedHashMap<>();
        for (String nombre : Collections.list(req.getParameterNames())) {
            if (!nombre.startsWith("acc_")) continue;
            try {
                int accId = Integer.parseInt(nombre.substring(4));
                int qty = Integer.parseInt(texto(req, nombre));
                if (accId > 0 && qty > 0) {
                    mapa.put(accId, Math.min(qty, 20));
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return mapa;
    }

    private List<AccesorioSeleccionado> resolverAccesoriosSeleccionados(Map<Integer, Integer> mapa) {
        if (mapa.isEmpty()) return Collections.emptyList();
        List<AccesorioSeleccionado> lista = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : mapa.entrySet()) {
            try {
                Accesorio a = accesorioDAO.obtenerPorId(e.getKey());
                if (a != null) {
                    lista.add(new AccesorioSeleccionado(
                            a.getAccesorioId(),
                            a.getNombre(),
                            e.getValue(),
                            a.getCosto() != null ? a.getCosto() : BigDecimal.ZERO,
                            a.getNombreTipoCobro() != null ? a.getNombreTipoCobro() : "Por Día"
                    ));
                }
            } catch (RuntimeException ignored) {
            }
        }
        return lista;
    }

    private void agregarParamQuery(StringBuilder sb, String nombre, String valor) {
        if (valor == null || valor.isBlank()) {
            return;
        }
        if (sb.length() > 0) {
            sb.append('&');
        }
        sb.append(nombre).append('=').append(UrlSeguraUtil.codificarParametro(valor));
    }
}
