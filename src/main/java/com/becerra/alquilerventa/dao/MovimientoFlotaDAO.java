package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.MovimientoFlota;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.TipoMovimiento;
import java.util.List;

public interface MovimientoFlotaDAO {
    List<MovimientoFlota> listar(int sucursalId, int vehiculoId);
    void registrar(MovimientoFlota movimiento, boolean actualizarSucursalVehiculo);

    List<TipoMovimiento> listarTiposMovimiento();
    List<Sucursal> listarSucursales();
    List<OpcionCombo> listarVehiculosCombo();
    List<OpcionCombo> listarTrabajadoresCombo();

    record OpcionCombo(int id, String etiqueta) {}
}
