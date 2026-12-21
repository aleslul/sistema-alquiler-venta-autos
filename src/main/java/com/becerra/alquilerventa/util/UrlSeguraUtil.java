package com.becerra.alquilerventa.util;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Valida rutas internas de retorno (?siguiente=...) para evitar ataques de Open Redirect
 * cuando un usuario inicia sesión o se registra desde un flujo del portal.
 */
public final class UrlSeguraUtil {

    private UrlSeguraUtil() {
    }

    /**
     * Devuelve la ruta si es estrictamente interna y segura (comienza con "/",
     * no con "//", sin esquemas externos ni caracteres de control ni bucles a login/logout/registro).
     * En caso contrario retorna null.
     */
    public static String sanitizarSiguiente(String siguiente) {
        if (siguiente == null) {
            return null;
        }
        String s = siguiente.trim();
        if (s.isEmpty() || s.length() > 500) {
            return null;
        }
        if (!s.startsWith("/") || s.startsWith("//") || s.startsWith("/\\")) {
            return null;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x20 || c == 0x7F || c == '\\') {
                return null;
            }
        }
        String soloRuta = s;
        int q = soloRuta.indexOf('?');
        if (q >= 0) {
            soloRuta = soloRuta.substring(0, q);
        }
        int hash = soloRuta.indexOf('#');
        if (hash >= 0) {
            soloRuta = soloRuta.substring(0, hash);
        }
        if (soloRuta.equals("/login") || soloRuta.equals("/logout") || soloRuta.equals("/registro")) {
            return null;
        }
        return s;
    }

    /**
     * Construye la ruta relativa (path + query) de la petición GET actual
     * para usarla como parámetro ?siguiente=..., devolviendo null para la raíz.
     */
    public static String extraerRutaRetorno(HttpServletRequest req, String rutaSinContexto) {
        if (req == null || rutaSinContexto == null || !"GET".equalsIgnoreCase(req.getMethod())) {
            return null;
        }
        if (rutaSinContexto.equals("/") || rutaSinContexto.equals("/index.jsp")) {
            return null;
        }
        String qs = req.getQueryString();
        String completa = (qs == null || qs.isBlank()) ? rutaSinContexto : rutaSinContexto + "?" + qs;
        return sanitizarSiguiente(completa);
    }

    public static String codificarParametro(String valor) {
        if (valor == null) {
            return "";
        }
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
