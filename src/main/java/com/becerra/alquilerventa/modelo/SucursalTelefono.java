package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Sucursal_Telefono")
public class SucursalTelefono implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Telefono_ID")
    private int telefonoId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "Sucursal_ID", nullable = false)
    private Sucursal sucursal;

    @Column(name = "Tipo_Telefono_ID", nullable = false)
    private int tipoTelefonoId;

    @Column(name = "Telefono", length = 20, nullable = false)
    private String telefono;

    @Transient
    private String nombreTipoTelefono;

    public SucursalTelefono() {}

    public SucursalTelefono(int telefonoId, int sucursalId, int tipoTelefonoId, String telefono) {
        this.telefonoId = telefonoId;
        this.setSucursalId(sucursalId);
        this.tipoTelefonoId = tipoTelefonoId;
        this.telefono = telefono;
    }

    public int getTelefonoId() { return telefonoId; }
    public void setTelefonoId(int telefonoId) { this.telefonoId = telefonoId; }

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

    public int getTipoTelefonoId() { return tipoTelefonoId; }
    public void setTipoTelefonoId(int tipoTelefonoId) { this.tipoTelefonoId = tipoTelefonoId; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getNombreTipoTelefono() { return nombreTipoTelefono; }
    public void setNombreTipoTelefono(String nombreTipoTelefono) { this.nombreTipoTelefono = nombreTipoTelefono; }
}