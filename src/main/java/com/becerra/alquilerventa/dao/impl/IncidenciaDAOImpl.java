package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.IncidenciaDAO;
import com.becerra.alquilerventa.modelo.EstadoPago;
import com.becerra.alquilerventa.modelo.GravedadIncidencia;
import com.becerra.alquilerventa.modelo.Incidencia;
import com.becerra.alquilerventa.modelo.IncidenciaEvidencia;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class IncidenciaDAOImpl implements IncidenciaDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<Incidencia> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Incidencia> lista = new ArrayList<>();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_incidencias_completo").getResultList();
            for (Object[] r : filas) {
                lista.add(mapearIncidencia(r));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Incidencia obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_obtener_incidencia");
            entrada(sp, 1, Integer.class, id);
            List<Object[]> filas = sp.getResultList();
            return filas.isEmpty() ? null : mapearIncidencia(filas.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Incidencia inc) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_incidencia");
            entrada(sp, 1, Integer.class, inc.getDetalleAlquilerId());
            entrada(sp, 2, Integer.class, inc.getTrabajadorId());
            entrada(sp, 3, Integer.class, inc.getGravedadId());
            entrada(sp, 4, Integer.class, inc.getEstadoPagoId());
            entrada(sp, 5, String.class,  inc.getDescripcion());
            entrada(sp, 6, String.class,  inc.getEvidenciaUrl());
            sp.registerStoredProcedureParameter(7, Integer.class,    ParameterMode.OUT);
            sp.registerStoredProcedureParameter(8, BigDecimal.class, ParameterMode.OUT);
            entrada(sp, 9, BigDecimal.class, inc.getCostoPenalidad());
            sp.execute();

            inc.setIncidenciaId(entero(sp.getOutputParameterValue(7)));
            inc.setCostoPenalidad(decimal(sp.getOutputParameterValue(8)));
        });
    }

    @Override
    public void actualizar(Incidencia inc) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_actualizar_incidencia");
            entrada(sp, 1, Integer.class, inc.getIncidenciaId());
            entrada(sp, 2, Integer.class, inc.getDetalleAlquilerId());
            entrada(sp, 3, Integer.class, inc.getTrabajadorId());
            entrada(sp, 4, Integer.class, inc.getGravedadId());
            entrada(sp, 5, Integer.class, inc.getEstadoPagoId());
            entrada(sp, 6, String.class,  inc.getDescripcion());
            sp.registerStoredProcedureParameter(7, BigDecimal.class, ParameterMode.OUT);
            entrada(sp, 8, BigDecimal.class, inc.getCostoPenalidad());
            sp.execute();

            inc.setCostoPenalidad(decimal(sp.getOutputParameterValue(7)));
        });
    }

    @Override
    public void cambiarEstadoPago(int incidenciaId, int estadoPagoId) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_cambiar_estado_pago_incidencia");
            entrada(sp, 1, Integer.class, incidenciaId);
            entrada(sp, 2, Integer.class, estadoPagoId);
            sp.execute();
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<GravedadIncidencia> listarGravedades() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_gravedades_incidencia", GravedadIncidencia.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<EstadoPago> listarEstadosPago() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_estados_pago", EstadoPago.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<DetalleAlquilerOpcion> listarDetallesAlquilerElegibles() {
        EntityManager em = JPAUtil.getEntityManager();
        List<DetalleAlquilerOpcion> lista = new ArrayList<>();
        try {
            List<Object[]> filas = em.createStoredProcedureQuery("sp_listar_detalles_alquiler_incidencia").getResultList();
            for (Object[] r : filas) {
                lista.add(new DetalleAlquilerOpcion(
                        entero(r[0]), entero(r[1]), entero(r[2]), str(r[3]),
                        str(r[4]), str(r[5]), str(r[6]), str(r[7]), decimal(r[8])
                ));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<IncidenciaEvidencia> listarEvidencias(int incidenciaId) {
        EntityManager em = JPAUtil.getEntityManager();
        List<IncidenciaEvidencia> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_evidencias_incidencia");
            entrada(sp, 1, Integer.class, incidenciaId);
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                IncidenciaEvidencia ev = new IncidenciaEvidencia();
                ev.setIncidenciaEvidenciaId(entero(r[0]));
                ev.setIncidenciaId(entero(r[1]));
                ev.setUrl(str(r[2]));
                ev.setPublicId(str(r[3]));
                if (r.length > 4 && r[4] != null) {
                    if (r[4] instanceof Timestamp ts) ev.setFechaRegistro(ts.toLocalDateTime());
                    else if (r[4] instanceof LocalDateTime ldt) ev.setFechaRegistro(ldt);
                }
                lista.add(ev);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public IncidenciaEvidencia insertarEvidencia(IncidenciaEvidencia evidencia) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_incidencia_evidencia");
            entrada(sp, 1, Integer.class, evidencia.getIncidenciaId());
            entrada(sp, 2, String.class,  evidencia.getUrl());
            entrada(sp, 3, String.class,  evidencia.getPublicId());
            sp.registerStoredProcedureParameter(4, Integer.class, ParameterMode.OUT);
            sp.execute();
            evidencia.setIncidenciaEvidenciaId(entero(sp.getOutputParameterValue(4)));
        });
        return evidencia;
    }

    @Override
    public String eliminarEvidencia(int incidenciaId, int evidenciaId) {
        final String[] publicId = new String[1];
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_eliminar_incidencia_evidencia");
            entrada(sp, 1, Integer.class, evidenciaId);
            sp.registerStoredProcedureParameter(2, String.class, ParameterMode.OUT);
            entrada(sp, 3, Integer.class, incidenciaId > 0 ? incidenciaId : null);
            sp.execute();
            publicId[0] = str(sp.getOutputParameterValue(2));
        });
        return publicId[0];
    }

    // ===================== MÉTODOS DE APOYO =====================

    private Incidencia mapearIncidencia(Object[] r) {
        Incidencia i = new Incidencia();
        i.setIncidenciaId(entero(r[0]));
        i.setDetalleAlquilerId(entero(r[1]));
        i.setReservaId(entero(r[2]));
        i.setVehiculoId(entero(r[3]));
        i.setTrabajadorId(entero(r[4]));
        i.setGravedadId(entero(r[5]));
        i.setEstadoPagoId(entero(r[6]));
        i.setDescripcion(str(r[7]));
        i.setEvidenciaUrl(str(r[8]));
        i.setCostoPenalidad(decimal(r[9]));
        i.setSubtotalVehiculo(decimal(r[10]));
        i.setNombreCliente(str(r[11]));
        i.setPlacaVehiculo(str(r[12]));
        i.setIdentificadorVehiculo(str(r[13]));
        i.setVehiculoDescripcion(str(r[14]));
        i.setNombreTrabajador(str(r[15]));
        i.setNombreGravedad(str(r[16]));
        i.setNombreEstadoPago(str(r[17]));
        if (r.length > 18) {
            i.setTotalEvidencias(entero(r[18]));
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

    private BigDecimal decimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        return (o instanceof BigDecimal b) ? b : new BigDecimal(o.toString());
    }
}
