package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.SeguroDAO;
import com.becerra.alquilerventa.modelo.ReservaSeguro;
import com.becerra.alquilerventa.modelo.Seguro;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.sql.SQLException;
import java.util.List;

public class SeguroDAOImpl implements SeguroDAO {

    @Override
    public List<Seguro> listar() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT s FROM Seguro s ORDER BY s.seguroId DESC", Seguro.class)
                     .getResultList();
        } catch (Exception e) {
            throw new SQLException("Error al listar planes de seguro: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Seguro obtenerPorId(int id) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Seguro.class, id);
        } catch (Exception e) {
            throw new SQLException("Error al obtener seguro: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Seguro s) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(s);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al registrar seguro (verifique que el nombre no esté duplicado): " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void actualizar(Seguro s) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(s);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al actualizar seguro: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Seguro s = em.find(Seguro.class, id);
            if (s != null) {
                em.remove(s);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("No se puede eliminar el seguro porque está asignado a reservas de alquiler.", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<ReservaSeguro> listarAsignacionesPorReserva(int reservaId) throws SQLException {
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
        } catch (Exception e) {
            throw new SQLException("Error al consultar seguros de la reserva: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}