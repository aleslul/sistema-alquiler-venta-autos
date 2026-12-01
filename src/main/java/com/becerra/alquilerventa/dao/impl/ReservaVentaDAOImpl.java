package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.ReservaVentaDAO;
import com.becerra.alquilerventa.modelo.ReservaVenta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaVentaDAOImpl implements ReservaVentaDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<ReservaVenta> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        List<ReservaVenta> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_listar_reservas_venta");
            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                ReservaVenta rv = new ReservaVenta();
                rv.setReservaId(((Number) r[0]).intValue());
                //Usar ID 1, si es necesario, para obtener el ID del cliente
                rv.setPrecioAcordado((BigDecimal) r[3]);
                rv.setMontoSeparacion((BigDecimal) r[4]);
                rv.setFechaEntregaPactada(r[5] != null ? java.sql.Date.valueOf(r[5].toString()).toLocalDate() : null);
                rv.setNombreCliente((String) r[6]);
                rv.setPlacaVehiculo((String) r[7]);
                rv.setNombreModalidad((String) r[8]);
                rv.setNombreSucursalEntrega((String) r[9]);
                
               
                rv.setTipoReserva((String) r[2]); 
                
                lista.add(rv);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public void registrarReserva(ReservaVenta rv, int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_registrar_reserva_venta");
            sp.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(2, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(3, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(4, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(5, BigDecimal.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(6, BigDecimal.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(7, LocalDate.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(8, Integer.class, ParameterMode.IN);

            sp.setParameter(1, rv.getClienteId());
            sp.setParameter(2, rv.getVehiculoId());
            sp.setParameter(3, rv.getSucursalEntregaId());
            sp.setParameter(4, rv.getModalidadCompraId());
            sp.setParameter(5, rv.getPrecioAcordado());
            sp.setParameter(6, rv.getMontoSeparacion());
            sp.setParameter(7, rv.getFechaEntregaPactada());
            sp.setParameter(8, trabajadorId); 

            sp.execute();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
    @Override
    public void cancelarReserva(int reservaId, int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_cancelar_reserva");
            sp.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(2, Integer.class, ParameterMode.IN);
            sp.setParameter(1, reservaId);
            sp.setParameter(2, trabajadorId);
            sp.execute();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void liquidarVenta(int reservaId, int trabajadorId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_liquidar_venta");
            sp.registerStoredProcedureParameter(1, Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter(2, Integer.class, ParameterMode.IN);
            sp.setParameter(1, reservaId);
            sp.setParameter(2, trabajadorId);
            sp.execute();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}