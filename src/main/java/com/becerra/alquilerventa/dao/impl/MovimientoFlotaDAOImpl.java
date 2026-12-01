package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.MovimientoFlotaDAO;
import com.becerra.alquilerventa.modelo.MovimientoFlota;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.TipoMovimiento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MovimientoFlotaDAOImpl implements MovimientoFlotaDAO {

    @Override
    public List<MovimientoFlota> listar(int sucursalId, int vehiculoId) throws SQLException {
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
            List<Object[]> filasVeh = em.createNativeQuery("SELECT Vehiculo_ID, Placa FROM dbo.Vehiculo").getResultList();
            for (Object[] r : filasVeh) {
                if (r[0] != null) {
                    mapaPlacas.put(((Number) r[0]).intValue(), r[1] != null ? r[1].toString() : "");
                }
            }

            for (MovimientoFlota m : lista) {
                m.setNombreSucursal(mapaSucursales.getOrDefault(m.getSucursalId(), ""));
                m.setNombreTipoMovimiento(mapaTipos.getOrDefault(m.getTipoMovimientoId(), ""));
                m.setPlacaVehiculo(mapaPlacas.getOrDefault(m.getVehiculoId(), "ID #" + m.getVehiculoId()));
            }
            return lista;
        } catch (Exception e) {
            throw new SQLException("Error al listar movimientos de flota: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public void registrar(MovimientoFlota movimiento, boolean actualizarSucursalVehiculo) throws SQLException {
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
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new SQLException("Error al registrar movimiento de flota: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<TipoMovimiento> listarTiposMovimiento() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT t FROM TipoMovimiento t ORDER BY t.nombre ASC", TipoMovimiento.class)
                     .getResultList();
        } catch (Exception e) {
            throw new SQLException("Error al listar tipos de movimiento: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Sucursal> listarSucursales() throws SQLException {
        return new SucursalDAOImpl().listar();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<OpcionCombo> listarVehiculosCombo() throws SQLException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createNativeQuery(
                    "SELECT v.Vehiculo_ID, v.Placa, s.Nombre " +
                    "FROM dbo.Vehiculo v " +
                    "INNER JOIN dbo.Sucursal s ON s.Sucursal_ID = v.Sucursal_Actual_ID " +
                    "ORDER BY v.Placa ASC").getResultList();
            List<OpcionCombo> combos = new ArrayList<>();
            for (Object[] r : filas) {
                int id = ((Number) r[0]).intValue();
                String placa = r[1] != null ? r[1].toString() : "";
                String suc = r[2] != null ? r[2].toString() : "";
                combos.add(new OpcionCombo(id, placa + " — Sede actual: " + suc));
            }
            return combos;
        } catch (Exception e) {
            throw new SQLException("Error al cargar vehículos: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<OpcionCombo> listarTrabajadoresCombo() throws SQLException {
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
        } catch (Exception e) {
            throw new SQLException("Error al cargar trabajadores: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}