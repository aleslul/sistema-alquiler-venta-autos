package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.MovimientoFlotaDAO;
import com.becerra.alquilerventa.modelo.MovimientoFlota;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.TipoMovimiento;
import com.becerra.alquilerventa.util.VehiculoIdentificador;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MovimientoFlotaDAOImpl implements MovimientoFlotaDAO {

    @Override
    public List<MovimientoFlota> listar(int sucursalId, int vehiculoId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT m FROM MovimientoFlota m WHERE 1=1");
            if (sucursalId > 0) {
                jpql.append(" AND m.sucursalId = :sucursalId");
            }
            if (vehiculoId > 0) {
                jpql.append(" AND m.vehiculoId = :vehiculoId");
            }
            jpql.append(" ORDER BY m.fechaHoraMovimiento DESC, m.movimientoId DESC");

            var query = em.createQuery(jpql.toString(), MovimientoFlota.class);
            if (sucursalId > 0) query.setParameter("sucursalId", sucursalId);
            if (vehiculoId > 0) query.setParameter("vehiculoId", vehiculoId);

            List<MovimientoFlota> lista = query.getResultList();

            Map<Integer, String> mapaSucursales = new HashMap<>();
            for (Sucursal s : em.createQuery("SELECT s FROM Sucursal s", Sucursal.class).getResultList()) {
                mapaSucursales.put(s.getSucursalId(), s.getNombre());
            }

            Map<Integer, String> mapaTipos = new HashMap<>();
            for (TipoMovimiento tm : em.createQuery("SELECT t FROM TipoMovimiento t", TipoMovimiento.class).getResultList()) {
                mapaTipos.put(tm.getTipoMovimientoId(), tm.getNombre());
            }

            Map<Integer, String> mapaPlacas = new HashMap<>();
            @SuppressWarnings("unchecked")
            List<Object[]> filasVeh = em.createNativeQuery(
                    "SELECT Vehiculo_ID, Placa, Identificador FROM dbo.Vehiculo").getResultList();
            for (Object[] r : filasVeh) {
                if (r[0] != null) {
                    String placa = r[1] != null ? r[1].toString() : null;
                    String ident = r[2] != null ? r[2].toString() : null;
                    mapaPlacas.put(((Number) r[0]).intValue(), VehiculoIdentificador.mostrar(placa, ident));
                }
            }

            for (MovimientoFlota m : lista) {
                m.setNombreSucursal(mapaSucursales.getOrDefault(m.getSucursalId(), ""));
                m.setNombreTipoMovimiento(mapaTipos.getOrDefault(m.getTipoMovimientoId(), ""));
                m.setPlacaVehiculo(mapaPlacas.getOrDefault(m.getVehiculoId(), "ID #" + m.getVehiculoId()));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public void registrar(MovimientoFlota movimiento, boolean actualizarSucursalVehiculo) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (movimiento.getFechaHoraMovimiento() == null) {
                movimiento.setFechaHoraMovimiento(LocalDateTime.now());
            }
            em.persist(movimiento);

            if (actualizarSucursalVehiculo) {
                em.createNativeQuery("UPDATE dbo.Vehiculo SET Sucursal_Actual_ID = :sucursalId WHERE Vehiculo_ID = :vehiculoId")
                  .setParameter("sucursalId", movimiento.getSucursalId())
                  .setParameter("vehiculoId", movimiento.getVehiculoId())
                  .executeUpdate();
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public List<TipoMovimiento> listarTiposMovimiento() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT t FROM TipoMovimiento t ORDER BY t.nombre ASC", TipoMovimiento.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Sucursal> listarSucursales() {
        return new SucursalDAOImpl().listar();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<OpcionCombo> listarVehiculosCombo() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String sql = """
                    SELECT v.Vehiculo_ID,
                           v.Placa,
                           v.Identificador,
                           ma.Nombre AS Marca,
                           mo.Nombre AS Modelo,
                           s.Nombre  AS Sucursal
                    FROM dbo.Vehiculo v
                    INNER JOIN dbo.Modelo mo  ON mo.Modelo_ID = v.Modelo_ID
                    INNER JOIN dbo.Marca ma   ON ma.Marca_ID = mo.Marca_ID
                    INNER JOIN dbo.Sucursal s ON s.Sucursal_ID = v.Sucursal_Actual_ID
                    ORDER BY %s ASC
                    """.formatted(VehiculoIdentificador.SQL_COLUMNA_INTERNA);
            List<Object[]> filas = em.createNativeQuery(sql).getResultList();
            List<OpcionCombo> combos = new ArrayList<>();
            for (Object[] r : filas) {
                int id = ((Number) r[0]).intValue();
                String placa = r[1] != null ? r[1].toString() : null;
                String ident = r[2] != null ? r[2].toString() : null;
                String marca = r[3] != null ? r[3].toString() : "";
                String modelo = r[4] != null ? r[4].toString() : "";
                String suc = r[5] != null ? r[5].toString() : "";
                String codigo = VehiculoIdentificador.mostrar(placa, ident);
                combos.add(new OpcionCombo(id, codigo + " (" + marca + " " + modelo + ") — Sede actual: " + suc));
            }
            return combos;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<OpcionCombo> listarTrabajadoresCombo() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT Trabajador_ID, Codigo_Empleado, Nombres, Apellidos " +
                    "FROM dbo.Trabajador ORDER BY Apellidos ASC, Nombres ASC").getResultList();
            List<OpcionCombo> combos = new ArrayList<>();
            for (Object[] r : filas) {
                int id = ((Number) r[0]).intValue();
                String cod = r[1] != null ? r[1].toString() : "";
                String nom = r[2] != null ? r[2].toString() : "";
                String ape = r[3] != null ? r[3].toString() : "";
                combos.add(new OpcionCombo(id, cod + " - " + ape + ", " + nom));
            }
            return combos;
        } finally {
            em.close();
        }
    }
}
