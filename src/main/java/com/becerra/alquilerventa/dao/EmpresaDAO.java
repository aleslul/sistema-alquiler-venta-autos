package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Cargo;
import com.becerra.alquilerventa.modelo.DirectorioEmpresa;
import com.becerra.alquilerventa.modelo.Empresa;
import java.sql.SQLException;
import java.util.List;

public interface EmpresaDAO {
    List<Empresa> listar() throws SQLException;
    Empresa obtenerPorId(int id) throws SQLException;
    void insertar(Empresa e) throws SQLException;
    void actualizar(Empresa e) throws SQLException;
    void eliminar(int id) throws SQLException;

    // Directorio de Empresa y catálogo de Cargos
    List<DirectorioEmpresa> listarDirectorio(int empresaId) throws SQLException;
    void insertarMiembro(DirectorioEmpresa miembro) throws SQLException;
    void eliminarMiembro(int miembroId) throws SQLException;
    List<Cargo> listarCargos() throws SQLException;
}