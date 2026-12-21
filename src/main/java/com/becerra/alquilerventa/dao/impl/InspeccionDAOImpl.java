package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.InspeccionDAO;
import com.becerra.alquilerventa.modelo.Inspeccion;
import com.becerra.alquilerventa.modelo.NivelCombustible;
import com.becerra.alquilerventa.modelo.ResultadoInspeccion;
import com.becerra.alquilerventa.modelo.TipoInspeccion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class InspeccionDAOImpl implements InspeccionDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<Inspeccion> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Inspeccion> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_inspecciones_completo");
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                lista.add(mapearInspeccion(r));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Inspeccion obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_obtener_inspeccion");
            entrada(sp, 1, Integer.class, id);
            List<Object[]> filas = sp.getResultList();
            return filas.isEmpty() ? null : mapearInspeccion(filas.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Inspeccion ins) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_inspeccion");
            entrada(sp, 1, Integer.class, ins.getReservaId());
            entrada(sp, 2, Integer.class, ins.getVehiculoId());
            entrada(sp, 3, Integer.class, ins.getTrabajadorId());
            entrada(sp, 4, Integer.class, ins.getTipoInspeccionId());
            entrada(sp, 5, Integer.class, ins.getNivelCombustibleId());
            entrada(sp, 6, Integer.class, ins.getResultadoInspeccionId());
            entrada(sp, 7, Integer.class, ins.getKilometraje());
            entrada(sp, 8, String.class,  ins.getObservaciones());
            sp.registerStoredProcedureParameter(9, Integer.class, ParameterMode.OUT);
            sp.execute();
            ins.setInspeccionId(entero(sp.getOutputParameterValue(9)));
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TipoInspeccion> listarTiposInspeccion() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_tipos_inspeccion", TipoInspeccion.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<NivelCombustible> listarNivelesCombustible() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_niveles_combustible", NivelCombustible.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<ResultadoInspeccion> listarResultadosInspeccion() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_resultados_inspeccion", ResultadoInspeccion.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TrabajadorOpcion> listarTrabajadoresActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        List<TrabajadorOpcion> lista = new ArrayList<>();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_trabajadores_activos").getResultList();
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

    @Override
    @SuppressWarnings("unchecked")
    public List<ReservaVehiculoOpcion> listarReservasVehiculosElegibles() {
        EntityManager em = JPAUtil.getEntityManager();
        List<ReservaVehiculoOpcion> lista = new ArrayList<>();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_reservas_vehiculos_inspeccion").getResultList();
            for (Object[] r : filas) {
                boolean tieneEntrega = r.length > 10 && logico(r[10]);
                Integer kmEntrega    = (r.length > 11 && r[11] != null) ? entero(r[11]) : null;
                String combEntrega   = r.length > 12 ? str(r[12]) : null;
                LocalDateTime fEnt   = r.length > 13 ? fechaHora(r[13]) : null;
                LocalDateTime fPrev  = r.length > 14 ? fechaHora(r[14]) : null;
                boolean enRetraso    = r.length > 15 && logico(r[15]);

                lista.add(new ReservaVehiculoOpcion(
                        entero(r[0]), entero(r[1]), str(r[2]), str(r[3]),
                        str(r[4]), str(r[5]), str(r[6]), str(r[7]),
                        entero(r[8]), str(r[9]),
                        tieneEntrega, kmEntrega, combEntrega, fEnt, fPrev, enRetraso
                ));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    // ===================== MÉTODOS DE APOYO =====================

    private Inspeccion mapearInspeccion(Object[] r) {
        Inspeccion i = new Inspeccion();
        i.setInspeccionId(entero(r[0]));
        i.setReservaId(entero(r[1]));
        i.setVehiculoId(entero(r[2]));
        i.setTrabajadorId(entero(r[3]));
        i.setTipoInspeccionId(entero(r[4]));
        i.setNivelCombustibleId(entero(r[5]));
        i.setResultadoInspeccionId(entero(r[6]));
        i.setKilometraje(entero(r[7]));
        i.setFechaHora(fechaHora(r[8]));
        i.setObservaciones(str(r[9]));
        i.setTipoReserva(str(r[10]));
        i.setNombreCliente(str(r[11]));
        i.setPlacaVehiculo(str(r[12]));
        i.setIdentificadorVehiculo(str(r[13]));
        i.setVehiculoDescripcion(str(r[14]));
        i.setNombreTrabajador(str(r[15]));
        i.setNombreTipo(str(r[16]));
        i.setNombreNivelCombustible(str(r[17]));
        i.setNombreResultado(str(r[18]));
        if (r.length > 19 && r[19] != null) {
            i.setDetalleAlquilerId(entero(r[19]));
        }
        return i;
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
        if (o instanceof Timestamp ts) return ts.toLocalDateTime();
        if (o instanceof LocalDateTime ldt) return ldt;
        return null;
    }
}
