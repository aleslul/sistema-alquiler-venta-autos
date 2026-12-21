package com.becerra.alquilerventa.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class FlashUtil {

    public static final String MENSAJE = "mensaje";
    public static final String ERROR = "error";

    private FlashUtil() {}

    public static void guardarMensaje(HttpServletRequest req, String texto) {
        guardar(req, MENSAJE, texto);
    }

    public static void guardarError(HttpServletRequest req, String texto) {
        guardar(req, ERROR, texto);
    }

    public static void guardar(HttpServletRequest req, String tipo, String texto) {
        if (texto == null || texto.isBlank()) {
            return;
        }
        req.getSession(true).setAttribute(tipo, texto);
    }

    public static void mover(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        if (sesion == null) {
            return;
        }
        for (String tipo : new String[]{MENSAJE, ERROR}) {
            Object valor = sesion.getAttribute(tipo);
            if (valor != null) {
                req.setAttribute(tipo, valor);
                sesion.removeAttribute(tipo);
            }
        }
    }
}
