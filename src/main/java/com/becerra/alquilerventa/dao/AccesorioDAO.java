package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Accesorio;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.SucursalAccesorio;
import com.becerra.alquilerventa.modelo.TipoCobro;
import java.util.List;

public interface AccesorioDAO {
    List<Accesorio> listar();
    Accesorio obtenerPorId(int id);
    void insertar(Accesorio a);
    void actualizar(Accesorio a);
    void eliminar(int id);
    List<TipoCobro> listarTiposCobro();

    // Stock por sucursal
    List<SucursalAccesorio> listarStockPorSucursal(int sucursalId);
    void guardarStock(SucursalAccesorio sa);
    void eliminarStock(int sucursalId, int accesorioId);
    List<Sucursal> listarSucursales();
}
