package com.becerra.alquilerventa.servicio;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class CheckoutValidacionServicioTest {

    @Test
    public void validarPagoSimuladoAceptaDatosValidosYRechazaInvalidos() {
        List<String> ok = new ArrayList<>();
        CheckoutValidacionServicio.validarPagoSimulado("Juan Pérez", "4111 1111 1111 1111", "12/29", "123", ok);
        assertTrue(ok.isEmpty());

        List<String> err = new ArrayList<>();
        CheckoutValidacionServicio.validarPagoSimulado("JP", "1234", "13/29", "12", err);
        assertEquals(4, err.size());
    }

    @Test
    public void validarInvitadoVerificaEdadMinimaYCorreoYConfirmacion() {
        List<String> errores = new ArrayList<>();
        LocalDateTime rec = LocalDateTime.of(2026, 12, 25, 10, 0);
        LocalDateTime dev = rec.plusDays(3);

        CheckoutValidacionServicio.validarYConstruirInvitado(
                1, "12345678", "Carlos", "Díaz",
                LocalDate.of(2008, 5, 10), // 18 años -> falla RN-21
                "carlos@correo.com", "otro@correo.com",
                "999888777", "Av. Principal 123",
                "Q12345678", LocalDate.of(2026, 12, 26), // vence antes de devolución
                rec, dev, errores
        );

        assertEquals(3, errores.size());
    }

    @Test
    public void construirVehiculosAlquilerJsonEscapaCaracteresEspecialesDeFormaSegura() throws Exception {
        String json = CheckoutValidacionServicio.construirVehiculosAlquilerJson(
                7, "Ana \"María\"", "O'Connor \\ Test", "q12345678", LocalDate.of(2028, 6, 30)
        );
        JsonNode root = new ObjectMapper().readTree(json);
        assertTrue(root.isArray());
        assertEquals(1, root.size());
        JsonNode item = root.get(0);
        assertEquals(7, item.get("vehiculoId").asInt());
        assertEquals("Ana \"María\"", item.get("nombres").asText());
        assertEquals("O'Connor \\ Test", item.get("apellidos").asText());
        assertEquals("Q12345678", item.get("licencia").asText());
        assertEquals("2028-06-30", item.get("vencimiento").asText());
    }

    @Test
    public void validarInvitadoVentaSoportaNaturalYJuridicoSinLicencia() {
        List<String> okNat = new ArrayList<>();
        var nat = CheckoutValidacionServicio.validarYConstruirInvitadoVenta(
                false, 1, "74581234", "Lucía", "Gómez", LocalDate.of(1998, 4, 15),
                null, null, null,
                "lucia@correo.com", "lucia@correo.com", "987654321", "Av. Grau 120",
                okNat
        );
        assertTrue(okNat.isEmpty());
        assertFalse(nat.esJuridico());
        assertEquals("Lucía Gómez", nat.nombreMostrar());

        List<String> okJur = new ArrayList<>();
        var jur = CheckoutValidacionServicio.validarYConstruirInvitadoVenta(
                true, null, "20601234567", null, null, null,
                "Andes Logística S.A.C.", "Carlos Pérez", "Transporte",
                "compras@andes.pe", "compras@andes.pe", "999111222", "Jr. Lima 450",
                okJur
        );
        assertTrue(okJur.isEmpty());
        assertTrue(jur.esJuridico());
        assertEquals("Andes Logística S.A.C.", jur.nombreMostrar());

        List<String> errJur = new ArrayList<>();
        CheckoutValidacionServicio.validarYConstruirInvitadoVenta(
                true, null, "12345", null, null, null,
                "", "123", null,
                "invalido", "otro@correo.com", "abc", null,
                errJur
        );
        assertTrue(errJur.size() >= 4);
    }
}
