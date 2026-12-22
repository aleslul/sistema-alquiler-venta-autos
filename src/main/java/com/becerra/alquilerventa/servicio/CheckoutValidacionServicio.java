package com.becerra.alquilerventa.servicio;

import com.becerra.alquilerventa.dao.AutoservicioDAO.DatosInvitado;
import com.becerra.alquilerventa.dao.AutoservicioDAO.DatosInvitadoVenta;
import com.becerra.alquilerventa.util.IdCodec;
import com.becerra.alquilerventa.util.IdInvalidoException;
import com.becerra.alquilerventa.util.IntegracionModulos;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Capa de servicio para validaciones de checkout (conductor, invitado, pago simulado),
 * resolución de tokens de vehículo y serialización segura de JSON de vehículos.
 */
public final class CheckoutValidacionServicio {

    private static final ObjectMapper JSON = new ObjectMapper();

    private CheckoutValidacionServicio() {}

    public static Integer resolverVehiculoId(String param) {
        if (param == null || param.isBlank()) {
            return null;
        }
        String limpio = param.trim();
        try {
            return IdCodec.decode(IdCodec.ENTIDAD_VEHICULO, limpio);
        } catch (IdInvalidoException e) {
            if (IntegracionModulos.ACEPTAR_ID_VEHICULO_NUMERICO_EN_CHECKOUT && limpio.matches("\\d+")) {
                try {
                    int id = Integer.parseInt(limpio);
                    return id > 0 ? id : null;
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
            return null;
        }
    }

    public static void validarPagoSimulado(String titular, String numero, String expiracion,
                                           String cvv, List<String> errores) {
        String tit = titular == null ? "" : titular.trim();
        String num = numero == null ? "" : numero.trim().replaceAll("[\\s-]", "");
        String exp = expiracion == null ? "" : expiracion.trim();
        String cod = cvv == null ? "" : cvv.trim();

        if (tit.length() < 3) {
            errores.add("Ingrese el nombre del titular de la tarjeta.");
        }
        if (!num.matches("\\d{13,19}")) {
            errores.add("Ingrese un número de tarjeta válido (13 a 19 dígitos, pasarela de prueba).");
        }
        if (!exp.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            errores.add("Ingrese el vencimiento de la tarjeta en formato MM/AA.");
        }
        if (!cod.matches("\\d{3,4}")) {
            errores.add("Ingrese un código CVV válido (3 o 4 dígitos).");
        }
    }

    public static DatosInvitado validarYConstruirInvitado(
            int tipoDocId,
            String numDoc,
            String nombres,
            String apellidos,
            LocalDate nacimiento,
            String correo,
            String confirmarCorreo,
            String telefono,
            String direccion,
            String licencia,
            LocalDate vencimientoLicencia,
            LocalDateTime recogida,
            LocalDateTime devolucion,
            List<String> errores) {

        String doc = safe(numDoc);
        String nom = safe(nombres);
        String ape = safe(apellidos);
        String mail = safe(correo);
        String mailConf = safe(confirmarCorreo);
        String tel = safe(telefono);
        String dir = safe(direccion);
        String lic = safe(licencia).toUpperCase();

        if (tipoDocId <= 0) {
            errores.add("Seleccione su tipo de documento.");
        }
        if (doc.length() < 8 || doc.length() > 15) {
            errores.add("El número de documento debe tener entre 8 y 15 caracteres.");
        }
        if (nom.isEmpty() || !ReglasNegocioServicio.PATRON_SOLO_LETRAS.matcher(nom).matches()) {
            errores.add("Ingrese sus nombres (solo letras).");
        }
        if (ape.isEmpty() || !ReglasNegocioServicio.PATRON_SOLO_LETRAS.matcher(ape).matches()) {
            errores.add("Ingrese sus apellidos (solo letras).");
        }
        if (nacimiento == null) {
            errores.add("Ingrese su fecha de nacimiento.");
        } else {
            LocalDate refEdad = recogida != null ? recogida.toLocalDate() : LocalDate.now();
            if (!ReglasNegocioServicio.cumpleEdadMinimaAlquiler(nacimiento, refEdad)) {
                errores.add("Debe tener al menos " + ReglasNegocioServicio.EDAD_MINIMA_ALQUILER
                        + " años a la fecha de recogida para alquilar un vehículo (RN-21).");
            }
        }
        if (mail.isEmpty() || !ReglasNegocioServicio.PATRON_CORREO.matcher(mail).matches()) {
            errores.add("Ingrese un correo electrónico válido.");
        } else if (!mail.equalsIgnoreCase(mailConf)) {
            errores.add("Los correos electrónicos ingresados no coinciden.");
        }
        if (!tel.isEmpty() && !ReglasNegocioServicio.PATRON_TELEFONO.matcher(tel).matches()) {
            errores.add("El teléfono debe tener entre 9 y 15 dígitos.");
        }
        if (!ReglasNegocioServicio.esLicenciaValida(lic)) {
            errores.add("La licencia de conducir debe tener 8 o 9 caracteres alfanuméricos.");
        }
        if (vencimientoLicencia == null) {
            errores.add("Ingrese la fecha de vencimiento de su licencia de conducir.");
        } else if (devolucion != null
                && !ReglasNegocioServicio.esLicenciaVigenteHasta(vencimientoLicencia, devolucion.toLocalDate())) {
            errores.add("La licencia de conducir debe estar vigente hasta la fecha de devolución.");
        }

        return new DatosInvitado(
                tipoDocId, doc, nom, ape, nacimiento, mail,
                tel.isEmpty() ? null : tel,
                dir.isEmpty() ? null : dir,
                lic, vencimientoLicencia
        );
    }

    public static DatosInvitadoVenta validarYConstruirInvitadoVenta(
            boolean esJuridico,
            Integer tipoDocId,
            String numDoc,
            String nombres,
            String apellidos,
            LocalDate nacimiento,
            String razonSocial,
            String representanteLegal,
            String giroNegocio,
            String correo,
            String confirmarCorreo,
            String telefono,
            String direccion,
            List<String> errores) {

        String doc = safe(numDoc);
        String mail = safe(correo);
        String mailConf = safe(confirmarCorreo);
        String tel = safe(telefono);
        String dir = safe(direccion);

        if (esJuridico) {
            String razon = safe(razonSocial);
            String rep = safe(representanteLegal);
            String giro = safe(giroNegocio);

            if (!doc.matches("\\d{11}")) {
                errores.add("El RUC debe tener exactamente 11 dígitos numéricos.");
            }
            if (razon.isEmpty()) {
                errores.add("La razón social es obligatoria.");
            }
            if (rep.isEmpty() || !ReglasNegocioServicio.PATRON_SOLO_LETRAS.matcher(rep).matches()) {
                errores.add("Ingrese el nombre del representante legal (solo letras).");
            }
            validarContactoVenta(mail, mailConf, tel, errores);

            return new DatosInvitadoVenta(
                    true, tipoDocId, doc,
                    null, null, null,
                    razon, rep, giro.isEmpty() ? null : giro,
                    mail, tel.isEmpty() ? null : tel, dir.isEmpty() ? null : dir
            );
        }

        String nom = safe(nombres);
        String ape = safe(apellidos);

        if (tipoDocId == null || tipoDocId <= 0) {
            errores.add("Seleccione su tipo de documento.");
        }
        if (doc.length() < 8 || doc.length() > 15) {
            errores.add("El número de documento debe tener entre 8 y 15 caracteres.");
        }
        if (nom.isEmpty() || !ReglasNegocioServicio.PATRON_SOLO_LETRAS.matcher(nom).matches()) {
            errores.add("Ingrese sus nombres (solo letras).");
        }
        if (ape.isEmpty() || !ReglasNegocioServicio.PATRON_SOLO_LETRAS.matcher(ape).matches()) {
            errores.add("Ingrese sus apellidos (solo letras).");
        }
        if (nacimiento == null) {
            errores.add("Ingrese su fecha de nacimiento.");
        } else if (nacimiento.isAfter(LocalDate.now().minusYears(18))) {
            errores.add("Debe ser mayor de 18 años para registrar una separación de compra.");
        }
        validarContactoVenta(mail, mailConf, tel, errores);

        return new DatosInvitadoVenta(
                false, tipoDocId, doc,
                nom, ape, nacimiento,
                null, null, null,
                mail, tel.isEmpty() ? null : tel, dir.isEmpty() ? null : dir
        );
    }

    private static void validarContactoVenta(String mail, String mailConf, String tel, List<String> errores) {
        if (mail.isEmpty() || !ReglasNegocioServicio.PATRON_CORREO.matcher(mail).matches()) {
            errores.add("Ingrese un correo electrónico válido.");
        } else if (!mail.equalsIgnoreCase(mailConf)) {
            errores.add("Los correos electrónicos ingresados no coinciden.");
        }
        if (!tel.isEmpty() && !ReglasNegocioServicio.PATRON_TELEFONO.matcher(tel).matches()) {
            errores.add("El teléfono debe tener entre 9 y 15 dígitos.");
        }
    }

    public static void validarConductor(String nombres, String apellidos, String licencia,
                                        LocalDate vencimiento, LocalDateTime devolucion,
                                        List<String> errores) {
        ReglasNegocioServicio.validarConductor(nombres, apellidos, licencia, vencimiento, devolucion, errores);
    }

    public static void validarPeriodoAlquiler(LocalDateTime recogida, LocalDateTime devolucion,
                                              List<String> errores) {
        ReglasNegocioServicio.validarPeriodoAlquiler(recogida, devolucion, LocalDateTime.now(), errores);
    }

    public static String construirVehiculosAlquilerJson(int vehiculoId, String nombres, String apellidos,
                                                        String licencia, LocalDate vencimiento) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("vehiculoId", vehiculoId);
        item.put("nombres", safe(nombres));
        item.put("apellidos", safe(apellidos));
        item.put("licencia", safe(licencia).toUpperCase());
        item.put("vencimiento", vencimiento != null ? vencimiento.toString() : "");
        try {
            return JSON.writeValueAsString(List.of(item));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo serializar el detalle del vehículo para la reserva.", e);
        }
    }

    public static String construirAccesoriosAlquilerJson(Map<Integer, Integer> cantidadesPorId) {
        if (cantidadesPorId == null || cantidadesPorId.isEmpty()) {
            return "[]";
        }
        List<Map<String, Object>> items = new java.util.ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : cantidadesPorId.entrySet()) {
            Integer id = entry.getKey();
            Integer cant = entry.getValue();
            if (id != null && id > 0 && cant != null && cant > 0) {
                Map<String, Object> obj = new LinkedHashMap<>();
                obj.put("accesorioId", id);
                obj.put("cantidad", Math.min(cant, 20));
                items.add(obj);
            }
        }
        if (items.isEmpty()) {
            return "[]";
        }
        try {
            return JSON.writeValueAsString(items);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo serializar la lista de accesorios.", e);
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
