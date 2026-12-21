package com.becerra.alquilerventa.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class UrlSeguraUtilTest {

    @Test
    public void aceptaRutasInternasValidas() {
        assertEquals("/mis-reservas", UrlSeguraUtil.sanitizarSiguiente("/mis-reservas"));
        assertEquals("/checkout/venta?vehiculo=abc123", UrlSeguraUtil.sanitizarSiguiente("/checkout/venta?vehiculo=abc123"));
        assertEquals("/catalogo/autos?modalidad=Alquiler", UrlSeguraUtil.sanitizarSiguiente("  /catalogo/autos?modalidad=Alquiler  "));
    }

    @Test
    public void rechazaOpenRedirectsYBucles() {
        assertNull(UrlSeguraUtil.sanitizarSiguiente(null));
        assertNull(UrlSeguraUtil.sanitizarSiguiente(""));
        assertNull(UrlSeguraUtil.sanitizarSiguiente("https://evil.com/phishing"));
        assertNull(UrlSeguraUtil.sanitizarSiguiente("http://localhost:8080/otro"));
        assertNull(UrlSeguraUtil.sanitizarSiguiente("//evil.com/phishing"));
        assertNull(UrlSeguraUtil.sanitizarSiguiente("/\\evil.com"));
        assertNull(UrlSeguraUtil.sanitizarSiguiente("/mis-reservas\r\nSet-Cookie: x=1"));
        assertNull(UrlSeguraUtil.sanitizarSiguiente("/login"));
        assertNull(UrlSeguraUtil.sanitizarSiguiente("/login?motivo=expirado"));
        assertNull(UrlSeguraUtil.sanitizarSiguiente("/logout"));
        assertNull(UrlSeguraUtil.sanitizarSiguiente("/registro"));
    }
}
