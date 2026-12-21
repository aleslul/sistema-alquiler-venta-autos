package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "Sucursal_Accesorio")
@IdClass(SucursalAccesorio.SucursalAccesorioId.class)
public class SucursalAccesorio implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "Sucursal_ID")
    private int sucursalId;

    @Id
    @Column(name = "Accesorio_ID")
    private int accesorioId;

    @Column(name = "Stock_Total", nullable = false)
    private int stockTotal;

    @Column(name = "Stock_Disponible", nullable = false)
    private int stockDisponible;

    @Transient
    private String nombreSucursal;

    @Transient
    private String nombreAccesorio;

    public SucursalAccesorio() {}

    public int getSucursalId() { return sucursalId; }
    public void setSucursalId(int sucursalId) { this.sucursalId = sucursalId; }

    public int getAccesorioId() { return accesorioId; }
    public void setAccesorioId(int accesorioId) { this.accesorioId = accesorioId; }

    public int getStockTotal() { return stockTotal; }
    public void setStockTotal(int stockTotal) { this.stockTotal = stockTotal; }

    public int getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(int stockDisponible) { this.stockDisponible = stockDisponible; }

    public String getNombreSucursal() { return nombreSucursal; }
    public void setNombreSucursal(String nombreSucursal) { this.nombreSucursal = nombreSucursal; }

    public String getNombreAccesorio() { return nombreAccesorio; }
    public void setNombreAccesorio(String nombreAccesorio) { this.nombreAccesorio = nombreAccesorio; }

    public static class SucursalAccesorioId implements Serializable {
        private int sucursalId;
        private int accesorioId;

        public SucursalAccesorioId() {}

        public SucursalAccesorioId(int sucursalId, int accesorioId) {
            this.sucursalId = sucursalId;
            this.accesorioId = accesorioId;
        }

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
}