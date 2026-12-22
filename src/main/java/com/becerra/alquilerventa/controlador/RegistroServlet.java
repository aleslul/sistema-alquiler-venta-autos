package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.AutoservicioDAO;
import com.becerra.alquilerventa.dao.PersonaDAO;
import com.becerra.alquilerventa.dao.impl.AutoservicioDAOImpl;
import com.becerra.alquilerventa.dao.impl.PersonaDAOImpl;
import com.becerra.alquilerventa.modelo.ClienteJuridico;
import com.becerra.alquilerventa.modelo.ClienteNatural;
import com.becerra.alquilerventa.modelo.Persona;
import com.becerra.alquilerventa.seguridad.CookieUtil;
import com.becerra.alquilerventa.seguridad.JwtUtil;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.CsrfUtil;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.UrlSeguraUtil;
import io.jsonwebtoken.JwtException;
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
import java.util.regex.Pattern;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Registro público de clientes (Persona Natural o Persona Jurídica).
 * Por seguridad, nunca permite crear cuentas de tipo Trabajador ni modificar el estado inicial.
 */
@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/persona/registro.jsp";
    private static final Pattern SOLO_LETRAS = Pattern.compile("[\\p{L} ]+");
    private static final Pattern LICENCIA = Pattern.compile("[A-Za-z0-9]{8,9}");
    private static final Pattern TELEFONO = Pattern.compile("[+]?[0-9\\s]{9,15}");
    private static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final PersonaDAO personaDAO = new PersonaDAOImpl();
    private final AutoservicioDAO autoservicioDAO = new AutoservicioDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String siguiente = UrlSeguraUtil.sanitizarSiguiente(req.getParameter("siguiente"));
        String token = CookieUtil.leerToken(req);
        if (token != null) {
            try {
                UsuarioSesion usuario = JwtUtil.validar(token);
                res.sendRedirect(req.getContextPath() + LoginServlet.resolverDestinoPostLogin(usuario, siguiente));
                return;
            } catch (JwtException | IllegalArgumentException e) {
                CookieUtil.eliminar(req, res);
            }
        }

        String tipoParam = texto(req, "tipo");
        boolean preseleccionEmpresa = "empresa".equalsIgnoreCase(tipoParam)
                || Persona.CLIENTE_JURIDICO.equalsIgnoreCase(tipoParam);
        if (preseleccionEmpresa) {
            mostrarFormulario(req, res, new ClienteJuridico(), Persona.CLIENTE_JURIDICO, null, siguiente);
        } else {
            mostrarFormulario(req, res, new ClienteNatural(), Persona.CLIENTE_NATURAL, null, siguiente);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String siguiente = UrlSeguraUtil.sanitizarSiguiente(req.getParameter("siguiente"));
        List<String> errores = new ArrayList<>();

        String tipoCliente = texto(req, "tipoRegistro");
        Persona persona;

        // Solo se permiten cuentas de cliente en el autorregistro público
        if (Persona.CLIENTE_NATURAL.equals(tipoCliente)) {
            persona = leerClienteNatural(req, errores);
        } else if (Persona.CLIENTE_JURIDICO.equals(tipoCliente)) {
            persona = leerClienteJuridico(req, errores);
        } else {
            errores.add("Seleccione si desea registrarse como Cliente Natural o Cliente Jurídico.");
            tipoCliente = Persona.CLIENTE_NATURAL;
            persona = new ClienteNatural();
        }

        try {
            int tipoDocId = Integer.parseInt(texto(req, "tipoDocumentoId"));
            if (tipoDocId <= 0) {
                errores.add("Seleccione un tipo de documento.");
            } else {
                persona.setTipoDocumentoId(tipoDocId);
            }
        } catch (NumberFormatException e) {
            errores.add("Seleccione un tipo de documento válido.");
        }

        String numeroDocumento = texto(req, "numeroDocumento");
        String correo = texto(req, "correo");
        String telefono = texto(req, "telefono");
        String direccion = texto(req, "direccion");
        String clave = req.getParameter("contrasena") == null ? "" : req.getParameter("contrasena");
        String confirmar = req.getParameter("confirmarContrasena") == null ? "" : req.getParameter("confirmarContrasena");

        persona.setNumeroDocumento(numeroDocumento);
        persona.setCorreo(correo);
        persona.setTelefono(telefono.isEmpty() ? null : telefono);
        persona.setDireccion(direccion.isEmpty() ? null : direccion);
        persona.setEstadoUsuario("Activo"); // Siempre forzado en el servidor

        if (numeroDocumento.isEmpty()) {
            errores.add("El número de documento es obligatorio.");
        } else if (numeroDocumento.length() < 8 || numeroDocumento.length() > 15) {
            errores.add("El número de documento debe tener entre 8 y 15 caracteres.");
        }

        if (correo.isEmpty() || !CORREO.matcher(correo).matches()) {
            errores.add("Ingrese un correo electrónico válido.");
        }

        if (!telefono.isEmpty() && !TELEFONO.matcher(telefono).matches()) {
            errores.add("El teléfono ingresado no tiene un formato válido (9 a 15 dígitos).");
        }

        if (clave.length() < 8) {
            errores.add("La contraseña debe tener al menos 8 caracteres.");
        } else if (!clave.equals(confirmar)) {
            errores.add("Las contraseñas no coinciden.");
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, persona, tipoCliente, errores, siguiente);
            return;
        }

        persona.setPasswordHash(BCrypt.hashpw(clave, BCrypt.gensalt()));

        try {
            // Si el cliente había alquilado antes como invitado (Password_Hash IS NULL),
            // activamos su cuenta y hereda automáticamente su historial en /mis-reservas.
            boolean activada = autoservicioDAO.activarCuentaInvitadoSiExiste(persona);
            if (!activada) {
                personaDAO.insertar(persona);
            }
            CsrfUtil.rotar(req);
            String destino = req.getContextPath() + "/login?motivo=registrado";
            if (siguiente != null) {
                destino += "&siguiente=" + UrlSeguraUtil.codificarParametro(siguiente);
            }
            res.sendRedirect(destino);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo completar el registro. Verifique que su documento o correo no estén ya registrados."));
            mostrarFormulario(req, res, persona, tipoCliente, errores, siguiente);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   Persona persona, String tipoRegistro, List<String> errores, String siguiente)
            throws ServletException, IOException {
        req.setAttribute("persona", persona);
        req.setAttribute("tipoRegistro", tipoRegistro);
        req.setAttribute("errores", errores);
        req.setAttribute("clienteNatural", persona instanceof ClienteNatural cn ? cn : new ClienteNatural());
        req.setAttribute("clienteJuridico", persona instanceof ClienteJuridico cj ? cj : new ClienteJuridico());
        if (siguiente != null) {
            req.setAttribute("siguiente", siguiente);
            req.setAttribute("siguienteCodificado", UrlSeguraUtil.codificarParametro(siguiente));
        }

        try {
            req.setAttribute("tiposDocumento", personaDAO.listarTiposDocumento());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los tipos de documento."));
        }
        req.getRequestDispatcher(VISTA).forward(req, res);
    }

    private ClienteNatural leerClienteNatural(HttpServletRequest req, List<String> errores) {
        ClienteNatural cn = new ClienteNatural();
        String nombres = texto(req, "cn_nombres");
        String apellidos = texto(req, "cn_apellidos");
        LocalDate nacimiento = parseFecha(req, "cn_fechaNacimiento", "La fecha de nacimiento no es válida.", errores);
        String licencia = texto(req, "cn_licencia").toUpperCase();
        LocalDate vencLicencia = parseFecha(req, "cn_fechaVencLicencia", "La fecha de vencimiento de licencia no es válida.", errores);

        cn.setNombres(nombres);
        cn.setApellidos(apellidos);
        cn.setFechaNacimiento(nacimiento);
        cn.setLicenciaConducir(licencia.isEmpty() ? null : licencia);
        cn.setFechaVencimientoLicencia(vencLicencia);

        if (nombres.isEmpty() || !SOLO_LETRAS.matcher(nombres).matches()) {
            errores.add("Ingrese sus nombres (solo letras).");
        }
        if (apellidos.isEmpty() || !SOLO_LETRAS.matcher(apellidos).matches()) {
            errores.add("Ingrese sus apellidos (solo letras).");
        }
        if (nacimiento == null) {
            if (texto(req, "cn_fechaNacimiento").isEmpty()) {
                errores.add("La fecha de nacimiento es obligatoria.");
            }
        } else if (nacimiento.isAfter(LocalDate.now().minusYears(18))) {
            errores.add("Debe ser mayor de 18 años para crear una cuenta.");
        }

        if (!licencia.isEmpty() && !LICENCIA.matcher(licencia).matches()) {
            errores.add("La licencia de conducir debe tener 8 o 9 caracteres alfanuméricos.");
        }
        if (vencLicencia != null && !vencLicencia.isAfter(LocalDate.now())) {
            errores.add("La licencia de conducir debe estar vigente.");
        }

        return cn;
    }

    private ClienteJuridico leerClienteJuridico(HttpServletRequest req, List<String> errores) {
        ClienteJuridico cj = new ClienteJuridico();
        String razon = texto(req, "cj_razonSocial");
        String representante = texto(req, "cj_representante");
        String giro = texto(req, "cj_giro");

        cj.setRazonSocial(razon);
        cj.setRepresentanteLegal(representante);
        cj.setGiroNegocio(giro.isEmpty() ? null : giro);

        if (razon.isEmpty()) {
            errores.add("La razón social es obligatoria.");
        }
        if (representante.isEmpty() || !SOLO_LETRAS.matcher(representante).matches()) {
            errores.add("Ingrese el representante legal (solo letras).");
        }
        return cj;
    }

    private LocalDate parseFecha(HttpServletRequest req, String nombre, String mensajeError, List<String> errores) {
        String valor = texto(req, nombre);
        if (valor.isEmpty()) return null;
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            errores.add(mensajeError);
            return null;
        }
    }

    private String texto(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }
}
