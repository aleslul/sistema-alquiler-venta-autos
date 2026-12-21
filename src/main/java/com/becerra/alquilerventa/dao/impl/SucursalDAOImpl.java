package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.SucursalDAO;
import com.becerra.alquilerventa.modelo.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.sql.SQLException;
import java.util.List;

public class SucursalDAOImpl implements SucursalDAO {

    @Override
    public List<Sucursal> listar() throws SQLException {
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
        } catch (Exception e) {
            throw new SQLException("Error al listar sucursales: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public Sucursal obtenerPorId(int id) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Sucursal s = em.find(Sucursal.class, id);
            if (s != null) {
                EstadoSucursal es = em.find(EstadoSucursal.class, s.getEstadoSucursalId());
                if (es != null) s.setEstadoSucursal(es.getNombre());
            }
            return s;
        } catch (Exception e) {
            throw new SQLException("Error al obtener sucursal: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Sucursal s) throws SQLException {
        insertar(s, List.of(), List.of());
    }

    @Override
    public void actualizar(Sucursal s) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Empresa refEmpresa = em.getReference(Empresa.class, s.getEmpresaId());
            s.setEmpresa(refEmpresa);
            em.merge(s);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al actualizar sucursal: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Sucursal s, List<SucursalTelefono> telefonos, List<SucursalCorreo> correos) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Empresa refEmpresa = em.getReference(Empresa.class, s.getEmpresaId());
            s.setEmpresa(refEmpresa);
            em.persist(s);
            em.flush(); // Genera el Sucursal_ID antes de insertar hijos

            for (SucursalTelefono t : telefonos) {
                t.setSucursal(s);
                em.persist(t);
            }
            for (SucursalCorreo c : correos) {
                c.setSucursal(s);
                em.persist(c);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al registrar sucursal y contactos (verifique que ningún correo esté duplicado): " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void actualizar(Sucursal s, List<SucursalTelefono> telefonos, List<SucursalCorreo> correos) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Empresa refEmpresa = em.getReference(Empresa.class, s.getEmpresaId());
            s.setEmpresa(refEmpresa);
            Sucursal managed = em.merge(s);

            // Reemplaza los contactos anteriores por la lista actualizada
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
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al actualizar sucursal y contactos (verifique que ningún correo esté duplicado): " + e.getMessage(), e);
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
            Sucursal s = em.find(Sucursal.class, id);
            if (s != null) em.remove(s);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("No se puede eliminar la sucursal porque tiene registros asociados.", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Empresa> listarEmpresas() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM Empresa e ORDER BY e.razonSocial ASC", Empresa.class)
                     .getResultList();
        } catch (Exception e) {
            throw new SQLException("Error al listar empresas: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<EstadoSucursal> listarEstadosSucursal() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM EstadoSucursal e ORDER BY e.nombre ASC", EstadoSucursal.class)
                     .getResultList();
        } catch (Exception e) {
            throw new SQLException("Error al listar estados de sucursal: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<SucursalTelefono> listarTelefonos(int sucursalId) throws SQLException {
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
        } catch (Exception e) {
            throw new SQLException("Error al listar teléfonos: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertarTelefono(SucursalTelefono t) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Sucursal ref = em.getReference(Sucursal.class, t.getSucursalId());
            t.setSucursal(ref);
            em.persist(t);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al agregar teléfono: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void eliminarTelefono(int telefonoId) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            SucursalTelefono t = em.find(SucursalTelefono.class, telefonoId);
            if (t != null) em.remove(t);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al eliminar teléfono: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<TipoTelefono> listarTiposTelefono() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT t FROM TipoTelefono t ORDER BY t.nombre ASC", TipoTelefono.class)
                     .getResultList();
        } catch (Exception e) {
            throw new SQLException("Error al listar tipos de teléfono: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<SucursalCorreo> listarCorreos(int sucursalId) throws SQLException {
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
        } catch (Exception e) {
            throw new SQLException("Error al listar correos: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertarCorreo(SucursalCorreo c) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Sucursal ref = em.getReference(Sucursal.class, c.getSucursalId());
            c.setSucursal(ref);
            em.persist(c);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al agregar correo (verifique que no esté duplicado): " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void eliminarCorreo(int correoId) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            SucursalCorreo c = em.find(SucursalCorreo.class, correoId);
            if (c != null) em.remove(c);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al eliminar correo: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<TipoArea> listarTiposArea() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT t FROM TipoArea t ORDER BY t.nombre ASC", TipoArea.class)
                     .getResultList();
        } catch (Exception e) {
            throw new SQLException("Error al listar tipos de área: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}