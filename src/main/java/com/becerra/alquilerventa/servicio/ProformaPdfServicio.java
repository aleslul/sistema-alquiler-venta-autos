package com.becerra.alquilerventa.servicio;

import com.becerra.alquilerventa.util.NumeroALetras;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import com.lowagie.text.Chunk;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ProformaPdfServicio {

    public static final int DIAS_VALIDEZ = 7;
    public static final boolean PROFORMA_MUESTRA_IGV = false;

    private static final System.Logger LOGGER = System.getLogger(ProformaPdfServicio.class.getName());
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Color COLOR_MARINO = new Color(0x2D, 0x3E, 0x7A);
    private static final Color COLOR_AZUL = new Color(0x44, 0x5B, 0xDB);
    private static final Color COLOR_CELESTE_SUAVE = new Color(0xE6, 0xF2, 0xFB);
    private static final Color COLOR_CREMA = new Color(0xF5, 0xDA, 0xAB);
    private static final Color COLOR_CREMA_SUAVE = new Color(0xFB, 0xF0, 0xDC);
    private static final Color COLOR_BORDE = new Color(0xD6, 0xE6, 0xF3);
    private static final Color COLOR_TEXTO = new Color(0x1F, 0x2A, 0x52);
    private static final Color COLOR_SUAVE = new Color(0x5F, 0x6C, 0x94);
    private static final Color COLOR_FILA_ALT = new Color(0xF8, 0xFB, 0xFE);

    private static final Font F_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COLOR_MARINO);
    private static final Font F_EMPRESA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, COLOR_MARINO);
    private static final Font F_SECCION = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10.5f, Color.WHITE);
    private static final Font F_ETIQUETA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, COLOR_SUAVE);
    private static final Font F_VALOR = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, COLOR_TEXTO);
    private static final Font F_VALOR_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, COLOR_MARINO);
    private static final Font F_NUMERO_PF = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, COLOR_AZUL);
    private static final Font F_SUAVE = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, COLOR_SUAVE);
    private static final Font F_TOTAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, COLOR_MARINO);
    private static final Font F_LETRAS = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.8f, COLOR_TEXTO);
    private static final Font F_CLAUSULA = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, COLOR_TEXTO);
    private static final Font F_BORRADOR = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, new Color(0xC0, 0x48, 0x3F));

    public byte[] generar(ProformaDatos d) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 38, 38, 34, 36);
        try {
            PdfWriter.getInstance(doc, salida);
            doc.open();

            agregarEncabezado(doc, d);
            agregarSeparadorAcento(doc);
            agregarSeccionCliente(doc, d);
            agregarSeccionVehiculo(doc, d);
            agregarSeccionEconomica(doc, d);
            agregarCondiciones(doc, d);
            agregarFirmas(doc, d);

            doc.close();
            return salida.toByteArray();
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo construir el documento PDF de la proforma.", e);
        }
    }

    private void agregarEncabezado(Document doc, ProformaDatos d) throws DocumentException {
        PdfPTable tabla = new PdfPTable(new float[]{60f, 40f});
        tabla.setWidthPercentage(100);
        tabla.setSpacingAfter(8f);

        PdfPCell izq = new PdfPCell();
        izq.setBorder(Rectangle.NO_BORDER);
        izq.setPadding(0);
        izq.setVerticalAlignment(Element.ALIGN_MIDDLE);

        Image logo = cargarLogoOpcional(d.empresaLogoUrl());
        if (logo != null) {
            logo.scaleToFit(120, 46);
            logo.setSpacingAfter(4f);
            izq.addElement(logo);
        }

        Paragraph pEmp = new Paragraph(val(d.empresaRazonSocial()), F_EMPRESA);
        pEmp.setSpacingAfter(2f);
        izq.addElement(pEmp);
        izq.addElement(new Paragraph("RUC: " + val(d.empresaRuc()), F_VALOR));
        izq.addElement(new Paragraph("Sucursal de entrega: " + val(d.sucursalNombre()), F_SUAVE));
        if (!vacio(d.sucursalDireccion())) {
            izq.addElement(new Paragraph(d.sucursalDireccion(), F_SUAVE));
        }

        LocalDate emision = d.fechaEmision() != null ? d.fechaEmision() : LocalDate.now();
        LocalDate vencimiento = emision.plusDays(DIAS_VALIDEZ);

        PdfPCell der = new PdfPCell();
        der.setBackgroundColor(COLOR_CELESTE_SUAVE);
        der.setBorderColor(COLOR_BORDE);
        der.setBorderWidth(1f);
        der.setPadding(10f);
        der.setVerticalAlignment(Element.ALIGN_MIDDLE);

        Paragraph titulo = new Paragraph("PROFORMA DE VENTA", F_TITULO);
        titulo.setAlignment(Element.ALIGN_RIGHT);
        titulo.setSpacingAfter(3f);
        der.addElement(titulo);

        Paragraph num = new Paragraph("N° " + val(d.numeroProforma()), F_NUMERO_PF);
        num.setAlignment(Element.ALIGN_RIGHT);
        num.setSpacingAfter(4f);
        der.addElement(num);

        if (d.esBorrador()) {
            Paragraph borrador = new Paragraph("VISTA PREVIA — NO REGISTRADA", F_BORRADOR);
            borrador.setAlignment(Element.ALIGN_RIGHT);
            borrador.setSpacingAfter(4f);
            der.addElement(borrador);
        }

        Paragraph fechas = new Paragraph(
                "Emisión: " + emision.format(FMT_FECHA) + "\nVálida hasta: " + vencimiento.format(FMT_FECHA)
                        + " (" + DIAS_VALIDEZ + " días)",
                F_SUAVE);
        fechas.setAlignment(Element.ALIGN_RIGHT);
        der.addElement(fechas);

        tabla.addCell(izq);
        tabla.addCell(der);
        doc.add(tabla);
    }

    private void agregarSeparadorAcento(Document doc) throws DocumentException {
        PdfPTable barra = new PdfPTable(new float[]{22f, 78f});
        barra.setWidthPercentage(100);
        barra.setSpacingAfter(12f);

        PdfPCell c1 = new PdfPCell();
        c1.setFixedHeight(3.5f);
        c1.setBackgroundColor(COLOR_CREMA);
        c1.setBorder(Rectangle.NO_BORDER);

        PdfPCell c2 = new PdfPCell();
        c2.setFixedHeight(3.5f);
        c2.setBackgroundColor(COLOR_MARINO);
        c2.setBorder(Rectangle.NO_BORDER);

        barra.addCell(c1);
        barra.addCell(c2);
        doc.add(barra);
    }

    private void agregarSeccionCliente(Document doc, ProformaDatos d) throws DocumentException {
        doc.add(encabezadoSeccion("1. DATOS DEL CLIENTE"));

        PdfPTable t = new PdfPTable(new float[]{22f, 34f, 18f, 26f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(10f);

        boolean esJuridico = "Juridico".equalsIgnoreCase(d.clienteTipo());
        String etiquetaNombre = esJuridico ? "Razón Social" : "Cliente";

        agregarPar(t, etiquetaNombre, val(d.clienteNombre()), true);
        agregarPar(t, val(d.clienteTipoDocumento()), val(d.clienteNumeroDocumento()), true);

        if (esJuridico) {
            agregarPar(t, "Representante Legal", val(d.clienteRepresentanteLegal()), false);
            agregarPar(t, "Tipo de Cliente", "Persona Jurídica", false);
        } else {
            agregarPar(t, "Tipo de Cliente", "Persona Natural", false);
            agregarPar(t, "Correo Electrónico", val(d.clienteCorreo()), false);
        }

        agregarPar(t, "Teléfono", val(d.clienteTelefono()), false);
        if (esJuridico) {
            agregarPar(t, "Correo Electrónico", val(d.clienteCorreo()), false);
        } else {
            agregarPar(t, "Dirección", val(d.clienteDireccion()), false);
        }

        if (esJuridico) {
            PdfPCell lbl = celdaEtiqueta("Dirección");
            PdfPCell v = celdaValor(val(d.clienteDireccion()), false);
            v.setColspan(3);
            t.addCell(lbl);
            t.addCell(v);
        }

        doc.add(t);
    }

    private void agregarSeccionVehiculo(Document doc, ProformaDatos d) throws DocumentException {
        doc.add(encabezadoSeccion("2. ESPECIFICACIONES DEL VEHÍCULO"));

        PdfPTable t = new PdfPTable(new float[]{22f, 28f, 22f, 28f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(10f);

        String marcaModelo = (val(d.vehiculoMarca()) + " " + val(d.vehiculoModelo())).trim();
        agregarPar(t, "Marca y Modelo", marcaModelo, true);
        agregarPar(t, "Año", d.vehiculoAnio() > 0 ? String.valueOf(d.vehiculoAnio()) : "—", true);

        agregarPar(t, VehiculoIdentificador.ETIQUETA_UI, VehiculoIdentificador.mostrar(d.vehiculoIdentificador()), true);
        agregarPar(t, "Condición", val(d.vehiculoCondicion()), false);

        agregarPar(t, "Kilometraje", d.vehiculoKilometraje() >= 0 ? formatearEntero(d.vehiculoKilometraje()) + " km" : "—", false);
        agregarPar(t, "Combustible", val(d.vehiculoCombustible()), false);

        agregarPar(t, "Transmisión", val(d.vehiculoTransmision()), false);
        agregarPar(t, "Capacidad", (d.vehiculoPasajeros() > 0 ? d.vehiculoPasajeros() + " pas." : "—")
                + " / " + (d.vehiculoPuertas() > 0 ? d.vehiculoPuertas() + " puertas" : "—"), false);

        PdfPCell lblGar = celdaEtiqueta("Garantía");
        PdfPCell valGar = celdaValor(d.vehiculoGarantiaMeses() > 0 ? d.vehiculoGarantiaMeses() + " meses" : "—", false);
        valGar.setColspan(3);
        t.addCell(lblGar);
        t.addCell(valGar);

        doc.add(t);
    }

    private void agregarSeccionEconomica(Document doc, ProformaDatos d) throws DocumentException {
        doc.add(encabezadoSeccion("3. CONDICIONES ECONÓMICAS"));

        PdfPTable t = new PdfPTable(new float[]{68f, 32f});
        t.setWidthPercentage(100);
        t.setSpacingAfter(6f);

        BigDecimal precio = d.precioAcordado() != null ? d.precioAcordado() : BigDecimal.ZERO;
        BigDecimal separacion = d.montoSeparacion() != null ? d.montoSeparacion() : BigDecimal.ZERO;
        BigDecimal saldo = d.saldoAPagar();

        agregarFilaEconomica(t, "Precio Acordado del Vehículo", "S/ " + formatearMonto(precio), false, false);

        if (PROFORMA_MUESTRA_IGV) {
            BigDecimal base = precio.divide(new BigDecimal("1.18"), 2, java.math.RoundingMode.HALF_UP);
            BigDecimal igv = precio.subtract(base);
            agregarFilaEconomica(t, "Base Imponible (referencial)", "S/ " + formatearMonto(base), false, true);
            agregarFilaEconomica(t, "IGV (18%)", "S/ " + formatearMonto(igv), false, false);
        }

        agregarFilaEconomica(t, "Monto de Separación (No reembolsable)", "S/ " + formatearMonto(separacion), false, true);
        agregarFilaEconomica(t, "SALDO A PAGAR PARA ENTREGA", "S/ " + formatearMonto(saldo), true, false);

        String entrega = d.fechaEntregaPactada() != null ? d.fechaEntregaPactada().format(FMT_FECHA) : "—";
        agregarFilaEconomica(t, "Modalidad de Compra / Entrega Pactada",
                val(d.modalidadCompra()) + "  ·  " + entrega, false, true);

        doc.add(t);

        PdfPTable letrasBox = new PdfPTable(1);
        letrasBox.setWidthPercentage(100);
        letrasBox.setSpacingAfter(10f);
        PdfPCell cLetras = new PdfPCell(new Phrase(NumeroALetras.convertirSoles(precio), F_LETRAS));
        cLetras.setBackgroundColor(COLOR_CELESTE_SUAVE);
        cLetras.setBorderColor(COLOR_BORDE);
        cLetras.setPadding(8f);
        letrasBox.addCell(cLetras);
        doc.add(letrasBox);
    }

    private void agregarCondiciones(Document doc, ProformaDatos d) throws DocumentException {
        LocalDate emision = d.fechaEmision() != null ? d.fechaEmision() : LocalDate.now();
        LocalDate venc = emision.plusDays(DIAS_VALIDEZ);

        PdfPTable caja = new PdfPTable(1);
        caja.setWidthPercentage(100);
        caja.setSpacingAfter(24f);

        PdfPCell c = new PdfPCell();
        c.setBackgroundColor(COLOR_CREMA_SUAVE);
        c.setBorderColor(COLOR_BORDE);
        c.setBorderColorLeft(COLOR_CREMA);
        c.setBorderWidthLeft(3.5f);
        c.setPadding(10f);

        Paragraph titulo = new Paragraph("CONDICIONES COMERCIALES", F_VALOR_BOLD);
        titulo.setSpacingAfter(5f);
        c.addElement(titulo);

        Paragraph cuerpo = new Paragraph();
        cuerpo.setLeading(13.5f);
        cuerpo.add(new Chunk("• Separación no reembolsable: ", F_VALOR_BOLD));
        cuerpo.add(new Chunk("El monto abonado por concepto de separación bloquea comercialmente el vehículo y NO es reembolsable en caso de cancelación o desistimiento.\n", F_CLAUSULA));
        cuerpo.add(new Chunk("• Validez de la proforma: ", F_VALOR_BOLD));
        cuerpo.add(new Chunk("Esta proforma tiene una vigencia de " + DIAS_VALIDEZ + " días calendario (válida hasta el " + venc.format(FMT_FECHA) + "), sujeta a disponibilidad de stock si aún no se ha formalizado la separación.\n", F_CLAUSULA));
        cuerpo.add(new Chunk("• Entrega del vehículo: ", F_VALOR_BOLD));
        cuerpo.add(new Chunk("La entrega definitiva en la sucursal indicada se efectúa únicamente contra la cancelación total del saldo pendiente y la verificación documental correspondiente.", F_CLAUSULA));

        c.addElement(cuerpo);
        caja.addCell(c);
        doc.add(caja);
    }

    private void agregarFirmas(Document doc, ProformaDatos d) throws DocumentException {
        PdfPTable firmas = new PdfPTable(new float[]{45f, 10f, 45f});
        firmas.setWidthPercentage(100);
        firmas.setKeepTogether(true);

        PdfPCell fCliente = crearBloqueFirma(
                "CONFORMIDAD DEL CLIENTE",
                val(d.clienteNombre()),
                val(d.clienteTipoDocumento()) + ": " + val(d.clienteNumeroDocumento())
        );

        PdfPCell espacio = new PdfPCell();
        espacio.setBorder(Rectangle.NO_BORDER);

        PdfPCell fAsesor = crearBloqueFirma(
                "ASESOR DE VENTAS",
                val(d.nombreAsesor()),
                val(d.empresaRazonSocial())
        );

        firmas.addCell(fCliente);
        firmas.addCell(espacio);
        firmas.addCell(fAsesor);
        doc.add(firmas);
    }

    private PdfPCell crearBloqueFirma(String rol, String nombre, String sub) {
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.NO_BORDER);
        c.setPaddingTop(24f);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);

        PdfPTable linea = new PdfPTable(1);
        linea.setWidthPercentage(85);
        PdfPCell l = new PdfPCell();
        l.setBorder(Rectangle.TOP);
        l.setBorderColorTop(COLOR_MARINO);
        l.setBorderWidthTop(1f);
        l.setFixedHeight(6f);
        linea.addCell(l);
        c.addElement(linea);

        Paragraph pRol = new Paragraph(rol, F_ETIQUETA);
        pRol.setAlignment(Element.ALIGN_CENTER);
        c.addElement(pRol);

        Paragraph pNom = new Paragraph(nombre, F_VALOR_BOLD);
        pNom.setAlignment(Element.ALIGN_CENTER);
        c.addElement(pNom);

        Paragraph pSub = new Paragraph(sub, F_SUAVE);
        pSub.setAlignment(Element.ALIGN_CENTER);
        c.addElement(pSub);

        return c;
    }

    private PdfPTable encabezadoSeccion(String titulo) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        PdfPCell c = new PdfPCell(new Phrase(titulo, F_SECCION));
        c.setBackgroundColor(COLOR_MARINO);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPaddingTop(6f);
        c.setPaddingBottom(6f);
        c.setPaddingLeft(10f);
        t.addCell(c);
        return t;
    }

    private void agregarPar(PdfPTable tabla, String etiqueta, String valor, boolean negrita) {
        tabla.addCell(celdaEtiqueta(etiqueta));
        tabla.addCell(celdaValor(valor, negrita));
    }

    private PdfPCell celdaEtiqueta(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F_ETIQUETA));
        c.setBackgroundColor(COLOR_FILA_ALT);
        c.setBorderColor(COLOR_BORDE);
        c.setPadding(6f);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return c;
    }

    private PdfPCell celdaValor(String texto, boolean negrita) {
        PdfPCell c = new PdfPCell(new Phrase(texto, negrita ? F_VALOR_BOLD : F_VALOR));
        c.setBorderColor(COLOR_BORDE);
        c.setPadding(6f);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return c;
    }

    private void agregarFilaEconomica(PdfPTable tabla, String concepto, String monto, boolean destacar, boolean alterna) {
        Color fondo = destacar ? COLOR_CELESTE_SUAVE : (alterna ? COLOR_FILA_ALT : Color.WHITE);
        Font fuenteConcepto = destacar ? F_TOTAL : F_VALOR;
        Font fuenteMonto = destacar ? F_TOTAL : F_VALOR_BOLD;

        PdfPCell c1 = new PdfPCell(new Phrase(concepto, fuenteConcepto));
        c1.setBackgroundColor(fondo);
        c1.setBorderColor(COLOR_BORDE);
        c1.setPadding(7.5f);

        PdfPCell c2 = new PdfPCell(new Phrase(monto, fuenteMonto));
        c2.setBackgroundColor(fondo);
        c2.setBorderColor(COLOR_BORDE);
        c2.setPadding(7.5f);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);

        tabla.addCell(c1);
        tabla.addCell(c2);
    }

    private Image cargarLogoOpcional(String logoUrl) {
        if (vacio(logoUrl)) {
            return null;
        }
        try {
            URL url = URI.create(logoUrl.trim()).toURL();
            String protocolo = url.getProtocol();
            if (!"http".equalsIgnoreCase(protocolo) && !"https".equalsIgnoreCase(protocolo)) {
                return null;
            }
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setConnectTimeout(2000);
            con.setReadTimeout(2000);
            con.setInstanceFollowRedirects(true);
            if (con.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }
            try (InputStream in = con.getInputStream()) {
                byte[] bytes = in.readNBytes(2 * 1024 * 1024);
                return bytes.length > 0 ? Image.getInstance(bytes) : null;
            }
        } catch (Exception e) {
            LOGGER.log(System.Logger.Level.WARNING, "No se pudo cargar el logo de la empresa para la proforma; se omitirá.", e);
            return null;
        }
    }

    private static String formatearMonto(BigDecimal monto) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat("#,##0.00", sym);
        return df.format(monto != null ? monto : BigDecimal.ZERO);
    }

    private static String formatearEntero(int valor) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat("#,##0", sym);
        return df.format(valor);
    }

    private static String val(String s) {
        return vacio(s) ? "—" : s.trim();
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
