package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Cargo;
import com.becerra.alquilerventa.modelo.DirectorioEmpresa;
import com.becerra.alquilerventa.modelo.Empresa;
import java.util.List;

public interface EmpresaDAO {
    List<Empresa> listar();
    Empresa obtenerPorId(int id);
    void insertar(Empresa e);
    void actualizar(Empresa e);
    void eliminar(int id);

    // Directorio de Empresa y catálogo de Cargos
    List<DirectorioEmpresa> listarDirectorio(int empresaId);
    void insertarMiembro(DirectorioEmpresa miembro);
    void eliminarMiembro(int miembroId);
    List<Cargo> listarCargos();
}
