package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.*;
import java.util.List;

public interface VehiculoDAO {
    List<Vehiculo> listar();
    Vehiculo obtenerPorId(int id);
    boolean existePlaca(String placa, int idExcluir);
    boolean existeIdentificador(String identificador, int idExcluir);
    void insertar(Vehiculo v);
    void actualizar(Vehiculo v);
    void cambiarEstado(int id, int nuevoEstadoId);

    // Combos propios de Vehículo (Categoría, Marca y Modelo se reutilizan desde sus propios DAOs)
    List<EstadoVehiculo> listarEstadosVehiculo();
    List<TipoTransmision> listarTiposTransmision();
    List<TipoCombustible> listarTiposCombustible();
    List<CondicionVehiculo> listarCondicionesVehiculo();
    List<Sucursal> listarSucursalesActivas();

    // Galería de imágenes del vehículo
    List<VehiculoImagen> listarImagenes(int vehiculoId);
    VehiculoImagen insertarImagen(VehiculoImagen imagen);
    void marcarImagenPrincipal(int vehiculoId, int vehiculoImagenId);
    void reordenarImagen(int vehiculoId, int vehiculoImagenId, String direccion);
    String eliminarImagen(int vehiculoId, int vehiculoImagenId);
}