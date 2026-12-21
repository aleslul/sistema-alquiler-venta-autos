package com.becerra.alquilerventa.seguridad;

public final class Permisos {
    private Permisos() { }

    public static boolean permitido(String rol, String metodo, String ruta, String accion) {
        if (rol == null || ruta == null) {
            return false;
        }

        String rutaNorm = normalizarRuta(ruta);
        String metodoNorm = metodo == null ? "GET" : metodo.trim().toUpperCase();

        if (rol.equalsIgnoreCase("Administrador")) {
            // APIs de búsqueda: solo GET para trabajadores autorizados
            if (rutaNorm.equals("/api") || rutaNorm.startsWith("/api/")) {
                return "GET".equals(metodoNorm);
            }

            return true;
        }

        if (rol.equalsIgnoreCase("Operador_Alquiler") || rol.equalsIgnoreCase("Asesor_Ventas")) {
            return permitidoTrabajador(metodoNorm, rutaNorm, accion);
        }

        // Rutas API: nunca permitidas para Cliente ni roles no autorizados
        if (rutaNorm.equals("/api") || rutaNorm.startsWith("/api/")) {
            return false;
        }

        // Cliente (Natural o Jurídico): inicio, catálogo público, autoservicio de reservas y su historial
        return rutaNorm.equals("/") || rutaNorm.equals("/index.jsp")
                || rutaNorm.equals("/catalogo") || rutaNorm.startsWith("/catalogo/")
                || rutaNorm.equals("/checkout/venta") || rutaNorm.startsWith("/checkout/venta/")
                || rutaNorm.equals("/checkout/alquiler") || rutaNorm.startsWith("/checkout/alquiler/")
                || rutaNorm.equals("/mi-reserva") || rutaNorm.startsWith("/mi-reserva/")
                || (("GET".equals(metodoNorm))
                    && (rutaNorm.equals("/mis-reservas") || rutaNorm.startsWith("/mis-reservas/")));
    }

    private static boolean permitidoTrabajador(String metodo, String ruta, String accion) {
        if (ruta.equals("/TestJPA.jsp")) {
            return false;
        }

        // Personas: estrictamente solo lectura en GET /personas (sin /nuevo, /{token}/editar ni POST)
        if (ruta.equals("/personas") || ruta.startsWith("/personas/")) {
            return "GET".equals(metodo)
                    && ruta.equals("/personas")
                    && (accion == null || accion.equals("listar"));
        }

        // Sucursales: mantener compatibilidad con la regla actual del compañero
        if (ruta.equals("/sucursales") || ruta.startsWith("/sucursales/")) {
            return "GET".equals(metodo)
                    && ruta.equals("/sucursales")
                    && (accion == null || accion.equals("listar"));
        }

        // APIs de búsqueda: solo GET para trabajadores autorizados
        if (ruta.equals("/api") || ruta.startsWith("/api/")) {
            return "GET".equals(metodo);
        }

        return true;
    }

    private static String normalizarRuta(String ruta) {
        String r = ruta.trim();
        if (r.isEmpty()) {
            return "/";
        }
        if (r.length() > 1 && r.endsWith("/")) {
            return r.substring(0, r.length() - 1);
        }
        return r;
    }
}
