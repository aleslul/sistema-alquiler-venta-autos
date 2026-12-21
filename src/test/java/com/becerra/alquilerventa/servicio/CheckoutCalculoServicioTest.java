package com.becerra.alquilerventa.servicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class CheckoutCalculoServicioTest {

    @Test
    public void aplicaCincoPorCientoCuandoSuperaMinimo() {
        // 5% de 80,000 = 4,000 (>= 1,000)
        BigDecimal sep = CheckoutCalculoServicio.calcularCuotaSeparacionVenta(new BigDecimal("80000.00"));
        assertEquals(new BigDecimal("4000.00"), sep);
        assertEquals(new BigDecimal("76000.00"),
                CheckoutCalculoServicio.calcularSaldoVenta(new BigDecimal("80000.00"), sep));
    }

    @Test
    public void aplicaMinimoMilSolesCuandoCincoPorCientoEsMenor() {
        // 5% de 15,000 = 750 -> mínimo 1,000
        BigDecimal sep = CheckoutCalculoServicio.calcularCuotaSeparacionVenta(new BigDecimal("15000.00"));
        assertEquals(new BigDecimal("1000.00"), sep);
    }

    @Test
    public void mantieneSaldoPositivoSiPrecioEsMenorAlMinimo() {
        BigDecimal sep = CheckoutCalculoServicio.calcularCuotaSeparacionVenta(new BigDecimal("800.00"));
        assertEquals(new BigDecimal("400.00"), sep);
        assertTrue(CheckoutCalculoServicio.calcularSaldoVenta(new BigDecimal("800.00"), sep)
                .compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    public void calculaDiasAlquilerRedondeandoHaciaArriba() {
        LocalDateTime inicio = LocalDateTime.of(2026, 6, 1, 10, 0);
        assertEquals(1, CheckoutCalculoServicio.calcularDiasAlquiler(inicio, inicio.plusHours(5)));
        assertEquals(1, CheckoutCalculoServicio.calcularDiasAlquiler(inicio, inicio.plusHours(24)));
        assertEquals(2, CheckoutCalculoServicio.calcularDiasAlquiler(inicio, inicio.plusHours(25)));
    }
}
