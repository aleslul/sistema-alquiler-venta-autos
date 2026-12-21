package com.becerra.alquilerventa.servicio;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Properties;

/**
 * Envío de correos de confirmación en modo "best-effort" vía Jakarta Mail (SMTP configurable
 * en mail.properties). Nunca lanza excepciones que bloqueen o reviertan una reserva confirmada:
 * si SMTP no está configurado o el correo destino falla/no existe, devuelve enviado=false con un
 * aviso amigable para mostrar junto al botón de descarga de comprobante PDF.
 */
public class CorreoServicio {

    private static final System.Logger LOGGER = System.getLogger(CorreoServicio.class.getName());

    public record ResultadoCorreo(boolean enviado, String mensaje) {}

    public ResultadoCorreo enviarConfirmacionAlquiler(String correoDestino, String nombreCliente,
                                                      String codigoReserva, String vehiculoResumen,
                                                      String fechasResumen, String sucursalRecogida,
                                                      BigDecimal totalAlquiler, BigDecimal deposito) {
        String asunto = "Confirmación de reserva de alquiler " + codigoReserva + " · Becerra Autos";
        String html = """
                <div style="font-family: Arial, sans-serif; color: #1f2a52; max-width: 600px; margin: 0 auto; border: 1px solid #d6e6f3; border-radius: 12px; overflow: hidden;">
                  <div style="background: #2d3e7a; color: #ffffff; padding: 20px 24px;">
                    <h2 style="margin: 0; font-size: 20px;">Becerra Autos · Reserva Confirmada</h2>
                    <p style="margin: 6px 0 0; opacity: 0.9;">Código de reserva: <strong>%s</strong></p>
                  </div>
                  <div style="padding: 22px 24px;">
                    <p>Hola <strong>%s</strong>,</p>
                    <p>Tu reserva de alquiler ha sido registrada exitosamente. Aquí tienes el resumen:</p>
                    <table style="width: 100%%; border-collapse: collapse; margin: 14px 0; font-size: 14px;">
                      <tr><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; color: #5f6c94;">Vehículo</td><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; font-weight: bold;">%s</td></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; color: #5f6c94;">Periodo</td><td style="padding: 8px; border-bottom: 1px solid #e6f2fb;">%s</td></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; color: #5f6c94;">Sucursal de recojo</td><td style="padding: 8px; border-bottom: 1px solid #e6f2fb;">%s</td></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; color: #5f6c94;">Total alquiler</td><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; font-weight: bold;">S/ %s</td></tr>
                      <tr><td style="padding: 8px; color: #5f6c94;">Depósito de garantía</td><td style="padding: 8px; font-weight: bold;">S/ %s</td></tr>
                    </table>
                    <p style="font-size: 13px; color: #5f6c94;">Puedes consultar tu reserva o descargar tu comprobante en PDF desde <strong>Consultar mi reserva</strong> ingresando tu código <strong>%s</strong> y tu número de documento.</p>
                  </div>
                </div>
                """.formatted(
                esc(codigoReserva), esc(nombreCliente), esc(vehiculoResumen),
                esc(fechasResumen), esc(sucursalRecogida),
                fmtMonto(totalAlquiler), fmtMonto(deposito), esc(codigoReserva));

        return enviarHtml(correoDestino, asunto, html);
    }

    public ResultadoCorreo enviarConfirmacionVenta(String correoDestino, String nombreCliente,
                                                   String codigoReserva, String vehiculoResumen,
                                                   String sucursalEntrega, BigDecimal precioAcordado,
                                                   BigDecimal separacion, BigDecimal saldoPendiente) {
        String asunto = "Separación de vehículo confirmada " + codigoReserva + " · Becerra Autos";
        String html = """
                <div style="font-family: Arial, sans-serif; color: #1f2a52; max-width: 600px; margin: 0 auto; border: 1px solid #d6e6f3; border-radius: 12px; overflow: hidden;">
                  <div style="background: #2d3e7a; color: #ffffff; padding: 20px 24px;">
                    <h2 style="margin: 0; font-size: 20px;">Becerra Autos · Vehículo Separado</h2>
                    <p style="margin: 6px 0 0; opacity: 0.9;">Código de operación: <strong>%s</strong></p>
                  </div>
                  <div style="padding: 22px 24px;">
                    <p>Hola <strong>%s</strong>,</p>
                    <p>Hemos bloqueado tu unidad en el inventario. Este es el resumen de tu separación comercial:</p>
                    <table style="width: 100%%; border-collapse: collapse; margin: 14px 0; font-size: 14px;">
                      <tr><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; color: #5f6c94;">Vehículo</td><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; font-weight: bold;">%s</td></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; color: #5f6c94;">Sucursal de entrega</td><td style="padding: 8px; border-bottom: 1px solid #e6f2fb;">%s</td></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; color: #5f6c94;">Precio oficial</td><td style="padding: 8px; border-bottom: 1px solid #e6f2fb;">S/ %s</td></tr>
                      <tr><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; color: #5f6c94;">Cuota de separación pagada</td><td style="padding: 8px; border-bottom: 1px solid #e6f2fb; font-weight: bold; color: #18794b;">S/ %s</td></tr>
                      <tr><td style="padding: 8px; color: #5f6c94;">Saldo a cancelar en concesionario</td><td style="padding: 8px; font-weight: bold;">S/ %s</td></tr>
                    </table>
                    <p style="font-size: 13px; color: #5f6c94;">Recuerda que la cuota de separación no es reembolsable (RN-19). Puedes descargar tu <strong>Proforma PDF</strong> en cualquier momento desde <strong>Mis Reservas</strong>.</p>
                  </div>
                </div>
                """.formatted(
                esc(codigoReserva), esc(nombreCliente), esc(vehiculoResumen),
                esc(sucursalEntrega), fmtMonto(precioAcordado),
                fmtMonto(separacion), fmtMonto(saldoPendiente));

        return enviarHtml(correoDestino, asunto, html);
    }

    private ResultadoCorreo enviarHtml(String destino, String asunto, String html) {
        if (destino == null || destino.isBlank() || !destino.contains("@")) {
            return new ResultadoCorreo(false, "No se pudo enviar el correo de confirmación porque la dirección no es válida, pero tu reserva quedó confirmada. Puedes descargar el comprobante en PDF.");
        }

        Properties cfg = cargarConfiguracion();
        boolean habilitado = Boolean.parseBoolean(cfg.getProperty("mail.habilitado", "false").trim());
        String host = cfg.getProperty("mail.smtp.host", "").trim();
        String usuario = cfg.getProperty("mail.usuario", "").trim();
        String clave = cfg.getProperty("mail.clave", "").trim();

        if (!habilitado || host.isEmpty() || usuario.isEmpty() || clave.isEmpty()) {
            LOGGER.log(System.Logger.Level.INFO,
                    "Correo no enviado a {0} (SMTP no configurado en mail.properties). La reserva continúa confirmada.", destino);
            return new ResultadoCorreo(false,
                    "El correo de confirmación a " + destino + " no fue enviado (servicio de correo no configurado en este servidor). Tu reserva está confirmada y puedes descargar tu comprobante en PDF.");
        }

        try {
            String puerto = cfg.getProperty("mail.smtp.port", "587").trim();
            String timeout = cfg.getProperty("mail.smtp.timeout.ms", "5000").trim();
            String remitente = cfg.getProperty("mail.remitente", usuario).trim();
            String nombreRemitente = cfg.getProperty("mail.remitente.nombre", "Becerra Autos").trim();

            Properties smtp = new Properties();
            smtp.put("mail.smtp.host", host);
            smtp.put("mail.smtp.port", puerto);
            smtp.put("mail.smtp.auth", cfg.getProperty("mail.smtp.auth", "true"));
            smtp.put("mail.smtp.starttls.enable", cfg.getProperty("mail.smtp.starttls", "true"));
            smtp.put("mail.smtp.connectiontimeout", timeout);
            smtp.put("mail.smtp.timeout", timeout);
            smtp.put("mail.smtp.writetimeout", timeout);

            Session sesion = Session.getInstance(smtp, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(usuario, clave);
                }
            });

            MimeMessage msg = new MimeMessage(sesion);
            msg.setFrom(new InternetAddress(remitente, nombreRemitente, StandardCharsets.UTF_8.name()));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destino.trim(), true));
            msg.setSubject(asunto, StandardCharsets.UTF_8.name());
            msg.setContent(html, "text/html; charset=UTF-8");

            Transport.send(msg);
            return new ResultadoCorreo(true, "Hemos enviado el resumen de tu reserva al correo " + destino.trim() + ".");
        } catch (MessagingException | UnsupportedEncodingException | RuntimeException e) {
            LOGGER.log(System.Logger.Level.WARNING, "No se pudo enviar correo de confirmación a " + destino, e);
            return new ResultadoCorreo(false,
                    "No se pudo enviar el correo de confirmación a " + destino.trim() + " (verifica que la dirección exista). Tu reserva quedó confirmada y puedes descargar el comprobante en PDF.");
        }
    }

    private Properties cargarConfiguracion() {
        Properties props = new Properties();
        try (InputStream in = CorreoServicio.class.getClassLoader().getResourceAsStream("mail.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            LOGGER.log(System.Logger.Level.WARNING, "No se pudo leer mail.properties", e);
        }
        return props;
    }

    private String fmtMonto(BigDecimal bd) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.US);
        return new DecimalFormat("#,##0.00", sym).format(bd == null ? BigDecimal.ZERO : bd);
    }

    private String esc(String s) {
        if (s == null) return "—";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
