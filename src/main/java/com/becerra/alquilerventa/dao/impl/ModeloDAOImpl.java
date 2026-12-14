package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.ModeloDAO;
import com.becerra.alquilerventa.modelo.Modelo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ModeloDAOImpl implements ModeloDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<Modelo> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Modelo> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_modelos_completo");
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                Modelo m = new Modelo(entero(r[0]), entero(r[1]), str(r[3]), logico(r[4]));
                m.setNombreMarca(str(r[2]));
                m.setTotalVehiculos(entero(r[5]));
                lista.add(m);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Modelo> listarActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Modelo> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_modelos_activos");
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                Modelo m = new Modelo(entero(r[0]), entero(r[1]), str(r[3]), logico(r[4]));
                m.setNombreMarca(str(r[2]));
                lista.add(m);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Modelo> listarPorMarca(int marcaId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_modelos_por_marca", Modelo.class);
            entrada(sp, 1, Integer.class, marcaId);
            return sp.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Modelo obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_obtener_modelo");
            entrada(sp, 1, Integer.class, id);
            List<Object[]> filas = sp.getResultList();
            if (filas.isEmpty()) return null;

            Object[] r = filas.get(0);
            Modelo m = new Modelo(entero(r[0]), entero(r[1]), str(r[3]), logico(r[4]));
            m.setNombreMarca(str(r[2]));
            return m;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existeNombre(int marcaId, String nombre, int idExcluir) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_modelo_existe_nombre");
            entrada(sp, 1, Integer.class, marcaId);
            entrada(sp, 2, String.class, nombre);
            entrada(sp, 3, Integer.class, idExcluir);
            sp.registerStoredProcedureParameter(4, Integer.class, ParameterMode.OUT);
            sp.execute();
            return entero(sp.getOutputParameterValue(4)) > 0;
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Modelo m) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_modelo");
            entrada(sp, 1, Integer.class, m.getMarcaId());
            entrada(sp, 2, String.class, m.getNombre());
            sp.registerStoredProcedureParameter(3, Integer.class, ParameterMode.OUT);
            sp.execute();
            m.setModeloId(entero(sp.getOutputParameterValue(3)));
        });
    }

    @Override
    public void actualizar(Modelo m) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_actualizar_modelo");
            entrada(sp, 1, Integer.class, m.getModeloId());
            entrada(sp, 2, Integer.class, m.getMarcaId());
            entrada(sp, 3, String.class, m.getNombre());
            sp.execute();
        });
    }

    @Override
    public void cambiarEstado(int id, boolean activo) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_cambiar_estado_modelo");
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