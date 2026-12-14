# TODO — Rama `vehiculos` (Fernando Wong Díaz)

Checklist de ajustes, correcciones y módulos pendientes para completar al 100% la rama `vehiculos` del **Sistema de Alquiler y Venta de Autos**.

---

## 1. Ajustes y nuevas reglas en el módulo de Vehículos y Categorías

### A. Capacidad de maletero por volumen (litros) ligada a `Vehiculo`
- [ ] **Base de datos (SQL Server):**
  - Eliminar `Capacidad_Maletas` de la tabla `Categoria`.
  - Agregar `Capacidad_Maletero_Litros INT NOT NULL` (o `Capacidad_Maletero`) en la tabla `Vehiculo` con restricción `CHECK (> 0)`.
  - Actualizar los procedimientos almacenados de `Categoria` (`sp_listar_categorias_completo`, `sp_obtener_categoria`, `sp_insertar_categoria`, `sp_actualizar_categoria`).
  - Actualizar los procedimientos almacenados de `Vehiculo` (`sp_listar_vehiculos_completo`, `sp_obtener_vehiculo`, `sp_insertar_vehiculo`, `sp_actualizar_vehiculo`) y de `Catalogo` (`sp_catalogo_buscar_alquiler`, `sp_catalogo_buscar_venta`).
- [ ] **Backend (Java):**
  - Quitar `capacidadMaletas` de `Categoria.java`, `CategoriaDAOImpl.java` y `CategoriaServlet.java`.
  - Agregar `capacidadMaleteroLitros` (en litros) a `Vehiculo.java`, `VehiculoDAOImpl.java`, `VehiculoServlet.java` y `CatalogoDAOImpl.java`.
- [ ] **Frontend (JSP):**
  - Quitar el campo/columna de maletas en `categoria/formulario.jsp` y `categoria/listar.jsp`.
  - Agregar el campo numérico **Capacidad de maletero (L)** en `vehiculo/formulario.jsp`.
  - Mostrar el volumen en litros (ej. `450 L`) en `vehiculo/listar.jsp` y en las tarjetas de `catalogo/catalogo.jsp`.

### B. Estados permitidos al crear un vehículo
- [ ] **Frontend (`vehiculo/formulario.jsp`):** Cuando sea registro nuevo (`!esEdicion`), mostrar en el `<select>` de estado únicamente: **Disponible**, **En revisión** y **Mantenimiento** (ocultar *Reservado*, *Alquilado*, *Inactivo* y *Vendido*).
- [ ] **Backend (`VehiculoServlet.java`):** Validar en el servidor (al insertar) que el `estadoVehiculoId` enviado pertenezca únicamente a esos 3 estados permitidos.

### C. Validación dinámica del año del vehículo
- [ ] **Frontend (`vehiculo/formulario.jsp`):** Reemplazar el `max="2028"` fijo por el año máximo permitido dinámicamente (`anioActual - 1`, según la regla de que sea menor al año actual).
- [ ] **Backend (`VehiculoServlet.java`):** Reemplazar `anio > 2028` por una validación dinámica usando `java.time.Year.now().getValue()` para exigir que `anio < Year.now().getValue()`.

### D. Bloquear edición de autos vendidos (y en estados operativos cerrados)
- [ ] **Frontend (`vehiculo/listar.jsp`):** Ocultar o deshabilitar el botón **Editar** cuando el estado del vehículo sea **Vendido** (y opcionalmente también si está **Alquilado** o **Reservado** para evitar alterar datos en medio de una operación).
- [ ] **Backend (`VehiculoServlet.java`):** En `editar()` y `guardar()`, verificar el estado actual del vehículo en BD y rechazar la edición con un mensaje flash de error si está **Vendido** (o **Alquilado** / **Reservado**).

### E. Vehículos nuevos (Venta) sin placa
- [ ] **Base de datos (SQL Server):**
  - Permitir `NULL` en `Vehiculo.Placa` (`ALTER TABLE Vehiculo ALTER COLUMN Placa VARCHAR(20) NULL`).
  - Reemplazar la restricción `UNIQUE` actual de `Placa` por un índice único filtrado (`CREATE UNIQUE INDEX UX_Vehiculo_Placa ON Vehiculo(Placa) WHERE Placa IS NOT NULL`) para permitir múltiples autos nuevos sin placa sin chocar por duplicado de `NULL`.
  - Ajustar `sp_vehiculo_existe_placa`, `sp_insertar_vehiculo` y `sp_actualizar_vehiculo` para manejar `@Placa = NULL`.
- [ ] **Frontend (`vehiculo/formulario.jsp`):** En el JavaScript, cuando la modalidad sea **Venta** y la condición sea **Nuevo**, deshabilitar y limpiar el campo `placa` (y quitarle el atributo `required`), mostrando un placeholder como *"No aplica para vehículos nuevos"*.
- [ ] **Backend (`VehiculoServlet.java`):**
  - Si el vehículo es de **Venta** con condición **Nuevo**, validar que no se registre placa (o rechazar con error si intentan enviar una) y guardar `null`.
  - Para el resto de casos (Alquiler, Seminuevo, Usado), mantener la placa como obligatoria y única.
- [ ] **Vistas (`vehiculo/listar.jsp` y `catalogo/catalogo.jsp`):** Mostrar `"Sin placa"` o `"—"` cuando `v.placa` sea nulo o vacío.

---

## 2. Bugs detectados en el código actual

- [ ] **Typo en `WEB-INF/views/categoria/listar.jsp` (línea ~118):**
  - Corregir `docFument.querySelectorAll('#filtroEstado button')` por `document.querySelectorAll('#filtroEstado button')` (actualmente rompe los filtros en tiempo real de Categorías).

---

## 3. Módulos pendientes de la rama `vehiculos`

### A. Módulo de Inspecciones Unificadas (`Inspeccion` y `Tipo_Inspeccion`)
- [ ] **Base de datos (SQL Server):**
  - Crear procedimientos almacenados: listar inspecciones, obtener por ID, insertar inspección, listar tipos de inspección (`Entrega de Alquiler`, `Devolución de Alquiler`, `Pre-Entrega de Venta`).
  - Actualizar automáticamente `Vehiculo.Kilometraje_Actual` y el estado del vehículo según el `Tipo_Inspeccion` y el `Resultado` (`Aprobada`, `Con Observaciones`, `Rechazada`).
- [ ] **Modelos JPA y `persistence.xml`:**
  - Anotar `Inspeccion.java` (agregando el campo `resultado`) y `TipoInspeccion.java` con `@Entity`.
  - Registrarlas en `META-INF/persistence.xml`.
- [ ] **DAO y Servlet:**
  - Crear `InspeccionDAO`, `InspeccionDAOImpl` e `InspeccionServlet` (`/inspecciones`).
- [ ] **Vistas JSP (`WEB-INF/views/inspeccion/`):**
  - `listar.jsp`: historial de inspecciones con filtros por tipo y resultado.
  - `formulario.jsp`: registro de inspección (reserva, vehículo, trabajador, tipo, kilometraje verificado, nivel de combustible, resultado y observaciones).

### B. Módulo de Incidencias y Penalidades (`Incidencia` y `Gravedad_Incidencia`)
- [ ] **Base de datos (SQL Server):**
  - Crear procedimientos almacenados: listar incidencias, obtener por ID, insertar/actualizar incidencia, listar gravedades (`Leve`, `Moderado`, `Grave`).
- [ ] **Modelos JPA y `persistence.xml`:**
  - Anotar `Incidencia.java` (agregando el campo `evidenciaUrl`) y `GravedadIncidencia.java` con `@Entity`.
  - Registrarlas en `META-INF/persistence.xml`.
- [ ] **DAO y Servlet:**
  - Crear `IncidenciaDAO`, `IncidenciaDAOImpl` e `IncidenciaServlet` (`/incidencias`).
  - Implementar cálculo automático de penalidad (**RF-13**, **RN-18 a RN-20**): `10%` (Leve), `30%` (Moderado) o `60%` (Grave) sobre el subtotal base del alquiler del vehículo (excluyendo accesorios).
- [ ] **Vistas JSP (`WEB-INF/views/incidencia/`):**
  - `listar.jsp`: tabla de incidencias con filtro por gravedad, costo de penalidad y enlace a evidencia.
  - `formulario.jsp`: registro de daño/retraso con cálculo previo de penalidad y campo de evidencia fotográfica.

---

## 4. Mejoras futuras / Integración

- [ ] **Galería de imágenes (Vehículos e Incidencias):** Definir e implementar el almacenamiento de múltiples imágenes (tablas `Vehiculo_Imagen` e `Incidencia_Evidencia` + subida a Cloudinary o Azure Blob Storage).
- [ ] **Navegación e integración con `main`:** Conectar los accesos del menú principal (`index.jsp` / `layout`) hacia `/vehiculos`, `/categorias`, `/marcas`, `/modelos`, `/catalogo`, `/inspecciones` e `/incidencias`.
- [ ] **Conexión con módulo de Reservas (rama `persona`):** Agregar el botón *"Reservar"* / *"Separar"* en las tarjetas de `catalogo/catalogo.jsp` cuando Enzo publique sus Servlets de reserva.