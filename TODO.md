# TODO.md — Plan de corrección y cierre para Antigravity

> Contexto: Auditoría sobre `repomix-output.xml` (dump truncado en `TransaccionDAOImpl.java`; faltaron `VehiculoServlet`, `VehiculoDAOImpl`, `VehiculoImagen`, `SeguridadFiltro`, `persistence.xml` y JSPs de `vehiculo/` en el archivo revisado). Ejecutar en orden de prioridad.

## P0 — Urgente (SQL y módulo de Vehículos)

- [x] **Unificar scripts SQL de Vehículos y Catálogo**
  - Revisar `sql/migracion_vehiculos_categorias_v2.sql` y `sql/procedimientos_vehiculo_imagen.sql`.
  - Dejar un orden de ejecución único o un script idempotente final para que `sp_listar_vehiculos_completo`, `sp_obtener_vehiculo`, `sp_catalogo_buscar_alquiler` y `sp_catalogo_buscar_venta` conserven `Imagen_Principal_Url` y `Capacidad_Maletero_Litros`, y **no** expongan `Identificador` (VIN) al catálogo público (incluyendo corrección `N'Confirmada'` en traslapes).
  - Verificar que las semillas de catálogos coincidan con los filtros `LIKE` en `sp_insertar_inspeccion` y `sp_insertar_incidencia`.
- [x] **Auditar y cerrar el módulo de Vehículos (archivos no incluidos en el dump anterior)**
  - Revisar `VehiculoServlet`, `VehiculoDAOImpl`, `VehiculoImagen` y `WEB-INF/views/vehiculo/{listar,formulario}.jsp`.
  - Validar VIN (ISO 3779, 17 caracteres sin I/O/Q), `Placa` nullable en unidades nuevas/venta, alta/reorden/portada/eliminación de fotos con consistencia ante fallos de Cloudinary, y transiciones de estado (`Disponible`, `Reservado`, `Alquilado`, `En revisión`, `Mantenimiento`, `Vendido`).

## P1 — Alta (Desalineaciones en módulos vecinos, reglas y seguridad)

- [x] **Corregir referencias a Vehículo en Flota y Reportes**
  - En `MovimientoFlotaDAOImpl`: usar `Identificador` como fallback cuando `Placa` sea nula (en combos y `mapaPlacas`) y unificar excepciones en lugar de envolver errores JPA como `SQLException` sin contexto.
  - En `ReporteDAOImpl`: incluir identificador/descripción en rankings de autos más alquilados/vendidos y revisar el `LEFT JOIN` de ingresos por sucursal para evitar doble conteo en reservas entre sedes (`UNION ALL`).
- [x] **Consolidar reglas de negocio y consistencia en evidencias**
  - Centralizar porcentajes de penalidad (10% / 30% / 60%), estados permitidos y validaciones de licencia/edad/reserva en `ReglasNegocioServicio`.
  - En `IncidenciaServlet.guardar`: revisar el orden de persistencia y subida a Cloudinary para evitar evidencias huérfanas o mensajes flash contradictorios ante errores.
- [x] **Auditar seguridad en capas no revisadas**
  - Verificar `SeguridadFiltro`, tokens CSRF (21 JSPs + soporte multipart) y autorización/roles en endpoints `/api/*` y acciones `POST`.
  - Restringir `/empresas`, `/reportes`, `/accesorios`, `/seguros`, `/categorias`, `/marcas` y `/modelos` a `Administrador` por defecto, con panel `/permisos` para otorgar/revocar permisos dinámicos (por rol o cuenta específica, permanentes o temporales).

## P2 — Media (Arquitectura y estandarización)

- [x] **Unificar acceso a datos y manejo de errores**
  - Alinear `AccesorioDAOImpl`, `EmpresaDAOImpl`, `MovimientoFlotaDAOImpl`, `SeguroDAOImpl`, `SucursalDAOImpl` y `ReporteDAOImpl` con el criterio de excepciones JPA del proyecto.
- [x] **Reemplazar helpers flash duplicados por `FlashUtil`**
  - Migrar `moverFlash` / `guardarFlash` locales en los 11 servlets afectados (`Accesorio`, `Categoria`, `Empresa`, `Incidencia`, `Inspeccion`, `Marca`, `Modelo`, `MovimientoFlota`, `Seguro`, `Sucursal`, `Vehiculo`).
- [x] **Descargar lógica de `CheckoutAlquilerServlet` y `CheckoutVentaServlet`**
  - Mover validaciones de conductor/invitado/pago simulado y construcción de JSON de vehículos (con Jackson) a `CheckoutValidacionServicio`.

## P3 — Baja (Limpieza, cobertura y verificación)

- [x] **Limpieza y sincronización**
  - Revisar `.gitkeep` residuales y eliminar `TestJPA.jsp` antes de empaquetar para producción.
  - Regenerar `repomix-output.xml` incluyendo `Vehiculo*`, `seguridad/`, `persistence.xml` y `web.xml`.
- [x] **Pruebas**
  - Agregar tests unitarios para reglas de inspección/incidencia/VIN ISO-3779, permisos dinámicos, checkout y regresión JPA/catálogos (`38` tests aprobados).
  - Ejecutar `mvn test` y `mvn clean package` (`BUILD SUCCESS`); pendiente prueba de humo manual en Tomcat 10.1 tras ejecutar los scripts SQL en Azure SQL.
