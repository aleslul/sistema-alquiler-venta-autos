package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.VehiculoDAO;
import com.becerra.alquilerventa.modelo.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class VehiculoDAOImpl implements VehiculoDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<Vehiculo> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Vehiculo> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_vehiculos_completo");
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                lista.add(mapearFila(r));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Vehiculo obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_obtener_vehiculo");
            entrada(sp, 1, Integer.class, id);
            List<Object[]> filas = sp.getResultList();
            return filas.isEmpty() ? null : mapearFila(filas.get(0));
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existePlaca(String placa, int idExcluir) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_vehiculo_existe_placa");
            entrada(sp, 1, String.class, placa);
            entrada(sp, 2, Integer.class, idExcluir);
            sp.registerStoredProcedureParameter(3, Integer.class, ParameterMode.OUT);
            sp.execute();
            return entero(sp.getOutputParameterValue(3)) > 0;
        } finally {
            em.close();
        }
    }

    @Override
    public void insertar(Vehiculo v) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_insertar_vehiculo");
            datosVehiculo(sp, 1, v); // posiciones 1 a 13
            sp.registerStoredProcedureParameter(14, Integer.class, ParameterMode.OUT);
            sp.execute();

            v.setVehiculoId(entero(sp.getOutputParameterValue(14)));
            guardarModalidadEspecifica(em, v);
        });
    }

    @Override
    public void actualizar(Vehiculo v) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_actualizar_vehiculo");
            entrada(sp, 1, Integer.class, v.getVehiculoId());
            datosVehiculo(sp, 2, v); // posiciones 2 a 14
            sp.execute();

            guardarModalidadEspecifica(em, v);
        });
    }

    @Override
    public void cambiarEstado(int id, int nuevoEstadoId) {
        enTransaccion(em -> {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_cambiar_estado_vehiculo");
            entrada(sp, 1, Integer.class, id);
            entrada(sp, 2, Integer.class, nuevoEstadoId);
            sp.execute();
        });
    }

    // ===================== COMBOS (<select>) =====================

    @Override
    @SuppressWarnings("unchecked")
    public List<EstadoVehiculo> listarEstadosVehiculo() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_estados_vehiculo", EstadoVehiculo.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TipoTransmision> listarTiposTransmision() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_tipos_transmision", TipoTransmision.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TipoCombustible> listarTiposCombustible() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_tipos_combustible", TipoCombustible.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<CondicionVehiculo> listarCondicionesVehiculo() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createStoredProcedureQuery("sp_listar_condiciones_vehiculo", CondicionVehiculo.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Sucursal> listarSucursalesActivas() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Sucursal> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_sucursales_activas");
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                Sucursal s = new Sucursal();
                s.setSucursalId(entero(r[0]));
                s.setNombre(str(r[1]));
                lista.add(s);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    // ===================== MÉTODOS DE APOYO =====================

    private void guardarModalidadEspecifica(EntityManager em, Vehiculo v) {
        if (v instanceof VehiculoAlquiler va) {
            StoredProcedureQuery spAlq = em.createStoredProcedureQuery("sp_guardar_vehiculo_alquiler");
            entrada(spAlq, 1, Integer.class, v.getVehiculoId());
            entrada(spAlq, 2, BigDecimal.class, va.getTarifaDiariaEspecifica());
            entrada(spAlq, 3, BigDecimal.class, va.getDepositoGarantiaBase());
            spAlq.execute();
        } else if (v instanceof VehiculoVenta vv) {
            StoredProcedureQuery spVen = em.createStoredProcedureQuery("sp_guardar_vehiculo_venta");
            entrada(spVen, 1, Integer.class, v.getVehiculoId());
            entrada(spVen, 2, Integer.class, vv.getCondicionVehiculoId());
            entrada(spVen, 3, BigDecimal.class, vv.getPrecioVenta());
            entrada(spVen, 4, Integer.class, vv.getMesesGarantia());
            spVen.execute();
        }
    }

    private void datosVehiculo(StoredProcedureQuery sp, int desde, Vehiculo v) {
        entrada(sp, desde,      Integer.class, v.getCategoriaId());
        entrada(sp, desde + 1,  Integer.class, v.getModeloId());
        entrada(sp, desde + 2,  Integer.class, v.getEstadoVehiculoId());
        entrada(sp, desde + 3,  Integer.class, v.getTipoTransmisionId());
        entrada(sp, desde + 4,  Integer.class, v.getTipoCombustibleId());
        entrada(sp, desde + 5,  Integer.class, v.getSucursalActualId());
        entrada(sp, desde + 6,  String.class,  v.getPlaca());
        entrada(sp, desde + 7,  Integer.class, v.getAnio());
        entrada(sp, desde + 8,  Integer.class, v.getKilometrajeActual());
        entrada(sp, desde + 9,  Integer.class, v.getNumPasajeros());
        entrada(sp, desde + 10, Integer.class, v.getNumPuertas());
        entrada(sp, desde + 11, Boolean.class, v.isAireAcondicionado());
        entrada(sp, desde + 12, String.class,  v.getModalidad());
    }

    private Vehiculo mapearFila(Object[] r) {
        String modalidad = str(r[14]);
        Vehiculo v;

        if (Vehiculo.MODALIDAD_ALQUILER.equalsIgnoreCase(modalidad)) {
            VehiculoAlquiler va = new VehiculoAlquiler();
            va.setTarifaDiariaEspecifica(decimalOpcional(r[22]));
            va.setDepositoGarantiaBase(decimalOpcional(r[23]));
            v = va;
        } else if (Vehiculo.MODALIDAD_VENTA.equalsIgnoreCase(modalidad)) {
            VehiculoVenta vv = new VehiculoVenta();
            vv.setCondicionVehiculoId(r[24] != null ? entero(r[24]) : null);
            vv.setNombreCondicion(str(r[25]));
            vv.setPrecioVenta(decimalOpcional(r[26]));
            vv.setMesesGarantia(r[27] != null ? entero(r[27]) : 12);
            v = vv;
        } else {
            v = new Vehiculo();
        }

        v.setVehiculoId(entero(r[0]));
        v.setCategoriaId(entero(r[1]));
        v.setModeloId(entero(r[2]));
        v.setMarcaId(entero(r[3]));
        v.setEstadoVehiculoId(entero(r[4]));
        v.setTipoTransmisionId(entero(r[5]));
        v.setTipoCombustibleId(entero(r[6]));
        v.setSucursalActualId(entero(r[7]));
        v.setPlaca(str(r[8]));
        v.setAnio(entero(r[9]));
        v.setKilometrajeActual(entero(r[10]));
        v.setNumPasajeros(entero(r[11]));
        v.setNumPuertas(entero(r[12]));
        v.setAireAcondicionado(logico(r[13]));
        v.setModalidad(modalidad);

        v.setNombreCategoria(str(r[15]));
        v.setNombreMarca(str(r[16]));
        v.setNombreModelo(str(r[17]));
        v.setNombreEstado(str(r[18]));
        v.setNombreTransmision(str(r[19]));
        v.setNombreCombustible(str(r[20]));
        v.setNombreSucursal(str(r[21]));

        return v;
    }

    private void entrada(StoredProcedureQuery sp, int posicion, Class<?> tipo, Object valor) {
        sp.registerStoredProcedureParameter(posicion, tipo, ParameterMode.IN);
        sp.setParameter(posicion, valor);
    }

    private void enTransaccion(Consumer<EntityManager> operacion) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            operacion.accept(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private String str(Object o) { return o == null ? null : o.toString(); }
    private int entero(Object o) { return o == null ? 0 : ((Number) o).intValue(); }

    private BigDecimal decimalOpcional(Object o) {
        if (o == null) return null;
        return (o instanceof BigDecimal b) ? b : new BigDecimal(o.toString());
    }

    private boolean logico(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof Number n) return n.intValue() != 0;
        return Boolean.parseBoolean(o.toString());
    }
}