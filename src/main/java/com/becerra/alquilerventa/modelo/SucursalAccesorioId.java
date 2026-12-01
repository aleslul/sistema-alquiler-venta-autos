package com.becerra.alquilerventa.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class SucursalAccesorioId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "Sucursal_ID")
    private int sucursalId;

    @Column(name = "Accesorio_ID")
    private int accesorioId;

    public SucursalAccesorioId() {}

    public SucursalAccesorioId(int sucursalId, int accesorioId) {
        this.sucursalId = sucursalId;
        this.accesorioId = accesorioId;
    }

    public int getSucursalId() { return sucursalId; }
    public void setSucursalId(int sucursalId) { this.sucursalId = sucursalId; }
    public int getAccesorioId() { return accesorioId; }
    public void setAccesorioId(int accesorioId) { this.accesorioId = accesorioId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SucursalAccesorioId that)) return false;
        return sucursalId == that.sucursalId && accesorioId == that.accesorioId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sucursalId, accesorioId);
    }
}