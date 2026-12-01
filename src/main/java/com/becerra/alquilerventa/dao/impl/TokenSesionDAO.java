package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.modelo.TokenSesion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import java.time.LocalDateTime;
import java.util.function.Consumer;

public class TokenSesionDAO {
    
    public void registrar(TokenSesion t) {
        ejecutar("sp_tokensesion_registrar", sp -> {
            entrada(sp, 1, Integer.class, t.getPersona().getPersonaId());
            entrada(sp, 2, String.class, t.getJti());
            entrada(sp, 3, LocalDateTime.class, t.getFechaEmision());
            entrada(sp, 4, LocalDateTime.class, t.getFechaExpiracion());
            entrada(sp, 5, String.class, t.getIp());
            entrada(sp, 6, String.class, t.getAgenteUsuario());
        });
    }

    public boolean estaActivo(String jti) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_tokensesion_activo");
            sp.registerStoredProcedureParameter(1, String.class, ParameterMode.IN);
            sp.setParameter(1, jti);
            Number activo = (Number) sp.getSingleResult();
            return activo.intValue() > 0;
        } finally {
            em.close();
        }
    }

    public void revocar(String jti) {
        ejecutar("sp_tokensesion_revocar", sp -> entrada(sp, 1, String.class, jti));
    }

    public void revocarTodas(int idPersona) {
        ejecutar("sp_tokensesion_revocar_usuario", sp -> entrada(sp, 1, Integer.class, idPersona));
    }

    public void limpiarVencidos() {
        ejecutar("sp_tokensesion_limpiar", sp -> {});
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