package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.modelo.TokenSesion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class TokenSesionDAO {

    private static final long TTL_CACHE_MS = 30_000L;
    private static final int MAX_ENTRADAS_SIN_PURGA = 500;
    private static final ConcurrentHashMap<String, EntradaCache> CACHE_ACTIVOS = new ConcurrentHashMap<>();

    private record EntradaCache(boolean activo, long expiraEnMs) {}
    
    public void registrar(TokenSesion t) {
        ejecutar("sp_tokensesion_registrar", sp -> {
            entrada(sp, 1, Integer.class, t.getPersona().getPersonaId());
            entrada(sp, 2, String.class, t.getJti());
            entrada(sp, 3, LocalDateTime.class, t.getFechaEmision());
            entrada(sp, 4, LocalDateTime.class, t.getFechaExpiracion());
            entrada(sp, 5, String.class, t.getIp());
            entrada(sp, 6, String.class, t.getAgenteUsuario());
        });
        if (t.getJti() != null) {
            CACHE_ACTIVOS.remove(t.getJti());
        }
    }

    public boolean estaActivo(String jti) {
        if (jti == null || jti.isBlank()) {
            return false;
        }
        long ahoraMs = System.currentTimeMillis();
        EntradaCache enCache = CACHE_ACTIVOS.get(jti);
        if (enCache != null && ahoraMs < enCache.expiraEnMs()) {
            return enCache.activo();
        }

        EntityManager em = JPAUtil.getEntityManager();
        boolean activo;
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_tokensesion_activo");
            sp.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            sp.setParameter(1, jti);
            Number resultado = (Number) sp.getSingleResult();
            activo = resultado != null && resultado.intValue() > 0;
        } finally {
            em.close();
        }

        if (CACHE_ACTIVOS.size() > MAX_ENTRADAS_SIN_PURGA) {
            CACHE_ACTIVOS.entrySet().removeIf(e -> ahoraMs >= e.getValue().expiraEnMs());
        }
        CACHE_ACTIVOS.put(jti, new EntradaCache(activo, ahoraMs + TTL_CACHE_MS));
        return activo;
    }

    public void revocar(String jti) {
        ejecutar("sp_tokensesion_revocar", sp -> entrada(sp, 1, String.class, jti));
        if (jti != null) {
            CACHE_ACTIVOS.remove(jti);
        }
    }

    public void revocarTodas(int idPersona) {
        ejecutar("sp_tokensesion_revocar_usuario", sp -> entrada(sp, 1, Integer.class, idPersona));
        CACHE_ACTIVOS.clear();
    }

    public void limpiarVencidos() {
        ejecutar("sp_tokensesion_limpiar", sp -> {});
        CACHE_ACTIVOS.clear();
    }

    private void ejecutar(String procedimiento, Consumer<StoredProcedureQuery> parametros) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            StoredProcedureQuery sp = em.createStoredProcedureQuery(procedimiento);
            parametros.accept(sp);
            sp.execute();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    private void entrada(StoredProcedureQuery sp, int posicion, Class<?> tipo, Object valor) {
        sp.registerStoredProcedureParameter(posicion, tipo, ParameterMode.IN);
        sp.setParameter(posicion, valor);
    }
}