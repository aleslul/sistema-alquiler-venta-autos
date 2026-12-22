package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "Permiso_Acceso")
public class PermisoAcceso implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static final String TIPO_ROL     = "ROL";
    public static final String TIPO_USUARIO = "USUARIO";

    public static final String NIVEL_COMPLETO = "COMPLETO";
    public static final String NIVEL_LECTURA  = "LECTURA";
    public static final String NIVEL_DENEGADO = "DENEGADO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Permiso_Acceso_ID")
    private int permisoAccesoId;

    @Column(name = "Tipo_Objetivo", length = 15, nullable = false)
    private String tipoObjetivo;

    @Column(name = "Rol_Objetivo", length = 50)
    private String rolObjetivo;

    @Column(name = "Persona_ID")
    private Integer personaId;

    @Column(name = "Modulo", length = 40, nullable = false)
    private String modulo;

    @Column(name = "Nivel_Acceso", length = 15, nullable = false)
    private String nivelAcceso;

    @Column(name = "Fecha_Expiracion")
    private LocalDateTime fechaExpiracion;

    @Column(name = "Activo", nullable = false)
    private boolean activo = true;

    @Column(name = "Otorgado_Por_ID")
    private Integer otorgadoPorId;

    @Column(name = "Motivo", length = 255)
    private String motivo;

    @Column(name = "Fecha_Creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    // ===== Campos @Transient para presentación =====
    @Transient private String nombreObjetivo;
    @Transient private String correoObjetivo;
    @Transient private String rolCuenta;
    @Transient private String nombreAdmin;

    public PermisoAcceso() {}

    public boolean isTemporal() {
        return fechaExpiracion != null;
    }

    public boolean isExpirado() {
        return isExpiradoEn(LocalDateTime.now());
    }

    public boolean isExpiradoEn(LocalDateTime momento) {
        return fechaExpiracion != null && !fechaExpiracion.isAfter(momento);
    }

    public boolean isVigenteEn(LocalDateTime momento) {
        return activo && !isExpiradoEn(momento);
    }

    public boolean isVigente() {
        return isVigenteEn(LocalDateTime.now());
    }

    public String getEstadoEtiqueta() {
        if (!activo) return "Revocado";
        if (isExpirado()) return "Expirado";
        return isTemporal() ? "Temporal vigente" : "Permanente";
    }

    public String getFechaExpiracionFormateada() {
        return fechaExpiracion == null ? "Sin vencimiento (hasta cambio manual)" : fechaExpiracion.format(FMT_FECHA);
    }

    public String getFechaCreacionFormateada() {
        return fechaCreacion == null ? "—" : fechaCreacion.format(FMT_FECHA);
    }

    public int getPermisoAccesoId() { return permisoAccesoId; }
    public void setPermisoAccesoId(int permisoAccesoId) { this.permisoAccesoId = permisoAccesoId; }

    public String getTipoObjetivo() { return tipoObjetivo; }
    public void setTipoObjetivo(String tipoObjetivo) { this.tipoObjetivo = tipoObjetivo; }

    public String getRolObjetivo() { return rolObjetivo; }
    public void setRolObjetivo(String rolObjetivo) { this.rolObjetivo = rolObjetivo; }

    public Integer getPersonaId() { return personaId; }
    public void setPersonaId(Integer personaId) { this.personaId = personaId; }

    public String getModulo() { return modulo; }
    public void setModulo(String modulo) { this.modulo = modulo; }

    public String getNivelAcceso() { return nivelAcceso; }
    public void setNivelAcceso(String nivelAcceso) { this.nivelAcceso = nivelAcceso; }

    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public Integer getOtorgadoPorId() { return otorgadoPorId; }
    public void setOtorgadoPorId(Integer otorgadoPorId) { this.otorgadoPorId = otorgadoPorId; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getNombreObjetivo() { return nombreObjetivo; }
    public void setNombreObjetivo(String nombreObjetivo) { this.nombreObjetivo = nombreObjetivo; }

    public String getCorreoObjetivo() { return correoObjetivo; }
    public void setCorreoObjetivo(String correoObjetivo) { this.correoObjetivo = correoObjetivo; }

    public String getRolCuenta() { return rolCuenta; }
    public void setRolCuenta(String rolCuenta) { this.rolCuenta = rolCuenta; }

    public String getNombreAdmin() { return nombreAdmin; }
    public void setNombreAdmin(String nombreAdmin) { this.nombreAdmin = nombreAdmin; }
}
