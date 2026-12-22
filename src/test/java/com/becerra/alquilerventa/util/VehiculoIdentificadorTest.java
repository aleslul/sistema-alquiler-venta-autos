package com.becerra.alquilerventa.util;

import org.junit.Test;

import static org.junit.Assert.*;

public class VehiculoIdentificadorTest {

    @Test
    public void sqlInternaUsaFallbackAIdentificadorYPublicaNoExponeVin() {
        assertTrue(VehiculoIdentificador.SQL_COLUMNA_INTERNA.contains("v.Placa"));
        assertTrue(VehiculoIdentificador.SQL_COLUMNA_INTERNA.contains("v.Identificador"));
        assertTrue(VehiculoIdentificador.sqlInterna("veh").contains("veh.Identificador"));

        assertEquals("v.Placa", VehiculoIdentificador.SQL_COLUMNA_PUBLICA);
        assertFalse("Expresión pública nunca debe mencionar Identificador",
                VehiculoIdentificador.SQL_COLUMNA_PUBLICA.contains("Identificador"));
        assertEquals("veh.Placa", VehiculoIdentificador.sqlPublica("veh"));
    }

    @Test
    public void mostrarInternoHaceFallbackYPublicoNuncaExponeVin() {
        assertEquals("ABC-123", VehiculoIdentificador.mostrar("ABC-123", "1HGCM82633A004352"));
        assertEquals("1HGCM82633A004352", VehiculoIdentificador.mostrar(null, "1HGCM82633A004352"));
        assertEquals("1HGCM82633A004352", VehiculoIdentificador.mostrar("   ", "1HGCM82633A004352"));
        assertEquals("—", VehiculoIdentificador.mostrar(null, null));

        assertEquals("ABC-123", VehiculoIdentificador.mostrarPublico("ABC-123"));
        assertEquals("Sin placa (Unidad nueva)", VehiculoIdentificador.mostrarPublico(null));
        assertEquals("Sin placa (Unidad nueva)", VehiculoIdentificador.mostrarPublico("   "));
    }
}
