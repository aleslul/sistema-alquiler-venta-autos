package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.ReservaVenta;
import com.becerra.alquilerventa.util.Pagina;
import java.util.List;

public interface ReservaVentaDAO {
    List<ReservaVenta> listar();
    Pagina<ReservaVenta> listarPaginado(String q, String estado, int pagina, int tamano);
    ReservaVenta obtenerPorId(int reservaId);
    List<Object[]> detalleTransacciones(int reservaId);
    void registrarReserva(ReservaVenta reserva, int trabajadorId);
    void cancelarReserva(int reservaId, int trabajadorId);
    void liquidarVenta(int reservaId, int trabajadorId);
}
