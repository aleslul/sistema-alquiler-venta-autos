package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.CategoriaDAO;
import com.becerra.alquilerventa.modelo.Categoria;
import com.becerra.alquilerventa.modelo.EstadoCategoria;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CategoriaDAOImpl implements CategoriaDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<Categoria> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Categoria> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_categorias_completo");
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                Categoria c = new Categoria();
                c.setCategoriaId(entero(r[0]));
                c.setEstadoCategoriaId(entero(r[1]));
                c.setNombreEstado(str(r[2]));
                c.setNombre(str(r[3]));
                c.setTarifaDiariaBase(decimal(r[4]));
                c.setCapacidadMaletas(entero(r[5]));
                c.setTotalVehiculos(entero(r[6]));
                lista.add(c);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Categoria> listarActivas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_categorias_activas", Categoria.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Categoria obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_obtener_categoria");
            entrada(sp, 1, Integer.class, id);
            List<Object[]> filas = sp.getResultList();
            if (filas.isEmpty()) return null;

            Object[] r = filas.get(0);
            Categoria c = new Categoria();
            c.setCategoriaId(entero(r[0]));
            c.setEstadoCategoriaId(entero(r[1]));
            c.setNombreEstado(str(r[2]));
            c.setNombre(str(r[3]));
            c.setTarifaDiariaBase(decimal(r[4]));
            c.setCapacidadMaletas(entero(r[5]));
            return c;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existeNombre(String nombre, int idExcluir) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_categoria_existe_nombre");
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
    public void insertar(Categoria c) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_categoria");
            entrada(sp, 1, Integer.class, c.getEstadoCategoriaId());
            entrada(sp, 2, String.class, c.getNombre());
            entrada(sp, 3, BigDecimal.class, c.getTarifaDiariaBase());
            entrada(sp, 4, Integer.class, c.getCapacidadMaletas());
            sp.registerStoredProcedureParameter(5, Integer.class, ParameterMode.OUT);
            sp.execute();
            c.setCategoriaId(entero(sp.getOutputParameterValue(5)));
        });
    }

    @Override
    public void actualizar(Categoria c) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_actualizar_categoria");
            entrada(sp, 1, Integer.class, c.getCategoriaId());
            entrada(sp, 2, Integer.class, c.getEstadoCategoriaId());
            entrada(sp, 3, String.class, c.getNombre());
            entrada(sp, 4, BigDecimal.class, c.getTarifaDiariaBase());
            entrada(sp, 5, Integer.class, c.getCapacidadMaletas());
            sp.execute();
        });
    }

    @Override
    public void cambiarEstado(int id, int nuevoEstadoId) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_cambiar_estado_categoria");
            entrada(sp, 1, Integer.class, id);
            entrada(sp, 2, Integer.class, nuevoEstadoId);
            sp.execute();
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<EstadoCategoria> listarEstados() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_estados_categoria", EstadoCategoria.class)
                     .getResultList();
        } finally {
            em.close();
        }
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

    private BigDecimal decimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        if (o instanceof BigDecimal b) return b;
        return new BigDecimal(o.toString());
    }
}