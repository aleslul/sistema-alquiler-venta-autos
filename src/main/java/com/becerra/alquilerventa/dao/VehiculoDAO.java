package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.*;
import java.util.List;

public interface VehiculoDAO {
    List<Vehiculo> listar();
    Vehiculo obtenerPorId(int id);
    boolean existePlaca(String placa, int idExcluir);
    void insertar(Vehiculo v);
    void actualizar(Vehiculo v);
    void cambiarEstado(int id, int nuevoEstadoId);

    // Combos propios de Vehículo (Categoría, Marca y Modelo se reutilizan desde sus propios DAOs)
    List<EstadoVehiculo> listarEstadosVehiculo();
    List<TipoTransmision> listarTiposTransmision();
    List<TipoCombustible> listarTiposCombustible();
    List<CondicionVehiculo> listarCondicionesVehiculo();
    List<Sucursal> listarSucursalesActivas();
}