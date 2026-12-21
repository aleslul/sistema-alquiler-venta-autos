package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.BuscadorDAO;
import com.becerra.alquilerventa.dao.ProformaVentaDAO;
import com.becerra.alquilerventa.dao.ReservaVentaDAO;
import com.becerra.alquilerventa.dao.TransaccionDAO;
import com.becerra.alquilerventa.dao.impl.BuscadorDAOImpl;
import com.becerra.alquilerventa.dao.impl.ProformaVentaDAOImpl;
import com.becerra.alquilerventa.dao.impl.ReservaVentaDAOImpl;
import com.becerra.alquilerventa.dao.impl.TransaccionDAOImpl;
import com.becerra.alquilerventa.modelo.ReservaVenta;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.servicio.ProformaDatos;
import com.becerra.alquilerventa.servicio.ProformaPdfServicio;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.FlashUtil;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IdInvalidoException;
import com.becerra.alquilerventa.util.IntegracionModulos;
import com.becerra.alquilerventa.util.Pagina;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(urlPatterns = {"/reservas-venta", "/reservas-venta/*"})
public class ReservaVentaServlet extends HttpServlet {

    private static final String VISTA_LISTAR = "/WEB-INF/views/reserva_venta/listar.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/views/reserva_venta/formulario.jsp";
    private static final String VISTA_DETALLE = "/WEB-INF/views/reserva_venta/detalle.jsp";

    private static final int TAMANO_PAGINA = 20;

    private final ReservaVentaDAO reservaVentaDAO = new ReservaVentaDAOImpl();
    private final BuscadorDAO buscadorDAO = new BuscadorDAOImpl();
    private final ProformaVentaDAO proformaVentaDAO = new ProformaVentaDAOImpl();
    private final ProformaPdfServicio proformaPdfServicio = new ProformaPdfServicio();
    private final TransaccionDAO transaccionDAO = new TransaccionDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getPathInfo();

        if (path == null || path.equals("/")) {
            listar(request, response);
            return;
        }

        if (path.equals("/nuevo") || path.equals("/nuevo/")) {
            mostrarFormulario(request, response, new ReservaVenta(), null);
            return;
        }

        String limpio = path.startsWith("/") ? path.substring(1) : path;
        if (limpio.endsWith("/")) {
            limpio = limpio.substring(0, limpio.length() - 1);
        }
        String[] segmentos = limpio.split("/");

        if (segmentos.length == 1) {
            ver(request, response, segmentos[0]);
            return;
        }
        if (segmentos.length == 2 && "proforma.pdf".equals(segmentos[1])) {
            descargarProforma(request, response, segmentos[0]);
            return;
        }

        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getPathInfo();
        if ("/proforma/vista-previa".equals(path) || "/proforma/vista-previa/".equals(path)) {
            vistaPreviaProforma(request, response);
            return;
        }

        String accion = request.getParameter("accion");

        if ("guardar".equals(accion)) {
            guardar(request, response);
        } else if ("cancelar".equals(accion)) {
            cancelar(request, response);
        } else if ("liquidar".equals(accion)) {
            liquidar(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/reservas-venta");
        }
    }

    private void cancelar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int reservaId;
        try {
            reservaId = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_VENTA, texto(request, "token"));
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
            reservaVentaDAO.cancelarReserva(reservaId, usuarioActual.getId());
            String codigo = CodigoFormato.reservaVenta(reservaId, LocalDateTime.now());
            FlashUtil.guardarMensaje(request, "Reserva " + codigo + " cancelada. El vehículo vuelve a estar disponible.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo cancelar la reserva de venta."));
        }
        response.sendRedirect(request.getContextPath() + "/reservas-venta");
    }

    private void liquidar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int reservaId;
        try {
            reservaId = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_VENTA, texto(request, "token"));
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            if (IntegracionModulos.EXIGIR_INSPECCION_PRE_ENTREGA_VENTA
                    && !transaccionDAO.tieneInspeccionAprobada(reservaId, IntegracionModulos.TIPO_INSPECCION_PRE_ENTREGA_VENTA)) {
                FlashUtil.guardarError(request, "Antes de liquidar y entregar el vehículo debe aprobarse la inspección de 'Pre-Entrega de Venta' (RN-29).");
                response.sendRedirect(request.getContextPath() + "/reservas-venta");
                return;
            }
            UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
            reservaVentaDAO.liquidarVenta(reservaId, usuarioActual.getId());
            String codigo = CodigoFormato.reservaVenta(reservaId, LocalDateTime.now());
            FlashUtil.guardarMensaje(request, "Venta " + codigo + " liquidada y entregada con éxito.");
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo liquidar la venta."));
        }
        response.sendRedirect(request.getContextPath() + "/reservas-venta");
    }

    private void listar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        FlashUtil.mover(request);
        request.setAttribute("etiquetaColumnaIdentificador", VehiculoIdentificador.ETIQUETA_COLUMNA_LISTADO);
        String q = texto(request, "q");
        String estado = texto(request, "estado");
        int paginaNum = parsePagina(request.getParameter("pagina"));

        request.setAttribute("filtroQ", q);
        request.setAttribute("filtroEstado", estado);

        try {
            Pagina<ReservaVenta> pagina = reservaVentaDAO.listarPaginado(q, estado, paginaNum, TAMANO_PAGINA);
            request.setAttribute("pagina", pagina);
            request.setAttribute("reservas", pagina.elementos());
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar las reservas de venta."));
            request.setAttribute("pagina", Pagina.of(List.of(), 1, TAMANO_PAGINA, 0));
            request.setAttribute("reservas", List.of());
        }
        request.getRequestDispatcher(VISTA_LISTAR).forward(request, response);
    }

    private int parsePagina(String raw) {
        if (raw == null || raw.isBlank()) return 1;
        try {
            return Math.max(1, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private void ver(HttpServletRequest request, HttpServletResponse response, String token) throws ServletException, IOException {
        FlashUtil.mover(request);
        int id;
        try {
            id = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_VENTA, token);
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            ReservaVenta rv = reservaVentaDAO.obtenerPorId(id);
            if (rv == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("etiquetaIdentificador", VehiculoIdentificador.ETIQUETA_UI);
            request.setAttribute("reserva", rv);
            request.setAttribute("transacciones", reservaVentaDAO.detalleTransacciones(id));
            request.setAttribute("inspecciones", transaccionDAO.listarInspeccionesPorReserva(id));
            request.setAttribute("exigeInspeccionPreEntrega", IntegracionModulos.EXIGIR_INSPECCION_PRE_ENTREGA_VENTA);
            request.getRequestDispatcher(VISTA_DETALLE).forward(request, response);
        } catch (RuntimeException e) {
            FlashUtil.guardarError(request, ErroresUtil.manejar(e, "No se pudo cargar el detalle de la venta."));
            response.sendRedirect(request.getContextPath() + "/reservas-venta");
        }
    }

    @SuppressWarnings("unchecked")
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, ReservaVenta reserva, List<String> errores) throws ServletException, IOException {
        request.setAttribute("reserva", reserva);
        request.setAttribute("errores", errores);
        request.setAttribute("etiquetaIdentificador", VehiculoIdentificador.ETIQUETA_UI);

        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Solo catálogos pequeños (sucursales y modalidades) en <select>
            request.setAttribute("sucursales", em.createNativeQuery(
                    "SELECT Sucursal_ID, Nombre FROM Sucursal WHERE Estado_Sucursal_ID = (SELECT Estado_Sucursal_ID FROM Estado_Sucursal WHERE Nombre = 'Activo') ORDER BY Nombre").getResultList());

            request.setAttribute("modalidades", em.createNativeQuery(
                    "SELECT Modalidad_Compra_ID, Nombre FROM Modalidad_Compra ORDER BY Nombre").getResultList());

            // Repoblar chips si el formulario se vuelve a renderizar tras errores de validación
            if (reserva.getClienteId() > 0) {
                request.setAttribute("clienteInicial", buscadorDAO.obtenerClienteActivoPorId(reserva.getClienteId()));
            }
            if (reserva.getVehiculoId() > 0) {
                request.setAttribute("vehiculoInicial", buscadorDAO.obtenerVehiculoVentaDisponiblePorId(reserva.getVehiculoId()));
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", ErroresUtil.manejar(e, "No se pudieron cargar los datos para el registro de venta."));
        } finally {
            em.close();
        }

        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        ReservaVenta rv = new ReservaVenta();

        try {
            int clienteId = IdCodec.decode(IdCodec.ENTIDAD_CLIENTE, texto(request, "clienteToken"));
            if (buscadorDAO.obtenerClienteActivoPorId(clienteId) == null) {
                errores.add("El cliente seleccionado no existe o ya no se encuentra activo.");
            } else {
                rv.setClienteId(clienteId);
            }
        } catch (IdInvalidoException e) {
            errores.add("Seleccione un cliente válido.");
        }

        try {
            int vehiculoId = IdCodec.decode(IdCodec.ENTIDAD_VEHICULO, texto(request, "vehiculoToken"));
            if (buscadorDAO.obtenerVehiculoVentaDisponiblePorId(vehiculoId) == null) {
                errores.add("El vehículo seleccionado ya no está disponible para venta.");
            } else {
                rv.setVehiculoId(vehiculoId);
            }
        } catch (IdInvalidoException e) {
            errores.add("Seleccione un vehículo válido.");
        }

        try {
            rv.setSucursalEntregaId(Integer.parseInt(texto(request, "sucursalEntregaId")));
            if (rv.getSucursalEntregaId() <= 0) errores.add("Seleccione una sucursal de entrega.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una sucursal de entrega.");
        }

        try {
            rv.setModalidadCompraId(Integer.parseInt(texto(request, "modalidadCompraId")));
            if (rv.getModalidadCompraId() <= 0) errores.add("Seleccione la modalidad de compra.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione la modalidad de compra.");
        }

        try {
            rv.setPrecioAcordado(new BigDecimal(texto(request, "precioAcordado")));
            if (rv.getPrecioAcordado().compareTo(BigDecimal.ZERO) <= 0) errores.add("El precio acordado debe ser mayor a 0.");
        } catch (Exception e) {
            errores.add("Precio acordado inválido.");
        }

        try {
            rv.setMontoSeparacion(new BigDecimal(texto(request, "montoSeparacion")));
            if (rv.getMontoSeparacion().compareTo(BigDecimal.ZERO) <= 0
                    || (rv.getPrecioAcordado() != null && rv.getMontoSeparacion().compareTo(rv.getPrecioAcordado()) > 0)) {
                errores.add("La separación debe ser mayor a 0 y no puede exceder el precio acordado.");
            }
        } catch (Exception e) {
            errores.add("Monto de separación inválido.");
        }

        String fechaPactadaStr = texto(request, "fechaEntregaPactada");
        if (!fechaPactadaStr.isEmpty()) {
            try {
                rv.setFechaEntregaPactada(LocalDate.parse(fechaPactadaStr));
                if (rv.getFechaEntregaPactada().isBefore(LocalDate.now())) {
                    errores.add("La fecha de entrega pactada no puede estar en el pasado.");
                }
            } catch (DateTimeParseException e) {
                errores.add("Formato de fecha inválido.");
            }
        } else {
            errores.add("Ingrese la fecha de entrega pactada.");
        }

        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, rv, errores);
            return;
        }

        try {
            UsuarioSesion usuarioActual = (UsuarioSesion) request.getAttribute("usuarioActual");
            reservaVentaDAO.registrarReserva(rv, usuarioActual.getId());
            FlashUtil.guardarMensaje(request, "Separación de venta registrada y cobrada correctamente.");
            response.sendRedirect(request.getContextPath() + "/reservas-venta");
        } catch (RuntimeException e) {
            errores.add(ErroresUtil.manejar(e, "No se pudo procesar la separación. Verifique que el vehículo siga disponible."));
            mostrarFormulario(request, response, rv, errores);
        }
    }

    private void descargarProforma(HttpServletRequest request, HttpServletResponse response, String token) throws IOException {
        int id;
        try {
            id = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_VENTA, token);
        } catch (IdInvalidoException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            UsuarioSesion usuario = (UsuarioSesion) request.getAttribute("usuarioActual");
            String asesor = usuario != null ? usuario.getNombre() : "Asesor de Ventas";
            ProformaDatos datos = proformaVentaDAO.obtenerPorReservaId(id, asesor);

            if (datos == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (!"Confirmada".equalsIgnoreCase(datos.estadoReserva())
                    && !"Finalizada".equalsIgnoreCase(datos.estadoReserva())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            byte[] pdf = proformaPdfServicio.generar(datos);
            enviarPdf(response, pdf, "Proforma-" + datos.numeroProforma() + ".pdf");
        } catch (RuntimeException e) {
            ErroresUtil.registrarError("Error al generar la proforma PDF de la venta.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void vistaPreviaProforma(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> errores = new ArrayList<>();
        int clienteId = 0;
        int vehiculoId = 0;
        int sucursalId = 0;
        int modalidadId = 0;
        BigDecimal precioAcordado = null;
        BigDecimal montoSeparacion = BigDecimal.ZERO;
        LocalDate fechaEntrega = null;

        try {
            clienteId = IdCodec.decode(IdCodec.ENTIDAD_CLIENTE, texto(request, "clienteToken"));
        } catch (IdInvalidoException e) {
            errores.add("Seleccione un cliente válido.");
        }

        try {
            vehiculoId = IdCodec.decode(IdCodec.ENTIDAD_VEHICULO, texto(request, "vehiculoToken"));
        } catch (IdInvalidoException e) {
            errores.add("Seleccione un vehículo disponible.");
        }

        try {
            sucursalId = Integer.parseInt(texto(request, "sucursalEntregaId"));
            if (sucursalId <= 0) errores.add("Seleccione una sucursal de entrega.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una sucursal de entrega.");
        }

        try {
            modalidadId = Integer.parseInt(texto(request, "modalidadCompraId"));
            if (modalidadId <= 0) errores.add("Seleccione una modalidad de compra.");
        } catch (NumberFormatException e) {
            errores.add("Seleccione una modalidad de compra.");
        }

        String precioTxt = texto(request, "precioAcordado");
        if (!precioTxt.isEmpty()) {
            try {
                precioAcordado = new BigDecimal(precioTxt);
                if (precioAcordado.compareTo(BigDecimal.ZERO) <= 0) {
                    errores.add("El precio acordado debe ser mayor a 0.");
                }
            } catch (NumberFormatException e) {
                errores.add("Precio acordado inválido.");
            }
        }

        String sepTxt = texto(request, "montoSeparacion");
        if (!sepTxt.isEmpty()) {
            try {
                montoSeparacion = new BigDecimal(sepTxt);
                if (montoSeparacion.compareTo(BigDecimal.ZERO) < 0) {
                    errores.add("El monto de separación no puede ser negativo.");
                }
            } catch (NumberFormatException e) {
                errores.add("Monto de separación inválido.");
            }
        }

        String fechaTxt = texto(request, "fechaEntregaPactada");
        if (!fechaTxt.isEmpty()) {
            try {
                fechaEntrega = LocalDate.parse(fechaTxt);
            } catch (DateTimeParseException e) {
                errores.add("Fecha de entrega pactada inválida.");
            }
        }

        if (!errores.isEmpty()) {
            responderErrorVistaPrevia(response, errores);
            return;
        }

        try {
            UsuarioSesion usuario = (UsuarioSesion) request.getAttribute("usuarioActual");
            String asesor = usuario != null ? usuario.getNombre() : "Asesor de Ventas";
            ProformaDatos borrador = proformaVentaDAO.construirBorrador(
                    clienteId, vehiculoId, sucursalId, modalidadId,
                    precioAcordado, montoSeparacion, fechaEntrega, asesor);

            if (borrador == null) {
                responderErrorVistaPrevia(response, List.of("Verifique que el cliente esté activo y que el vehículo, sucursal y modalidad existan."));
                return;
            }

            byte[] pdf = proformaPdfServicio.generar(borrador);
            enviarPdf(response, pdf, "Proforma-PF-BORRADOR.pdf");
        } catch (RuntimeException e) {
            String msg = ErroresUtil.manejar(e, "No se pudo generar la vista previa de la proforma.");
            responderErrorVistaPrevia(response, List.of(msg));
        }
    }

    private void enviarPdf(HttpServletResponse response, byte[] pdf, String nombreArchivo) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=\"" + nombreArchivo + "\"");
        response.setContentLength(pdf.length);
        response.getOutputStream().write(pdf);
        response.getOutputStream().flush();
    }

    private void responderErrorVistaPrevia(HttpServletResponse response, List<String> errores) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("text/html; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        StringBuilder html = new StringBuilder("""
                <!DOCTYPE html><html lang="es"><head><meta charset="UTF-8"><title>Vista previa incompleta</title>
                <style>body{font-family:"Segoe UI",Arial,sans-serif;background:#f4f8fc;color:#1f2a52;padding:40px 16px;}
                .box{max-width:520px;margin:0 auto;background:#fff;border:1px solid #d6e6f3;border-radius:14px;padding:28px;box-shadow:0 8px 24px rgba(45,62,122,.1);}
                h2{color:#2d3e7a;margin-top:0;}ul{padding-left:20px;color:#8e2f28;}button{margin-top:14px;padding:10px 18px;border:0;border-radius:8px;background:#445bdb;color:#fff;font-weight:600;cursor:pointer;}</style>
                </head><body><div class="box"><h2>Complete los datos para generar la vista previa</h2><ul>
                """);
        for (String err : errores) {
            html.append("<li>").append(escaparHtml(err)).append("</li>");
        }
        html.append("</ul><button onclick=\"window.close()\">Cerrar pestaña</button></div></body></html>");
        response.getWriter().write(html.toString());
    }

    private static String escaparHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }
}
