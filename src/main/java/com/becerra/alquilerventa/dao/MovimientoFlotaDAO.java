package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.MovimientoFlota;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.TipoMovimiento;
import java.sql.SQLException;
import java.util.List;

public interface MovimientoFlotaDAO {
    List<MovimientoFlota> listar(int sucursalId, int vehiculoId) throws SQLException;
    void registrar(MovimientoFlota movimiento, boolean actualizarSucursalVehiculo) throws SQLException;

    List<TipoMovimiento> listarTiposMovimiento() throws SQLException;
    List<Sucursal> listarSucursales() throws SQLException;
    List<OpcionCombo> listarVehiculosCombo() throws SQLException;
    List<OpcionCombo> listarTrabajadoresCombo() throws SQLException;

    record OpcionCombo(int id, String etiqueta) {}
}