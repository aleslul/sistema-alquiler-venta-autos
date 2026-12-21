package com.becerra.alquilerventa.util;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class NumeroALetrasTest {

    @Test
    public void debeConvertirMontosComunesCorrectamente() {
        assertEquals("SON: CERO CON 00/100 SOLES", NumeroALetras.convertirSoles(BigDecimal.ZERO));
        assertEquals("SON: UNO CON 50/100 SOLES", NumeroALetras.convertirSoles(new BigDecimal("1.50")));
        assertEquals("SON: CIEN CON 00/100 SOLES", NumeroALetras.convertirSoles(new BigDecimal("100.00")));
        assertEquals("SON: MIL CON 00/100 SOLES", NumeroALetras.convertirSoles(new BigDecimal("1000.00")));
        assertEquals("SON: CUARENTA Y CINCO MIL DOSCIENTOS CINCUENTA CON 00/100 SOLES",
                NumeroALetras.convertirSoles(new BigDecimal("45250.00")));
        assertEquals("SON: UN MILLÓN CON 99/100 SOLES",
                NumeroALetras.convertirSoles(new BigDecimal("1000000.99")));
    }

    @Test
    public void debeManejarNullSinFallar() {
        assertEquals("SON: CERO CON 00/100 SOLES", NumeroALetras.convertirSoles(null));
    }
}
