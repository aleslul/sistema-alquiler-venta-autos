package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Sucursal_Correo")
public class SucursalCorreo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Correo_ID")
    private int correoId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "Sucursal_ID", nullable = false)
    private Sucursal sucursal;

    @Column(name = "Tipo_Area_ID", nullable = false)
    private int tipoAreaId;

    @Column(name = "Correo", length = 100, nullable = false, unique = true)
    private String correo;

    @Transient
    private String nombreTipoArea;

    public SucursalCorreo() {}

    public SucursalCorreo(int correoId, int sucursalId, int tipoAreaId, String correo) {
        this.correoId = correoId;
        this.setSucursalId(sucursalId);
        this.tipoAreaId = tipoAreaId;
        this.correo = correo;
    }

    public int getCorreoId() { return correoId; }
    public void setCorreoId(int correoId) { this.correoId = correoId; }

    public Sucursal getSucursal() { return sucursal; }
    public void setSucursal(Sucursal sucursal) { this.sucursal = sucursal; }

    public int getSucursalId() {
        return sucursal != null ? sucursal.getSucursalId() : 0;
    }

    public void setSucursalId(int sucursalId) {
        if (this.sucursal == null) {
            this.sucursal = new Sucursal();
        }
        this.sucursal.setSucursalId(sucursalId);
    }

    public int getTipoAreaId() { return tipoAreaId; }
    public void setTipoAreaId(int tipoAreaId) { this.tipoAreaId = tipoAreaId; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getNombreTipoArea() { return nombreTipoArea; }
    public void setNombreTipoArea(String nombreTipoArea) { this.nombreTipoArea = nombreTipoArea; }
}