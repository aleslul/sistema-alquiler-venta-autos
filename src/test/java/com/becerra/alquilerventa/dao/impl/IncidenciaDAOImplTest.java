package com.becerra.alquilerventa.dao.impl;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class IncidenciaDAOImplTest {

    @Test
    public void extraerTokensBusquedaNormalizaEspaciosYLimitaACinco() {
        assertEquals(List.of(), IncidenciaDAOImpl.extraerTokensBusqueda(null));
        assertEquals(List.of(), IncidenciaDAOImpl.extraerTokensBusqueda("   "));
        assertEquals(List.of("Reserva", "#5"), IncidenciaDAOImpl.extraerTokensBusqueda("  Reserva   #5  "));
        assertEquals(
                List.of("uno", "dos", "tres", "cuatro", "cinco"),
                IncidenciaDAOImpl.extraerTokensBusqueda("uno dos tres cuatro cinco seis siete")
        );
    }

    @Test
    public void escaparLikeProtegeComodinesSqlServer() {
        assertEquals("", IncidenciaDAOImpl.escaparLike(null));
        assertEquals("100!% !_ ![a] !!b", IncidenciaDAOImpl.escaparLike("100% _ [a] !b"));
    }
}
