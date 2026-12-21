package com.becerra.alquilerventa.dao;

import com.becerra.alquilerventa.modelo.Persona;
import com.becerra.alquilerventa.modelo.RolTrabajador;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.TipoDocumento;
import com.becerra.alquilerventa.util.Pagina;
import java.util.List;

public interface PersonaDAO {
    List<Persona> listar();
    Pagina<Persona> listarPaginado(String q, String estado, String grupo, String subtipo, int pagina, int tamano);
    Persona obtenerPorId(int id);
    Persona buscarParaLogin(String correo);
    void registrarAcceso(int idPersona);
    void insertar(Persona p);
    void actualizar(Persona p);
    void eliminar(int id);

    List<TipoDocumento> listarTiposDocumento();
    List<RolTrabajador> listarRolesTrabajador();
    List<Sucursal> listarSucursales();
}