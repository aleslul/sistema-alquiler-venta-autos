package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.modelo.Marca;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MarcaDAOImpl implements MarcaDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<Marca> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Marca> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_marcas_completo");
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                Marca m = new Marca(entero(r[0]), str(r[1]), logico(r[2]));
                m.setTotalModelos(entero(r[3]));
                lista.add(m);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Marca> listarActivas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_marcas_activas", Marca.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Marca obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_obtener_marca", Marca.class);
            entrada(sp, 1, Integer.class, id);
            List<Marca> filas = sp.getResultList();
            return filas.isEmpty() ? null : filas.get(0);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existeNombre(String nombre, int idExcluir) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_marca_existe_nombre");
            entrada(sp, 1, String.class, nombre);
            entrada(sp, 2, Integer.class, idExcluir);
            sp.registerStoredProcedureParameter(3, Integer.class, ParameterMode.OUT);
            sp.execute();
            return entero(sp.getOutputParameterValue(3)) > 0;
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Marca m) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_marca");
            entrada(sp, 1, String.class, m.getNombre());
            sp.registerStoredProcedureParameter(2, Integer.class, ParameterMode.OUT);
            sp.execute();
            m.setMarcaId(entero(sp.getOutputParameterValue(2)));
        });
    }

    @Override
    public void actualizar(Marca m) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_actualizar_marca");
            entrada(sp, 1, Integer.class, m.getMarcaId());
            entrada(sp, 2, String.class, m.getNombre());
            sp.execute();
        });
    }

    @Override
    public void cambiarEstado(int id, boolean activo) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_cambiar_estado_marca");
            entrada(sp, 1, Integer.class, id);
            entrada(sp, 2, Boolean.class, activo);
            sp.execute();
        });
    }

    // ===== Métodos de apoyo =====

    private void entrada(StoredProcedureQuery sp, int posicion, Class<?> tipo, Object valor) {
        sp.registerStoredProcedureParameter(posicion, tipo, ParameterMode.IN);
        sp.setParameter(posicion, valor);
    }

    private void enTransaccion(Consumer<EntityManager> operacion) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            operacion.accept(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private String str(Object o) {
        return o == null ? null : o.toString();
    }

    private int entero(Object o) {
        return o == null ? 0 : ((Number) o).intValue();
    }

    private boolean logico(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof Number n) return n.intValue() != 0;
        return Boolean.parseBoolean(o.toString());
    }
}