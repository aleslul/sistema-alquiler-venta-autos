package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.EmpresaDAO;
import com.becerra.alquilerventa.modelo.Cargo;
import com.becerra.alquilerventa.modelo.DirectorioEmpresa;
import com.becerra.alquilerventa.modelo.Empresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.sql.SQLException;
import java.util.List;

public class EmpresaDAOImpl implements EmpresaDAO {

    @Override
    public List<Empresa> listar() throws SQLException {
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
    public Empresa obtenerPorId(int id) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Empresa.class, id);
        } catch (Exception e) {
            throw new SQLException("Error al obtener empresa: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Empresa empresa) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(empresa);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al insertar empresa (verifique que el RUC no esté duplicado): " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void actualizar(Empresa empresa) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(empresa);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al actualizar empresa: " + e.getMessage(), e);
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
            Empresa empresa = em.find(Empresa.class, id);
            if (empresa != null) {
                em.remove(empresa);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("No se puede eliminar la empresa porque tiene sucursales o miembros asociados.", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<DirectorioEmpresa> listarDirectorio(int empresaId) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<DirectorioEmpresa> lista = em.createQuery(
                    "SELECT d FROM DirectorioEmpresa d WHERE d.empresa.empresaId = :empresaId ORDER BY d.ordenJerarquico ASC, d.apellidos ASC",
                    DirectorioEmpresa.class)
                    .setParameter("empresaId", empresaId)
                    .getResultList();

            // Llenar el nombre del cargo para mostrarlo en el JSP
            for (DirectorioEmpresa d : lista) {
                Cargo c = em.find(Cargo.class, d.getCargoId());
                if (c != null) {
                    d.setNombreCargo(c.getNombre());
                }
            }
            return lista;
        } catch (Exception e) {
            throw new SQLException("Error al listar directorio de empresa: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertarMiembro(DirectorioEmpresa miembro) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Empresa refEmpresa = em.getReference(Empresa.class, miembro.getEmpresaId());
            miembro.setEmpresa(refEmpresa);
            em.persist(miembro);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al registrar miembro del directorio: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void eliminarMiembro(int miembroId) throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            DirectorioEmpresa m = em.find(DirectorioEmpresa.class, miembroId);
            if (m != null) {
                em.remove(m);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al eliminar miembro del directorio: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Cargo> listarCargos() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cargo c ORDER BY c.nombre ASC", Cargo.class)
                     .getResultList();
        } catch (Exception e) {
            throw new SQLException("Error al listar cargos: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}