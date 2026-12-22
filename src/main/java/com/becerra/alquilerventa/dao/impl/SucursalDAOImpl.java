package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.SucursalDAO;
import com.becerra.alquilerventa.modelo.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.function.Consumer;

public class SucursalDAOImpl implements SucursalDAO {

    @Override
    public List<Sucursal> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Sucursal> lista = em.createQuery(
                    "SELECT s FROM Sucursal s ORDER BY s.sucursalId DESC", Sucursal.class)
                    .getResultList();
            for (Sucursal s : lista) {
                EstadoSucursal es = em.find(EstadoSucursal.class, s.getEstadoSucursalId());
                if (es != null) s.setEstadoSucursal(es.getNombre());
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public Sucursal obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Sucursal s = em.find(Sucursal.class, id);
            if (s != null) {
                EstadoSucursal es = em.find(EstadoSucursal.class, s.getEstadoSucursalId());
                if (es != null) s.setEstadoSucursal(es.getNombre());
            }
            return s;
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Sucursal s) {
        insertar(s, List.of(), List.of());
    }

    @Override
    public void actualizar(Sucursal s) {
        enTransaccion(em -> {
            Empresa refEmpresa = em.getReference(Empresa.class, s.getEmpresaId());
            s.setEmpresa(refEmpresa);
            em.merge(s);
        });
    }

    @Override
    public void insertar(Sucursal s, List<SucursalTelefono> telefonos, List<SucursalCorreo> correos) {
        enTransaccion(em -> {
            Empresa refEmpresa = em.getReference(Empresa.class, s.getEmpresaId());
            s.setEmpresa(refEmpresa);
            em.persist(s);
            em.flush();

            for (SucursalTelefono t : telefonos) {
                t.setSucursal(s);
                em.persist(t);
            }
            for (SucursalCorreo c : correos) {
                c.setSucursal(s);
                em.persist(c);
            }
        });
    }

    @Override
    public void actualizar(Sucursal s, List<SucursalTelefono> telefonos, List<SucursalCorreo> correos) {
        enTransaccion(em -> {
            Empresa refEmpresa = em.getReference(Empresa.class, s.getEmpresaId());
            s.setEmpresa(refEmpresa);
            Sucursal managed = em.merge(s);

            em.createQuery("DELETE FROM SucursalTelefono t WHERE t.sucursal.sucursalId = :id")
              .setParameter("id", managed.getSucursalId())
              .executeUpdate();
            em.createQuery("DELETE FROM SucursalCorreo c WHERE c.sucursal.sucursalId = :id")
              .setParameter("id", managed.getSucursalId())
              .executeUpdate();
            em.flush();

            for (SucursalTelefono t : telefonos) {
                t.setTelefonoId(0);
                t.setSucursal(managed);
                em.persist(t);
            }
            for (SucursalCorreo c : correos) {
                c.setCorreoId(0);
                c.setSucursal(managed);
                em.persist(c);
            }
        });
    }

    @Override
    public void eliminar(int id) {
        enTransaccion(em -> {
            Sucursal s = em.find(Sucursal.class, id);
            if (s != null) em.remove(s);
        });
    }

    @Override
    public List<Empresa> listarEmpresas() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM Empresa e ORDER BY e.razonSocial ASC", Empresa.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<EstadoSucursal> listarEstadosSucursal() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM EstadoSucursal e ORDER BY e.nombre ASC", EstadoSucursal.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<SucursalTelefono> listarTelefonos(int sucursalId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<SucursalTelefono> lista = em.createQuery(
                    "SELECT t FROM SucursalTelefono t WHERE t.sucursal.sucursalId = :sucursalId ORDER BY t.telefonoId DESC",
                    SucursalTelefono.class)
                    .setParameter("sucursalId", sucursalId)
                    .getResultList();
            for (SucursalTelefono t : lista) {
                TipoTelefono tt = em.find(TipoTelefono.class, t.getTipoTelefonoId());
                if (tt != null) t.setNombreTipoTelefono(tt.getNombre());
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public void insertarTelefono(SucursalTelefono t) {
        enTransaccion(em -> {
            Sucursal ref = em.getReference(Sucursal.class, t.getSucursalId());
            t.setSucursal(ref);
            em.persist(t);
        });
    }

    @Override
    public void eliminarTelefono(int telefonoId) {
        enTransaccion(em -> {
            SucursalTelefono t = em.find(SucursalTelefono.class, telefonoId);
            if (t != null) em.remove(t);
        });
    }

    @Override
    public List<TipoTelefono> listarTiposTelefono() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT t FROM TipoTelefono t ORDER BY t.nombre ASC", TipoTelefono.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<SucursalCorreo> listarCorreos(int sucursalId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<SucursalCorreo> lista = em.createQuery(
                    "SELECT c FROM SucursalCorreo c WHERE c.sucursal.sucursalId = :sucursalId ORDER BY c.correoId DESC",
                    SucursalCorreo.class)
                    .setParameter("sucursalId", sucursalId)
                    .getResultList();
            for (SucursalCorreo c : lista) {
                TipoArea ta = em.find(TipoArea.class, c.getTipoAreaId());
                if (ta != null) c.setNombreTipoArea(ta.getNombre());
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public void insertarCorreo(SucursalCorreo c) {
        enTransaccion(em -> {
            Sucursal ref = em.getReference(Sucursal.class, c.getSucursalId());
            c.setSucursal(ref);
            em.persist(c);
        });
    }

    @Override
    public void eliminarCorreo(int correoId) {
        enTransaccion(em -> {
            SucursalCorreo c = em.find(SucursalCorreo.class, correoId);
            if (c != null) em.remove(c);
        });
    }

    @Override
    public List<TipoArea> listarTiposArea() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT t FROM TipoArea t ORDER BY t.nombre ASC", TipoArea.class)
                     .getResultList();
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
