package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.AccesorioDAO;
import com.becerra.alquilerventa.modelo.Accesorio;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.SucursalAccesorio;
import com.becerra.alquilerventa.modelo.SucursalAccesorio.SucursalAccesorioId;
import com.becerra.alquilerventa.modelo.TipoCobro;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.sql.SQLException;
import java.util.List;

public class AccesorioDAOImpl implements AccesorioDAO {

    @Override
    public List<Accesorio> listar() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Accesorio> lista = em.createQuery(
                    "SELECT a FROM Accesorio a ORDER BY a.accesorioId DESC", Accesorio.class)
                    .getResultList();
            for (Accesorio a : lista) {
                TipoCobro tc = em.find(TipoCobro.class, a.getTipoCobroId());
                if (tc != null) {
                    a.setNombreTipoCobro(tc.getNombre());
                }
            }
            return lista;
        } catch (Exception e) {
            throw new SQLException("Error al listar accesorios: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Accesorio obtenerPorId(int id) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Accesorio a = em.find(Accesorio.class, id);
            if (a != null) {
                TipoCobro tc = em.find(TipoCobro.class, a.getTipoCobroId());
                if (tc != null) {
                    a.setNombreTipoCobro(tc.getNombre());
                }
            }
            return a;
        } catch (Exception e) {
            throw new SQLException("Error al obtener accesorio: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Accesorio a) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(a);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al registrar accesorio: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void actualizar(Accesorio a) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(a);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al actualizar accesorio: " + e.getMessage(), e);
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
            Accesorio a = em.find(Accesorio.class, id);
            if (a != null) {
                em.remove(a);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("No se puede eliminar el accesorio porque tiene stock o reservas asociadas.", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<TipoCobro> listarTiposCobro() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT t FROM TipoCobro t ORDER BY t.nombre ASC", TipoCobro.class)
                     .getResultList();
        } catch (Exception e) {
            throw new SQLException("Error al listar tipos de cobro: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<SucursalAccesorio> listarStockPorSucursal(int sucursalId) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = sucursalId > 0
                    ? "SELECT sa FROM SucursalAccesorio sa WHERE sa.sucursalId = :sucursalId ORDER BY sa.accesorioId ASC"
                    : "SELECT sa FROM SucursalAccesorio sa ORDER BY sa.sucursalId ASC, sa.accesorioId ASC";

            var query = em.createQuery(jpql, SucursalAccesorio.class);
            if (sucursalId > 0) {
                query.setParameter("sucursalId", sucursalId);
            }
            List<SucursalAccesorio> lista = query.getResultList();

            for (SucursalAccesorio sa : lista) {
                Sucursal s = em.find(Sucursal.class, sa.getSucursalId());
                Accesorio a = em.find(Accesorio.class, sa.getAccesorioId());
                if (s != null) sa.setNombreSucursal(s.getNombre());
                if (a != null) sa.setNombreAccesorio(a.getNombre());
            }
            return lista;
        } catch (Exception e) {
            throw new SQLException("Error al listar stock por sucursal: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void guardarStock(SucursalAccesorio sa) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            SucursalAccesorioId clave = new SucursalAccesorioId(sa.getSucursalId(), sa.getAccesorioId());
            SucursalAccesorio existente = em.find(SucursalAccesorio.class, clave);
            if (existente != null) {
                int enUso = existente.getStockTotal() - existente.getStockDisponible();
                if (sa.getStockTotal() < enUso) {
                    throw new IllegalArgumentException("El stock total (" + sa.getStockTotal()
                            + ") no puede ser menor a las " + enUso + " unidades actualmente en uso.");
                }
                existente.setStockTotal(sa.getStockTotal());
                existente.setStockDisponible(sa.getStockTotal() - enUso);
                em.merge(existente);
            } else {
                sa.setStockDisponible(sa.getStockTotal());
                em.persist(sa);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al guardar stock en sucursal: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void eliminarStock(int sucursalId, int accesorioId) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            SucursalAccesorio sa = em.find(SucursalAccesorio.class, new SucursalAccesorioId(sucursalId, accesorioId));
            if (sa != null) {
                em.remove(sa);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("No se puede eliminar el stock porque hay reservas asociadas.", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Sucursal> listarSucursales() throws SQLException {
        return new SucursalDAOImpl().listar();
    }
}