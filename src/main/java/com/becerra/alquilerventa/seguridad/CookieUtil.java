package com.becerra.alquilerventa.seguridad;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;

public final class CookieUtil {
    private static final String NOMBRE_COOKIE = "JWT_SESION";

    private CookieUtil() {}

    public static void guardar(HttpServletRequest req, HttpServletResponse res, String token, int duracionSegundos) {
        Cookie cookie = new Cookie(NOMBRE_COOKIE, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(JwtUtil.isCookieSegura()); 
        cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        cookie.setMaxAge(duracionSegundos);
        cookie.setAttribute("SameSite", "Lax");
        res.addCookie(cookie);
    }

    public static String leerToken(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        return Arrays.stream(req.getCookies())
                .filter(c -> NOMBRE_COOKIE.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    public static void eliminar(HttpServletRequest req, HttpServletResponse res) {
        Cookie cookie = new Cookie(NOMBRE_COOKIE, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(JwtUtil.isCookieSegura());
        cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        cookie.setMaxAge(0);
        cookie.setAttribute("SameSite", "Lax");
        res.addCookie(cookie);
    }
}