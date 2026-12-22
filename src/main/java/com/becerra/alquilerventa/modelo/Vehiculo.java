package com.becerra.alquilerventa.modelo;

import com.becerra.alquilerventa.servicio.ReglasNegocioServicio;
import com.becerra.alquilerventa.util.CloudinaryService;
import com.becerra.alquilerventa.util.IdCodec;
import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Vehiculo")
@Inheritance(strategy = InheritanceType.JOINED)
public class Vehiculo implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String MODALIDAD_ALQUILER = "Alquiler";
    public static final String MODALIDAD_VENTA    = "Venta";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Vehiculo_ID")
    private int vehiculoId;

    @Column(name = "Categoria_ID", nullable = false)
    private int categoriaId;

    @Column(name = "Modelo_ID", nullable = false)
    private int modeloId;

    @Column(name = "Estado_Vehiculo_ID", nullable = false)
    private int estadoVehiculoId = 1; // 1 = Disponible por defecto

    @Column(name = "Tipo_Transmision_ID", nullable = false)
    private int tipoTransmisionId;

    @Column(name = "Tipo_Combustible_ID", nullable = false)
    private int tipoCombustibleId;

    @Column(name = "Sucursal_Actual_ID", nullable = false)
    private int sucursalActualId;

    @Column(name = "Placa", length = 20, nullable = true)
    private String placa;

    @Column(name = "Identificador", length = 17, nullable = false, unique = true)
    private String identificador;

    @Column(name = "Capacidad_Maletero_Litros", nullable = false)
    private int capacidadMaleteroLitros;

    @Column(name = "Anio", nullable = false)
    private int anio;

    @Column(name = "Kilometraje_Actual", nullable = false)
    private int kilometrajeActual;

    @Column(name = "Num_Pasajeros", nullable = false)
    private int numPasajeros;

    @Column(name = "Num_Puertas", nullable = false)
    private int numPuertas;

    @Column(name = "Aire_Acondicionado", nullable = false)
    private boolean aireAcondicionado = true;

    @Column(name = "Modalidad", length = 20, nullable = false)
    private String modalidad;

    // ===== Campos @Transient (provienen de JOINs en los SP, no son columnas de Vehiculo) =====
    @Transient
    private int marcaId;

    @Transient
    private String nombreCategoria;

    @Transient
    private String nombreMarca;

    @Transient
    private String nombreModelo;

    @Transient
    private String nombreEstado;

    @Transient
    private String nombreTransmision;

    @Transient
    private String nombreCombustible;

    @Transient
    private String nombreSucursal;

    @Transient
    private String imagenPrincipalUrl;

    @Transient
    private List<VehiculoImagen> imagenes = new ArrayList<>();

    public Vehiculo() {}

    
    public boolean isInactivo() {
        return ReglasNegocioServicio.esEstadoInactivo(nombreEstado);
    }

    /**
     * Solo se permite editar o desactivar en Disponible, En revisión o Mantenimiento.
     */
    public boolean isEditable() {
        return esEstadoOperativoEditable(nombreEstado);
    }

    public static boolean esEstadoOperativoEditable(String nombreEstado) {
        return ReglasNegocioServicio.esEstadoOperativoEditable(nombreEstado);
    }

    public boolean isAlquiler() {
        return MODALIDAD_ALQUILER.equalsIgnoreCase(modalidad);
    }

    public boolean isVenta() {
        return MODALIDAD_VENTA.equalsIgnoreCase(modalidad);
    }

    public String getToken() {
        return vehiculoId > 0 ? IdCodec.encode(IdCodec.ENTIDAD_VEHICULO, vehiculoId) : "";
    }

    // ===== Getters polimórficos =====
    public BigDecimal getTarifaDiariaEspecifica() { return null; }
    public BigDecimal getDepositoGarantiaBase()   { return null; }
    public Integer getCondicionVehiculoId()       { return null; }
    public String getNombreCondicion()            { return null; }
    public BigDecimal getPrecioVenta()            { return null; }
    public Integer getMesesGarantia()             { return null; }

    // ===== Getters y Setters =====
    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int vehiculoId) { this.vehiculoId = vehiculoId; }

    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }

    public int getModeloId() { return modeloId; }
    public void setModeloId(int modeloId) { this.modeloId = modeloId; }

    public int getEstadoVehiculoId() { return estadoVehiculoId; }
    public void setEstadoVehiculoId(int estadoVehiculoId) { this.estadoVehiculoId = estadoVehiculoId; }

    public int getTipoTransmisionId() { return tipoTransmisionId; }
    public void setTipoTransmisionId(int tipoTransmisionId) { this.tipoTransmisionId = tipoTransmisionId; }

    public int getTipoCombustibleId() { return tipoCombustibleId; }
    public void setTipoCombustibleId(int tipoCombustibleId) { this.tipoCombustibleId = tipoCombustibleId; }

    public int getSucursalActualId() { return sucursalActualId; }
    public void setSucursalActualId(int sucursalActualId) { this.sucursalActualId = sucursalActualId; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getIdentificador() { return identificador; }
    public void setIdentificador(String identificador) { this.identificador = identificador; }

    public int getCapacidadMaleteroLitros() { return capacidadMaleteroLitros; }
    public void setCapacidadMaleteroLitros(int capacidadMaleteroLitros) { this.capacidadMaleteroLitros = capacidadMaleteroLitros; }

    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }

    public int getKilometrajeActual() { return kilometrajeActual; }
    public void setKilometrajeActual(int kilometrajeActual) { this.kilometrajeActual = kilometrajeActual; }

    public int getNumPasajeros() { return numPasajeros; }
    public void setNumPasajeros(int numPasajeros) { this.numPasajeros = numPasajeros; }

    public int getNumPuertas() { return numPuertas; }
    public void setNumPuertas(int numPuertas) { this.numPuertas = numPuertas; }

    public boolean isAireAcondicionado() { return aireAcondicionado; }
    public void setAireAcondicionado(boolean aireAcondicionado) { this.aireAcondicionado = aireAcondicionado; }

    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    public int getMarcaId() { return marcaId; }
    public void setMarcaId(int marcaId) { this.marcaId = marcaId; }

    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }

    public String getNombreMarca() { return nombreMarca; }
    public void setNombreMarca(String nombreMarca) { this.nombreMarca = nombreMarca; }

    public String getNombreModelo() { return nombreModelo; }
    public void setNombreModelo(String nombreModelo) { this.nombreModelo = nombreModelo; }

    public String getNombreEstado() { return nombreEstado; }
    public void setNombreEstado(String nombreEstado) { this.nombreEstado = nombreEstado; }

    public String getNombreTransmision() { return nombreTransmision; }
    public void setNombreTransmision(String nombreTransmision) { this.nombreTransmision = nombreTransmision; }

    public String getNombreCombustible() { return nombreCombustible; }
    public void setNombreCombustible(String nombreCombustible) { this.nombreCombustible = nombreCombustible; }

    public String getNombreSucursal() { return nombreSucursal; }
    public void setNombreSucursal(String nombreSucursal) { this.nombreSucursal = nombreSucursal; }

    public String getImagenPrincipalUrl() { return imagenPrincipalUrl; }
    public void setImagenPrincipalUrl(String imagenPrincipalUrl) { this.imagenPrincipalUrl = imagenPrincipalUrl; }

    public String getImagenPrincipalTarjetaUrl() {
        return CloudinaryService.urlOptimizadaTarjeta(imagenPrincipalUrl);
    }

    public List<VehiculoImagen> getImagenes() { return imagenes; }
    public void setImagenes(List<VehiculoImagen> imagenes) {
        this.imagenes = (imagenes == null) ? new ArrayList<>() : imagenes;
    }
}