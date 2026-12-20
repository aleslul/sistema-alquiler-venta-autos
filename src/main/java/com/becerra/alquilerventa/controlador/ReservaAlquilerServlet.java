package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.BuscadorDAO;
import com.becerra.alquilerventa.dao.ReservaAlquilerDAO;
import com.becerra.alquilerventa.dao.impl.BuscadorDAOImpl;
import com.becerra.alquilerventa.dao.impl.ReservaAlquilerDAOImpl;
import com.becerra.alquilerventa.modelo.ReservaAlquiler;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IdInvalidoException;
import com.becerra.alquilerventa.util.Pagina;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

@WebServlet(urlPatterns = {"/reservas-alquiler", "/reservas-alquiler/*"})
public class ReservaAlquilerServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/reserva_alquiler/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/reserva_alquiler/formulario.jsp";
    private static final String VISTA_DETALLE = "/WEB-INF/views/reserva_alquiler/detalle.jsp";

    private static final Pattern LICENCIA = Pattern.compile("[A-Za-z0-9]{8,9}");
    private static final Pattern NOMBRE = Pattern.compile("[\\p{L} ]+");

    private static final int TAMANO_PAGINA = 20;

    private final ReservaAlquilerDAO dao = new ReservaAlquilerDAOImpl();
    private final BuscadorDAO buscadorDAO = new BuscadorDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getPathInfo();

        if (path == null || path.equals("/")) {
            listar(request, response);
            return;
        }

        if (path.equals("/nuevo") || path.equals("/nuevo/")) {
            if ("1".equals(request.getParameter("consultar"))) {
                List<String> errores = new ArrayList<>();
                int clienteId = decodificarClienteOpcional(request, errores);
                boolean ok = validarPeriodo(request, clienteId, errores);
                mostrarFormulario(request, response, errores, ok, clienteId, Collections.emptySet(), Collections.emptyMap());
            } else {
                mostrarFormulario(request, response, null, false, 0, Collections.emptySet(), Collections.emptyMap());
            }
            return;
        }

        String limpio = path.startsWith("/") ? path.substring(1) : path;
        if (limpio.endsWith("/")) {
            limpio = limpio.substring(0, limpio.length() - 1);
        }
        if (!limpio.contains("/")) {
            ver(request, response, limpio);
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");

        if ("guardar".equals(accion)) {
            guardar(request, response);
        } else if ("cancelar".equals(accion)) {
            cancelar(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/reservas-alquiler");
        }
    }

    private void cancelar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int reservaId;
        try {
            reservaId = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_ALQUILER, texto(request, "token"));
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
            dao.cancelarReserva(reservaId, usuarioActual.getId());
            String codigo = CodigoFormato.reservaAlquiler(reservaId, LocalDateTime.now());
            FlashUtil.guardarMensaje(request, "Reserva de alquiler " + codigo + " cancelada. Los vehículos han sido liberados en el inventario.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo cancelar la reserva de alquiler."));
        }
        response.sendRedirect(request.getContextPath() + "/reservas-alquiler");
    }

    private void listar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        FlashUtil.mover(request);
        request.setAttribute("etiquetaColumnaIdentificador", VehiculoIdentificador.ETIQUETA_COLUMNA_LISTADO);
        String q = texto(request, "q");
        String estado = texto(request, "estado");
        int paginaNum = Math.max(1, entero(request, "pagina"));

        request.setAttribute("filtroQ", q);
        request.setAttribute("filtroEstado", estado);

        try {
            Pagina<ReservaAlquiler> pagina = dao.listarPaginado(q, estado, paginaNum, TAMANO_PAGINA);
            request.setAttribute("pagina", pagina);
            request.setAttribute("reservas", pagina.elementos());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudo cargar las reservas de alquiler."));
            request.setAttribute("pagina", Pagina.of(List.of(), 1, TAMANO_PAGINA, 0));
            request.setAttribute("reservas", List.of());
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void ver(HttpServletRequest request, HttpServletResponse response, String token) throws ServletException, IOException {
        FlashUtil.mover(request);
        int id;
        try {
            id = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_ALQUILER, token);
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            ReservaAlquiler ra = dao.obtener(id);
            if (ra == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("etiquetaIdentificador", VehiculoIdentificador.ETIQUETA_UI);
            request.setAttribute("reserva", ra);
            request.setAttribute("vehiculos", dao.detalleVehiculos(id));
            request.setAttribute("accesorios", dao.detalleAccesorios(id));
            request.setAttribute("seguro", dao.detalleSeguro(id));
            request.setAttribute("transacciones", dao.detalleTransacciones(id));
            request.getRequestDispatcher(VISTA_DETALLE).forward(request, response);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo cargar el detalle de la reserva."));
            response.sendRedirect(request.getContextPath() + "/reservas-alquiler");
        }
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   List<String> errores, boolean buscar, int clienteSeleccionadoId,
                                   Set<Integer> seleccionados, Map<Integer, Map<String, String>> conductores)
            throws ServletException, IOException {
        request.setAttribute("errores", errores);
        request.setAttribute("etiquetaIdentificador", VehiculoIdentificador.ETIQUETA_UI);
        request.setAttribute("clienteSeleccionadoId", clienteSeleccionadoId);
        if (clienteSeleccionadoId > 0) {
            request.setAttribute("clienteTokenActual", IdCodec.encode(IdCodec.ENTIDAD_CLIENTE, clienteSeleccionadoId));
        }

        try {
            if (clienteSeleccionadoId > 0) {
                BuscadorDAO.ClienteOpcion cli = buscadorDAO.obtenerClienteActivoPorId(clienteSeleccionadoId);
                request.setAttribute("clienteInicial", cli);
                if (cli != null) {
                    request.setAttribute("clienteTokenActual", cli.id());
                }
            }
            request.setAttribute("sucursales", dao.listarSucursales());
            request.setAttribute("seguros", dao.listarSeguros());

            if (buscar) {
                LocalDateTime rec = fecha(request, "fechaRecogida");
                LocalDateTime dev = fecha(request, "fechaDevolucion");
                int suc = entero(request, "sucursalRecogidaId");
                request.setAttribute("vehiculos", dao.vehiculosDisponibles(suc, rec, dev));
                request.setAttribute("accesorios", dao.accesoriosDisponibles(suc, rec, dev));
                request.setAttribute("buscado", true);
                request.setAttribute("seleccionados", seleccionados);
                request.setAttribute("conductores", conductores);
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los datos para la reserva."));
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        int clienteId = decodificarClienteOpcional(request, errores);

        if (!validarPeriodo(request, clienteId, errores)) {
            mostrarFormulario(request, response, errores, false, clienteId, Collections.emptySet(), Collections.emptyMap());
            return;
        }

        LocalDateTime recogida = fecha(request, "fechaRecogida");
        LocalDateTime devolucion = fecha(request, "fechaDevolucion");

        Map<Integer, String> vehiculosTokens = new LinkedHashMap<>();
        String[] marcados = request.getParameterValues("vehiculoToken");
        if (marcados != null) {
            for (String tok : marcados) {
                try {
                    int vid = IdCodec.decode(IdCodec.ENTIDAD_VEHICULO, tok);
                    vehiculosTokens.put(vid, tok);
                } catch (IdInvalidoException e) {
                    errores.add("Uno de los vehículos seleccionados no es válido.");
                }
            }
        }
        if (vehiculosTokens.isEmpty()) {
            errores.add("Seleccione al menos un vehículo.");
        }

        Map<Integer, Map<String, String>> conductores = new HashMap<>();
        StringBuilder jsonVeh = new StringBuilder("[");
        boolean primero = true;
        int indice = 0;

        for (Map.Entry<Integer, String> entry : vehiculosTokens.entrySet()) {
            indice++;
            int id = entry.getKey();
            String tok = entry.getValue();
            String nombres = texto(request, "nombres_" + tok);
            String apellidos = texto(request, "apellidos_" + tok);
            String licencia = texto(request, "licencia_" + tok).toUpperCase();
            String vencTxt = texto(request, "venc_" + tok);

            Map<String, String> datosCond = new HashMap<>();
            datosCond.put("nombres", nombres);
            datosCond.put("apellidos", apellidos);
            datosCond.put("licencia", licencia);
            datosCond.put("venc", vencTxt);
            conductores.put(id, datosCond);

            String etiqueta = "Vehículo #" + indice;
            if (nombres.isEmpty() || !NOMBRE.matcher(nombres).matches())
                errores.add(etiqueta + ": ingrese los nombres del conductor (solo letras).");
            if (apellidos.isEmpty() || !NOMBRE.matcher(apellidos).matches())
                errores.add(etiqueta + ": ingrese los apellidos del conductor (solo letras).");
            if (!LICENCIA.matcher(licencia).matches())
                errores.add(etiqueta + ": la licencia debe tener 8 o 9 caracteres alfanuméricos.");

            LocalDate venc = null;
            try {
                venc = LocalDate.parse(vencTxt);
                if (venc.isBefore(devolucion.toLocalDate()))
                    errores.add(etiqueta + ": la licencia vence antes de la devolución prevista.");
            } catch (DateTimeParseException e) {
                errores.add(etiqueta + ": fecha de vencimiento de licencia inválida.");
            }

            if (!primero) jsonVeh.append(',');
            primero = false;
            jsonVeh.append("{\"vehiculoId\":").append(id)
                    .append(",\"nombres\":\"").append(esc(nombres))
                    .append("\",\"apellidos\":\"").append(esc(apellidos))
                    .append("\",\"licencia\":\"").append(esc(licencia))
                    .append("\",\"vencimiento\":\"").append(venc == null ? "" : venc.toString())
                    .append("\"}");
        }
        jsonVeh.append(']');

        StringBuilder jsonAcc = new StringBuilder("[");
        boolean primeroAcc = true;
        for (String nombre : Collections.list(request.getParameterNames())) {
            if (!nombre.startsWith("acc_")) continue;
            try {
                int accId = Integer.parseInt(nombre.substring(4));
                int cantidad = Integer.parseInt(request.getParameter(nombre).trim());
                if (cantidad <= 0) continue;
                if (!primeroAcc) jsonAcc.append(',');
                primeroAcc = false;
                jsonAcc.append("{\"accesorioId\":").append(accId).append(",\"cantidad\":").append(cantidad).append('}');
            } catch (NumberFormatException e) {
                errores.add("Cantidad de accesorio inválida.");
            }
        }
        jsonAcc.append(']');

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, errores, true, clienteId, vehiculosTokens.keySet(), conductores);
            return;
        }

        ReservaAlquiler ra = new ReservaAlquiler();
        ra.setClienteId(clienteId);
        ra.setSucursalRecogidaId(entero(request, "sucursalRecogidaId"));
        ra.setSucursalDevolucionId(entero(request, "sucursalDevolucionId"));
        ra.setFechaHoraRecogida(recogida);
        ra.setFechaHoraDevPrevista(devolucion);

        try {
            UsuarioSesion usuario = (UsuarioSesion) request.getAttribute("usuarioActual");
            int id = dao.registrar(ra, jsonVeh.toString(), jsonAcc.toString(),
                    entero(request, "seguroId"), usuario.getId());
            String codigo = CodigoFormato.reservaAlquiler(id, LocalDateTime.now());
            FlashUtil.guardarMensaje(request, "Reserva de alquiler " + codigo + " registrada y cobrada correctamente.");
            response.sendRedirect(request.getContextPath() + "/reservas-alquiler/" + IdCodec.encode(IdCodec.ENTIDAD_RESERVA_ALQUILER, id));
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo registrar la reserva de alquiler. Verifique la disponibilidad e intente nuevamente."));
            mostrarFormulario(request, response, errores, true, clienteId, vehiculosTokens.keySet(), conductores);
        }
    }

    private int decodificarClienteOpcional(HttpServletRequest rq, List<String> errores) {
        String token = texto(rq, "clienteToken");
        if (token.isEmpty()) {
            return 0;
        }
        try {
            int clienteId = IdCodec.decode(IdCodec.ENTIDAD_CLIENTE, token);
            if (buscadorDAO.obtenerClienteActivoPorId(clienteId) == null) {
                errores.add("El cliente seleccionado no existe o se encuentra inactivo.");
                return 0;
            }
            return clienteId;
        } catch (IdInvalidoException e) {
            errores.add("El cliente seleccionado no es válido.");
            return 0;
        }
    }

    private boolean validarPeriodo(HttpServletRequest rq, int clienteId, List<String> errores) {
        int antes = errores.size();
        if (clienteId <= 0) errores.add("Seleccione el cliente.");
        if (entero(rq, "sucursalRecogidaId") <= 0) errores.add("Seleccione la sucursal de recogida.");
        if (entero(rq, "sucursalDevolucionId") <= 0) errores.add("Seleccione la sucursal de devolución.");

        LocalDateTime rec = fecha(rq, "fechaRecogida");
        LocalDateTime dev = fecha(rq, "fechaDevolucion");
        if (rec == null || dev == null) {
            errores.add("Indique fecha y hora de recogida y de devolución.");
        } else {
            if (rec.isBefore(LocalDateTime.now().minusMinutes(5))) errores.add("La recogida no puede estar en el pasado.");
            if (!dev.isAfter(rec)) errores.add("La devolución debe ser posterior a la recogida.");
        }
        return errores.size() == antes;
    }

    private LocalDateTime fecha(HttpServletRequest rq, String nombre) {
        String v = texto(rq, nombre);
        if (v.isEmpty()) return null;
        try { return LocalDateTime.parse(v); } catch (DateTimeParseException e) { return null; }
    }

    private int entero(HttpServletRequest rq, String nombre) {
        try { return Integer.parseInt(texto(rq, nombre)); } catch (NumberFormatException e) { return 0; }
    }

    private String texto(HttpServletRequest rq, String nombre) {
        String v = rq.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private static String esc(String s) {
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) sb.append(String.format("\\u%04x", (int) ch));
                    else sb.append(ch);
                }
            }
        }
        return sb.toString();
    }
}
