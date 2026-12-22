package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.PermisoAccesoDAO;
import com.becerra.alquilerventa.dao.impl.PermisoAccesoDAOImpl;
import com.becerra.alquilerventa.modelo.PermisoAcceso;
import com.becerra.alquilerventa.seguridad.PermisoAccesoServicio;
import com.becerra.alquilerventa.seguridad.Permisos;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel exclusivo del Administrador para otorgar, modificar o revocar permisos
 * dinámicos por rol o cuenta específica (permanentes o temporales con expiración).
 */
@WebServlet("/permisos")
public class PermisoAccesoServlet extends HttpServlet {

    private static final String VISTA_GESTIONAR = "/WEB-INF/views/permiso/gestionar.jsp";
    private final PermisoAccesoDAO permisoDAO = new PermisoAccesoDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        FlashUtil.mover(req);
        cargarVista(req, res, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = texto(req, "accion");

        if ("guardar".equals(accion)) {
            guardar(req, res);
        } else if ("revocar".equals(accion)) {
            revocar(req, res);
        } else {
            redirigir(req, res);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        PermisoAcceso p = new PermisoAcceso();

        String tipoObjetivo = texto(req, "tipoObjetivo").toUpperCase();
        String rolObjetivo = texto(req, "rolObjetivo");
        String personaIdTxt = texto(req, "personaId");
        String modulo = texto(req, "modulo").toUpperCase();
        String nivelAcceso = texto(req, "nivelAcceso").toUpperCase();
        String duracionTipo = texto(req, "duracionTipo").toUpperCase();
        String fechaExpTxt = texto(req, "fechaExpiracion");
        String motivo = texto(req, "motivo");

        if (!PermisoAcceso.TIPO_ROL.equals(tipoObjetivo) && !PermisoAcceso.TIPO_USUARIO.equals(tipoObjetivo)) {
            errores.add("Seleccione si el permiso aplica a un Rol o a una Cuenta específica.");
        }
        p.setTipoObjetivo(tipoObjetivo);

        if (PermisoAcceso.TIPO_ROL.equals(tipoObjetivo)) {
            if (rolObjetivo.isEmpty() || "ADMINISTRADOR".equalsIgnoreCase(rolObjetivo) || "CLIENTE".equalsIgnoreCase(rolObjetivo)) {
                errores.add("Seleccione un rol de trabajador delegable.");
            }
            p.setRolObjetivo(rolObjetivo);
            p.setPersonaId(null);
        } else if (PermisoAcceso.TIPO_USUARIO.equals(tipoObjetivo)) {
            try {
                int personaId = Integer.parseInt(personaIdTxt);
                if (personaId <= 0) errores.add("Seleccione una cuenta de trabajador.");
                else p.setPersonaId(personaId);
            } catch (NumberFormatException e) {
                errores.add("Seleccione una cuenta de trabajador válida.");
            }
            p.setRolObjetivo(null);
        }

        if (!Permisos.esModuloDelegableValido(modulo)) {
            errores.add("Seleccione un módulo válido.");
        }
        p.setModulo(modulo);

        if (!PermisoAcceso.NIVEL_COMPLETO.equals(nivelAcceso)
                && !PermisoAcceso.NIVEL_LECTURA.equals(nivelAcceso)
                && !PermisoAcceso.NIVEL_DENEGADO.equals(nivelAcceso)) {
            errores.add("Seleccione un nivel de acceso válido (Completo, Solo lectura o Denegado).");
        }
        p.setNivelAcceso(nivelAcceso);

        LocalDateTime expiracion = resolverExpiracion(duracionTipo, fechaExpTxt, errores);
        p.setFechaExpiracion(expiracion);

        if (motivo.length() > 255) {
            errores.add("El motivo no debe superar los 255 caracteres.");
        }
        p.setMotivo(motivo.isEmpty() ? null : motivo);

        UsuarioSesion admin = (UsuarioSesion) req.getAttribute("usuarioActual");
        if (admin != null) {
            p.setOtorgadoPorId(admin.getId());
        }

        if (!errores.isEmpty()) {
            cargarVista(req, res, errores);
            return;
        }

        try {
            permisoDAO.guardar(p);
            PermisoAccesoServicio.invalidarCache();
            String vigenciaTxt = p.isTemporal()
                    ? "temporal hasta " + p.getFechaExpiracionFormateada()
                    : "permanente (hasta que un administrador lo cambie)";
            FlashUtil.guardarMensaje(req,
                    "Permiso guardado correctamente para " + Permisos.etiquetaModulo(modulo)
                    + " (" + nivelAcceso + ", " + vigenciaTxt + ").");
            redirigir(req, res);
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo guardar el permiso. Verifique que el script SQL de Permiso_Acceso haya sido ejecutado."));
            cargarVista(req, res, errores);
        }
    }

    private void revocar(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(texto(req, "id"));
            permisoDAO.revocar(id);
            PermisoAccesoServicio.invalidarCache();
            FlashUtil.guardarMensaje(req, "Permiso revocado correctamente. El acceso volvió a la política vigente.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "ID de permiso no válido.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "No se pudo revocar el permiso."));
        }
        redirigir(req, res);
    }

    private LocalDateTime resolverExpiracion(String duracionTipo, String fechaExpTxt, List<String> errores) {
        LocalDateTime ahora = LocalDateTime.now();
        return switch (duracionTipo) {
            case "", "PERMANENTE" -> null;
            case "1H"  -> ahora.plusHours(1);
            case "4H"  -> ahora.plusHours(4);
            case "24H" -> ahora.plusHours(24);
            case "7D"  -> ahora.plusDays(7);
            case "PERSONALIZADO" -> {
                if (fechaExpTxt.isEmpty()) {
                    errores.add("Indique la fecha y hora de expiración para el permiso temporal.");
                    yield null;
                }
                try {
                    LocalDateTime dt = LocalDateTime.parse(fechaExpTxt);
                    if (!dt.isAfter(ahora)) {
                        errores.add("La fecha y hora de expiración debe ser posterior al momento actual.");
                        yield null;
                    }
                    yield dt;
                } catch (DateTimeParseException e) {
                    errores.add("El formato de fecha y hora de expiración no es válido.");
                    yield null;
                }
            }
            default -> {
                errores.add("Seleccione una duración válida.");
                yield null;
            }
        };
    }

    private void cargarVista(HttpServletRequest req, HttpServletResponse res, List<String> errores)
            throws ServletException, IOException {
        req.setAttribute("errores", errores);
        req.setAttribute("modulos", Permisos.listarModulosDelegables());
        try {
            req.setAttribute("permisos", permisoDAO.listarTodos());
            req.setAttribute("rolesDelegables", permisoDAO.listarRolesDelegables());
            req.setAttribute("trabajadores", permisoDAO.listarTrabajadoresDelegables());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e,
                    "No se pudo consultar la tabla Permiso_Acceso. Ejecute sql/procedimientos_permisos_dinamicos.sql en la base de datos."));
            req.setAttribute("permisos", List.of());
            req.setAttribute("rolesDelegables", List.of("Operador_Alquiler", "Asesor_Ventas"));
            req.setAttribute("trabajadores", List.of());
        }
        req.getRequestDispatcher(VISTA_GESTIONAR).forward(req, res);
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private void redirigir(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/permisos");
    }
}
