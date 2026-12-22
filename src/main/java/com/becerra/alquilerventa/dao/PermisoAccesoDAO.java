package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.PermisoAcceso;
import java.util.List;

public interface PermisoAccesoDAO {

    List<PermisoAcceso> listarTodos();
    List<PermisoAcceso> listarVigentes();
    int guardar(PermisoAcceso permiso);
    void revocar(int permisoAccesoId);

    List<String> listarRolesDelegables();
    List<TrabajadorOpcion> listarTrabajadoresDelegables();

    record TrabajadorOpcion(int personaId, String codigoEmpleado, String nombreCompleto, String correo, String rol) {}
}
