package com.becerra.alquilerventa.seguridad;

import com.becerra.alquilerventa.dao.PermisoAccesoDAO;
import com.becerra.alquilerventa.dao.impl.PermisoAccesoDAOImpl;
import com.becerra.alquilerventa.modelo.PermisoAcceso;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Caché liviano de corta duración (15 s) para evaluar permisos dinámicos de BD
 * sin consultar en cada recurso HTTP, con invalidación inmediata cuando el
 * Administrador modifica o revoca un permiso.
 */
public final class PermisoAccesoServicio {

    private static final System.Logger LOGGER = System.getLogger(PermisoAccesoServicio.class.getName());
    private static final long TTL_MS = 15_000L;

    private static final PermisoAccesoDAO DAO = new PermisoAccesoDAOImpl();
    private static volatile List<PermisoAcceso> cacheVigentes = List.of();
    private static volatile long ultimaCargaMs = 0L;
    private static volatile boolean avisoErrorEmitido = false;

    private PermisoAccesoServicio() {}

    public static boolean permitido(UsuarioSesion usuario, String metodo, String ruta, String accion) {
        if (usuario == null) {
            return false;
        }
        if (usuario.isAdmin() || "CLIENTE".equalsIgnoreCase(usuario.getRol())) {
            return Permisos.permitido(usuario.getId(), usuario.getRol(), metodo, ruta, accion, List.of(), LocalDateTime.now());
        }
        List<PermisoAcceso> reglas = obtenerVigentesConCache();
        return Permisos.permitido(usuario.getId(), usuario.getRol(), metodo, ruta, accion, reglas, LocalDateTime.now());
    }

    public static void invalidarCache() {
        ultimaCargaMs = 0L;
    }

    private static List<PermisoAcceso> obtenerVigentesConCache() {
        long ahoraMs = System.currentTimeMillis();
        if (ahoraMs - ultimaCargaMs < TTL_MS) {
            return cacheVigentes;
        }
        synchronized (PermisoAccesoServicio.class) {
            ahoraMs = System.currentTimeMillis();
            if (ahoraMs - ultimaCargaMs < TTL_MS) {
                return cacheVigentes;
            }
            try {
                cacheVigentes = List.copyOf(DAO.listarVigentes());
                avisoErrorEmitido = false;
            } catch (RuntimeException e) {
                if (!avisoErrorEmitido) {
                    LOGGER.log(System.Logger.Level.WARNING,
                            "No se pudieron cargar permisos dinámicos desde BD (se usarán permisos por defecto): {0}",
                            e.getMessage());
                    avisoErrorEmitido = true;
                }
                cacheVigentes = List.of();
            }
            ultimaCargaMs = ahoraMs;
            return cacheVigentes;
        }
    }
}
