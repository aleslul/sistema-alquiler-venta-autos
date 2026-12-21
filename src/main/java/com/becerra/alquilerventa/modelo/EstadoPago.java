package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Estado_Pago")
public class EstadoPago implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Estado_Pago_ID")
    private int estadoPagoId;

    @Column(name = "Nombre", length = 50, nullable = false, unique = true)
    private String nombre;

    public EstadoPago() {}

    public EstadoPago(int estadoPagoId, String nombre) {
        this.estadoPagoId = estadoPagoId;
        this.nombre = nombre;
    }

    public int getEstadoPagoId() { return estadoPagoId; }
    public void setEstadoPagoId(int estadoPagoId) { this.estadoPagoId = estadoPagoId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
