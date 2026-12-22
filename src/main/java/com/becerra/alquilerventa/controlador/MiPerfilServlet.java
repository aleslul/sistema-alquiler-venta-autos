package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.PersonaDAO;
import com.becerra.alquilerventa.dao.impl.PersonaDAOImpl;
import com.becerra.alquilerventa.modelo.ClienteJuridico;
import com.becerra.alquilerventa.modelo.ClienteNatural;
import com.becerra.alquilerventa.modelo.Persona;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.CsrfUtil;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Centro de cuenta para clientes autenticados: edición de perfil, actualización
 * de documentos importantes (DNI/RUC y licencia de conducir) y cambio de contraseña.
 */
@WebServlet("/mi-perfil")
public class MiPerfilServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/cliente/mi-perfil.jsp";
    private static final Pattern SOLO_LETRAS = Pattern.compile("[\\p{L} ]+");
    private static final Pattern LICENCIA = Pattern.compile("[A-Za-z0-9]{8,9}");
    private static final Pattern TELEFONO = Pattern.compile("[+]?[0-9\\s]{9,15}");
    private static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final PersonaDAO personaDAO = new PersonaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        if (usuario == null) {
            res.sendRedirect(req.getContextPath() + "/login?motivo=requerido");
            return;
        }
        FlashUtil.mover(req);
        cargarYMostrar(req, res, usuario.getId(), null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        if (usuario == null) {
            res.sendRedirect(req.getContextPath() + "/login?motivo=requerido");
            return;
        }

        String accion = texto(req, "accion");
        if ("contrasena".equalsIgnoreCase(accion)) {
            cambiarContrasena(req, res, usuario.getId());
        } else {
            actualizarPerfil(req, res, usuario.getId());
        }
    }

    private void actualizarPerfil(HttpServletRequest req, HttpServletResponse res, int personaId)
            throws ServletException, IOException {
        Persona actual = personaDAO.obtenerPorId(personaId);
        if (actual == null) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        List<String> errores = new ArrayList<>();

        int tipoDocId = entero(req, "tipoDocumentoId");
        String numDoc = texto(req, "numeroDocumento");
        String correo = texto(req, "correo");
        String telefono = texto(req, "telefono");
        String direccion = texto(req, "direccion");

        if (tipoDocId <= 0) {
            errores.add("Seleccione un tipo de documento válido.");
        } else {
            actual.setTipoDocumentoId(tipoDocId);
        }

        if (numDoc.isEmpty() || numDoc.length() < 8 || numDoc.length() > 15) {
            errores.add("El número de documento debe tener entre 8 y 15 caracteres.");
        }
        if (correo.isEmpty() || !CORREO.matcher(correo).matches()) {
            errores.add("Ingrese un correo electrónico válido.");
        }
        if (!telefono.isEmpty() && !TELEFONO.matcher(telefono).matches()) {
            errores.add("El teléfono debe tener entre 9 y 15 dígitos.");
        }

        actual.setNumeroDocumento(numDoc);
        actual.setCorreo(correo);
        actual.setTelefono(telefono.isEmpty() ? null : telefono);
        actual.setDireccion(direccion.isEmpty() ? null : direccion);
        actual.setEstadoUsuario("Activo");

        if (actual instanceof ClienteNatural cn) {
            String nombres = texto(req, "nombres");
            String apellidos = texto(req, "apellidos");
            LocalDate nacimiento = parseFecha(req, "fechaNacimiento", "La fecha de nacimiento no es válida.", errores);
            String licencia = texto(req, "licenciaConducir").toUpperCase();
            LocalDate vencLicencia = parseFecha(req, "fechaVencimientoLicencia", "La fecha de vencimiento de licencia no es válida.", errores);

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
                if (texto(req, "fechaNacimiento").isEmpty()) {
                    errores.add("La fecha de nacimiento es obligatoria.");
                }
            } else if (nacimiento.isAfter(LocalDate.now().minusYears(18))) {
                errores.add("Debe ser mayor de 18 años.");
            }
            if (!licencia.isEmpty() && !LICENCIA.matcher(licencia).matches()) {
                errores.add("La licencia de conducir debe tener 8 o 9 caracteres alfanuméricos.");
            }
            if (!licencia.isEmpty() && vencLicencia == null) {
                errores.add("Indique la fecha de vencimiento de su licencia de conducir.");
            } else if (vencLicencia != null && !vencLicencia.isAfter(LocalDate.now())) {
                errores.add("La fecha de vencimiento de la licencia debe ser posterior a hoy.");
            }
        } else if (actual instanceof ClienteJuridico cj) {
            String razon = texto(req, "razonSocial");
            String rep = texto(req, "representanteLegal");
            String giro = texto(req, "giroNegocio");

            cj.setRazonSocial(razon);
            cj.setRepresentanteLegal(rep);
            cj.setGiroNegocio(giro.isEmpty() ? null : giro);

            if (razon.isEmpty()) {
                errores.add("La razón social es obligatoria.");
            }
            if (rep.isEmpty() || !SOLO_LETRAS.matcher(rep).matches()) {
                errores.add("Ingrese el representante legal (solo letras).");
            }
        }

        if (!errores.isEmpty()) {
            cargarYMostrar(req, res, personaId, actual, errores);
            return;
        }

        try {
            personaDAO.actualizar(actual);
            CsrfUtil.rotar(req);
            FlashUtil.guardarMensaje(req, "Tus datos y documentos se actualizaron correctamente.");
            res.sendRedirect(req.getContextPath() + "/mi-perfil");
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo actualizar tu perfil. Verifica que el correo o documento no estén en uso."));
            cargarYMostrar(req, res, personaId, actual, errores);
        }
    }

    private void cambiarContrasena(HttpServletRequest req, HttpServletResponse res, int personaId)
            throws ServletException, IOException {
        Persona actual = personaDAO.obtenerPorId(personaId);
        if (actual == null) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        List<String> errores = new ArrayList<>();
        String claveActual = req.getParameter("contrasenaActual") == null ? "" : req.getParameter("contrasenaActual");
        String claveNueva = req.getParameter("contrasenaNueva") == null ? "" : req.getParameter("contrasenaNueva");
        String confirmar = req.getParameter("confirmarContrasena") == null ? "" : req.getParameter("confirmarContrasena");

        if (actual.getPasswordHash() == null || !BCrypt.checkpw(claveActual, actual.getPasswordHash())) {
            errores.add("La contraseña actual ingresada no es correcta.");
        }
        if (claveNueva.length() < 8) {
            errores.add("La nueva contraseña debe tener al menos 8 caracteres.");
        } else if (!claveNueva.equals(confirmar)) {
            errores.add("La confirmación de la nueva contraseña no coincide.");
        }

        if (!errores.isEmpty()) {
            req.setAttribute("tabActiva", "seguridad");
            cargarYMostrar(req, res, personaId, actual, errores);
            return;
        }

        try {
            actual.setPasswordHash(BCrypt.hashpw(claveNueva, BCrypt.gensalt()));
            personaDAO.actualizar(actual);
            CsrfUtil.rotar(req);
            FlashUtil.guardarMensaje(req, "Tu contraseña se actualizó correctamente.");
            res.sendRedirect(req.getContextPath() + "/mi-perfil");
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo actualizar la contraseña."));
            req.setAttribute("tabActiva", "seguridad");
            cargarYMostrar(req, res, personaId, actual, errores);
        }
    }

    private void cargarYMostrar(HttpServletRequest req, HttpServletResponse res, int personaId,
                                Persona personaOverride, List<String> errores) throws ServletException, IOException {
        try {
            Persona p = personaOverride != null ? personaOverride : personaDAO.obtenerPorId(personaId);
            req.setAttribute("persona", p);
            req.setAttribute("esNatural", p instanceof ClienteNatural);
            req.setAttribute("esJuridico", p instanceof ClienteJuridico);
            if (p instanceof ClienteNatural cn) {
                req.setAttribute("clienteNatural", cn);
                boolean licenciaPorVencer = cn.getFechaVencimientoLicencia() != null
                        && !cn.getFechaVencimientoLicencia().isAfter(LocalDate.now().plusDays(30));
                req.setAttribute("licenciaPorVencer", licenciaPorVencer);
            } else if (p instanceof ClienteJuridico cj) {
                req.setAttribute("clienteJuridico", cj);
            }
            req.setAttribute("tiposDocumento", personaDAO.listarTiposDocumento());
            req.setAttribute("hoy", LocalDate.now().toString());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudo cargar tu información de perfil."));
        }
        req.setAttribute("errores", errores);
        req.getRequestDispatcher(VISTA).forward(req, res);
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

    private int entero(HttpServletRequest req, String nombre) {
        try { return Integer.parseInt(texto(req, nombre)); } catch (NumberFormatException e) { return 0; }
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }
}
