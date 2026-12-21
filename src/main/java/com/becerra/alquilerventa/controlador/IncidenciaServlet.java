package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.IncidenciaDAO;
import com.becerra.alquilerventa.dao.InspeccionDAO;
import com.becerra.alquilerventa.dao.impl.IncidenciaDAOImpl;
import com.becerra.alquilerventa.dao.impl.InspeccionDAOImpl;
import com.becerra.alquilerventa.modelo.EstadoPago;
import com.becerra.alquilerventa.modelo.GravedadIncidencia;
import com.becerra.alquilerventa.modelo.Incidencia;
import com.becerra.alquilerventa.modelo.IncidenciaEvidencia;
import com.becerra.alquilerventa.util.CloudinaryService;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@WebServlet("/incidencias")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,      // 1 MB
    maxFileSize       = 5 * 1024 * 1024,  // 5 MB por evidencia
    maxRequestSize    = 30 * 1024 * 1024  // 30 MB por solicitud
)
public class IncidenciaServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/incidencia/listar.jsp";
    private static final String VISTA_FORM   = "/WEB-INF/views/incidencia/formulario.jsp";
    private static final long MAX_BYTES_IMAGEN = 5L * 1024 * 1024;
    private static final Set<String> MIMES_PERMITIDOS = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    private final IncidenciaDAO incidenciaDAO  = new IncidenciaDAOImpl();
    private final InspeccionDAO inspeccionDAO  = new InspeccionDAOImpl();
    private final CloudinaryService cloudinary = new CloudinaryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "evidencias" -> responderEvidenciasJson(req, res);
            case "nuevo"      -> nuevo(req, res);
            case "editar"     -> editar(req, res);
            default           -> listar(req, res);
        }
    }

    private void nuevo(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Incidencia inc = new Incidencia();
        String det = texto(req, "detalleAlquilerId");
        if (!det.isEmpty()) {
            try {
                int detId = Integer.parseInt(det);
                if (detId > 0) inc.setDetalleAlquilerId(detId);
            } catch (NumberFormatException ignored) {}
        }
        mostrarFormulario(req, res, inc, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");

        if ("guardar".equals(accion)) {
            guardar(req, res);
        } else if ("estadoPago".equals(accion)) {
            cambiarEstadoPago(req, res);
        } else if ("eliminarEvidencia".equals(accion)) {
            eliminarEvidencia(req, res);
        } else {
            redirigir(req, res);
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        moverFlash(req);
        try {
            req.setAttribute("incidencias", incidenciaDAO.listar());
            req.setAttribute("gravedades", incidenciaDAO.listarGravedades());
            req.setAttribute("estadosPago", incidenciaDAO.listarEstadosPago());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar las incidencias: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        moverFlash(req);
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Incidencia inc = incidenciaDAO.obtenerPorId(id);
            if (inc == null) {
                guardarFlash(req, "error", "La incidencia solicitada no existe.");
                redirigir(req, res);
                return;
            }
            if (inc.isPagada()) {
                guardarFlash(req, "error", "No se puede editar una incidencia cuya penalidad ya fue pagada/cancelada.");
                redirigir(req, res);
                return;
            }
            cargarEvidencias(inc);
            mostrarFormulario(req, res, inc, null);
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "ID de incidencia no válido.");
            redirigir(req, res);
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "Error al obtener la incidencia: " + causaRaiz(e));
            redirigir(req, res);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Incidencia inc = leerFormulario(req, errores);
        boolean esEdicion = inc.getIncidenciaId() > 0;

        // 1. Al crear, forzar estado inicial "Pendiente"; al editar, bloquear si ya está pagada
        if (!esEdicion) {
            int idPendiente = resolverEstadoPagoPendienteId();
            if (idPendiente > 0) {
                inc.setEstadoPagoId(idPendiente);
            }
        } else {
            try {
                Incidencia actual = incidenciaDAO.obtenerPorId(inc.getIncidenciaId());
                if (actual == null) {
                    guardarFlash(req, "error", "La incidencia solicitada no existe.");
                    redirigir(req, res);
                    return;
                }
                if (actual.isPagada()) {
                    guardarFlash(req, "error", "No se puede modificar una incidencia cuya penalidad ya fue pagada/cancelada.");
                    redirigir(req, res);
                    return;
                }
            } catch (PersistenceException e) {
                errores.add("No se pudo verificar el estado actual de la incidencia: " + causaRaiz(e));
            }
        }

        // 2. Validar evidencias antes de guardar (obligatoria al menos 1 foto en Moderado o Grave)
        List<Part> partesValidas = recolectarPartesValidas(req, errores);
        boolean requiereEvidencia = requiereEvidenciaFotografica(inc.getGravedadId());
        int evidenciasExistentes = 0;
        if (esEdicion) {
            cargarEvidencias(inc);
            evidenciasExistentes = inc.getEvidencias().size();
        }
        if (requiereEvidencia && (partesValidas.size() + evidenciasExistentes) == 0) {
            errores.add("Las incidencias de gravedad Moderada (30%) o Grave (60%) requieren adjuntar al menos una fotografía de evidencia.");
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, inc, errores);
            return;
        }

        try {
            if (esEdicion) {
                incidenciaDAO.actualizar(inc);
            } else {
                incidenciaDAO.insertar(inc);
            }

            List<String> avisos = subirEvidenciasCloudinary(partesValidas, inc.getIncidenciaId());
            String montoFmt = new DecimalFormat("0.00").format(inc.getCostoPenalidad());
            String msg = (esEdicion ? "Incidencia actualizada" : "Incidencia registrada")
                    + " correctamente. Penalidad calculada: S/ " + montoFmt + ".";

            guardarFlash(req, "mensaje", msg);
            if (!avisos.isEmpty()) {
                guardarFlash(req, "error", "Algunas evidencias no se pudieron subir: " + String.join(" ", avisos));
            }
            redirigir(req, res);
        } catch (PersistenceException e) {
            errores.add(causaRaiz(e));
            if (esEdicion) cargarEvidencias(inc);
            mostrarFormulario(req, res, inc, errores);
        }
    }

    private void cambiarEstadoPago(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            int estadoPagoId = Integer.parseInt(req.getParameter("estadoPagoId"));
            incidenciaDAO.cambiarEstadoPago(id, estadoPagoId);
            guardarFlash(req, "mensaje", "Estado de pago de la incidencia actualizado.");
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "Parámetros de estado de pago no válidos.");
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "No se pudo actualizar el estado de pago: " + causaRaiz(e));
        }
        redirigir(req, res);
    }

    private void eliminarEvidencia(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int incidenciaId = 0;
        try {
            incidenciaId = Integer.parseInt(req.getParameter("incidenciaId"));
            int evidenciaId = Integer.parseInt(req.getParameter("evidenciaId"));
            String publicId = incidenciaDAO.eliminarEvidencia(evidenciaId);
            if (publicId != null && !publicId.isBlank()) {
                cloudinary.eliminarImagen(publicId);
            }
            guardarFlash(req, "mensaje", "Evidencia eliminada correctamente.");
        } catch (NumberFormatException e) {
            guardarFlash(req, "error", "Parámetros de evidencia no válidos.");
        } catch (PersistenceException e) {
            guardarFlash(req, "error", "No se pudo eliminar la evidencia: " + causaRaiz(e));
        }
        if (incidenciaId > 0) {
            res.sendRedirect(req.getContextPath() + "/incidencias?accion=editar&id=" + incidenciaId);
        } else {
            redirigir(req, res);
        }
    }

    private void responderEvidenciasJson(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");

        List<IncidenciaEvidencia> lista = Collections.emptyList();
        String fallbackUrl = null;
        try {
            int id = Integer.parseInt(texto(req, "id"));
            if (id > 0) {
                lista = incidenciaDAO.listarEvidencias(id);
                if (lista.isEmpty()) {
                    Incidencia inc = incidenciaDAO.obtenerPorId(id);
                    if (inc != null && inc.getEvidenciaUrl() != null && !inc.getEvidenciaUrl().isBlank()) {
                        fallbackUrl = inc.getEvidenciaUrl();
                    }
                }
            }
        } catch (NumberFormatException | PersistenceException ignored) {}

        StringBuilder json = new StringBuilder("[");
        if (!lista.isEmpty()) {
            for (int i = 0; i < lista.size(); i++) {
                IncidenciaEvidencia ev = lista.get(i);
                if (i > 0) json.append(',');
                json.append("{\"id\":").append(ev.getIncidenciaEvidenciaId())
                    .append(",\"url\":\"").append(escaparJson(ev.getUrl())).append("\"}");
            }
        } else if (fallbackUrl != null) {
            json.append("{\"id\":0,\"url\":\"").append(escaparJson(fallbackUrl)).append("\"}");
        }
        json.append(']');

        try (PrintWriter out = res.getWriter()) {
            out.write(json.toString());
        }
    }

    private List<Part> recolectarPartesValidas(HttpServletRequest req, List<String> errores)
            throws IOException, ServletException {
        List<Part> validas = new ArrayList<>();
        String contentType = req.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("multipart/")) {
            return validas;
        }

        for (Part part : req.getParts()) {
            if (!"evidencias".equals(part.getName()) || part.getSize() <= 0) continue;

            String nombre = part.getSubmittedFileName();
            String mime = part.getContentType() == null ? "" : part.getContentType().toLowerCase();
            if (!MIMES_PERMITIDOS.contains(mime)) {
                errores.add("'" + nombre + "' no es un formato permitido (use JPG, PNG o WebP).");
                continue;
            }
            if (part.getSize() > MAX_BYTES_IMAGEN) {
                errores.add("'" + nombre + "' supera el límite de 5 MB.");
                continue;
            }
            validas.add(part);
        }
        return validas;
    }

    private List<String> subirEvidenciasCloudinary(List<Part> partes, int incidenciaId) throws IOException {
        List<String> avisos = new ArrayList<>();
        if (partes.isEmpty()) return avisos;

        if (!cloudinary.estaConfigurado()) {
            avisos.add("Configure Cloudinary en src/main/resources/cloudinary.properties.");
            return avisos;
        }

        for (Part part : partes) {
            String nombre = part.getSubmittedFileName();
            String mime = part.getContentType() == null ? "" : part.getContentType().toLowerCase();
            try (InputStream is = part.getInputStream()) {
                byte[] bytes = is.readAllBytes();
                CloudinaryService.ResultadoSubida sub = cloudinary.subirImagen(bytes, nombre, mime, "incidencias");
                incidenciaDAO.insertarEvidencia(new IncidenciaEvidencia(incidenciaId, sub.url(), sub.publicId()));
            } catch (IOException | PersistenceException e) {
                avisos.add("Error con '" + nombre + "': " + causaRaiz(e));
            }
        }
        return avisos;
    }

    private int resolverEstadoPagoPendienteId() {
        try {
            List<EstadoPago> lista = incidenciaDAO.listarEstadosPago();
            for (EstadoPago ep : lista) {
                if (ep.getNombre() != null && ep.getNombre().toLowerCase().contains("pendient")) {
                    return ep.getEstadoPagoId();
                }
            }
            return lista.isEmpty() ? 0 : lista.get(0).getEstadoPagoId();
        } catch (PersistenceException e) {
            return 0;
        }
    }

    private boolean requiereEvidenciaFotografica(int gravedadId) {
        if (gravedadId <= 0) return false;
        try {
            for (GravedadIncidencia g : incidenciaDAO.listarGravedades()) {
                if (g.getGravedadIncidenciaId() == gravedadId) {
                    return g.getPorcentajePenalidad() >= 30;
                }
            }
        } catch (PersistenceException ignored) {}
        return false;
    }

    private void cargarEvidencias(Incidencia inc) {
        try {
            inc.setEvidencias(incidenciaDAO.listarEvidencias(inc.getIncidenciaId()));
        } catch (PersistenceException ignored) {}
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse res,
                                   Incidencia incidencia, List<String> errores)
            throws ServletException, IOException {
        req.setAttribute("incidencia", incidencia);
        req.setAttribute("errores", errores);
        try {
            req.setAttribute("detallesAlquiler", incidenciaDAO.listarDetallesAlquilerElegibles());
            req.setAttribute("trabajadores", inspeccionDAO.listarTrabajadoresActivos());
            req.setAttribute("gravedades", incidenciaDAO.listarGravedades());
            req.setAttribute("estadosPago", incidenciaDAO.listarEstadosPago());
        } catch (PersistenceException e) {
            req.setAttribute("error", "No se pudieron cargar los catálogos del formulario: " + causaRaiz(e));
        }
        req.getRequestDispatcher(VISTA_FORM).forward(req, res);
    }

    private Incidencia leerFormulario(HttpServletRequest req, List<String> errores) {
        Incidencia inc = new Incidencia();

        String idTxt = texto(req, "incidenciaId");
        if (!idTxt.isEmpty()) {
            try {
                inc.setIncidenciaId(Integer.parseInt(idTxt));
            } catch (NumberFormatException e) {
                errores.add("ID de incidencia inválido.");
            }
        }

        try {
            inc.setDetalleAlquilerId(Integer.parseInt(texto(req, "detalleAlquilerId")));
            if (inc.getDetalleAlquilerId() <= 0) errores.add("Seleccione la reserva y vehículo de alquiler.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un alquiler válido.");
        }

        try {
            inc.setTrabajadorId(Integer.parseInt(texto(req, "trabajadorId")));
            if (inc.getTrabajadorId() <= 0) errores.add("Seleccione el trabajador que registra la incidencia.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione un trabajador válido.");
        }

        try {
            inc.setGravedadId(Integer.parseInt(texto(req, "gravedadId")));
            if (inc.getGravedadId() <= 0) errores.add("Seleccione la gravedad de la incidencia.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una gravedad válida.");
        }

        String estadoPagoTxt = texto(req, "estadoPagoId");
        if (!estadoPagoTxt.isEmpty()) {
            try {
                inc.setEstadoPagoId(Integer.parseInt(estadoPagoTxt));
                if (inc.getEstadoPagoId() <= 0) errores.add("Seleccione el estado de pago.");
            } catch (NumberFormatException e) {
                errores.add("Seleccione un estado de pago válido.");
            }
        } else if (inc.getIncidenciaId() > 0) {
            errores.add("Seleccione el estado de pago.");
        }

        inc.setDescripcion(texto(req, "descripcion"));
        if (inc.getDescripcion().isEmpty()) {
            errores.add("La descripción del daño o retraso es obligatoria.");
        }

        return inc;
    }

    private String escaparJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "").replace("\n", "");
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

    private void guardarFlash(HttpServletRequest req, String tipo, String msg) {
        req.getSession().setAttribute(tipo, msg);
    }

    private void moverFlash(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return;
        for (String k : new String[]{"mensaje", "error"}) {
            Object v = s.getAttribute(k);
            if (v != null) {
                req.setAttribute(k, v);
                s.removeAttribute(k);
            }
        }
    }

    private void redirigir(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/incidencias");
    }
}
