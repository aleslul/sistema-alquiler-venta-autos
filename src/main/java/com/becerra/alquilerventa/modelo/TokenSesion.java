package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Token_Sesion")
public class TokenSesion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Token_Sesion_ID")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "Persona_ID", nullable = false)
    private Persona persona;

    @Column(name = "JTI", nullable = false, unique = true, length = 36)
    private String jti;

    @Column(name = "Fecha_Emision", nullable = false)
    private LocalDateTime fechaEmision;

    @Column(name = "Fecha_Expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    @Column(name = "IP", length = 45)
    private String ip;

    @Column(name = "Agente_Usuario", length = 255)
    private String agenteUsuario;

    @Column(name = "Revocado", nullable = false)
    private Boolean revocado = Boolean.FALSE;

    @Column(name = "Fecha_Revocacion")
    private LocalDateTime fechaRevocacion;

    public TokenSesion() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Persona getPersona() { return persona; }
    public void setPersona(Persona persona) { this.persona = persona; }
    public String getJti() { return jti; }
    public void setJti(String jti) { this.jti = jti; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) { this.fechaEmision = fechaEmision; }
    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public String getAgenteUsuario() { return agenteUsuario; }
    public void setAgenteUsuario(String agenteUsuario) { this.agenteUsuario = agenteUsuario; }
    public Boolean getRevocado() { return revocado; }
    public void setRevocado(Boolean revocado) { this.revocado = revocado; }
    public LocalDateTime getFechaRevocacion() { return fechaRevocacion; }
    public void setFechaRevocacion(LocalDateTime fechaRevocacion) { this.fechaRevocacion = fechaRevocacion; }
}