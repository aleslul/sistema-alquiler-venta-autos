package com.becerra.alquilerventa.servicio;

import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteAccesorioItem;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteAlquilerDatos;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteVehiculoItem;
import com.becerra.alquilerventa.util.NumeroALetras;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Genera el comprobante oficial en PDF de una reserva de alquiler (para clientes registrados e invitados).
 */
public class ComprobanteAlquilerPdfServicio {

    private static final System.Logger LOGGER = System.getLogger(ComprobanteAlquilerPdfServicio.class.getName());
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Color COLOR_MARINO = new Color(0x2D, 0x3E, 0x7A);
    private static final Color COLOR_AZUL = new Color(0x44, 0x5B, 0xDB);
    private static final Color COLOR_CELESTE_SUAVE = new Color(0xE6, 0xF2, 0xFB);
    private static final Color COLOR_BORDE = new Color(0xD6, 0xE6, 0xF3);
    private static final Color COLOR_TEXTO = new Color(0x1F, 0x2A, 0x52);
    private static final Color COLOR_SUAVE = new Color(0x5F, 0x6C, 0x94);
    private static final Color COLOR_FILA_ALT = new Color(0xF8, 0xFB, 0xFE);

    private static final Font F_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, COLOR_MARINO);
    private static final Font F_EMPRESA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, COLOR_MARINO);
    private static final Font F_SECCION = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, Color.WHITE);
    private static final Font F_ETIQUETA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, COLOR_SUAVE);
    private static final Font F_VALOR = FontFactory.getFont(FontFactory.HELVETICA, 9.2f, COLOR_TEXTO);
    private static final Font F_VALOR_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.2f, COLOR_MARINO);
    private static final Font F_CODIGO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, COLOR_AZUL);
    private static final Font F_SUAVE = FontFactory.getFont(FontFactory.HELVETICA, 8.3f, COLOR_SUAVE);
    private static final Font F_TOTAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COLOR_MARINO);

    public byte[] generar(ComprobanteAlquilerDatos d) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 38, 38, 34, 36);
        try {
            PdfWriter.getInstance(doc, salida);
            doc.open();

            agregarEncabezado(doc, d);
            agregarLineaAcento(doc);
            agregarClienteYPeriodo(doc, d);
            agregarVehiculos(doc, d);
            agregarAdicionales(doc, d);
            agregarResumenEconomico(doc, d);
            agregarIndicaciones(doc, d);

            doc.close();
            return salida.toByteArray();
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el comprobante PDF del alquiler.", e);
        }
    }

    private void agregarEncabezado(Document doc, ComprobanteAlquilerDatos d) throws DocumentException {
        PdfPTable t = new PdfPTable(new float[]{58f, 42f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(8f);

        PdfPCell izq = new PdfPCell();
        izq.setBorder(Rectangle.NO_BORDER);
        izq.setPadding(0);

        Image logo = cargarLogoOpcional(d.empresaLogoUrl());
        if (logo != null) {
            logo.scaleToFit(115, 44);
            logo.setSpacingAfter(4f);
            izq.addElement(logo);
        }
        izq.addElement(new Paragraph(val(d.empresaRazonSocial()), F_EMPRESA));
        izq.addElement(new Paragraph("RUC: " + val(d.empresaRuc()), F_VALOR));
        izq.addElement(new Paragraph("Sede de recojo: " + val(d.sucursalRecogida()), F_SUAVE));
        if (!vacio(d.sucursalRecogidaDireccion())) {
            izq.addElement(new Paragraph(d.sucursalRecogidaDireccion(), F_SUAVE));
        }

        PdfPCell der = new PdfPCell();
        der.setBackgroundColor(COLOR_CELESTE_SUAVE);
        der.setBorderColor(COLOR_BORDE);
        der.setBorderWidth(1f);
        der.setPadding(10f);
        der.setVerticalAlignment(Element.ALIGN_MIDDLE);

        Paragraph pTit = new Paragraph("COMPROBANTE DE ALQUILER", F_TITULO);
        pTit.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(pTit);

        Paragraph pCod = new Paragraph(val(d.codigo()), F_CODIGO);
        pCod.setAlignment(Element.ALIGN_RIGHT);
        pCod.setSpacingBefore(3f);
        der.addElement(pCod);

        Paragraph pEst = new Paragraph("Estado: " + val(d.estado()), F_VALOR_BOLD);
        pEst.setAlignment(Element.ALIGN_RIGHT);
        pEst.setSpacingBefore(3f);
        der.addElement(pEst);

        Paragraph pFec = new Paragraph("Emisión: " + fmtFechaHora(d.fechaEmision()), F_SUAVE);
        pFec.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(pFec);

        t.addCell(izq);
        t.addCell(der);
        doc.add(t);
    }

    private void agregarLineaAcento(Document doc) throws DocumentException {
        PdfPTable linea = new PdfPTable(1);
        linea.setWidthPercentage(100);
        linea.setSpacingAfter(10f);
        PdfPCell c = new PdfPCell(new Phrase(" "));
        c.setFixedHeight(3f);
        c.setBackgroundColor(COLOR_AZUL);
        c.setBorder(Rectangle.NO_BORDER);
        linea.addCell(c);
        doc.add(linea);
    }

    private void agregarClienteYPeriodo(Document doc, ComprobanteAlquilerDatos d) throws DocumentException {
        agregarTituloSeccion(doc, "1. DATOS DEL TITULAR Y PERIODO DE ALQUILER");
        PdfPTable t = new PdfPTable(new float[]{22f, 28f, 22f, 28f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(10f);

        agregarPar(t, "Cliente", val(d.clienteNombre()), "Documento", val(d.clienteDocumento()));
        agregarPar(t, "Correo", val(d.clienteCorreo()), "Teléfono", val(d.clienteTelefono()));
        agregarPar(t, "Sucursal Recojo", val(d.sucursalRecogida()), "Sucursal Devolución", val(d.sucursalDevolucion()));
        agregarPar(t, "Fecha/Hora Recojo", fmtFechaHora(d.fechaRecogida()), "Devolución Prevista", fmtFechaHora(d.fechaDevolucion()));
        doc.add(t);
    }

    private void agregarVehiculos(Document doc, ComprobanteAlquilerDatos d) throws DocumentException {
        agregarTituloSeccion(doc, "2. VEHÍCULO(S) Y CONDUCTOR(ES) ASIGNADOS");
        PdfPTable t = new PdfPTable(new float[]{16f, 24f, 24f, 16f, 20f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(10f);

        agregarHeaderCol(t, VehiculoIdentificador.ETIQUETA_UI);
        agregarHeaderCol(t, "Vehículo");
        agregarHeaderCol(t, "Conductor");
        agregarHeaderCol(t, "Licencia");
        agregarHeaderCol(t, "Subtotal");

        boolean alt = false;
        if (d.vehiculos() != null) {
            for (ComprobanteVehiculoItem v : d.vehiculos()) {
                Color bg = alt ? COLOR_FILA_ALT : Color.WHITE;
                t.addCell(celdaTabla(val(v.identificador()), F_VALOR_BOLD, bg, Element.ALIGN_LEFT));
                t.addCell(celdaTabla(val(v.descripcionVehiculo()), F_VALOR, bg, Element.ALIGN_LEFT));
                t.addCell(celdaTabla(val(v.conductorNombre()), F_VALOR, bg, Element.ALIGN_LEFT));
                t.addCell(celdaTabla(val(v.licencia()) + (vacio(v.vencimientoLicencia()) ? "" : "\nVence: " + v.vencimientoLicencia()), F_SUAVE, bg, Element.ALIGN_LEFT));
                t.addCell(celdaTabla("S/ " + fmtMonto(v.subtotal()), F_VALOR_BOLD, bg, Element.ALIGN_RIGHT));
                alt = !alt;
            }
        }
        doc.add(t);
    }

    private void agregarAdicionales(Document doc, ComprobanteAlquilerDatos d) throws DocumentException {
        boolean tieneAcc = d.accesorios() != null && !d.accesorios().isEmpty();
        boolean tieneSeg = !vacio(d.seguroNombre());
        if (!tieneAcc && !tieneSeg) return;

        agregarTituloSeccion(doc, "3. SEGURO Y ACCESORIOS CONTRATADOS");
        PdfPTable t = new PdfPTable(new float[]{50f, 18f, 16f, 16f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(10f);

        agregarHeaderCol(t, "Concepto");
        agregarHeaderCol(t, "Tipo");
        agregarHeaderCol(t, "Cant.");
        agregarHeaderCol(t, "Subtotal");

        if (tieneSeg) {
            t.addCell(celdaTabla(val(d.seguroNombre()), F_VALOR_BOLD, Color.WHITE, Element.ALIGN_LEFT));
            t.addCell(celdaTabla("Seguro", F_SUAVE, Color.WHITE, Element.ALIGN_LEFT));
            t.addCell(celdaTabla("1", F_VALOR, Color.WHITE, Element.ALIGN_CENTER));
            t.addCell(celdaTabla("S/ " + fmtMonto(d.seguroCosto()), F_VALOR_BOLD, Color.WHITE, Element.ALIGN_RIGHT));
        }
        if (tieneAcc) {
            for (ComprobanteAccesorioItem a : d.accesorios()) {
                t.addCell(celdaTabla(val(a.nombre()), F_VALOR, COLOR_FILA_ALT, Element.ALIGN_LEFT));
                t.addCell(celdaTabla("Accesorio", F_SUAVE, COLOR_FILA_ALT, Element.ALIGN_LEFT));
                t.addCell(celdaTabla(String.valueOf(a.cantidad()), F_VALOR, COLOR_FILA_ALT, Element.ALIGN_CENTER));
                t.addCell(celdaTabla("S/ " + fmtMonto(a.subtotal()), F_VALOR_BOLD, COLOR_FILA_ALT, Element.ALIGN_RIGHT));
            }
        }
        doc.add(t);
    }

    private void agregarResumenEconomico(Document doc, ComprobanteAlquilerDatos d) throws DocumentException {
        agregarTituloSeccion(doc, "RESUMEN ECONÓMICO");
        PdfPTable t = new PdfPTable(new float[]{68f, 32f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(8f);

        agregarFilaMonto(t, "Importe del alquiler (vehículo, seguro y accesorios)", "S/ " + fmtMonto(d.montoAlquiler()), false);
        agregarFilaMonto(t, "Depósito de garantía reembolsable al cierre sin incidencias", "S/ " + fmtMonto(d.depositoGarantia()), false);
        agregarFilaMonto(t, "TOTAL REGISTRADO EN OPERACIÓN", "S/ " + fmtMonto(d.totalPagado()), true);
        doc.add(t);

        Paragraph pLetras = new Paragraph(NumeroALetras.convertirSoles(d.totalPagado()), F_VALOR_BOLD);
        pLetras.setSpacingAfter(10f);
        doc.add(pLetras);
    }

    private void agregarIndicaciones(Document doc, ComprobanteAlquilerDatos d) throws DocumentException {
        PdfPTable caja = new PdfPTable(1);
        caja.setWidthPercentage(100);
        PdfPCell c = new PdfPCell();
        c.setBackgroundColor(COLOR_FILA_ALT);
        c.setBorderColor(COLOR_BORDE);
        c.setPadding(10f);
        c.addElement(new Paragraph("Indicaciones para el recojo (Check-In):", F_VALOR_BOLD));
        c.addElement(new Paragraph("• Presenta este comprobante junto con el documento de identidad y la licencia de conducir vigente del conductor asignado.", F_SUAVE));
        c.addElement(new Paragraph("• El depósito de garantía se devuelve al finalizar el alquiler, descontando únicamente penalidades o retrasos si existieran.", F_SUAVE));
        c.addElement(new Paragraph("• Puedes consultar tu reserva en cualquier momento en la sección 'Consultar mi reserva' usando tu código " + val(d.codigo()) + " y tu número de documento.", F_SUAVE));
        caja.addCell(c);
        doc.add(caja);
    }

    private void agregarTituloSeccion(Document doc, String titulo) throws DocumentException {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.setSpacingAfter(4f);
        PdfPCell c = new PdfPCell(new Phrase(titulo, F_SECCION));
        c.setBackgroundColor(COLOR_MARINO);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(6f);
        t.addCell(c);
        doc.add(t);
    }

    private void agregarPar(PdfPTable t, String l1, String v1, String l2, String v2) {
        t.addCell(celdaTabla(l1, F_ETIQUETA, COLOR_FILA_ALT, Element.ALIGN_LEFT));
        t.addCell(celdaTabla(v1, F_VALOR, Color.WHITE, Element.ALIGN_LEFT));
        t.addCell(celdaTabla(l2, F_ETIQUETA, COLOR_FILA_ALT, Element.ALIGN_LEFT));
        t.addCell(celdaTabla(v2, F_VALOR, Color.WHITE, Element.ALIGN_LEFT));
    }

    private void agregarHeaderCol(PdfPTable t, String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F_ETIQUETA));
        c.setBackgroundColor(COLOR_CELESTE_SUAVE);
        c.setBorderColor(COLOR_BORDE);
        c.setPadding(5.5f);
        t.addCell(c);
    }

    private PdfPCell celdaTabla(String texto, Font font, Color bg, int align) {
        PdfPCell c = new PdfPCell(new Phrase(texto, font));
        c.setBackgroundColor(bg);
        c.setBorderColor(COLOR_BORDE);
        c.setPadding(5.5f);
        c.setHorizontalAlignment(align);
        return c;
    }

    private void agregarFilaMonto(PdfPTable t, String concepto, String monto, boolean total) {
        Color bg = total ? COLOR_CELESTE_SUAVE : Color.WHITE;
        Font f = total ? F_TOTAL : F_VALOR;
        t.addCell(celdaTabla(concepto, f, bg, Element.ALIGN_LEFT));
        t.addCell(celdaTabla(monto, total ? F_TOTAL : F_VALOR_BOLD, bg, Element.ALIGN_RIGHT));
    }

    private Image cargarLogoOpcional(String urlStr) {
        if (vacio(urlStr)) return null;
        try {
            URL url = URI.create(urlStr.trim()).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(2500);
            conn.setReadTimeout(2500);
            if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
                try (InputStream in = conn.getInputStream()) {
                    return Image.getInstance(in.readAllBytes());
                }
            }
        } catch (Exception e) {
            LOGGER.log(System.Logger.Level.WARNING, "No se pudo cargar el logo para el comprobante de alquiler; se omitirá.");
        }
        return null;
    }

    private String fmtFechaHora(LocalDateTime dt) {
        return dt == null ? "—" : dt.format(FMT_FECHA_HORA);
    }

    private String fmtMonto(BigDecimal bd) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat("#,##0.00", sym);
        return df.format(bd == null ? BigDecimal.ZERO : bd);
    }

    private String val(String s) {
        return vacio(s) ? "—" : s.trim();
    }

    private boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
