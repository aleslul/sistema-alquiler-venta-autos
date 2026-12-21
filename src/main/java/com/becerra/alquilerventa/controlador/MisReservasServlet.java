package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.AutoservicioDAO;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteAlquilerDatos;
import com.becerra.alquilerventa.dao.ProformaVentaDAO;
import com.becerra.alquilerventa.dao.impl.AutoservicioDAOImpl;
import com.becerra.alquilerventa.dao.impl.ProformaVentaDAOImpl;
import com.becerra.alquilerventa.seguridad.UsuarioSesion;
import com.becerra.alquilerventa.servicio.ComprobanteAlquilerPdfServicio;
import com.becerra.alquilerventa.servicio.ProformaDatos;
import com.becerra.alquilerventa.servicio.ProformaPdfServicio;
import com.becerra.alquilerventa.util.CodigoFormato;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IdInvalidoException;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Portal de historial personal del cliente autenticado (RF-11).
 * Filtra estrictamente por usuarioActual.getId() en el servidor.
 */
@WebServlet(urlPatterns = {"/mis-reservas", "/mis-reservas/*"})
public class MisReservasServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/cliente/mis-reservas.jsp";
    private static final DateTimeFormatter FMT_FH = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_F = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ProformaVentaDAO proformaDAO = new ProformaVentaDAOImpl();
    private final ProformaPdfServicio proformaPdf = new ProformaPdfServicio();
    private final AutoservicioDAO autoservicioDAO = new AutoservicioDAOImpl();
    private final ComprobanteAlquilerPdfServicio comprobantePdf = new ComprobanteAlquilerPdfServicio();

    public record MiAlquiler(
            String codigo,
            String token,
            String estado,
            String recogida,
            String devolucion,
            String sucursalRecogida,
            String sucursalDevolucion,
            String vehiculos,
            BigDecimal montoTotal,
            BigDecimal deposito
    ) {}

    public record MiVenta(
            String codigo,
            String token,
            String estado,
            String vehiculo,
            String identificador,
            String modalidad,
            String sucursal,
            String entregaPactada,
            BigDecimal precioAcordado,
            BigDecimal separacion,
            BigDecimal saldo
    ) {}

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        UsuarioSesion usuario = (UsuarioSesion) req.getAttribute("usuarioActual");
        if (usuario == null || usuario.getId() == null) {
            res.sendRedirect(req.getContextPath() + "/login?motivo=requerido");
            return;
        }

        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            listarPropias(req, res, usuario.getId());
            return;
        }

        String limpio = path.startsWith("/") ? path.substring(1) : path;
        if (limpio.endsWith("/")) limpio = limpio.substring(0, limpio.length() - 1);
        String[] seg = limpio.split("/");
        if (seg.length == 2 && "proforma.pdf".equals(seg[1])) {
            descargarMiProforma(req, res, usuario, seg[0]);
            return;
        }
        if (seg.length == 2 && "comprobante.pdf".equals(seg[1])) {
            descargarMiComprobanteAlquiler(req, res, usuario, seg[0]);
            return;
        }

        res.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @SuppressWarnings("unchecked")
    private void listarPropias(HttpServletRequest req, HttpServletResponse res, int clienteId)
            throws ServletException, IOException {
        String colId = VehiculoIdentificador.SQL_COLUMNA;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sqlAlq = """
                    SELECT r.Reserva_ID,
                           r.Fecha_Creacion,
                           er.Nombre,
                           ra.Fecha_Hora_Recogida,
                           ra.Fecha_Hora_Dev_Prevista,
                           sr.Nombre,
                           sd.Nombre,
                           (SELECT STRING_AGG(ma.Nombre + ' ' + mo.Nombre + ' (' + %s + ')', ', ')
                              FROM dbo.Detalle_Reserva_Alquiler d
                              INNER JOIN dbo.Vehiculo v ON v.Vehiculo_ID = d.Vehiculo_ID
                              INNER JOIN dbo.Modelo mo  ON mo.Modelo_ID = v.Modelo_ID
                              INNER JOIN dbo.Marca ma   ON ma.Marca_ID = mo.Marca_ID
                              WHERE d.Reserva_ID = r.Reserva_ID),
                           r.Monto_Total,
                           ISNULL((SELECT SUM(t.Monto)
                                   FROM dbo.Transaccion t
                                   INNER JOIN dbo.Tipo_Transaccion tt ON tt.Tipo_Transaccion_ID = t.Tipo_Transaccion_ID
                                   WHERE t.Reserva_ID = r.Reserva_ID AND tt.Nombre = N'Depósito Garantía'), 0)
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Reserva_Alquiler ra ON ra.Reserva_ID = r.Reserva_ID
                    INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Sucursal sr         ON sr.Sucursal_ID = ra.Sucursal_Recogida_ID
                    INNER JOIN dbo.Sucursal sd         ON sd.Sucursal_ID = ra.Sucursal_Devolucion_ID
                    WHERE r.Cliente_ID = :cid
                    ORDER BY r.Fecha_Creacion DESC
                    """.formatted(colId);

            List<Object[]> filasAlq = em.createNativeQuery(sqlAlq).setParameter("cid", clienteId).getResultList();
            List<MiAlquiler> alquileres = new ArrayList<>(filasAlq.size());
            for (Object[] r : filasAlq) {
                int id = entero(r[0]);
                LocalDateTime fc = fechaHora(r[1]);
                LocalDateTime rec = fechaHora(r[3]);
                LocalDateTime dev = fechaHora(r[4]);
                alquileres.add(new MiAlquiler(
                        CodigoFormato.reservaAlquiler(id, fc),
                        IdCodec.encode(IdCodec.ENTIDAD_RESERVA_ALQUILER, id),
                        str(r[2]),
                        rec != null ? rec.format(FMT_FH) : "—",
                        dev != null ? dev.format(FMT_FH) : "—",
                        str(r[5]),
                        str(r[6]),
                        VehiculoIdentificador.mostrar(str(r[7])),
                        decimal(r[8]),
                        decimal(r[9])
                ));
            }

            String sqlVen = """
                    SELECT r.Reserva_ID,
                           r.Fecha_Creacion,
                           er.Nombre,
                           ma.Nombre + ' ' + mo.Nombre + ' (' + CAST(v.Anio AS VARCHAR(4)) + ')',
                           %s,
                           mc.Nombre,
                           s.Nombre,
                           rv.Fecha_Entrega_Pactada,
                           rv.Precio_Acordado,
                           rv.Monto_Separacion
                    FROM dbo.Reserva r
                    INNER JOIN dbo.Reserva_Venta rv    ON rv.Reserva_ID = r.Reserva_ID
                    INNER JOIN dbo.Estado_Reserva er   ON er.Estado_Reserva_ID = r.Estado_Reserva_ID
                    INNER JOIN dbo.Vehiculo v          ON v.Vehiculo_ID = rv.Vehiculo_ID
                    INNER JOIN dbo.Modelo mo           ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma            ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Modalidad_Compra mc ON mc.Modalidad_Compra_ID = rv.Modalidad_Compra_ID
                    INNER JOIN dbo.Sucursal s          ON s.Sucursal_ID = rv.Sucursal_Entrega_ID
                    WHERE r.Cliente_ID = :cid
                    ORDER BY r.Fecha_Creacion DESC
                    """.formatted(colId);

            List<Object[]> filasVen = em.createNativeQuery(sqlVen).setParameter("cid", clienteId).getResultList();
            List<MiVenta> ventas = new ArrayList<>(filasVen.size());
            for (Object[] r : filasVen) {
                int id = entero(r[0]);
                LocalDateTime fc = fechaHora(r[1]);
                LocalDate entrega = fecha(r[7]);
                BigDecimal precio = decimal(r[8]);
                BigDecimal sep = decimal(r[9]);
                BigDecimal saldo = precio.subtract(sep).max(BigDecimal.ZERO);
                ventas.add(new MiVenta(
                        CodigoFormato.reservaVenta(id, fc),
                        IdCodec.encode(IdCodec.ENTIDAD_RESERVA_VENTA, id),
                        str(r[2]),
                        str(r[3]),
                        VehiculoIdentificador.mostrar(str(r[4])),
                        str(r[5]),
                        str(r[6]),
                        entrega != null ? entrega.format(FMT_F) : "—",
                        precio,
                        sep,
                        saldo
                ));
            }

            req.setAttribute("alquileres", alquileres);
            req.setAttribute("ventas", ventas);
            req.setAttribute("etiquetaIdentificador", VehiculoIdentificador.ETIQUETA_UI);
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudo cargar tu historial de reservas."));
            req.setAttribute("alquileres", List.of());
            req.setAttribute("ventas", List.of());
        } finally {
            em.close();
        }
        req.getRequestDispatcher(VISTA).forward(req, res);
    }

    private void descargarMiProforma(HttpServletRequest req, HttpServletResponse res, UsuarioSesion usuario, String token)
            throws IOException {
        int reservaId;
        try {
            reservaId = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_VENTA, token);
        } catch (IdInvalidoException e) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Verificar propiedad estricta antes de emitir el PDF (cero IDOR)
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Number pertenece = (Number) em.createNativeQuery(
                    "SELECT COUNT(*) FROM dbo.Reserva WHERE Reserva_ID = :rid AND Cliente_ID = :cid")
                    .setParameter("rid", reservaId)
                    .setParameter("cid", usuario.getId())
                    .getSingleResult();
            if (pertenece.intValue() == 0) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } finally {
            em.close();
        }

        ProformaDatos datos = proformaDAO.obtenerPorReservaId(reservaId, "Asesor de Ventas");
        if (datos == null || (!"Confirmada".equalsIgnoreCase(datos.estadoReserva())
                && !"Finalizada".equalsIgnoreCase(datos.estadoReserva()))) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        byte[] pdf = proformaPdf.generar(datos);
        res.setContentType("application/pdf");
        res.setHeader("Content-Disposition", "inline; filename=\"Proforma-" + datos.numeroProforma() + ".pdf\"");
        res.setContentLength(pdf.length);
        res.getOutputStream().write(pdf);
        res.getOutputStream().flush();
    }

    private void descargarMiComprobanteAlquiler(HttpServletRequest req, HttpServletResponse res, UsuarioSesion usuario, String token)
            throws IOException {
        int reservaId;
        try {
            reservaId = IdCodec.decode(IdCodec.ENTIDAD_RESERVA_ALQUILER, token);
        } catch (IdInvalidoException e) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            Number pertenece = (Number) em.createNativeQuery(
                    "SELECT COUNT(*) FROM dbo.Reserva WHERE Reserva_ID = :rid AND Cliente_ID = :cid")
                    .setParameter("rid", reservaId)
                    .setParameter("cid", usuario.getId())
                    .getSingleResult();
            if (pertenece.intValue() == 0) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } finally {
            em.close();
        }

        ComprobanteAlquilerDatos datos = autoservicioDAO.obtenerComprobanteAlquiler(reservaId);
        if (datos == null) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        byte[] pdf = comprobantePdf.generar(datos);
        res.setContentType("application/pdf");
        res.setHeader("Content-Disposition", "inline; filename=\"Comprobante-" + datos.codigo() + ".pdf\"");
        res.setContentLength(pdf.length);
        res.getOutputStream().write(pdf);
        res.getOutputStream().flush();
    }

    private static String str(Object o) { return o == null ? "" : o.toString().trim(); }
    private static int entero(Object o) { return o == null ? 0 : ((Number) o).intValue(); }
    private static BigDecimal decimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        return o instanceof BigDecimal b ? b : new BigDecimal(o.toString());
    }
    private static LocalDate fecha(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDate ld) return ld;
        if (o instanceof Date d) return d.toLocalDate();
        if (o instanceof Timestamp ts) return ts.toLocalDateTime().toLocalDate();
        return LocalDate.parse(o.toString().substring(0, 10));
    }
    private static LocalDateTime fechaHora(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDateTime ldt) return ldt;
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        return Timestamp.valueOf(o.toString()).toLocalDateTime();
    }
}
