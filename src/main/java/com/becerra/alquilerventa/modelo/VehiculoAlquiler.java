package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Vehiculo_Alquiler")
@PrimaryKeyJoinColumn(name = "Vehiculo_ID")
public class VehiculoAlquiler extends Vehiculo {

    private static final long serialVersionUID = 1L;

    @Column(name = "Tarifa_Diaria_Especifica", precision = 10, scale = 2)
    private BigDecimal tarifaDiariaEspecifica;

    @Column(name = "Deposito_Garantia_Base", precision = 10, scale = 2, nullable = false)
    private BigDecimal depositoGarantiaBase;

    public VehiculoAlquiler() {
        setModalidad(MODALIDAD_ALQUILER);
    }

    @Override
    public BigDecimal getTarifaDiariaEspecifica() { return tarifaDiariaEspecifica; }
    public void setTarifaDiariaEspecifica(BigDecimal tarifaDiariaEspecifica) {
        this.tarifaDiariaEspecifica = tarifaDiariaEspecifica;
    }

    @Override
    public BigDecimal getDepositoGarantiaBase() { return depositoGarantiaBase; }
    public void setDepositoGarantiaBase(BigDecimal depositoGarantiaBase) {
        this.depositoGarantiaBase = depositoGarantiaBase;
    }
}