package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "Incidencia_Evidencia")
public class IncidenciaEvidencia implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Incidencia_Evidencia_ID")
    private int incidenciaEvidenciaId;

    @Column(name = "Incidencia_ID", nullable = false)
    private int incidenciaId;

    @Column(name = "Url", length = 500, nullable = false)
    private String url;

    @Column(name = "Public_Id", length = 255)
    private String publicId;

    @Column(name = "Fecha_Registro", nullable = false)
    private LocalDateTime fechaRegistro;

    public IncidenciaEvidencia() {}

    public IncidenciaEvidencia(int incidenciaId, String url, String publicId) {
        this.incidenciaId = incidenciaId;
        this.url = url;
        this.publicId = publicId;
    }

    public int getIncidenciaEvidenciaId() { return incidenciaEvidenciaId; }
    public void setIncidenciaEvidenciaId(int incidenciaEvidenciaId) { this.incidenciaEvidenciaId = incidenciaEvidenciaId; }

    public int getIncidenciaId() { return incidenciaId; }
    public void setIncidenciaId(int incidenciaId) { this.incidenciaId = incidenciaId; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getPublicId() { return publicId; }
    public void setPublicId(String publicId) { this.publicId = publicId; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
