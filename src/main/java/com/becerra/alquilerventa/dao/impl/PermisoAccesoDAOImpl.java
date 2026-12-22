package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.PermisoAccesoDAO;
import com.becerra.alquilerventa.modelo.PermisoAcceso;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class PermisoAccesoDAOImpl implements PermisoAccesoDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<PermisoAcceso> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        List<PermisoAcceso> lista = new ArrayList<>();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_permisos_acceso").getResultList();
            for (Object[] r : filas) {
                PermisoAcceso p = new PermisoAcceso();
                p.setPermisoAccesoId(entero(r[0]));
                p.setTipoObjetivo(str(r[1]));
                p.setRolObjetivo(str(r[2]));
                p.setPersonaId(r[3] == null ? null : entero(r[3]));
                p.setNombreObjetivo(str(r[4]));
                p.setCorreoObjetivo(str(r[5]));
                p.setRolCuenta(str(r[6]));
                p.setModulo(str(r[7]));
                p.setNivelAcceso(str(r[8]));
                p.setFechaExpiracion(fechaHora(r[9]));
                p.setActivo(logico(r[10]));
                p.setOtorgadoPorId(r[11] == null ? null : entero(r[11]));
                p.setNombreAdmin(str(r[12]));
                p.setMotivo(str(r[13]));
                p.setFechaCreacion(fechaHora(r[14]));
                lista.add(p);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<PermisoAcceso> listarVigentes() {
        EntityManager em = JPAUtil.getEntityManager();
        List<PermisoAcceso> lista = new ArrayList<>();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_permisos_acceso_vigentes").getResultList();
            for (Object[] r : filas) {
                PermisoAcceso p = new PermisoAcceso();
                p.setPermisoAccesoId(entero(r[0]));
                p.setTipoObjetivo(str(r[1]));
                p.setRolObjetivo(str(r[2]));
                p.setPersonaId(r[3] == null ? null : entero(r[3]));
                p.setModulo(str(r[4]));
                p.setNivelAcceso(str(r[5]));
                p.setFechaExpiracion(fechaHora(r[6]));
                p.setActivo(true);
                lista.add(p);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public int guardar(PermisoAcceso p) {
        final int[] idGenerado = new int[1];
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_guardar_permiso_acceso");
            entrada(sp, 1, String.class,    p.getTipoObjetivo());
            entrada(sp, 2, String.class,    p.getRolObjetivo());
            entrada(sp, 3, Integer.class,   p.getPersonaId());
            entrada(sp, 4, String.class,    p.getModulo());
            entrada(sp, 5, String.class,    p.getNivelAcceso());
            entrada(sp, 6, Timestamp.class, p.getFechaExpiracion() != null ? Timestamp.valueOf(p.getFechaExpiracion()) : null);
            entrada(sp, 7, Integer.class,   p.getOtorgadoPorId());
            entrada(sp, 8, String.class,    p.getMotivo());
            sp.registerStoredProcedureParameter(9, Integer.class, ParameterMode.OUT);
            sp.execute();
            idGenerado[0] = entero(sp.getOutputParameterValue(9));
            p.setPermisoAccesoId(idGenerado[0]);
        });
        return idGenerado[0];
    }

    @Override
    public void revocar(int permisoAccesoId) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_revocar_permiso_acceso");
            entrada(sp, 1, Integer.class, permisoAccesoId);
            sp.execute();
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> listarRolesDelegables() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<?> filas = em.createNativeQuery(
                    "SELECT Nombre FROM dbo.Rol_Trabajador WHERE UPPER(Nombre) <> 'ADMINISTRADOR' ORDER BY Nombre ASC")
                    .getResultList();
            List<String> roles = new ArrayList<>();
            for (Object f : filas) {
                if (f != null) roles.add(f.toString());
            }
            return roles;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TrabajadorOpcion> listarTrabajadoresDelegables() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery("""
                    SELECT t.Trabajador_ID,
                           t.Codigo_Empleado,
                           t.Nombres + ' ' + t.Apellidos AS Nombre_Completo,
                           p.Correo,
                           rt.Nombre AS Rol
                    FROM dbo.Trabajador t
                    INNER JOIN dbo.Persona p         ON p.Persona_ID = t.Trabajador_ID
                    INNER JOIN dbo.Estado_Usuario eu ON eu.Estado_Usuario_ID = p.Estado_Usuario_ID
                    INNER JOIN dbo.Rol_Trabajador rt ON rt.Rol_Trabajador_ID = t.Rol_Trabajador_ID
                    WHERE eu.Nombre IN (N'Activo', N'Activa')
                      AND UPPER(rt.Nombre) <> 'ADMINISTRADOR'
                    ORDER BY t.Apellidos ASC, t.Nombres ASC
                    """).getResultList();
            List<TrabajadorOpcion> lista = new ArrayList<>(filas.size());
            for (Object[] r : filas) {
                lista.add(new TrabajadorOpcion(
                        entero(r[0]), str(r[1]), str(r[2]), str(r[3]), str(r[4])
                ));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    private void entrada(StoredProcedureQuery sp, int pos, Class<?> tipo, Object valor) {
        sp.registerStoredProcedureParameter(pos, tipo, ParameterMode.IN);
        sp.setParameter(pos, valor);
    }

    private void enTransaccion(Consumer<EntityManager> op) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            op.accept(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    private String str(Object o) { return o == null ? null : o.toString(); }
    private int entero(Object o) { return o == null ? 0 : ((Number) o).intValue(); }

    private boolean logico(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof Number n) return n.intValue() != 0;
        return Boolean.parseBoolean(o.toString());
    }

    private LocalDateTime fechaHora(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDateTime ldt) return ldt;
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        return Timestamp.valueOf(o.toString()).toLocalDateTime();
    }
}
