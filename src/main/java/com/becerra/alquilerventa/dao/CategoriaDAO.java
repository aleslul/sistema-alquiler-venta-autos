package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Categoria;
import com.becerra.alquilerventa.modelo.EstadoCategoria;
import java.util.List;

public interface CategoriaDAO {
    List<Categoria> listar();
    List<Categoria> listarActivas();
    Categoria obtenerPorId(int id);
    boolean existeNombre(String nombre, int idExcluir);
    void insertar(Categoria c);
    void actualizar(Categoria c);
    void cambiarEstado(int id, int nuevoEstadoId);

    List<EstadoCategoria> listarEstados();
}