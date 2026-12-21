package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.*;
import java.sql.SQLException;
import java.util.List;

public interface SucursalDAO {
    List<Sucursal> listar() throws SQLException;
    Sucursal obtenerPorId(int id) throws SQLException;
    void insertar(Sucursal s) throws SQLException;
    void insertar(Sucursal s, List<SucursalTelefono> telefonos, List<SucursalCorreo> correos) throws SQLException;
    void actualizar(Sucursal s) throws SQLException;
    void actualizar(Sucursal s, List<SucursalTelefono> telefonos, List<SucursalCorreo> correos) throws SQLException;
    void eliminar(int id) throws SQLException;

    List<Empresa> listarEmpresas() throws SQLException;
    List<EstadoSucursal> listarEstadosSucursal() throws SQLException;

    List<SucursalTelefono> listarTelefonos(int sucursalId) throws SQLException;
    void insertarTelefono(SucursalTelefono t) throws SQLException;
    void eliminarTelefono(int telefonoId) throws SQLException;
    List<TipoTelefono> listarTiposTelefono() throws SQLException;

    List<SucursalCorreo> listarCorreos(int sucursalId) throws SQLException;
    void insertarCorreo(SucursalCorreo c) throws SQLException;
    void eliminarCorreo(int correoId) throws SQLException;
    List<TipoArea> listarTiposArea() throws SQLException;
}