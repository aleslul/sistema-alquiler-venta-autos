package com.becerra.alquilerventa.modelo;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "Categoria")
public class Categoria implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Categoria_ID")
    private int categoriaId;

    @Column(name = "Estado_Categoria_ID", nullable = false)
    private int estadoCategoriaId = 1; // 1 = Activo por defecto

    @Column(name = "Nombre", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column(name = "Tarifa_Diaria_Base", precision = 10, scale = 2, nullable = false)
    private BigDecimal tarifaDiariaBase;

    @Column(name = "Capacidad_Maletas", nullable = false)
    private int capacidadMaletas;

    @Transient
    private String nombreEstado;

    @Transient
    private int totalVehiculos;

    public Categoria() {}

    public Categoria(int categoriaId, int estadoCategoriaId, String nombre,
                     BigDecimal tarifaDiariaBase, int capacidadMaletas) {
        this.categoriaId = categoriaId;
        this.estadoCategoriaId = estadoCategoriaId;
        this.nombre = nombre;
        this.tarifaDiariaBase = tarifaDiariaBase;
        this.capacidadMaletas = capacidadMaletas;
    }

    // Método de apoyo para el JSP (${cat.activa})
    public boolean isActiva() {
        return "Activo".equalsIgnoreCase(nombreEstado) || estadoCategoriaId == 1;
    }

    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }

    public int getEstadoCategoriaId() { return estadoCategoriaId; }
    public void setEstadoCategoriaId(int estadoCategoriaId) { this.estadoCategoriaId = estadoCategoriaId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getTarifaDiariaBase() { return tarifaDiariaBase; }
    public void setTarifaDiariaBase(BigDecimal tarifaDiariaBase) { this.tarifaDiariaBase = tarifaDiariaBase; }

    public int getCapacidadMaletas() { return capacidadMaletas; }
    public void setCapacidadMaletas(int capacidadMaletas) { this.capacidadMaletas = capacidadMaletas; }

    public String getNombreEstado() { return nombreEstado; }
    public void setNombreEstado(String nombreEstado) { this.nombreEstado = nombreEstado; }

    public int getTotalVehiculos() { return totalVehiculos; }
    public void setTotalVehiculos(int totalVehiculos) { this.totalVehiculos = totalVehiculos; }
}