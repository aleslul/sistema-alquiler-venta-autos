package com.becerra.alquilerventa.servicio;

import com.becerra.alquilerventa.dao.CategoriaDAO;
import com.becerra.alquilerventa.dao.MarcaDAO;
import com.becerra.alquilerventa.dao.VehiculoDAO;
import com.becerra.alquilerventa.dao.impl.CategoriaDAOImpl;
import com.becerra.alquilerventa.dao.impl.MarcaDAOImpl;
import com.becerra.alquilerventa.dao.impl.VehiculoDAOImpl;
import com.becerra.alquilerventa.modelo.Categoria;
import com.becerra.alquilerventa.modelo.CondicionVehiculo;
import com.becerra.alquilerventa.modelo.Marca;
import com.becerra.alquilerventa.modelo.Sucursal;
import com.becerra.alquilerventa.modelo.TipoCombustible;
import com.becerra.alquilerventa.modelo.TipoTransmision;

import java.util.List;
import java.util.function.Supplier;

/**
 * Caché en memoria (TTL 5 minutos) para las listas de solo lectura usadas en los
 * filtros del catálogo público, evitando consultas secuenciales repetidas a BD.
 * Se invalida explícitamente al modificar sucursales, categorías, marcas o modelos.
 */
public final class CatalogoCacheServicio {

    private static final long TTL_MS = 5 * 60_000L;

    private static final VehiculoDAO VEHICULO_DAO   = new VehiculoDAOImpl();
    private static final CategoriaDAO CATEGORIA_DAO = new CategoriaDAOImpl();
    private static final MarcaDAO MARCA_DAO         = new MarcaDAOImpl();

    private static final EntradaCache<Sucursal> SUCURSALES_ACTIVAS      = new EntradaCache<>();
    private static final EntradaCache<Categoria> CATEGORIAS_ACTIVAS     = new EntradaCache<>();
    private static final EntradaCache<Marca> MARCAS_ACTIVAS             = new EntradaCache<>();
    private static final EntradaCache<TipoTransmision> TIPOS_TRANSMISION = new EntradaCache<>();
    private static final EntradaCache<TipoCombustible> TIPOS_COMBUSTIBLE = new EntradaCache<>();
    private static final EntradaCache<CondicionVehiculo> CONDICIONES    = new EntradaCache<>();

    private CatalogoCacheServicio() {}

    public static List<Sucursal> sucursalesActivas() {
        return SUCURSALES_ACTIVAS.obtener(VEHICULO_DAO::listarSucursalesActivas);
    }

    public static List<Categoria> categoriasActivas() {
        return CATEGORIAS_ACTIVAS.obtener(CATEGORIA_DAO::listarActivas);
    }

    public static List<Marca> marcasActivas() {
        return MARCAS_ACTIVAS.obtener(MARCA_DAO::listarActivas);
    }

    public static List<TipoTransmision> tiposTransmision() {
        return TIPOS_TRANSMISION.obtener(VEHICULO_DAO::listarTiposTransmision);
    }

    public static List<TipoCombustible> tiposCombustible() {
        return TIPOS_COMBUSTIBLE.obtener(VEHICULO_DAO::listarTiposCombustible);
    }

    public static List<CondicionVehiculo> condicionesVehiculo() {
        return CONDICIONES.obtener(VEHICULO_DAO::listarCondicionesVehiculo);
    }

    public static void invalidar() {
        SUCURSALES_ACTIVAS.invalidar();
        CATEGORIAS_ACTIVAS.invalidar();
        MARCAS_ACTIVAS.invalidar();
        TIPOS_TRANSMISION.invalidar();
        TIPOS_COMBUSTIBLE.invalidar();
        CONDICIONES.invalidar();
    }

    private static final class EntradaCache<T> {
        private volatile List<T> datos = List.of();
        private volatile long ultimaCargaMs = 0L;

        List<T> obtener(Supplier<List<T>> cargador) {
            long ahoraMs = System.currentTimeMillis();
            if (ultimaCargaMs > 0L && ahoraMs - ultimaCargaMs < TTL_MS) {
                return datos;
            }
            synchronized (this) {
                ahoraMs = System.currentTimeMillis();
                if (ultimaCargaMs > 0L && ahoraMs - ultimaCargaMs < TTL_MS) {
                    return datos;
                }
                List<T> cargados = cargador.get();
                datos = cargados == null ? List.of() : List.copyOf(cargados);
                ultimaCargaMs = System.currentTimeMillis();
                return datos;
            }
        }

        void invalidar() {
            ultimaCargaMs = 0L;
        }
    }
}
