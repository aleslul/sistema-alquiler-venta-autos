package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "Reserva_Seguro")
@IdClass(ReservaSeguro.ReservaSeguroId.class)
public class ReservaSeguro implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "Reserva_ID")
    private int reservaId;

    @Id
    @Column(name = "Seguro_ID")
    private int seguroId;

    @Column(name = "Costo_Aplicado", precision = 10, scale = 2, nullable = false)
    private BigDecimal costoAplicado;

    @Transient
    private String nombreSeguro;

    public ReservaSeguro() {}

    public int getReservaId() { return reservaId; }
    public void setReservaId(int reservaId) { this.reservaId = reservaId; }

    public int getSeguroId() { return seguroId; }
    public void setSeguroId(int seguroId) { this.seguroId = seguroId; }

    public BigDecimal getCostoAplicado() { return costoAplicado; }
    public void setCostoAplicado(BigDecimal costoAplicado) { this.costoAplicado = costoAplicado; }

    public String getNombreSeguro() { return nombreSeguro; }
    public void setNombreSeguro(String nombreSeguro) { this.nombreSeguro = nombreSeguro; }

    public static class ReservaSeguroId implements Serializable {
        private int reservaId;
        private int seguroId;

        public ReservaSeguroId() {}

        public ReservaSeguroId(int reservaId, int seguroId) {
            this.reservaId = reservaId;
            this.seguroId = seguroId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ReservaSeguroId that)) return false;
            return reservaId == that.reservaId && seguroId == that.seguroId;
        }

        @Override
        public int hashCode() {
            return Objects.hash(reservaId, seguroId);
        }
    }
}