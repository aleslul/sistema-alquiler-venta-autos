package com.becerra.alquilerventa.dao.impl;

import com.becerra.alquilerventa.config.JPAUtil;
import com.becerra.alquilerventa.dao.CatalogoDAO;
import com.becerra.alquilerventa.modelo.VehiculoAlquiler;
import com.becerra.alquilerventa.modelo.VehiculoVenta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CatalogoDAOImpl implements CatalogoDAO {

    @Override
    @SuppressWarnings("unchecked")
    public List<VehiculoAlquiler> buscarAlquiler(
            Integer sucursalId,
            LocalDateTime fechaRecogida,
            LocalDateTime fechaDevolucion,
            Integer categoriaId,
            Integer tipoTransmisionId,
            Integer tipoCombustibleId) {

        EntityManager em = JPAUtil.getEntityManager();
        List<VehiculoAlquiler> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_catalogo_buscar_alquiler");
            entrada(sp, 1, Integer.class,   sucursalId);
            entrada(sp, 2, Timestamp.class, fechaRecogida != null ? Timestamp.valueOf(fechaRecogida) : null);
            entrada(sp, 3, Timestamp.class, fechaDevolucion != null ? Timestamp.valueOf(fechaDevolucion) : null);
            entrada(sp, 4, Integer.class,   categoriaId);
            entrada(sp, 5, Integer.class,   tipoTransmisionId);
            entrada(sp, 6, Integer.class,   tipoCombustibleId);

            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                VehiculoAlquiler va = new VehiculoAlquiler();
                va.setVehiculoId(entero(r[0]));
                va.setPlaca(str(r[1]));
                va.setAnio(entero(r[2]));
                va.setKilometrajeActual(entero(r[3]));
                va.setNumPasajeros(entero(r[4]));
                va.setNumPuertas(entero(r[5]));
                va.setAireAcondicionado(logico(r[6]));
                va.setNombreCategoria(str(r[7]));
                va.setCapacidadMaleteroLitros(entero(r[8]));
                va.setNombreMarca(str(r[9]));
                va.setNombreModelo(str(r[10]));
                va.setNombreTransmision(str(r[11]));
                va.setNombreCombustible(str(r[12]));
                va.setSucursalActualId(entero(r[13]));
                va.setNombreSucursal(str(r[14]));
                va.setTarifaDiariaEspecifica(decimalOpcional(r[15])); // Tarifa_Diaria_Efectiva (COALESCE)
                va.setDepositoGarantiaBase(decimalOpcional(r[16]));
                if (r.length > 17) {
                    va.setImagenPrincipalUrl(str(r[17]));
                }
                va.setNombreEstado("Disponible");
                lista.add(va);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<VehiculoVenta> buscarVenta(
            Integer sucursalId,
            Integer categoriaId,
            Integer marcaId,
            Integer condicionVehiculoId,
            Integer tipoTransmisionId,
            Integer tipoCombustibleId) {

        EntityManager em = JPAUtil.getEntityManager();
        List<VehiculoVenta> lista = new ArrayList<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("sp_catalogo_buscar_venta");
            entrada(sp, 1, Integer.class, sucursalId);
            entrada(sp, 2, Integer.class, categoriaId);
            entrada(sp, 3, Integer.class, marcaId);
            entrada(sp, 4, Integer.class, condicionVehiculoId);
            entrada(sp, 5, Integer.class, tipoTransmisionId);
            entrada(sp, 6, Integer.class, tipoCombustibleId);

            List<Object[]> filas = sp.getResultList();
            for (Object[] r : filas) {
                VehiculoVenta vv = new VehiculoVenta();
                vv.setVehiculoId(entero(r[0]));
                vv.setPlaca(str(r[1]));
                vv.setAnio(entero(r[2]));
                vv.setKilometrajeActual(entero(r[3]));
                vv.setNumPasajeros(entero(r[4]));
                vv.setNumPuertas(entero(r[5]));
                vv.setAireAcondicionado(logico(r[6]));
                vv.setNombreCategoria(str(r[7]));
                vv.setNombreMarca(str(r[8]));
                vv.setNombreModelo(str(r[9]));
                vv.setNombreTransmision(str(r[10]));
                vv.setNombreCombustible(str(r[11]));
                vv.setSucursalActualId(entero(r[12]));
                vv.setNombreSucursal(str(r[13]));
                vv.setNombreCondicion(str(r[14]));
                vv.setPrecioVenta(decimalOpcional(r[15]));
                vv.setMesesGarantia(r[16] != null ? entero(r[16]) : 12);
                if (r.length > 17) {
                    vv.setImagenPrincipalUrl(str(r[17]));
                }
                if (r.length > 18) {
                    vv.setCapacidadMaleteroLitros(entero(r[18]));
                }
                vv.setNombreEstado("Disponible");
                lista.add(vv);
            }
            return lista;
        } finally {
            em.close();
        }
    }

    // ===================== MÉTODOS DE APOYO =====================

    private void entrada(StoredProcedureQuery sp, int posicion, Class<?> tipo, Object valor) {
        sp.registerStoredProcedureParameter(posicion, tipo, ParameterMode.IN);
        sp.setParameter(posicion, valor);
    }

    private String str(Object o) {
        return o == null ? null : o.toString();
    }   

    private int entero(Object o) {
        return o == null ? 0 : ((Number) o).intValue();
    }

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