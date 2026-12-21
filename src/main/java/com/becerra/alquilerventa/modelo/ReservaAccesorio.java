package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "Reserva_Accesorio")
@IdClass(ReservaAccesorio.ReservaAccesorioId.class)
public class ReservaAccesorio {

    @Id
    @Column(name = "Reserva_ID")
    private int reservaId;

    @Id
    @Column(name = "Accesorio_ID")
    private int accesorioId;

    @Column(name = "Cantidad", nullable = false)
    private int cantidad;

    @Column(name = "Subtotal_Accesorio", nullable = false)
    private BigDecimal subtotalAccesorio;

    public ReservaAccesorio() {}

    public int getReservaId() { return reservaId; }
    public void setReservaId(int reservaId) { this.reservaId = reservaId; }
    public int getAccesorioId() { return accesorioId; }
    public void setAccesorioId(int accesorioId) { this.accesorioId = accesorioId; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public BigDecimal getSubtotalAccesorio() { return subtotalAccesorio; }
    public void setSubtotalAccesorio(BigDecimal subtotalAccesorio) { this.subtotalAccesorio = subtotalAccesorio; }

    // Clase estática para manejar la llave compuesta en JPA
    public static class ReservaAccesorioId implements Serializable {
        private int reservaId;
        private int accesorioId;
        
        public ReservaAccesorioId() {}
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ReservaAccesorioId that = (ReservaAccesorioId) o;
            return reservaId == that.reservaId && accesorioId == that.accesorioId;
        }
        @Override
        public int hashCode() {
            return Objects.hash(reservaId, accesorioId);
        }
    }
}