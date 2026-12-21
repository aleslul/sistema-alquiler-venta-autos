package com.becerra.alquilerventa.servicio;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class LiquidacionAlquilerCalculoTest {

    @Test
    public void alquilerNormalSinDaniosDevuelveDepositoCompleto() {
        LiquidacionAlquilerCalculo c = LiquidacionAlquilerCalculo.calcular(
                new BigDecimal("150.00"), BigDecimal.ZERO, BigDecimal.ZERO);

        assertEquals(new BigDecimal("0.00"), c.totalCargos());
        assertEquals(new BigDecimal("0.00"), c.depositoAplicado());
        assertEquals(new BigDecimal("150.00"), c.devolucionCliente());
        assertEquals(new BigDecimal("0.00"), c.saldoPendiente());
    }

    @Test
    public void ejemploDocumentoCargosMenoresQueDeposito() {
        // Documento pág. 6: Depósito 150, retraso 10, daño 100 -> aplicado 110, devolver 40, pendiente 0
        LiquidacionAlquilerCalculo c = LiquidacionAlquilerCalculo.calcular(
                new BigDecimal("150.00"), new BigDecimal("100.00"), new BigDecimal("10.00"));

        assertEquals(new BigDecimal("110.00"), c.totalCargos());
        assertEquals(new BigDecimal("110.00"), c.depositoAplicado());
        assertEquals(new BigDecimal("40.00"), c.devolucionCliente());
        assertEquals(new BigDecimal("0.00"), c.saldoPendiente());
    }

    @Test
    public void ejemploDocumentoDanioSuperiorAlDepositoGeneraSaldoPendiente() {
        // Documento pág. 7: Depósito 500, daños 900 -> aplicado 500, devolver 0, pendiente 400
        LiquidacionAlquilerCalculo c = LiquidacionAlquilerCalculo.calcular(
                new BigDecimal("500.00"), new BigDecimal("900.00"), BigDecimal.ZERO);

        assertEquals(new BigDecimal("900.00"), c.totalCargos());
        assertEquals(new BigDecimal("500.00"), c.depositoAplicado());
        assertEquals(new BigDecimal("0.00"), c.devolucionCliente());
        assertEquals(new BigDecimal("400.00"), c.saldoPendiente());
    }
}
