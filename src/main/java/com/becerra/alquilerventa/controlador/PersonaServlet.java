package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.PersonaDAO;
import com.becerra.alquilerventa.dao.impl.PersonaDAOImpl;
import com.becerra.alquilerventa.modelo.ClienteJuridico;
import com.becerra.alquilerventa.modelo.ClienteNatural;
import com.becerra.alquilerventa.modelo.Persona;
import com.becerra.alquilerventa.modelo.Trabajador;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {"/personas", "/personas/*"})
public class PersonaServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/persona/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/persona/formulario.jsp";

    private static final int TAMANO_PAGINA = 20;

    private final PersonaDAO personaDAO = new PersonaDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();

        if (path == null || path.equals("/")) {
            listar(request, response);
            return;
        }

        if (path.equals("/nuevo") || path.equals("/nuevo/")) {
            mostrarFormulario(request, response, new Persona(), null);
            return;
        }

        String limpio = path.startsWith("/") ? path.substring(1) : path;
        if (limpio.endsWith("/")) {
            limpio = limpio.substring(0, limpio.length() - 1);
        }
        String[] segmentos = limpio.split("/");

        if (segmentos.length == 2 && "editar".equals(segmentos[1])) {
            editar(request, response, segmentos[0]);
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");

        if ("guardar".equals(accion)) {
            guardar(request, response);
        } else if ("eliminar".equals(accion)) {
            eliminar(request, response);
        } else {
            redirigirAlListado(request, response);
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        FlashUtil.mover(request);
        String q = texto(request, "q");
        String estado = texto(request, "estado");
        String grupo = texto(request, "grupo");
        if (grupo.isEmpty()) grupo = "TODOS";
        String subtipo = "CLIENTE".equalsIgnoreCase(grupo) ? texto(request, "subtipo") : "TODOS";
        if (subtipo.isEmpty()) subtipo = "TODOS";
        int paginaNum = parsePagina(request.getParameter("pagina"));

        request.setAttribute("filtroQ", q);
        request.setAttribute("filtroEstado", estado);
        request.setAttribute("filtroGrupo", grupo.toUpperCase());
        request.setAttribute("filtroSubtipo", subtipo.toUpperCase());

        try {
            Pagina<Persona> pagina = personaDAO.listarPaginado(q, estado, grupo, subtipo, paginaNum, TAMANO_PAGINA);
            request.setAttribute("pagina", pagina);
            request.setAttribute("personas", pagina.elementos());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudo cargar el listado de personas."));
            request.setAttribute("pagina", Pagina.of(List.of(), 1, TAMANO_PAGINA, 0));
            request.setAttribute("personas", List.of());
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private int parsePagina(String raw) {
        if (raw == null || raw.isBlank()) return 1;
        try {
            int p = Integer.parseInt(raw.trim());
            return Math.max(1, p);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private void editar(HttpServletRequest request, HttpServletResponse response, String token)
            throws ServletException, IOException {
        int id;
        try {
            id = IdCodec.decode(IdCodec.ENTIDAD_PERSONA, token);
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            Persona p = personaDAO.obtenerPorId(id);
            if (p == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            mostrarFormulario(request, response, p, null);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo obtener la información de la persona."));
            redirigirAlListado(request, response);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        String tokenPersona = texto(request, "personaToken");
        int personaId = 0;

        if (!tokenPersona.isEmpty()) {
            try {
                personaId = IdCodec.decode(IdCodec.ENTIDAD_PERSONA, tokenPersona);
            } catch (IdInvalidoException e) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        Persona p = leerFormulario(request, personaId, tokenPersona, errores);

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, p, errores);
            return;
        }

        try {
            if (p.getPersonaId() > 0) {
                personaDAO.actualizar(p);
                FlashUtil.guardarMensaje(request, "Persona actualizada correctamente.");
            } else {
                personaDAO.insertar(p);
                FlashUtil.guardarMensaje(request, "Persona registrada correctamente.");
            }
            redirigirAlListado(request, response);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo guardar el registro. Verifique que el documento, correo o código no estén duplicados."));
            mostrarFormulario(request, response, p, errores);
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id;
        try {
            id = IdCodec.decode(IdCodec.ENTIDAD_PERSONA, texto(request, "token"));
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            personaDAO.eliminar(id);
            FlashUtil.guardarMensaje(request, "Persona eliminada correctamente.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se puede eliminar a la persona porque tiene registros asociados."));
        }
        redirigirAlListado(request, response);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   Persona persona, List<String> errores)
            throws ServletException, IOException {
        if (persona.getPersonaId() > 0 && (persona.getToken() == null || persona.getToken().isBlank())) {
            persona.setToken(IdCodec.encode(IdCodec.ENTIDAD_PERSONA, persona.getPersonaId()));
        }
        request.setAttribute("persona", persona);
        request.setAttribute("errores", errores);
        request.setAttribute("tipoRegistro", persona.getCodigoTipo());
        request.setAttribute("clienteNatural",
                persona instanceof ClienteNatural c ? c : new ClienteNatural());
        request.setAttribute("clienteJuridico",
                persona instanceof ClienteJuridico c ? c : new ClienteJuridico());
        request.setAttribute("trabajador",
                persona instanceof Trabajador t ? t : new Trabajador());

        try {
            request.setAttribute("tiposDocumento", personaDAO.listarTiposDocumento());
            request.setAttribute("rolesTrabajador", personaDAO.listarRolesTrabajador());
            request.setAttribute("sucursales", personaDAO.listarSucursales());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar las listas desplegables."));
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private Persona leerFormulario(HttpServletRequest request, int personaId, String personaToken, List<String> errores) {
        Persona p = switch (texto(request, "tipoRegistro")) {
            case Persona.CLIENTE_NATURAL -> leerClienteNatural(request, errores);
            case Persona.CLIENTE_JURIDICO -> leerClienteJuridico(request, errores);
            case Persona.TRABAJADOR -> leerTrabajador(request, errores);
            default -> {
                errores.add("Debe seleccionar un rol para la persona.");
                yield new Persona();
            }
        };

        if (personaId > 0) {
            p.setPersonaId(personaId);
            p.setToken(personaToken);
        }

        try {
            p.setTipoDocumentoId(Integer.parseInt(texto(request, "tipoDocumentoId")));
            if (p.getTipoDocumentoId() <= 0) errores.add("Seleccione un tipo de documento.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un tipo de documento.");
        }

        p.setNumeroDocumento(texto(request, "numeroDocumento"));
        p.setCorreo(texto(request, "correo"));
        p.setTelefono(texto(request, "telefono"));
        p.setDireccion(texto(request, "direccion"));
        p.setEstadoUsuario(texto(request, "estadoUsuario"));

        String claveIngresada = texto(request, "passwordHash");
        String claveActual = texto(request, "passwordHashActual");

        if (!claveIngresada.isEmpty()) {
            p.setPasswordHash(org.mindrot.jbcrypt.BCrypt.hashpw(claveIngresada, org.mindrot.jbcrypt.BCrypt.gensalt()));
        } else {
            p.setPasswordHash(claveActual.isEmpty() ? null : claveActual);
        }

        if (p.getNumeroDocumento().isEmpty()) errores.add("El número de documento es obligatorio.");
        if (p.getCorreo().isEmpty()) errores.add("El correo es obligatorio.");
        if (p.getEstadoUsuario().isEmpty()) errores.add("Seleccione el estado del usuario.");

        return p;
    }

    private ClienteNatural leerClienteNatural(HttpServletRequest request, List<String> errores) {
        ClienteNatural c = new ClienteNatural();
        c.setNombres(texto(request, "cn_nombres"));
        c.setApellidos(texto(request, "cn_apellidos"));
        c.setFechaNacimiento(fecha(request, "cn_fechaNacimiento", "La fecha de nacimiento no es válida.", errores));
        c.setLicenciaConducir(texto(request, "cn_licencia"));
        c.setFechaVencimientoLicencia(fecha(request, "cn_fechaVencLicencia", "La fecha de vencimiento de la licencia no es válida.", errores));

        if (c.getNombres().isEmpty()) errores.add("Los nombres del cliente son obligatorios.");
        if (c.getApellidos().isEmpty()) errores.add("Los apellidos del cliente son obligatorios.");
        if (c.getFechaNacimiento() == null && texto(request, "cn_fechaNacimiento").isEmpty()) {
            errores.add("La fecha de nacimiento es obligatoria.");
        }
        return c;
    }

    private ClienteJuridico leerClienteJuridico(HttpServletRequest request, List<String> errores) {
        ClienteJuridico c = new ClienteJuridico();
        c.setRazonSocial(texto(request, "cj_razonSocial"));
        c.setRepresentanteLegal(texto(request, "cj_representante"));
        c.setGiroNegocio(texto(request, "cj_giro"));

        if (c.getRazonSocial().isEmpty()) errores.add("La razón social es obligatoria.");
        if (c.getRepresentanteLegal().isEmpty()) errores.add("El representante legal es obligatorio.");
        return c;
    }

    private Trabajador leerTrabajador(HttpServletRequest request, List<String> errores) {
        Trabajador t = new Trabajador();
        t.setNombres(texto(request, "tr_nombres"));
        t.setApellidos(texto(request, "tr_apellidos"));
        t.setCodigoEmpleado(texto(request, "tr_codigo"));

        try {
            t.setSucursalId(Integer.parseInt(texto(request, "tr_sucursalId")));
            if (t.getSucursalId() <= 0) errores.add("Seleccione una sucursal.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una sucursal.");
        }
        try {
            t.setRolTrabajadorId(Integer.parseInt(texto(request, "tr_rolId")));
            if (t.getRolTrabajadorId() <= 0) errores.add("Seleccione un rol de trabajador.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un rol de trabajador.");
        }

        if (t.getNombres().isEmpty()) errores.add("Los nombres del trabajador son obligatorios.");
        if (t.getApellidos().isEmpty()) errores.add("Los apellidos del trabajador son obligatorios.");
        return t;
    }

    private LocalDate fecha(HttpServletRequest request, String nombre, String mensajeError, List<String> errores) {
        String valor = texto(request, nombre);
        if (valor.isEmpty()) return null;
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            errores.add(mensajeError);
            return null;
        }
    }

    private String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    private void redirigirAlListado(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/personas");
    }
}
