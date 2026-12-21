package com.becerra.alquilerventa.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class IdCodecTest {

    @Test
    public void debeCifrarYDescifrarCorrectamente() {
        String token = IdCodec.encode(IdCodec.ENTIDAD_RESERVA_VENTA, 57);
        assertNotNull(token);
        assertFalse(token.contains("="));
        assertFalse(token.contains("+"));
        assertFalse(token.contains("/"));
        assertEquals(57, IdCodec.decode(IdCodec.ENTIDAD_RESERVA_VENTA, token));
    }

    @Test
    public void ivAleatorioProduceTokensDistintosParaMismoId() {
        String t1 = IdCodec.encode(IdCodec.ENTIDAD_PERSONA, 12);
        String t2 = IdCodec.encode(IdCodec.ENTIDAD_PERSONA, 12);
        assertNotEquals(t1, t2);
        assertEquals(12, IdCodec.decode(IdCodec.ENTIDAD_PERSONA, t1));
        assertEquals(12, IdCodec.decode(IdCodec.ENTIDAD_PERSONA, t2));
    }

    @Test(expected = IdInvalidoException.class)
    public void debeRechazarTokenDeOtraEntidadPorAAD() {
        String tokenReserva = IdCodec.encode(IdCodec.ENTIDAD_RESERVA_ALQUILER, 57);
        IdCodec.decode(IdCodec.ENTIDAD_PERSONA, tokenReserva);
    }

    @Test(expected = IdInvalidoException.class)
    public void debeRechazarTokenManipulado() {
        String token = IdCodec.encode(IdCodec.ENTIDAD_PERSONA, 99);
        int pos = token.length() / 2;
        char c = token.charAt(pos);
        char alterado = (c == 'A') ? 'B' : 'A';
        String manipulado = token.substring(0, pos) + alterado + token.substring(pos + 1);
        IdCodec.decode(IdCodec.ENTIDAD_PERSONA, manipulado);
    }

    @Test(expected = IdInvalidoException.class)
    public void debeRechazarBase64NoCanonico() {
        String token = IdCodec.encode(IdCodec.ENTIDAD_PERSONA, 99);
        char ultimo = token.charAt(token.length() - 1);
        char alterado = (ultimo == 'A') ? 'B' : 'A';
        String manipulado = token.substring(0, token.length() - 1) + alterado;
        IdCodec.decode(IdCodec.ENTIDAD_PERSONA, manipulado);
    }

    @Test(expected = IdInvalidoException.class)
    public void debeRechazarTokenNoValido() {
        IdCodec.decode(IdCodec.ENTIDAD_PERSONA, "57");
    }
}
