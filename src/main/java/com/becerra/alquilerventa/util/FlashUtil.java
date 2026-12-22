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

    public static void guardarAtributo(HttpServletRequest req, String clave, Object valor) {
        if (clave == null || clave.isBlank() || valor == null) {
            return;
        }
        req.getSession(true).setAttribute(clave, valor);
    }

    public static void mover(HttpServletRequest req, String... clavesExtra) {
        HttpSession sesion = req.getSession(false);
        if (sesion == null) {
            return;
        }
        moverClave(req, sesion, MENSAJE);
        moverClave(req, sesion, ERROR);
        if (clavesExtra != null) {
            for (String clave : clavesExtra) {
                if (clave != null && !clave.isBlank()) {
                    moverClave(req, sesion, clave);
                }
            }
        }
    }

    private static void moverClave(HttpServletRequest req, HttpSession sesion, String clave) {
        Object valor = sesion.getAttribute(clave);
        if (valor != null) {
            req.setAttribute(clave, valor);
            sesion.removeAttribute(clave);
        }
    }
}
