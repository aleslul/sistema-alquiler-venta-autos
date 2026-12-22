package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.*;
import java.util.List;

public interface SucursalDAO {
    List<Sucursal> listar();
    Sucursal obtenerPorId(int id);
    void insertar(Sucursal s);
    void insertar(Sucursal s, List<SucursalTelefono> telefonos, List<SucursalCorreo> correos);
    void actualizar(Sucursal s);
    void actualizar(Sucursal s, List<SucursalTelefono> telefonos, List<SucursalCorreo> correos);
    void eliminar(int id);

    List<Empresa> listarEmpresas();
    List<EstadoSucursal> listarEstadosSucursal();

    List<SucursalTelefono> listarTelefonos(int sucursalId);
    void insertarTelefono(SucursalTelefono t);
    void eliminarTelefono(int telefonoId);
    List<TipoTelefono> listarTiposTelefono();

    List<SucursalCorreo> listarCorreos(int sucursalId);
    void insertarCorreo(SucursalCorreo c);
    void eliminarCorreo(int correoId);
    List<TipoArea> listarTiposArea();
}
