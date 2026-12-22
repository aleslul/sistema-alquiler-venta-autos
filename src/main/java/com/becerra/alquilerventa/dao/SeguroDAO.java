package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.ReservaSeguro;
import com.becerra.alquilerventa.modelo.Seguro;
import java.util.List;

public interface SeguroDAO {
    List<Seguro> listar();
    Seguro obtenerPorId(int id);
    void insertar(Seguro s);
    void actualizar(Seguro s);
    void eliminar(int id);

    List<ReservaSeguro> listarAsignacionesPorReserva(int reservaId);
}
