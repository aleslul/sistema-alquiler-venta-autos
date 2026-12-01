package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.ReservaAlquilerDAO;
import com.becerra.alquilerventa.dao.impl.ReservaAlquilerDAOImpl;
import com.becerra.alquilerventa.modelo.ReservaAlquiler;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

@WebServlet("/reservas-alquiler")
public class ReservaAlquilerServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/reserva_alquiler/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/reserva_alquiler/formulario.jsp";
    private static final String VISTA_DETALLE = "/WEB-INF/views/reserva_alquiler/detalle.jsp";

    private static final Pattern LICENCIA = Pattern.compile("[A-Za-z0-9]{8,9}");
    private static final Pattern NOMBRE = Pattern.compile("[\\p{L} ]+");

    private final ReservaAlquilerDAO dao = new ReservaAlquilerDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");
        if (accion == null) accion = "listar";

        switch (accion) {
            case "nuevo" -> mostrarFormulario(request, response, null, false);
            case "disponibilidad" -> {
                List<String> errores = new ArrayList<>();
                boolean ok = validarPeriodo(request, errores);
                mostrarFormulario(request, response, errores, ok);
            }
            case "ver" -> ver(request, response);
            default -> listar(request, response);
        }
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
            try {
                int reservaId = Integer.parseInt(request.getParameter("id"));
                UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
                dao.cancelarReserva(reservaId, usuarioActual.getId());
                request.getSession().setAttribute("mensaje", "Reserva de alquiler #" + reservaId + " cancelada. Los vehículos han sido liberados en el inventario.");
            } catch (Exception e) {
                request.getSession().setAttribute("error", "Error al cancelar la reserva: " + mensajeRaiz(e));
            }
            response.sendRedirect(request.getContextPath() + "/reservas-alquiler");
        }

    private void listar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        moverMensajeFlash(request);
        try {
            request.setAttribute("reservas", dao.listar());
        } catch (RuntimeException e) {
            request.setAttribute("error", "No se pudo cargar las reservas: " + mensajeRaiz(e));
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private void ver(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        moverMensajeFlash(request);
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            ReservaAlquiler ra = dao.obtener(id);
            if (ra == null) {
                request.getSession().setAttribute("error", "La reserva no existe.");
                response.sendRedirect(request.getContextPath() + "/reservas-alquiler");
                return;
            }
            request.setAttribute("reserva", ra);
            request.setAttribute("vehiculos", dao.detalleVehiculos(id));
            request.setAttribute("accesorios", dao.detalleAccesorios(id));
            request.setAttribute("seguro", dao.detalleSeguro(id));
            request.setAttribute("transacciones", dao.detalleTransacciones(id));
            request.getRequestDispatcher(VISTA_DETALLE).forward(request, response);
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("error", "ID de reserva no válido.");
            response.sendRedirect(request.getContextPath() + "/reservas-alquiler");
        }
    }


    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
                                   List<String> errores, boolean buscar) throws ServletException, IOException {
        request.setAttribute("errores", errores);
        try {
            request.setAttribute("clientes", dao.listarClientes());
            request.setAttribute("sucursales", dao.listarSucursales());
            request.setAttribute("seguros", dao.listarSeguros());

            if (buscar) {
                LocalDateTime rec = fecha(request, "fechaRecogida");
                LocalDateTime dev = fecha(request, "fechaDevolucion");
                int suc = entero(request, "sucursalRecogidaId");
                request.setAttribute("vehiculos", dao.vehiculosDisponibles(suc, rec, dev));
                request.setAttribute("accesorios", dao.accesoriosDisponibles(suc, rec, dev));
                request.setAttribute("buscado", true);

                Set<Integer> seleccionados = new HashSet<>();
                String[] marcados = request.getParameterValues("vehiculoId");
                if (marcados != null) {
                    for (String s : marcados) {
                        try { seleccionados.add(Integer.parseInt(s)); } catch (NumberFormatException ignorar) { }
                    }
                }
                request.setAttribute("seleccionados", seleccionados);
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", "No se pudieron cargar los datos: " + mensajeRaiz(e));
        }
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }


    private void guardar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<String> errores = new ArrayList<>();

        if (!validarPeriodo(request, errores)) {
            mostrarFormulario(request, response, errores, false);
            return;
        }

        LocalDateTime recogida = fecha(request, "fechaRecogida");
        LocalDateTime devolucion = fecha(request, "fechaDevolucion");

        Set<Integer> vehiculoIds = new LinkedHashSet<>();
        String[] marcados = request.getParameterValues("vehiculoId");
        if (marcados != null) {
            for (String s : marcados) {
                try { vehiculoIds.add(Integer.parseInt(s)); } catch (NumberFormatException ignorar) { }
            }
        }
        if (vehiculoIds.isEmpty()) errores.add("Seleccione al menos un vehículo.");

        StringBuilder jsonVeh = new StringBuilder("[");
        boolean primero = true;
        for (int id : vehiculoIds) {
            String nombres = texto(request, "nombres_" + id);
            String apellidos = texto(request, "apellidos_" + id);
            String licencia = texto(request, "licencia_" + id).toUpperCase();
            String vencTxt = texto(request, "venc_" + id);

            if (nombres.isEmpty() || !NOMBRE.matcher(nombres).matches())
                errores.add("Vehículo #" + id + ": ingrese los nombres del conductor (solo letras).");
            if (apellidos.isEmpty() || !NOMBRE.matcher(apellidos).matches())
                errores.add("Vehículo #" + id + ": ingrese los apellidos del conductor (solo letras).");
            if (!LICENCIA.matcher(licencia).matches())
                errores.add("Vehículo #" + id + ": la licencia debe tener 8 o 9 caracteres alfanuméricos.");

            LocalDate venc = null;
            try {
                venc = LocalDate.parse(vencTxt);
                if (venc.isBefore(devolucion.toLocalDate()))
                    errores.add("Vehículo #" + id + ": la licencia vence antes de la devolución prevista.");
            } catch (DateTimeParseException e) {
                errores.add("Vehículo #" + id + ": fecha de vencimiento de licencia inválida.");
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
            mostrarFormulario(request, response, errores, true);
            return;
        }

        ReservaAlquiler ra = new ReservaAlquiler();
        ra.setClienteId(entero(request, "clienteId"));
        ra.setSucursalRecogidaId(entero(request, "sucursalRecogidaId"));
        ra.setSucursalDevolucionId(entero(request, "sucursalDevolucionId"));
        ra.setFechaHoraRecogida(recogida);
        ra.setFechaHoraDevPrevista(devolucion);

        try {
            UsuarioSesion usuario = (UsuarioSesion) request.getAttribute("usuarioActual");
            int id = dao.registrar(ra, jsonVeh.toString(), jsonAcc.toString(),
                    entero(request, "seguroId"), usuario.getId());
            request.getSession().setAttribute("mensaje", "Reserva de alquiler #" + id + " registrada y cobrada correctamente.");
            response.sendRedirect(request.getContextPath() + "/reservas-alquiler?accion=ver&id=" + id);
        } catch (RuntimeException e) {
            errores.add(mensajeRaiz(e));
            mostrarFormulario(request, response, errores, true);
        }
    }


    private boolean validarPeriodo(HttpServletRequest rq, List<String> errores) {
        int antes = errores.size();
        if (entero(rq, "clienteId") <= 0) errores.add("Seleccione el cliente.");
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

    private String mensajeRaiz(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage() != null ? t.getMessage() : t.toString();
    }

    private void moverMensajeFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return;
        for (String tipo : new String[]{"mensaje", "error"}) {
            Object valor = session.getAttribute(tipo);
            if (valor != null) {
                request.setAttribute(tipo, valor);
                session.removeAttribute(tipo);
            }
        }
    }
}
