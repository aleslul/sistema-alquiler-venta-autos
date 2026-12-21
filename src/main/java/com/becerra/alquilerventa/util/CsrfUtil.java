package com.becerra.alquilerventa.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class CsrfUtil {

    public static final String ATRIBUTO_SESION = "CSRF_TOKEN";
    public static final String ATRIBUTO_REQUEST = "csrfToken";
    public static final String PARAMETRO = "csrfToken";
    public static final String HEADER = "X-CSRF-Token";

    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {}

    public static String obtenerOCrear(HttpServletRequest req) {
        HttpSession sesion = req.getSession(true);
        String token = (String) sesion.getAttribute(ATRIBUTO_SESION);
        if (token == null || token.isBlank()) {
            token = generarToken();
            sesion.setAttribute(ATRIBUTO_SESION, token);
        }
        req.setAttribute(ATRIBUTO_REQUEST, token);
        return token;
    }

    public static String rotar(HttpServletRequest req) {
        HttpSession sesion = req.getSession(true);
        String nuevo = generarToken();
        sesion.setAttribute(ATRIBUTO_SESION, nuevo);
        req.setAttribute(ATRIBUTO_REQUEST, nuevo);
        return nuevo;
    }

    public static boolean esValido(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        if (sesion == null) {
            return false;
        }
        String esperado = (String) sesion.getAttribute(ATRIBUTO_SESION);
        if (esperado == null || esperado.isBlank()) {
            return false;
        }
        String recibido = req.getParameter(PARAMETRO);
        if (recibido == null || recibido.isBlank()) {
            recibido = req.getHeader(HEADER);
        }
        if (recibido == null || recibido.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8),
                recibido.trim().getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String generarToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
