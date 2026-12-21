# TODO — Rama `vehiculos` (Fernando Wong Díaz)

Checklist de ajustes, correcciones y módulos pendientes para completar al 100% la rama `vehiculos` del **Sistema de Alquiler y Venta de Autos**.

---

## 1. Ajustes y nuevas reglas en el módulo de Vehículos y Categorías

### A. Capacidad de maletero por volumen (litros) ligada a `Vehiculo`
- [x] **Base de datos (SQL Server):**
  - Eliminar `Capacidad_Maletas` de la tabla `Categoria`.
  - Agregar `Capacidad_Maletero_Litros INT NOT NULL` (o `Capacidad_Maletero`) en la tabla `Vehiculo` con restricción `CHECK (> 0)`.
  - Actualizar los procedimientos almacenados de `Categoria` (`sp_listar_categorias_completo`, `sp_obtener_categoria`, `sp_insertar_categoria`, `sp_actualizar_categoria`).
  - Actualizar los procedimientos almacenados de `Vehiculo` (`sp_listar_vehiculos_completo`, `sp_obtener_vehiculo`, `sp_insertar_vehiculo`, `sp_actualizar_vehiculo`) y de `Catalogo` (`sp_catalogo_buscar_alquiler`, `sp_catalogo_buscar_venta`).
- [x] **Backend (Java):**
  - Quitar `capacidadMaletas` de `Categoria.java`, `CategoriaDAOImpl.java` y `CategoriaServlet.java`.
  - Agregar `capacidadMaleteroLitros` (en litros) a `Vehiculo.java`, `VehiculoDAOImpl.java`, `VehiculoServlet.java` y `CatalogoDAOImpl.java`.
- [x] **Frontend (JSP):**
  - Quitar el campo/columna de maletas en `categoria/formulario.jsp` y `categoria/listar.jsp`.
  - Agregar el campo numérico **Capacidad de maletero (L)** en `vehiculo/formulario.jsp`.
  - Mostrar el volumen en litros (ej. `450 L`) en `vehiculo/listar.jsp` y en las tarjetas de `catalogo/alquiler.jsp` y `catalogo/venta.jsp`.

### B. Estados permitidos al crear, editar y desactivar un vehículo
- [x] **Frontend (`vehiculo/formulario.jsp`):** Mostrar en el `<select>` de estado únicamente: **Disponible**, **En revisión** y **Mantenimiento**.
- [x] **Backend (`VehiculoServlet.java`):** Validar en el servidor (al insertar, editar y cambiar estado) que solo se permita crear/editar/desactivar en esos 3 estados (y reactivar si está *Inactivo*).

### C. Validación dinámica del año del vehículo
- [x] **Frontend (`vehiculo/formulario.jsp`):** Reemplazar el `max="2028"` fijo por el año actual dinámico (`anioActual`).
- [x] **Backend (`VehiculoServlet.java`):** Reemplazar `anio > 2028` por una validación dinámica usando `java.time.Year.now().getValue()` para exigir `1990 <= anio <= Year.now().getValue()`.

### D. Bloquear edición y desactivación en estados operativos cerrados
- [x] **Frontend (`vehiculo/listar.jsp`):** Mostrar **Editar** y **Desactivar** solo en *Disponible*, *En revisión* y *Mantenimiento*; mostrar **Reactivar** en *Inactivo*; bloquear en *Reservado*, *Alquilado* y *Vendido*.
- [x] **Backend (`VehiculoServlet.java`):** En `editar()`, `guardar()` y `cambiarEstado()`, verificar el estado actual del vehículo en BD y rechazar acciones no permitidas.

### E. Vehículos nuevos (Venta) sin placa + Identificador único (VIN)
- [x] **Base de datos (SQL Server):**
  - Permitir `NULL` en `Vehiculo.Placa` (`ALTER TABLE Vehiculo ALTER COLUMN Placa VARCHAR(20) NULL`) con índice único filtrado `UX_Vehiculo_Placa WHERE Placa IS NOT NULL`.
  - Agregar `Identificador VARCHAR(17) NOT NULL` único (VIN) en `Vehiculo` + `sp_vehiculo_existe_identificador`.
  - Ajustar `sp_vehiculo_existe_placa`, `sp_insertar_vehiculo` y `sp_actualizar_vehiculo` para manejar `@Placa = NULL` y `@Identificador`.
- [x] **Frontend (`vehiculo/formulario.jsp`):** Campo obligatorio **Identificador (VIN 17 caracteres)** con contador en vivo; en **Venta + Nuevo**, deshabilitar y limpiar `placa`.
- [x] **Backend (`VehiculoServlet.java`):** Validar VIN obligatorio (17 caracteres alfanuméricos, único); en **Venta + Nuevo**, rechazar placa y guardar `null`.
- [x] **Vistas (`vehiculo/listar.jsp`, `catalogo/alquiler.jsp` y `catalogo/venta.jsp`):** Mostrar `"Sin placa"` cuando `placa` sea nulo/vacío; mostrar VIN solo en gestión interna (`/vehiculos`), oculto en catálogos; tabla compacta con filtros avanzados y paginado de 10 en 10.

---

## 2. Bugs detectados en el código actual

- [x] **Typo en `WEB-INF/views/categoria/listar.jsp` (línea ~118):**
  - Corregir `docFument.querySelectorAll('#filtroEstado button')` por `document.querySelectorAll('#filtroEstado button')`.

---

## 3. Módulos pendientes de la rama `vehiculos`

### A. Módulo de Inspecciones Unificadas (`Inspeccion` y `Tipo_Inspeccion`)
- [x] **Base de datos (SQL Server):**
  - Procedimientos almacenados creados en `sql/procedimientos_inspeccion_incidencia.sql`: listar inspecciones, obtener por ID, insertar inspección, listar tipos de inspección, niveles de combustible, resultados, trabajadores activos y pares reserva/vehículo.
  - Actualización automática y transaccional de `Vehiculo.Kilometraje_Actual`, estado del vehículo (y sucursal/fecha real en devoluciones) según `Tipo_Inspeccion` y `Resultado_Inspeccion`.
- [x] **Modelos JPA y `persistence.xml`:**
  - Anotados `Inspeccion.java`, `TipoInspeccion.java`, `NivelCombustible.java` y `ResultadoInspeccion.java` con `@Entity` y registrados en `META-INF/persistence.xml`.
- [x] **DAO y Servlet:**
  - Creados `InspeccionDAO`, `InspeccionDAOImpl` e `InspeccionServlet` (`/inspecciones`).
- [x] **Vistas JSP (`WEB-INF/views/inspeccion/`):**
  - `listar.jsp`: historial de inspecciones con filtros por tipo, resultado, buscador y paginado de 10 en 10.
  - `formulario.jsp`: registro de inspección con combo inteligente reserva+vehículo, validación de kilometraje mínimo actual y previsualización del cambio de estado.

### B. Módulo de Incidencias y Penalidades (`Incidencia` y `Gravedad_Incidencia`)
- [x] **Base de datos (SQL Server):**
  - Procedimientos almacenados creados en `sql/procedimientos_inspeccion_incidencia.sql` + tabla hija `Incidencia_Evidencia` para múltiples fotos en Cloudinary.
- [x] **Modelos JPA y `persistence.xml`:**
  - Anotados `Incidencia.java`, `GravedadIncidencia.java`, `EstadoPago.java` e `IncidenciaEvidencia.java` con `@Entity` y registrados en `META-INF/persistence.xml`.
- [x] **DAO y Servlet:**
  - Creados `IncidenciaDAO`, `IncidenciaDAOImpl` e `IncidenciaServlet` (`/incidencias`) con subida/borrado en Cloudinary (`alquilerventa/incidencias/`).
  - Cálculo automático de penalidad (**RF-13**, **RN-18 a RN-20**) en SQL y vista previa en JS: `10%` (Leve), `30%` (Moderado) o `60%` (Grave) sobre `Detalle_Reserva_Alquiler.Subtotal_Vehiculo` (excluyendo accesorios).
- [x] **Vistas JSP (`WEB-INF/views/incidencia/`):**
  - `listar.jsp`: tabla de incidencias con filtros por gravedad y estado de pago, paginado de 10 en 10, cambio rápido a pagada y modal carrusel de evidencias fotográficas.
  - `formulario.jsp`: registro/edición de daño/retraso con cálculo previo en vivo y carga múltiple de evidencias.

---

## 4. Mejoras futuras / Integración

- [x] **Galería de imágenes de Vehículos (Cloudinary):** Tabla `Vehiculo_Imagen`, `CloudinaryService` reutilizable, subida múltiple/portada/eliminación en `/vehiculos` y modal centrado con carrusel en `/catalogo/alquiler` y `/catalogo/venta`.
- [x] **Evidencias de Incidencias (Cloudinary):** Reutilizado `CloudinaryService` con tabla `Incidencia_Evidencia` y visor carrusel en `/incidencias`.
- [x] **Navegación e integración con `main`:** Conectados todos los accesos desde `index.jsp` y barra de navegación compartida (`WEB-INF/views/layout/navbar.jsp`) hacia `/catalogo/alquiler`, `/catalogo/venta`, `/vehiculos`, `/inspecciones`, `/incidencias`, `/categorias`, `/marcas`, `/modelos`, `/sucursales` y `/personas`.
- [ ] **Conexión con módulo de Reservas (rama `persona`):** Agregar el botón *"Reservar"* / *"Separar"* en las tarjetas de `catalogo/catalogo.jsp` cuando Enzo publique sus Servlets de reserva.