package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Modelo;
import java.util.List;

public interface ModeloDAO {
    List<Modelo> listar();
    List<Modelo> listarActivos();
    List<Modelo> listarPorMarca(int marcaId);
    Modelo obtenerPorId(int id);
    boolean existeNombre(int marcaId, String nombre, int idExcluir);
    void insertar(Modelo m);
    void actualizar(Modelo m);
    void cambiarEstado(int id, boolean activo);
}