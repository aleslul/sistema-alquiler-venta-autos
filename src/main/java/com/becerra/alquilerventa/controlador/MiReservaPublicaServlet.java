package com.becerra.alquilerventa.controlador;

import com.becerra.alquilerventa.dao.AutoservicioDAO;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteAlquilerDatos;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ReservaConsultaPublica;
import com.becerra.alquilerventa.dao.ProformaVentaDAO;
import com.becerra.alquilerventa.dao.impl.AutoservicioDAOImpl;
import com.becerra.alquilerventa.dao.impl.ProformaVentaDAOImpl;
import com.becerra.alquilerventa.servicio.ComprobanteAlquilerPdfServicio;
import com.becerra.alquilerventa.servicio.ProformaDatos;
import com.becerra.alquilerventa.servicio.ProformaPdfServicio;
import com.becerra.alquilerventa.util.ErroresUtil;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IdInvalidoException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Consulta pública tipo check-in (/mi-reserva) para que clientes invitados o registrados
 * verifiquen el estado de su reserva con Código + N° de Documento y descarguen su comprobante PDF.
 */
@WebServlet("/mi-reserva/*")
public class MiReservaPublicaServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/checkout/mi-reserva.jsp";

    private final AutoservicioDAO autoservicioDAO = new AutoservicioDAOImpl();
    private final ProformaVentaDAO proformaDAO = new ProformaVentaDAOImpl();
    private final ComprobanteAlquilerPdfServicio comprobantePdfServicio = new ComprobanteAlquilerPdfServicio();
    private final ProformaPdfServicio proformaPdfServicio = new ProformaPdfServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/comprobante.pdf".equals(path)) {
            descargarComprobante(req, res);
            return;
        }
        if (path != null && !path.isEmpty() && !"/".equals(path)) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.getRequestDispatcher(VISTA).forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String codigo = texto(req, "codigo").toUpperCase();
        String documento = texto(req, "documento");

        req.setAttribute("codigoBuscado", codigo);
        req.setAttribute("documentoBuscado", documento);

        if (codigo.isEmpty() || documento.isEmpty()) {
            req.setAttribute("error", "Ingresa el código de reserva (ej. RA-2026-000012) y tu número de documento.");
            req.getRequestDispatcher(VISTA).forward(req, res);
            return;
        }

        try {
            ReservaConsultaPublica encontrada = autoservicioDAO.consultarReservaPublica(codigo, documento);
            if (encontrada == null) {
                req.setAttribute("error", "No encontramos ninguna reserva que coincida con ese código y número de documento.");
            } else {
                req.setAttribute("reserva", encontrada);
                String tipoParam = encontrada.esAlquiler() ? "alquiler" : "venta";
                req.setAttribute("urlPdf", req.getContextPath()
                        + "/mi-reserva/comprobante.pdf?tipo=" + tipoParam
                        + "&token=" + encontrada.comprobanteToken());
            }
        } catch (RuntimeException e) {
            req.setAttribute("error", ErroresUtil.manejar(e, "No se pudo consultar tu reserva en este momento."));
        }
        req.getRequestDispatcher(VISTA).forward(req, res);
    }

    private void descargarComprobante(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String tipo = texto(req, "tipo").toLowerCase();
        String token = texto(req, "token");

        if ("alquiler".equals(tipo)) {
            int reservaId;
            try {
                reservaId = IdCodec.decode(IdCodec.ENTIDAD_COMPROBANTE_ALQUILER, token);
            } catch (IdInvalidoException e) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            ComprobanteAlquilerDatos datos = autoservicioDAO.obtenerComprobanteAlquiler(reservaId);
            if (datos == null || "Cancelada".equalsIgnoreCase(datos.estado())) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            byte[] pdf = comprobantePdfServicio.generar(datos);
            enviarPdf(res, pdf, "Comprobante-" + datos.codigo() + ".pdf");
            return;
        }

        if ("venta".equals(tipo)) {
            int reservaId;
            try {
                reservaId = IdCodec.decode(IdCodec.ENTIDAD_COMPROBANTE_VENTA, token);
            } catch (IdInvalidoException e) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            ProformaDatos datos = proformaDAO.obtenerPorReservaId(reservaId, "Portal Web / Asesor de Ventas");
            if (datos == null || "Cancelada".equalsIgnoreCase(datos.estadoReserva())) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            byte[] pdf = proformaPdfServicio.generar(datos);
            enviarPdf(res, pdf, "Proforma-" + datos.numeroProforma() + ".pdf");
            return;
        }

        res.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private void enviarPdf(HttpServletResponse res, byte[] pdf, String nombreArchivo) throws IOException {
        res.setContentType("application/pdf");
        res.setHeader("Content-Disposition", "inline; filename=\"" + nombreArchivo + "\"");
        res.setHeader("Cache-Control", "no-store");
        res.setContentLength(pdf.length);
        res.getOutputStream().write(pdf);
    }

    private String texto(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }
}
