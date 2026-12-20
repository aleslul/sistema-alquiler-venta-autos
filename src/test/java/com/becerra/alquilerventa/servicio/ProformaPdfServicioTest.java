package com.becerra.alquilerventa.servicio;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProformaPdfServicioTest {

    @Test
    public void debeGenerarPdfValidoInclusoConDatosOpcionalesNulos() {
        ProformaDatos datos = new ProformaDatos(
                "PF-2026-000012",
                false,
                "Confirmada",
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 27),
                "Becerra Autos S.A.C.",
                "20123456789",
                null, // sin logo
                "Sucursal Central",
                "Av. Principal 123",
                "Natural",
                "Juan Pérez",
                null,
                "DNI",
                "12345678",
                null, // sin dirección
                null, // sin teléfono
                null, // sin correo
                "Toyota",
                "Corolla",
                2025,
                "Nuevo",
                0,
                "Gasolina",
                "Automática",
                5,
                4,
                36,
                "ABC-123",
                new BigDecimal("85000.00"),
                new BigDecimal("10000.00"),
                "Contado",
                "María López"
        );

        ProformaPdfServicio servicio = new ProformaPdfServicio();
        byte[] pdf = servicio.generar(datos);

        assertNotNull(pdf);
        assertTrue("El PDF debe tener contenido", pdf.length > 500);
        String cabecera = new String(pdf, 0, 5);
        assertEquals("%PDF-", cabecera);
    }

    @Test
    public void debeGenerarPdfBorradorParaClienteJuridico() {
        ProformaDatos datos = new ProformaDatos(
                "PF-BORRADOR",
                true,
                "Borrador",
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 29),
                "Becerra Autos S.A.C.",
                "20123456789",
                "http://url-invalida-inexistente.local/logo.png",
                "Sede Norte",
                null,
                "Juridico",
                "Transportes Norte S.A.",
                "Carlos Ramírez",
                "RUC",
                "20987654321",
                "Jr. Comercio 450",
                "987654321",
                "compras@norte.pe",
                "Hyundai",
                "Tucson",
                2024,
                "Seminuevo",
                12500,
                "Híbrido",
                "Automática",
                5,
                5,
                24,
                "XYZ-987",
                new BigDecimal("112500.50"),
                new BigDecimal("15000.00"),
                "Financiamiento",
                "Asesor Comercial"
        );

        byte[] pdf = new ProformaPdfServicio().generar(datos);
        assertNotNull(pdf);
        assertEquals("%PDF-", new String(pdf, 0, 5));
    }
}
