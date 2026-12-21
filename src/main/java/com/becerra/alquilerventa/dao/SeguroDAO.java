package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.ReservaSeguro;
import com.becerra.alquilerventa.modelo.Seguro;
import java.sql.SQLException;
import java.util.List;

public interface SeguroDAO {
    List<Seguro> listar() throws SQLException;
    Seguro obtenerPorId(int id) throws SQLException;
    void insertar(Seguro s) throws SQLException;
    void actualizar(Seguro s) throws SQLException;
    void eliminar(int id) throws SQLException;

    List<ReservaSeguro> listarAsignacionesPorReserva(int reservaId) throws SQLException;
}