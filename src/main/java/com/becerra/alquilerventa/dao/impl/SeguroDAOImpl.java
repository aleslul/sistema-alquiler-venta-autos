package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.SeguroDAO;
import com.becerra.alquilerventa.modelo.ReservaSeguro;
import com.becerra.alquilerventa.modelo.Seguro;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.function.Consumer;

public class SeguroDAOImpl implements SeguroDAO {

    @Override
    public List<Seguro> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT s FROM Seguro s ORDER BY s.seguroId DESC", Seguro.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Seguro obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Seguro.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Seguro s) {
        enTransaccion(em -> em.persist(s));
    }

    @Override
    public void actualizar(Seguro s) {
        enTransaccion(em -> em.merge(s));
    }

    @Override
    public void eliminar(int id) {
        enTransaccion(em -> {
            Seguro s = em.find(Seguro.class, id);
            if (s != null) {
                em.remove(s);
            }
        });
    }

    @Override
    public List<ReservaSeguro> listarAsignacionesPorReserva(int reservaId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<ReservaSeguro> lista = em.createQuery(
                    "SELECT rs FROM ReservaSeguro rs WHERE rs.reservaId = :reservaId",
                    ReservaSeguro.class)
                    .setParameter("reservaId", reservaId)
                    .getResultList();
            for (ReservaSeguro rs : lista) {
                Seguro s = em.find(Seguro.class, rs.getSeguroId());
                if (s != null) {
                    rs.setNombreSeguro(s.getNombre());
                }
            }
            return lista;
        } finally {
            em.close();
        }
    }

    private void enTransaccion(Consumer<EntityManager> operacion) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            operacion.accept(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
