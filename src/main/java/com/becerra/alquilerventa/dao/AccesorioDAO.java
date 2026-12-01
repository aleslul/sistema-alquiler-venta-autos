package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Accesorio;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.SucursalAccesorio;
import com.becerra.alquilerventa.modelo.TipoCobro;
import java.sql.SQLException;
import java.util.List;

public interface AccesorioDAO {
    List<Accesorio> listar() throws SQLException;
    Accesorio obtenerPorId(int id) throws SQLException;
    void insertar(Accesorio a) throws SQLException;
    void actualizar(Accesorio a) throws SQLException;
    void eliminar(int id) throws SQLException;
    List<TipoCobro> listarTiposCobro() throws SQLException;

    // Stock por sucursal
    List<SucursalAccesorio> listarStockPorSucursal(int sucursalId) throws SQLException;
    void guardarStock(SucursalAccesorio sa) throws SQLException;
    void eliminarStock(int sucursalId, int accesorioId) throws SQLException;
    List<Sucursal> listarSucursales() throws SQLException;
}