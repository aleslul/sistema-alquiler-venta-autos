package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Marca;
import java.util.List;

public interface MarcaDAO {
    List<Marca> listar();
    List<Marca> listarActivas();
    Marca obtenerPorId(int id);
    boolean existeNombre(String nombre, int idExcluir);
    void insertar(Marca m);
    void actualizar(Marca m);
    void cambiarEstado(int id, boolean activo);
}