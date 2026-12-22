package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.EmpresaDAO;
import com.becerra.alquilerventa.modelo.Cargo;
import com.becerra.alquilerventa.modelo.DirectorioEmpresa;
import com.becerra.alquilerventa.modelo.Empresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.function.Consumer;

public class EmpresaDAOImpl implements EmpresaDAO {

    @Override
    public List<Empresa> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM Empresa e ORDER BY e.razonSocial ASC", Empresa.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Empresa obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Empresa.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Empresa empresa) {
        enTransaccion(em -> em.persist(empresa));
    }

    @Override
    public void actualizar(Empresa empresa) {
        enTransaccion(em -> em.merge(empresa));
    }

    @Override
    public void eliminar(int id) {
        enTransaccion(em -> {
            Empresa empresa = em.find(Empresa.class, id);
            if (empresa != null) {
                em.remove(empresa);
            }
        });
    }

    @Override
    public List<DirectorioEmpresa> listarDirectorio(int empresaId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<DirectorioEmpresa> lista = em.createQuery(
                    "SELECT d FROM DirectorioEmpresa d WHERE d.empresa.empresaId = :empresaId ORDER BY d.ordenJerarquico ASC, d.apellidos ASC",
                    DirectorioEmpresa.class)
                    .setParameter("empresaId", empresaId)
                    .getResultList();

            for (DirectorioEmpresa d : lista) {
                Cargo c = em.find(Cargo.class, d.getCargoId());
                if (c != null) {
                    d.setNombreCargo(c.getNombre());
                }
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public void insertarMiembro(DirectorioEmpresa miembro) {
        enTransaccion(em -> {
            Empresa refEmpresa = em.getReference(Empresa.class, miembro.getEmpresaId());
            miembro.setEmpresa(refEmpresa);
            em.persist(miembro);
        });
    }

    @Override
    public void eliminarMiembro(int miembroId) {
        enTransaccion(em -> {
            DirectorioEmpresa m = em.find(DirectorioEmpresa.class, miembroId);
            if (m != null) {
                em.remove(m);
            }
        });
    }

    @Override
    public List<Cargo> listarCargos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cargo c ORDER BY c.nombre ASC", Cargo.class)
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
