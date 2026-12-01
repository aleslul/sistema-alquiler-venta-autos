package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.AccesorioDisponible;
import com.becerra.alquilerventa.modelo.ReservaAlquiler;
import com.becerra.alquilerventa.modelo.VehiculoDisponible;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservaAlquilerDAO {
    List<ReservaAlquiler> listar();
    ReservaAlquiler obtener(int reservaId);

    List<VehiculoDisponible> vehiculosDisponibles(int sucursalId, LocalDateTime desde, LocalDateTime hasta);
    List<AccesorioDisponible> accesoriosDisponibles(int sucursalId, LocalDateTime desde, LocalDateTime hasta);

    int registrar(ReservaAlquiler reserva, String vehiculosJson, String accesoriosJson, int seguroId, int trabajadorId);
    void cancelarReserva(int reservaId, int trabajadorId);

    List<Object[]> listarClientes();
    List<Object[]> listarSucursales();
    List<Object[]> listarSeguros();

    List<Object[]> detalleVehiculos(int reservaId);
    List<Object[]> detalleAccesorios(int reservaId);
    List<Object[]> detalleSeguro(int reservaId);
    List<Object[]> detalleTransacciones(int reservaId);
}
