package com.becerra.alquilerventa.dao;

import java.math.BigDecimal;
import java.util.List;

public interface BuscadorDAO {

    record ClienteOpcion(
            String id,
            String texto,
            String detalle
    ) {}

    record VehiculoVentaOpcion(
            String id,
            String texto,
            String detalle,
            BigDecimal precioVenta,
            String marca,
            String modelo,
            int anio,
            String condicion,
            int kilometraje,
            String combustible,
            String transmision,
            int garantiaMeses,
            String identificador
    ) {}

    List<ClienteOpcion> buscarClientesActivos(String q, int limite);
    ClienteOpcion obtenerClienteActivoPorId(int clienteId);

    List<VehiculoVentaOpcion> buscarVehiculosVentaDisponibles(String q, int limite);
    VehiculoVentaOpcion obtenerVehiculoVentaDisponiblePorId(int vehiculoId);
}
