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

import java.util.List;
import java.util.function.Consumer;

public class AccesorioDAOImpl implements AccesorioDAO {

    @Override
    public List<Accesorio> listar() {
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
        } finally {
            em.close();
        }
    }

    @Override
    public Accesorio obtenerPorId(int id) {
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
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Accesorio a) {
        enTransaccion(em -> em.persist(a));
    }

    @Override
    public void actualizar(Accesorio a) {
        enTransaccion(em -> em.merge(a));
    }

    @Override
    public void eliminar(int id) {
        enTransaccion(em -> {
            Accesorio a = em.find(Accesorio.class, id);
            if (a != null) {
                em.remove(a);
            }
        });
    }

    @Override
    public List<TipoCobro> listarTiposCobro() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT t FROM TipoCobro t ORDER BY t.nombre ASC", TipoCobro.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<SucursalAccesorio> listarStockPorSucursal(int sucursalId) {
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
        } finally {
            em.close();
        }
    }

    @Override
    public void guardarStock(SucursalAccesorio sa) {
        enTransaccion(em -> {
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
        });
    }

    @Override
    public void eliminarStock(int sucursalId, int accesorioId) {
        enTransaccion(em -> {
            SucursalAccesorio sa = em.find(SucursalAccesorio.class, new SucursalAccesorioId(sucursalId, accesorioId));
            if (sa != null) {
                em.remove(sa);
            }
        });
    }

    @Override
    public List<Sucursal> listarSucursales() {
        return new SucursalDAOImpl().listar();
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
