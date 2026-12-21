package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.VehiculoAlquiler;
import com.becerra.alquilerventa.modelo.VehiculoVenta;

import java.time.LocalDateTime;
import java.util.List;

public interface CatalogoDAO {

    List<VehiculoAlquiler> buscarAlquiler(
            Integer sucursalId,
            LocalDateTime fechaRecogida,
            LocalDateTime fechaDevolucion,
            Integer categoriaId,
            Integer tipoTransmisionId,
            Integer tipoCombustibleId
    );

    List<VehiculoVenta> buscarVenta(
            Integer sucursalId,
            Integer categoriaId,
            Integer marcaId,
            Integer condicionVehiculoId,
            Integer tipoTransmisionId,
            Integer tipoCombustibleId
    );
}