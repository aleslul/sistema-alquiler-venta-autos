package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.ReservaVenta;
import java.util.List;

public interface ReservaVentaDAO {
    List<ReservaVenta> listar();
    ReservaVenta obtenerPorId(int reservaId);
    List<Object[]> detalleTransacciones(int reservaId);
    void registrarReserva(ReservaVenta reserva, int trabajadorId);
    void cancelarReserva(int reservaId, int trabajadorId);
    void liquidarVenta(int reservaId, int trabajadorId);
}
