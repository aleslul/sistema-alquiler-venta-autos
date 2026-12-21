package com.becerra.alquilerventa.servicio;

import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteAccesorioItem;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteAlquilerDatos;
import com.becerra.alquilerventa.dao.AutoservicioDAO.ComprobanteVehiculoItem;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComprobanteAlquilerPdfServicioTest {

    @Test
    public void generaPdfComprobanteValidoSinLogo() {
        ComprobanteAlquilerDatos datos = new ComprobanteAlquilerDatos(
                42,
                "RA-2026-000042",
                LocalDateTime.of(2026, 6, 10, 9, 30),
                "Confirmada",
                "Becerra Autos S.A.C.",
                "20601234567",
                null,
                "Lucía Paredes Gómez",
                "DNI 74581234",
                "lucia@correo.com",
                null,
                "Sede Chiclayo Centro",
                "Av. Balta 123",
                "Sede Chiclayo Centro",
                LocalDateTime.of(2026, 6, 12, 10, 0),
                LocalDateTime.of(2026, 6, 15, 10, 0),
                new BigDecimal("690.00"),
                new BigDecimal("500.00"),
                "Seguro Todo Riesgo",
                new BigDecimal("90.00"),
                List.of(new ComprobanteVehiculoItem(
                        "ABC-123", "Toyota Corolla (2025)", "Lucía Paredes Gómez",
                        "Q74581234", "15/08/2029", new BigDecimal("200.00"), new BigDecimal("600.00")
                )),
                List.of(new ComprobanteAccesorioItem("GPS Navegador", 1, new BigDecimal("30.00"), new BigDecimal("30.00")))
        );

        byte[] pdf = new ComprobanteAlquilerPdfServicio().generar(datos);
        assertNotNull(pdf);
        assertTrue(pdf.length > 1000);
        assertEquals('%', (char) pdf[0]);
        assertEquals('P', (char) pdf[1]);
        assertEquals('D', (char) pdf[2]);
        assertEquals('F', (char) pdf[3]);
    }
}
