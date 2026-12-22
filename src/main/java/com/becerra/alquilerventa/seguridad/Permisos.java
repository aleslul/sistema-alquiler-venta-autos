package com.becerra.alquilerventa.seguridad;

import com.becerra.alquilerventa.modelo.PermisoAcceso;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Motor de autorización RBAC + excepciones dinámicas por rol o cuenta específica
 * (permanentes o temporales con expiración automática).
 */
public final class Permisos {

    public record ModuloInfo(String codigo, String etiqueta, String rutaBase, String politicaPorDefecto) {}

    public static final String MOD_EMPRESAS          = "EMPRESAS";
    public static final String MOD_REPORTES          = "REPORTES";
    public static final String MOD_ACCESORIOS        = "ACCESORIOS";
    public static final String MOD_SEGUROS           = "SEGUROS";
    public static final String MOD_CATEGORIAS        = "CATEGORIAS";
    public static final String MOD_MARCAS            = "MARCAS";
    public static final String MOD_MODELOS           = "MODELOS";
    public static final String MOD_SUCURSALES        = "SUCURSALES";
    public static final String MOD_PERSONAS          = "PERSONAS";
    public static final String MOD_VEHICULOS         = "VEHICULOS";
    public static final String MOD_MOVIMIENTOS_FLOTA = "MOVIMIENTOS_FLOTA";
    public static final String MOD_INSPECCIONES      = "INSPECCIONES";
    public static final String MOD_INCIDENCIAS       = "INCIDENCIAS";
    public static final String MOD_RESERVAS_ALQUILER = "RESERVAS_ALQUILER";
    public static final String MOD_RESERVAS_VENTA    = "RESERVAS_VENTA";
    public static final String MOD_TRANSACCIONES     = "TRANSACCIONES";

    private static final Set<String> MODULOS_SOLO_ADMIN_DEFECTO = Set.of(
            MOD_EMPRESAS,
            MOD_REPORTES,
            MOD_ACCESORIOS,
            MOD_SEGUROS,
            MOD_CATEGORIAS,
            MOD_MARCAS,
            MOD_MODELOS
    );

    private static final Set<String> MODULOS_SOLO_LECTURA_TRABAJADOR_DEFECTO = Set.of(
            MOD_PERSONAS,
            MOD_SUCURSALES
    );

    private static final Map<String, ModuloInfo> CATALOGO_MODULOS = new LinkedHashMap<>();

    static {
        registrarModulo(MOD_EMPRESAS,          "Empresas y Directorio",    "/empresas",          "Solo Administrador");
        registrarModulo(MOD_REPORTES,          "Reportes Gerenciales",     "/reportes",          "Solo Administrador");
        registrarModulo(MOD_ACCESORIOS,        "Accesorios y Stock",       "/accesorios",        "Solo Administrador");
        registrarModulo(MOD_SEGUROS,           "Planes de Seguro",         "/seguros",           "Solo Administrador");
        registrarModulo(MOD_CATEGORIAS,        "Categorías (Catálogo)",    "/categorias",        "Solo Administrador");
        registrarModulo(MOD_MARCAS,            "Marcas (Catálogo)",        "/marcas",            "Solo Administrador");
        registrarModulo(MOD_MODELOS,           "Modelos (Catálogo)",       "/modelos",           "Solo Administrador");
        registrarModulo(MOD_SUCURSALES,        "Sucursales",               "/sucursales",        "Solo lectura (trabajadores)");
        registrarModulo(MOD_PERSONAS,          "Personas y Usuarios",      "/personas",          "Solo lectura (trabajadores)");
        registrarModulo(MOD_VEHICULOS,         "Flota de Vehículos",       "/vehiculos",         "Acceso completo (trabajadores)");
        registrarModulo(MOD_MOVIMIENTOS_FLOTA, "Movimientos de Flota",     "/movimientos-flota", "Acceso completo (trabajadores)");
        registrarModulo(MOD_INSPECCIONES,      "Inspecciones",             "/inspecciones",      "Acceso completo (trabajadores)");
        registrarModulo(MOD_INCIDENCIAS,       "Incidencias y Penalidades","/incidencias",       "Acceso completo (trabajadores)");
        registrarModulo(MOD_RESERVAS_ALQUILER, "Reservas de Alquiler",     "/reservas-alquiler", "Acceso completo (trabajadores)");
        registrarModulo(MOD_RESERVAS_VENTA,    "Reservas de Venta",        "/reservas-venta",    "Acceso completo (trabajadores)");
        registrarModulo(MOD_TRANSACCIONES,     "Caja y Transacciones",     "/transacciones",     "Acceso completo (trabajadores)");
    }

    private static void registrarModulo(String codigo, String etiqueta, String rutaBase, String defecto) {
        CATALOGO_MODULOS.put(codigo, new ModuloInfo(codigo, etiqueta, rutaBase, defecto));
    }

    private Permisos() {}

    public static List<ModuloInfo> listarModulosDelegables() {
        return List.copyOf(CATALOGO_MODULOS.values());
    }

    public static boolean esModuloDelegableValido(String modulo) {
        return modulo != null && CATALOGO_MODULOS.containsKey(modulo.trim().toUpperCase());
    }

    public static String etiquetaModulo(String modulo) {
        if (modulo == null) return "";
        ModuloInfo info = CATALOGO_MODULOS.get(modulo.trim().toUpperCase());
        return info != null ? info.etiqueta() : modulo;
    }

    /**
     * Evaluación por defecto (sin overrides dinámicos de BD).
     */
    public static boolean permitido(String rol, String metodo, String ruta, String accion) {
        return permitido(null, rol, metodo, ruta, accion, List.of(), LocalDateTime.now());
    }

    /**
     * Evaluación completa con precedencia:
     * 1) Administrador: acceso total (excepto /api/* que es solo GET).
     * 2) Cliente: solo portal cliente y catálogo público.
     * 3) /permisos: exclusivo de Administrador (nunca delegable).
     * 4) Para trabajadores:
     *    a) Override vigente por cuenta específica (USUARIO)
     *    b) Override vigente por rol (ROL)
     *    c) Política por defecto (empresas, reportes, accesorios, seguros y catálogos maestros = solo admin;
     *       personas y sucursales = solo lectura; resto operativo = permitido).
     */
    public static boolean permitido(Integer personaId, String rol, String metodo, String ruta, String accion,
                                    List<PermisoAcceso> reglasDinamicas, LocalDateTime ahora) {
        if (rol == null || ruta == null) {
            return false;
        }

        String rutaNorm = normalizarRuta(ruta);
        String metodoNorm = metodo == null ? "GET" : metodo.trim().toUpperCase();
        LocalDateTime refAhora = ahora != null ? ahora : LocalDateTime.now();

        if (rol.equalsIgnoreCase("Administrador")) {
            if (esRutaApi(rutaNorm)) {
                return "GET".equals(metodoNorm);
            }
            return true;
        }

        // Gestión de permisos: estrictamente exclusiva de Administrador
        if (coincidePrefijo(rutaNorm, "/permisos")) {
            return false;
        }

        if (esRolTrabajador(rol)) {
            if (esRutaApi(rutaNorm)) {
                return "GET".equals(metodoNorm);
            }

            String modulo = resolverModulo(rutaNorm);
            if (modulo != null && reglasDinamicas != null && !reglasDinamicas.isEmpty()) {
                // 1. Mayor prioridad: regla vigente específica para esta cuenta (USUARIO)
                PermisoAcceso reglaUsuario = buscarReglaUsuario(reglasDinamicas, personaId, modulo, refAhora);
                if (reglaUsuario != null) {
                    return aplicarNivelAcceso(reglaUsuario.getNivelAcceso(), metodoNorm, rutaNorm, accion);
                }

                // 2. Segunda prioridad: regla vigente para el rol (ROL)
                PermisoAcceso reglaRol = buscarReglaRol(reglasDinamicas, rol, modulo, refAhora);
                if (reglaRol != null) {
                    return aplicarNivelAcceso(reglaRol.getNivelAcceso(), metodoNorm, rutaNorm, accion);
                }
            }

            return permitidoTrabajadorPorDefecto(metodoNorm, rutaNorm, accion, modulo);
        }

        // Rutas API: nunca permitidas para Cliente ni roles no autorizados
        if (esRutaApi(rutaNorm)) {
            return false;
        }

        // Cliente (Natural o Jurídico): inicio, catálogo público, autoservicio de reservas, perfil y su historial
        return rutaNorm.equals("/") || rutaNorm.equals("/index.jsp")
                || coincidePrefijo(rutaNorm, "/catalogo")
                || coincidePrefijo(rutaNorm, "/checkout/venta")
                || coincidePrefijo(rutaNorm, "/checkout/alquiler")
                || coincidePrefijo(rutaNorm, "/mi-reserva")
                || coincidePrefijo(rutaNorm, "/mi-perfil")
                || ("GET".equals(metodoNorm) && coincidePrefijo(rutaNorm, "/mis-reservas"));
    }

    public static String resolverModulo(String ruta) {
        if (ruta == null) return null;
        String r = normalizarRuta(ruta);
        if (coincidePrefijo(r, "/empresas"))          return MOD_EMPRESAS;
        if (coincidePrefijo(r, "/reportes"))          return MOD_REPORTES;
        if (coincidePrefijo(r, "/accesorios"))        return MOD_ACCESORIOS;
        if (coincidePrefijo(r, "/seguros"))           return MOD_SEGUROS;
        if (coincidePrefijo(r, "/categorias"))        return MOD_CATEGORIAS;
        if (coincidePrefijo(r, "/marcas"))            return MOD_MARCAS;
        if (coincidePrefijo(r, "/modelos"))           return MOD_MODELOS;
        if (coincidePrefijo(r, "/sucursales"))        return MOD_SUCURSALES;
        if (coincidePrefijo(r, "/personas"))          return MOD_PERSONAS;
        if (coincidePrefijo(r, "/vehiculos"))         return MOD_VEHICULOS;
        if (coincidePrefijo(r, "/movimientos-flota")) return MOD_MOVIMIENTOS_FLOTA;
        if (coincidePrefijo(r, "/inspecciones"))      return MOD_INSPECCIONES;
        if (coincidePrefijo(r, "/incidencias"))       return MOD_INCIDENCIAS;
        if (coincidePrefijo(r, "/reservas-alquiler")) return MOD_RESERVAS_ALQUILER;
        if (coincidePrefijo(r, "/reservas-venta"))    return MOD_RESERVAS_VENTA;
        if (coincidePrefijo(r, "/transacciones"))     return MOD_TRANSACCIONES;
        return null;
    }

    private static boolean permitidoTrabajadorPorDefecto(String metodo, String ruta, String accion, String modulo) {
        if (modulo != null && MODULOS_SOLO_ADMIN_DEFECTO.contains(modulo)) {
            return false;
        }
        if (modulo != null && MODULOS_SOLO_LECTURA_TRABAJADOR_DEFECTO.contains(modulo)) {
            return esSolicitudSoloLectura(metodo, ruta, accion);
        }
        return true;
    }

    private static boolean aplicarNivelAcceso(String nivel, String metodo, String ruta, String accion) {
        if (nivel == null) return false;
        return switch (nivel.trim().toUpperCase()) {
            case PermisoAcceso.NIVEL_COMPLETO -> true;
            case PermisoAcceso.NIVEL_LECTURA  -> esSolicitudSoloLectura(metodo, ruta, accion);
            case PermisoAcceso.NIVEL_DENEGADO -> false;
            default -> false;
        };
    }

    private static boolean esSolicitudSoloLectura(String metodo, String ruta, String accion) {
        if (!"GET".equals(metodo)) {
            return false;
        }
        if (ruta.endsWith("/nuevo") || ruta.endsWith("/editar") || ruta.endsWith("/liquidar")) {
            return false;
        }
        if (accion == null || accion.isBlank()) {
            return true;
        }
        String a = accion.trim().toLowerCase();
        return "listar".equals(a) || "evidencias".equals(a) || "imagenes".equals(a) || "ver".equals(a);
    }

    private static PermisoAcceso buscarReglaUsuario(List<PermisoAcceso> reglas, Integer personaId,
                                                    String modulo, LocalDateTime ahora) {
        if (personaId == null || personaId <= 0) return null;
        for (PermisoAcceso r : reglas) {
            if (PermisoAcceso.TIPO_USUARIO.equalsIgnoreCase(r.getTipoObjetivo())
                    && personaId.equals(r.getPersonaId())
                    && modulo.equalsIgnoreCase(r.getModulo())
                    && r.isVigenteEn(ahora)) {
                return r;
            }
        }
        return null;
    }

    private static PermisoAcceso buscarReglaRol(List<PermisoAcceso> reglas, String rol,
                                                String modulo, LocalDateTime ahora) {
        for (PermisoAcceso r : reglas) {
            if (PermisoAcceso.TIPO_ROL.equalsIgnoreCase(r.getTipoObjetivo())
                    && rol.equalsIgnoreCase(r.getRolObjetivo())
                    && modulo.equalsIgnoreCase(r.getModulo())
                    && r.isVigenteEn(ahora)) {
                return r;
            }
        }
        return null;
    }

    private static boolean esRolTrabajador(String rol) {
        return !rol.equalsIgnoreCase("CLIENTE") && !rol.equalsIgnoreCase("Administrador");
    }

    private static boolean esRutaApi(String rutaNorm) {
        return coincidePrefijo(rutaNorm, "/api");
    }

    private static boolean coincidePrefijo(String rutaNorm, String prefijo) {
        return rutaNorm.equals(prefijo) || rutaNorm.startsWith(prefijo + "/");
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
