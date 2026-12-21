package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.AutoservicioDAO;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ClientePerfilCheckout;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteAlquilerDatos;
import com.becerra.alquilerventa.dao.AutoservicioDAO.DatosInvitado;
import com.becerra.alquilerventa.dao.AutoservicioDAO.VehiculoAlquilerCheckout;
import com.becerra.alquilerventa.dao.PersonaDAO;
import com.becerra.alquilerventa.dao.ReservaAlquilerDAO;
import com.becerra.alquilerventa.dao.impl.AutoservicioDAOImpl;
import com.becerra.alquilerventa.dao.impl.PersonaDAOImpl;
import com.becerra.alquilerventa.dao.impl.ReservaAlquilerDAOImpl;
import com.becerra.alquilerventa.modelo.ReservaAlquiler;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.servicio.CheckoutCalculoServicio;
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
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Autoservicio público de alquiler:
 * - Si el usuario no tiene sesión y no ha elegido modo, muestra la pantalla de 2 opciones:
 *   "Continuar como invitado (sin cuenta)" o "Iniciar sesión / Crear cuenta".
 * - Si ya tiene sesión como CLIENTE, o eligió modo=invitado, muestra el formulario de reserva.
 * - Soporta llegar desde el catálogo (?vehiculo=tokenOId) o elegir vehículo directamente.
 */
@WebServlet("/checkout/alquiler/*")
public class CheckoutAlquilerServlet extends HttpServlet {

    private static final String VISTA_OPCIONES = "/WEB-INF/views/checkout/alquiler-opciones.jsp";
    private static final String VISTA_FORM = "/WEB-INF/views/checkout/alquiler-formulario.jsp";
    private static final String VISTA_CONFIRMACION = "/WEB-INF/views/checkout/confirmacion.jsp";

    private static final Pattern SOLO_LETRAS = Pattern.compile("[\\p{L} ]+");
    private static final Pattern LICENCIA = Pattern.compile("[A-Za-z0-9]{8,9}");
    private static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern TELEFONO = Pattern.compile("[+]?[0-9\\s]{9,15}");
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AutoservicioDAO autoservicioDAO = new AutoservicioDAOImpl();
    private final ReservaAlquilerDAO alquilerDAO = new ReservaAlquilerDAOImpl();
    private final PersonaDAO personaDAO = new PersonaDAOImpl();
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

        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        boolean esClienteLogueado = usuario != null && "CLIENTE".equalsIgnoreCase(usuario.getRol());
        boolean modoInvitado = "invitado".equalsIgnoreCase(texto(req, "modo"));

        String vehParam = texto(req, "vehiculo");
        VehiculoAlquilerCheckout vehiculoSel = resolverVehiculoAlquiler(vehParam);

        // Si no hay sesión de cliente y no eligió continuar como invitado -> mostrar pantalla de 2 opciones
        if (!esClienteLogueado && !modoInvitado) {
            String urlActual = "/checkout/alquiler" + (vehiculoSel != null ? "?vehiculo=" + vehiculoSel.token() : "");
            req.setAttribute("vehiculo", vehiculoSel);
            req.setAttribute("vehiculoParam", vehiculoSel != null ? vehiculoSel.token() : "");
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

        String vehToken = texto(req, "vehiculoToken");
        VehiculoAlquilerCheckout vehiculo = resolverVehiculoAlquiler(vehToken);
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
        if (recogida == null || devolucion == null) {
            errores.add("Indique las fechas y horas de recogida y devolución.");
        } else {
            if (recogida.isBefore(LocalDateTime.now().minusMinutes(5))) {
                errores.add("La fecha y hora de recogida no pueden estar en el pasado.");
            }
            if (!devolucion.isAfter(recogida)) {
                errores.add("La devolución debe ser posterior a la recogida.");
            }
        }

        int seguroId = entero(req, "seguroId");
        if (seguroId <= 0) {
            errores.add("Seleccione un plan de seguro para el alquiler.");
        }

        // Validación básica de pago simulado (NO se guardan datos de tarjeta en BD)
        validarPagoSimulado(req, errores);

        // Datos de invitado (si no es cliente logueado) y datos del conductor
        DatosInvitado datosInvitado = null;
        String condNombres;
        String condApellidos;
        String condLicencia;
        LocalDate condVencLic = null;
        String correoConfirmacion = null;
        String nombreConfirmacion = null;

        if (!esClienteLogueado) {
            int tipoDocId = entero(req, "inv_tipoDocumentoId");
            String numDoc = texto(req, "inv_numeroDocumento");
            String nombres = texto(req, "inv_nombres");
            String apellidos = texto(req, "inv_apellidos");
            LocalDate nacimiento = parseFecha(req, "inv_fechaNacimiento");
            String correo = texto(req, "inv_correo");
            String correoConf = texto(req, "inv_confirmarCorreo");
            String telefono = texto(req, "inv_telefono");
            String direccion = texto(req, "inv_direccion");
            String licencia = texto(req, "inv_licencia").toUpperCase();
            LocalDate vencLic = parseFecha(req, "inv_fechaVencLicencia");

            if (tipoDocId <= 0) errores.add("Seleccione su tipo de documento.");
            if (numDoc.length() < 8 || numDoc.length() > 15) errores.add("El número de documento debe tener entre 8 y 15 caracteres.");
            if (nombres.isEmpty() || !SOLO_LETRAS.matcher(nombres).matches()) errores.add("Ingrese sus nombres (solo letras).");
            if (apellidos.isEmpty() || !SOLO_LETRAS.matcher(apellidos).matches()) errores.add("Ingrese sus apellidos (solo letras).");
            if (nacimiento == null) {
                errores.add("Ingrese su fecha de nacimiento.");
            } else {
                LocalDate refEdad = recogida != null ? recogida.toLocalDate() : LocalDate.now();
                if (nacimiento.isAfter(refEdad.minusYears(21))) {
                    errores.add("Debe tener al menos 21 años a la fecha de recogida para alquilar un vehículo (RN-21).");
                }
            }
            if (correo.isEmpty() || !CORREO.matcher(correo).matches()) {
                errores.add("Ingrese un correo electrónico válido.");
            } else if (!correo.equalsIgnoreCase(correoConf)) {
                errores.add("Los correos electrónicos ingresados no coinciden.");
            }
            if (!telefono.isEmpty() && !TELEFONO.matcher(telefono).matches()) {
                errores.add("El teléfono debe tener entre 9 y 15 dígitos.");
            }
            if (!LICENCIA.matcher(licencia).matches()) {
                errores.add("La licencia de conducir debe tener 8 o 9 caracteres alfanuméricos.");
            }
            if (vencLic == null) {
                errores.add("Ingrese la fecha de vencimiento de su licencia de conducir.");
            } else if (devolucion != null && vencLic.isBefore(devolucion.toLocalDate())) {
                errores.add("La licencia de conducir debe estar vigente hasta la fecha de devolución.");
            }

            datosInvitado = new DatosInvitado(
                    tipoDocId, numDoc, nombres, apellidos, nacimiento, correo,
                    telefono.isEmpty() ? null : telefono,
                    direccion.isEmpty() ? null : direccion,
                    licencia, vencLic
            );

            // En modo invitado, el titular es el conductor salvo que marque conductor distinto
            if ("1".equals(texto(req, "conductorDistinto"))) {
                condNombres = texto(req, "cond_nombres");
                condApellidos = texto(req, "cond_apellidos");
                condLicencia = texto(req, "cond_licencia").toUpperCase();
                condVencLic = parseFecha(req, "cond_vencimiento");
                validarConductor(condNombres, condApellidos, condLicencia, condVencLic, devolucion, errores);
            } else {
                condNombres = nombres;
                condApellidos = apellidos;
                condLicencia = licencia;
                condVencLic = vencLic;
            }
            correoConfirmacion = correo;
            nombreConfirmacion = (nombres + " " + apellidos).trim();
        } else {
            condNombres = texto(req, "cond_nombres");
            condApellidos = texto(req, "cond_apellidos");
            condLicencia = texto(req, "cond_licencia").toUpperCase();
            condVencLic = parseFecha(req, "cond_vencimiento");
            validarConductor(condNombres, condApellidos, condLicencia, condVencLic, devolucion, errores);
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

            String vehiculosJson = "[{\"vehiculoId\":" + vehiculo.vehiculoId()
                    + ",\"nombres\":\"" + escJson(condNombres)
                    + "\",\"apellidos\":\"" + escJson(condApellidos)
                    + "\",\"licencia\":\"" + escJson(condLicencia)
                    + "\",\"vencimiento\":\"" + condVencLic.toString() + "\"}]";

            ReservaAlquiler ra = new ReservaAlquiler();
            ra.setClienteId(clienteId);
            ra.setSucursalRecogidaId(sucursalRecogidaId);
            ra.setSucursalDevolucionId(sucursalDevolucionId);
            ra.setFechaHoraRecogida(recogida);
            ra.setFechaHoraDevPrevista(devolucion);

            int reservaId = alquilerDAO.registrar(ra, vehiculosJson, "[]", seguroId, trabajadorWebId);

            ComprobanteAlquilerDatos comp = autoservicioDAO.obtenerComprobanteAlquiler(reservaId);
            String codigo = comp != null ? comp.codigo() : CodigoFormato.reservaAlquiler(reservaId, LocalDateTime.now());
            String rango = recogida.format(FMT_FECHA_HORA) + " al " + devolucion.format(FMT_FECHA_HORA);
            String sucNom = comp != null ? comp.sucursalRecogida() : vehiculo.sucursalActualNombre();
            BigDecimal totalAlq = comp != null ? comp.montoAlquiler() : BigDecimal.ZERO;
            BigDecimal depGar = comp != null ? comp.depositoGarantia() : vehiculo.depositoGarantia();

            // Envío de correo en modo best-effort: nunca falla la reserva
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
        } catch (IllegalStateException e) {
            errores.add(e.getMessage());
            mostrarFormulario(req, res, vehiculo, esClienteLogueado ? usuario : null, errores);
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
        req.setAttribute("etiquetaIdentificador", VehiculoIdentificador.ETIQUETA_UI);
        req.setAttribute("esInvitado", clienteLogueado == null);

        try {
            if (vehiculoSel == null) {
                req.setAttribute("vehiculosDisponibles", autoservicioDAO.listarVehiculosAlquilerDisponibles());
            }
            req.setAttribute("sucursales", alquilerDAO.listarSucursales());
            req.setAttribute("seguros", alquilerDAO.listarSeguros());
            if (clienteLogueado == null) {
                req.setAttribute("tiposDocumento", personaDAO.listarTiposDocumento());
            } else {
                req.setAttribute("perfilCliente", autoservicioDAO.obtenerPerfilCliente(clienteLogueado.getId()));
            }
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los datos para el alquiler."));
        }

        // Fechas sugeridas por defecto (mañana 10:00 por 2 días) si aún no hay valores enviados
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
        if (param == null || param.isBlank()) return null;
        try {
            int id = IdCodec.decode(IdCodec.ENTIDAD_VEHICULO, param);
            return autoservicioDAO.obtenerVehiculoAlquilerDisponible(id);
        } catch (IdInvalidoException e) {
            if (IntegracionModulos.ACEPTAR_ID_VEHICULO_NUMERICO_EN_CHECKOUT && param.matches("\\d+")) {
                try {
                    return autoservicioDAO.obtenerVehiculoAlquilerDisponible(Integer.parseInt(param));
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
            return null;
        }
    }

    private void validarConductor(String nombres, String apellidos, String licencia,
                                  LocalDate venc, LocalDateTime devolucion, List<String> errores) {
        if (nombres.isEmpty() || !SOLO_LETRAS.matcher(nombres).matches()) {
            errores.add("Ingrese los nombres del conductor (solo letras).");
        }
        if (apellidos.isEmpty() || !SOLO_LETRAS.matcher(apellidos).matches()) {
            errores.add("Ingrese los apellidos del conductor (solo letras).");
        }
        if (!LICENCIA.matcher(licencia).matches()) {
            errores.add("La licencia del conductor debe tener 8 o 9 caracteres alfanuméricos.");
        }
        if (venc == null) {
            errores.add("Indique la fecha de vencimiento de la licencia del conductor.");
        } else if (devolucion != null && venc.isBefore(devolucion.toLocalDate())) {
            errores.add("La licencia del conductor vence antes de la devolución prevista.");
        }
    }

    private void validarPagoSimulado(HttpServletRequest req, List<String> errores) {
        String titular = texto(req, "pago_titular");
        String num = texto(req, "pago_numero").replaceAll("[\\s-]", "");
        String exp = texto(req, "pago_exp");
        String cvv = texto(req, "pago_cvv");

        if (titular.length() < 3) {
            errores.add("Ingrese el nombre del titular de la tarjeta.");
        }
        if (!num.matches("\\d{13,19}")) {
            errores.add("Ingrese un número de tarjeta válido (13 a 19 dígitos, pasarela de prueba).");
        }
        if (!exp.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            errores.add("Ingrese el vencimiento de la tarjeta en formato MM/AA.");
        }
        if (!cvv.matches("\\d{3,4}")) {
            errores.add("Ingrese un código CVV válido (3 o 4 dígitos).");
        }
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

    private static String escJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
