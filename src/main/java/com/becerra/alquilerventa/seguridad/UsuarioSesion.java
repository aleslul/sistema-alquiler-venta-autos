package com.becerra.alquilerventa.seguridad;

import java.util.Date;

public class UsuarioSesion {
    private final Integer id;
    private final String correo;
    private final String nombre;
    private final String rol;
    private final String jti;
    private final Date expira;

    public UsuarioSesion(Integer id, String correo, String nombre, String rol, String jti, Date expira) {
        this.id = id;
        this.correo = correo;
        this.nombre = nombre;
        this.rol = rol;
        this.jti = jti;
        this.expira = expira;
    }

    public boolean isAdmin() {
        return "Administrador".equalsIgnoreCase(rol);
    }

    public Integer getId() { return id; }
    public String getCorreo() { return correo; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
    public String getJti() { return jti; }
    public Date getExpira() { return expira; }
}