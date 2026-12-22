package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.IncidenciaDAO;
import com.becerra.alquilerventa.dao.InspeccionDAO;
import com.becerra.alquilerventa.dao.impl.IncidenciaDAOImpl;
import com.becerra.alquilerventa.dao.impl.InspeccionDAOImpl;
import com.becerra.alquilerventa.modelo.EstadoPago;
import com.becerra.alquilerventa.modelo.GravedadIncidencia;
import com.becerra.alquilerventa.modelo.Incidencia;
import com.becerra.alquilerventa.modelo.IncidenciaEvidencia;
import com.becerra.alquilerventa.servicio.ReglasNegocioServicio;
import com.becerra.alquilerventa.util.CloudinaryService;
import com.becerra.alquilerventa.util.CsrfUtil;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import com.becerra.alquilerventa.util.Pagina;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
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
    private static final int TAMANO_PAGINA   = 15;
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

        // Validación CSRF explícita (crítica para solicitudes multipart/form-data en Tomcat 10.1)
        if (!CsrfUtil.esValido(req)) {
            req.setAttribute("errorDetalle", "Tu sesión de formulario expiró o el token de seguridad no es válido. Recarga la página e inténtalo nuevamente.");
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Token CSRF inválido o ausente.");
            return;
        }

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
        FlashUtil.mover(req);

        String q = texto(req, "q");
        Integer gravedadId = enteroOpcional(req, "gravedadId");
        Integer estadoPagoId = enteroOpcional(req, "estadoPagoId");
        int paginaNum = Math.max(1, entero(req, "pagina"));

        try {
            Pagina<Incidencia> pagina = incidenciaDAO.listarPaginado(
                    q, gravedadId, estadoPagoId, paginaNum, TAMANO_PAGINA
            );
            req.setAttribute("pagina", pagina);
            req.setAttribute("incidencias", pagina.elementos());
            req.setAttribute("gravedades", incidenciaDAO.listarGravedades());
            req.setAttribute("estadosPago", incidenciaDAO.listarEstadosPago());
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar las incidencias."));
            req.setAttribute("pagina", Pagina.of(List.of(), 1, TAMANO_PAGINA, 0));
            req.setAttribute("incidencias", List.of());
            try { req.setAttribute("gravedades", incidenciaDAO.listarGravedades()); } catch (RuntimeException ignored) {}
            try { req.setAttribute("estadosPago", incidenciaDAO.listarEstadosPago()); } catch (RuntimeException ignored) {}
        }

        req.setAttribute("filtroQ", q);
        req.setAttribute("filtroGravedadId", gravedadId);
        req.setAttribute("filtroEstadoPagoId", estadoPagoId);

        req.getRequestDispatcher(VISTA_LISTAR).forward(req, res);
    }

    private void editar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        FlashUtil.mover(req);
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            Incidencia inc = incidenciaDAO.obtenerPorId(id);
            if (inc == null) {
                FlashUtil.guardarError(req, "La incidencia solicitada no existe.");
                redirigir(req, res);
                return;
            }
            if (inc.isPagada()) {
                FlashUtil.guardarError(req, "No se puede editar una incidencia cuya penalidad ya fue pagada/cancelada.");
                redirigir(req, res);
                return;
            }
            cargarEvidencias(inc);
            mostrarFormulario(req, res, inc, null);
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "ID de incidencia no válido.");
            redirigir(req, res);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "Error al obtener la incidencia."));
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
                    FlashUtil.guardarError(req, "La incidencia solicitada no existe.");
                    redirigir(req, res);
                    return;
                }
                if (actual.isPagada()) {
                    FlashUtil.guardarError(req, "No se puede modificar una incidencia cuya penalidad ya fue pagada/cancelada.");
                    redirigir(req, res);
                    return;
                }
            } catch (RuntimeException e) {
                errores.add(ErroresUtil.manejar(e, "No se pudo verificar el estado actual de la incidencia."));
            }
        }

        // 2. Validar evidencias antes de persistir (obligatoria al menos 1 foto en Moderada o Grave)
        List<Part> partesValidas = recolectarPartesValidas(req, errores);
        boolean requiereEvidencia = requiereEvidenciaFotografica(inc.getGravedadId());
        int evidenciasExistentes = 0;
        if (esEdicion) {
            cargarEvidencias(inc);
            evidenciasExistentes = inc.getEvidencias().size();
        }
        if (requiereEvidencia && (partesValidas.size() + evidenciasExistentes) == 0) {
            errores.add("Las incidencias de gravedad Moderada (" + ReglasNegocioServicio.PORCENTAJE_PENALIDAD_MODERADO
                    + "%) o Grave (" + ReglasNegocioServicio.PORCENTAJE_PENALIDAD_GRAVE
                    + "%) requieren adjuntar al menos una fotografía de evidencia.");
        }
        if (!partesValidas.isEmpty() && !cloudinary.estaConfigurado()) {
            errores.add("No es posible subir evidencias porque Cloudinary no está configurado en cloudinary.properties.");
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(req, res, inc, errores);
            return;
        }

        // 3. Subir primero a Cloudinary para evitar guardar incidencias obligatorias sin evidencia
        List<CloudinaryService.ResultadoSubida> subidas = new ArrayList<>();
        List<String> avisosSubida = new ArrayList<>();
        for (Part part : partesValidas) {
            String nombre = part.getSubmittedFileName();
            String mime = part.getContentType() == null ? "" : part.getContentType().toLowerCase();
            try (InputStream is = part.getInputStream()) {
                byte[] bytes = is.readAllBytes();
                subidas.add(cloudinary.subirImagen(bytes, nombre, mime, "incidencias"));
            } catch (IOException e) {
                avisosSubida.add("Error con '" + nombre + "': " + e.getMessage());
            }
        }

        // Si las evidencias eran obligatorias y no se logró subir ninguna nueva ni había previas, abortar sin tocar BD
        if (requiereEvidencia && (evidenciasExistentes + subidas.size()) == 0) {
            limpiarSubidasCloudinary(subidas);
            errores.add("No se pudo registrar la incidencia porque falló la subida de las evidencias obligatorias: "
                    + String.join(" ", avisosSubida));
            mostrarFormulario(req, res, inc, errores);
            return;
        }

        // 4. Persistir incidencia + evidencias; si falla BD, compensar limpiando Cloudinary
        try {
            if (!subidas.isEmpty() && (inc.getEvidenciaUrl() == null || inc.getEvidenciaUrl().isBlank())) {
                inc.setEvidenciaUrl(subidas.get(0).url());
            }

            if (esEdicion) {
                incidenciaDAO.actualizar(inc);
            } else {
                incidenciaDAO.insertar(inc);
            }

            List<CloudinaryService.ResultadoSubida> noPersistidas = new ArrayList<>();
            for (CloudinaryService.ResultadoSubida sub : subidas) {
                try {
                    incidenciaDAO.insertarEvidencia(new IncidenciaEvidencia(inc.getIncidenciaId(), sub.url(), sub.publicId()));
                } catch (RuntimeException e) {
                    noPersistidas.add(sub);
                    avisosSubida.add("No se pudo asociar una evidencia en BD: " + ErroresUtil.manejar(e, "Error de persistencia."));
                }
            }
            limpiarSubidasCloudinary(noPersistidas);

            BigDecimal montoFinal = inc.getCostoPenalidad() != null ? inc.getCostoPenalidad() : BigDecimal.ZERO;
            String montoFmt = String.format(Locale.US, "%.2f", montoFinal);
            String msg = (esEdicion ? "Incidencia actualizada" : "Incidencia registrada")
                    + " correctamente. Penalidad registrada: S/ " + montoFmt + ".";

            // Un único mensaje flash coherente (nunca éxito + error contradictorios)
            if (avisosSubida.isEmpty()) {
                FlashUtil.guardarMensaje(req, msg);
            } else {
                FlashUtil.guardarError(req, msg + " Avisos en evidencias: " + String.join(" ", avisosSubida));
            }
            redirigir(req, res);
        } catch (RuntimeException e) {
            limpiarSubidasCloudinary(subidas);
            errores.add(ErroresUtil.manejar(e, "No se pudo guardar la incidencia."));
            if (esEdicion) cargarEvidencias(inc);
            mostrarFormulario(req, res, inc, errores);
        }
    }

    private void limpiarSubidasCloudinary(List<CloudinaryService.ResultadoSubida> subidas) {
        for (CloudinaryService.ResultadoSubida sub : subidas) {
            if (sub != null && sub.publicId() != null && !sub.publicId().isBlank()) {
                cloudinary.eliminarImagen(sub.publicId());
            }
        }
    }

    private void cambiarEstadoPago(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            int estadoPagoId = Integer.parseInt(req.getParameter("estadoPagoId"));
            incidenciaDAO.cambiarEstadoPago(id, estadoPagoId);
            FlashUtil.guardarMensaje(req, "Estado de pago de la incidencia actualizado.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "Parámetros de estado de pago no válidos.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "No se pudo actualizar el estado de pago."));
        }
        redirigir(req, res);
    }

    private void eliminarEvidencia(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int incidenciaId = 0;
        try {
            incidenciaId = Integer.parseInt(req.getParameter("incidenciaId"));
            int evidenciaId = Integer.parseInt(req.getParameter("evidenciaId"));
            String publicId = incidenciaDAO.eliminarEvidencia(incidenciaId, evidenciaId);
            if (publicId != null && !publicId.isBlank()) {
                boolean borradoRemoto = cloudinary.eliminarImagen(publicId);
                if (!borradoRemoto) {
                    ErroresUtil.registrarAdvertencia("La evidencia se eliminó de BD pero no pudo borrarse en Cloudinary: " + publicId, null);
                }
            }
            FlashUtil.guardarMensaje(req, "Evidencia eliminada correctamente.");
        } catch (NumberFormatException e) {
            FlashUtil.guardarError(req, "Parámetros de evidencia no válidos.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(req, ErroresUtil.manejar(e, "No se pudo eliminar la evidencia."));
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

    private int resolverEstadoPagoPendienteId() {
        try {
            List<EstadoPago> lista = incidenciaDAO.listarEstadosPago();
            for (EstadoPago ep : lista) {
                if (ep.getNombre() != null && ep.getNombre().toLowerCase().contains("pendient")) {
                    return ep.getEstadoPagoId();
                }
            }
            return lista.isEmpty() ? 0 : lista.get(0).getEstadoPagoId();
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private boolean requiereEvidenciaFotografica(int gravedadId) {
        if (gravedadId <= 0) return false;
        try {
            for (GravedadIncidencia g : incidenciaDAO.listarGravedades()) {
                if (g.getGravedadIncidenciaId() == gravedadId) {
                    return ReglasNegocioServicio.requiereEvidenciaObligatoria(g.getNombre());
                }
            }
        } catch (RuntimeException ignored) {}
        return false;
    }

    private void cargarEvidencias(Incidencia inc) {
        try {
            inc.setEvidencias(incidenciaDAO.listarEvidencias(inc.getIncidenciaId()));
        } catch (RuntimeException ignored) {}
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
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los catálogos del formulario."));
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

        String costoTxt = texto(req, "costoPenalidad").replace(",", ".");
        if (!costoTxt.isEmpty()) {
            try {
                BigDecimal costo = new BigDecimal(costoTxt);
                if (costo.compareTo(BigDecimal.ZERO) < 0) {
                    errores.add("El monto de la penalidad debe ser mayor o igual a 0.00.");
                } else if (costo.compareTo(new BigDecimal("99999999.99")) > 0) {
                    errores.add("El monto de la penalidad supera el máximo permitido.");
                } else {
                    inc.setCostoPenalidad(costo.setScale(2, RoundingMode.HALF_UP));
                }
            } catch (NumberFormatException e) {
                errores.add("Ingrese un monto de penalidad válido (decimal mayor o igual a 0).");
            }
        } else {
            inc.setCostoPenalidad(null);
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

    private Integer enteroOpcional(HttpServletRequest req, String nombre) {
        String v = texto(req, nombre);
        if (v.isEmpty()) return null;
        try {
            int n = Integer.parseInt(v);
            return n > 0 ? n : null;
        } catch (NumberFormatException e) {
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

    private void redirigir(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/incidencias");
    }
}
