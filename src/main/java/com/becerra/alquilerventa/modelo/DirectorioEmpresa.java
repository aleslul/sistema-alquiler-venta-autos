package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Directorio_Empresa")
public class DirectorioEmpresa implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Miembro_ID")
    private int miembroId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "Empresa_ID", nullable = false)
    private Empresa empresa;

    @Column(name = "Cargo_ID", nullable = false)
    private int cargoId;

    @Column(name = "Nombres", length = 100, nullable = false)
    private String nombres;

    @Column(name = "Apellidos", length = 100, nullable = false)
    private String apellidos;

    @Column(name = "Foto_URL", length = 255)
    private String fotoUrl;

    @Column(name = "Correo_Corporativo", length = 100)
    private String correoCorporativo;

    @Column(name = "Orden_Jerarquico", nullable = false)
    private int ordenJerarquico = 1;

    @Transient
    private String nombreCargo;

    public DirectorioEmpresa() {}

    public DirectorioEmpresa(int miembroId, int empresaId, int cargoId, String nombres,
                             String apellidos, String fotoUrl, String correoCorporativo,
                             int ordenJerarquico) {
        this.miembroId = miembroId;
        this.setEmpresaId(empresaId);
        this.cargoId = cargoId;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fotoUrl = fotoUrl;
        this.correoCorporativo = correoCorporativo;
        this.ordenJerarquico = ordenJerarquico;
    }

    public int getMiembroId() { return miembroId; }
    public void setMiembroId(int miembroId) { this.miembroId = miembroId; }

    public Empresa getEmpresa() { return empresa; }
    public void setEmpresa(Empresa empresa) { this.empresa = empresa; }

    public int getEmpresaId() {
        return empresa != null ? empresa.getEmpresaId() : 0;
    }

    public void setEmpresaId(int empresaId) {
        if (this.empresa == null) {
            this.empresa = new Empresa();
        }
        this.empresa.setEmpresaId(empresaId);
    }

    public int getCargoId() { return cargoId; }
    public void setCargoId(int cargoId) { this.cargoId = cargoId; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

    public String getCorreoCorporativo() { return correoCorporativo; }
    public void setCorreoCorporativo(String correoCorporativo) { this.correoCorporativo = correoCorporativo; }

    public int getOrdenJerarquico() { return ordenJerarquico; }
    public void setOrdenJerarquico(int ordenJerarquico) { this.ordenJerarquico = ordenJerarquico; }

    public String getNombreCargo() { return nombreCargo; }
    public void setNombreCargo(String nombreCargo) { this.nombreCargo = nombreCargo; }
}