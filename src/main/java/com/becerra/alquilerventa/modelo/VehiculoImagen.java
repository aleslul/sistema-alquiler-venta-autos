package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "Vehiculo_Imagen")
public class VehiculoImagen implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Vehiculo_Imagen_ID")
    private int vehiculoImagenId;

    @Column(name = "Vehiculo_ID", nullable = false)
    private int vehiculoId;

    @Column(name = "Url", length = 500, nullable = false)
    private String url;

    @Column(name = "Public_Id", length = 255)
    private String publicId;

    @Column(name = "Es_Principal", nullable = false)
    private boolean esPrincipal;

    @Column(name = "Orden", nullable = false)
    private int orden = 1;

    @Column(name = "Fecha_Registro", nullable = false)
    private LocalDateTime fechaRegistro;

    public VehiculoImagen() {}

    public VehiculoImagen(int vehiculoId, String url, String publicId, boolean esPrincipal, int orden) {
        this.vehiculoId = vehiculoId;
        this.url = url;
        this.publicId = publicId;
        this.esPrincipal = esPrincipal;
        this.orden = orden;
    }

    public int getVehiculoImagenId() { return vehiculoImagenId; }
    public void setVehiculoImagenId(int vehiculoImagenId) { this.vehiculoImagenId = vehiculoImagenId; }

    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int vehiculoId) { this.vehiculoId = vehiculoId; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getPublicId() { return publicId; }
    public void setPublicId(String publicId) { this.publicId = publicId; }

    public boolean isEsPrincipal() { return esPrincipal; }
    public void setEsPrincipal(boolean esPrincipal) { this.esPrincipal = esPrincipal; }

    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
