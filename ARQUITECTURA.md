# Arquitectura del Sistema — Becerra Autos

Documento técnico que describe la arquitectura, el flujo de ejecución, la seguridad, la persistencia y las optimizaciones de rendimiento implementadas en el **Sistema de Alquiler y Venta de Autos**.

---

## 1. Visión general

La aplicación es un **monolito modular MVC en Java 17 / Jakarta EE 10**, empaquetado como `WAR` y desplegable en **Apache Tomcat 10.1+** (Jakarta Servlet 6.0, JSP, JSTL 3.0). Se conecta a **SQL Server / Azure SQL Database** mediante **Hibernate ORM 6.6.4 (JPA 3.0)** con pool de conexiones **HikariCP**.

| Capa / Artefacto | Cantidad en el proyecto | Responsabilidad principal |
| --- | --- | --- |
| `controlador` + `controlador/api` | 30 clases | Servlets MVC (HTML/JSP) y 3 endpoints JSON de búsqueda |
| `dao` + `dao/impl` | 43 archivos | Interfaces e implementaciones de acceso a datos (SPs y SQL nativo) |
| `modelo` | 56 clases (50 entidades JPA) | Entidades de dominio, herencia `JOINED` y DTOs |
| `servicio` | 9 clases | Reglas de negocio, cálculos, caché de filtros, PDF y correo |
| `seguridad` | 7 clases | Autenticación JWT, cookies, filtro global y RBAC dinámico |
| `util` | 12 clases | Cloudinary, CSRF, cifrado de IDs, URLs seguras, paginación y formato |
| `config` | 3 clases | Ciclo de vida de `EntityManagerFactory` y conexión JDBC auxiliar |

---

## 2. Diagrama de arquitectura por capas

```mermaid
flowchart TD
    Cliente["Navegador (JSP + CSS + JS / ui-componentes.js)"] --> Filtro["SeguridadFiltro (@WebFilter '/*')"]
    Filtro --> CSRF["CsrfUtil (Validación POST)"]
    Filtro --> JWT["JwtUtil + TokenSesionDAO (Caché 30 s)"]
    Filtro --> RBAC["PermisoAccesoServicio (Caché 15 s) + Permisos"]

    RBAC --> Servlets["Controladores MVC (Servlets) & APIs JSON (/api/*)"]

    Servlets --> Servicios["Capa de Servicio\n(ReglasNegocioServicio, Checkout*, CatalogoCacheServicio,\nLiquidacion, ProformaPdf, ComprobantePdf, Correo)"]
    Servlets --> DAOs["Capa DAO (Interfaces + Impl)"]
    Servicios --> DAOs

    DAOs --> JPA["JPAUtil / Hibernate ORM 6.6.4\n(alquilerventaPU, hbm2ddl.auto=none)"]
    JPA --> Hikari["Pool HikariCP\n(min=2, max=10, idle=300 s, timeout=15 s)"]
    Hikari --> SQL["SQL Server / Azure SQL Database\n(Tablas, Índices y Procedimientos Almacenados)"]

    Servicios --> Cloud["Cloudinary REST API (Java HttpClient)"]
    Servicios --> SMTP["Servidor SMTP opcional (Jakarta Mail)"]
    Servicios --> PDF["OpenPDF (Proformas y Comprobantes)"]
```

---

## 3. Estructura de paquetes

```text
src/main/java/com/becerra/alquilerventa/
├── config/
│   ├── JPAListener.java           # Inicializa y cierra alquilerventaPU con el contexto de Tomcat
│   ├── JPAUtil.java               # Singleton de EntityManagerFactory (lazy + synchronized)
│   └── Conexion.java              # Conexión JDBC auxiliar desde db.properties
├── controlador/
│   ├── CatalogoServlet.java       # /catalogo, /catalogo/alquiler, /catalogo/venta, /catalogo/vehiculo/*
│   ├── CheckoutAlquilerServlet    # /checkout/alquiler/* (autoservicio invitado y cliente)
│   ├── CheckoutVentaServlet       # /checkout/venta/* (separación online 5%, mín. S/ 1,000)
│   ├── MiReservaPublicaServlet    # /mi-reserva/* (consulta pública + descarga PDF)
│   ├── LoginServlet / RegistroServlet / MiPerfilServlet / MisReservasServlet / PortalInfoServlet
│   ├── VehiculoServlet / CategoriaServlet / MarcaServlet / ModeloServlet
│   ├── EmpresaServlet / SucursalServlet / AccesorioServlet / SeguroServlet
│   ├── PersonaServlet / ReservaAlquilerServlet / ReservaVentaServlet / TransaccionServlet
│   ├── MovimientoFlotaServlet / InspeccionServlet / IncidenciaServlet
│   ├── PanelAdminServlet / ReporteServlet / PermisoAccesoServlet
│   └── api/                       # ClientesApiServlet, ReservasApiServlet, VehiculosVentaApiServlet
├── dao/                           # Contratos DAO + implementaciones JPA/SP en dao/impl/
├── modelo/                        # Entidades JPA (50 en persistence.xml) y modelos de lectura
├── seguridad/                     # AutenticacionServicio, CookieUtil, JwtUtil, Permisos,
│                                  # PermisoAccesoServicio, SeguridadFiltro, UsuarioSesion
├── servicio/                      # CatalogoCacheServicio, ReglasNegocioServicio,
│                                  # CheckoutCalculoServicio, CheckoutValidacionServicio,
│                                  # LiquidacionAlquilerCalculo, ProformaDatos,
│                                  # ProformaPdfServicio, ComprobanteAlquilerPdfServicio, CorreoServicio
└── util/                          # CloudinaryService, CsrfUtil, IdCodec, UrlSeguraUtil,
                                   # VehiculoIdentificador, IntegracionModulos, CodigoFormato,
                                   # FlashUtil, ErroresUtil, NumeroALetras, Pagina
```

En `src/main/webapp/`:
- **`WEB-INF/views/`**: vistas JSP organizadas por módulo, con layouts reutilizables:
  - Público: `componentes/topbar.jsp` y `componentes/footer-publico.jsp`.
  - Administración: `layout/admin-inicio.jsp` y `layout/admin-fin.jsp`.
  - Páginas de error configuradas en `web.xml`: `error/403.jsp` y `error/404.jsp`.
- **`assets/`**: hojas de estilo (`estilos.css`, `catalogo.css`, `ui-componentes.css`, `admin-layout.css`, etc.), scripts (`ui-componentes.js`, `admin-layout.js`, `buscador-select.js`, etc.) y sprite SVG (`icons/icons.svg`).

---

## 4. Flujo de una petición y arquitectura de seguridad

Todas las peticiones pasan por `SeguridadFiltro` (`@WebFilter("/*")`):

```mermaid
sequenceDiagram
    participant U as Usuario / Navegador
    participant F as SeguridadFiltro
    participant T as TokenSesionDAO (Caché 30s)
    participant P as PermisoAccesoServicio (Caché 15s)
    participant S as Servlet / JSP
    participant DB as Azure SQL (HikariCP)

    U->>F: HTTP Request
    alt Recurso estático (/assets/*, /favicon.ico)
        F-->>U: Sirve recurso directamente
    else Solicitud dinámica
        F->>F: Crea/expone token CSRF en sesión
        opt POST en prefijos protegidos (no multipart en /vehiculos o /incidencias)
            F->>F: Valida CSRF (CsrfUtil)
        end
        alt Ruta pública (/catalogo, /login, /registro, /faq, /soporte, /checkout/alquiler, /mi-reserva, GET /checkout/venta)
            F->>T: Si hay cookie JWT, carga sesión opcional
            F->>S: Continúa cadena
        else Ruta protegida
            F->>F: Valida firma y expiración JWT (JwtUtil)
            F->>T: estaActivo(jti)
            alt Cache miss o expirado (>30s)
                T->>DB: sp_tokensesion_activo
                DB-->>T: activo / revocado
            end
            F->>P: permitido(usuario, método, ruta, acción)
            alt Cache miss o expirado (>15s)
                P->>DB: listarVigentes()
                DB-->>P: reglas dinámicas
            end
            F->>S: Despacha al Servlet con Cache-Control: no-store
        end
    end
```

### Controles de seguridad implementados
- **Autenticación sin estado en cookie + revocación en BD:** JWT firmado con HS256 (`jjwt` 0.12.6) almacenado en cookie; cada token tiene un `jti` registrado en `TokenSesion` para permitir revocación inmediata (cierre individual o de todas las sesiones). Contraseñas cifradas con **BCrypt** (`jbcrypt` 0.4).
- **Autorización RBAC + excepciones dinámicas (`Permisos.java`):**
  1. **Administrador:** acceso total (excepto `/api/*`, restringido a `GET`).
  2. **`/permisos`:** estrictamente exclusivo de Administrador (nunca delegable).
  3. **Trabajadores:** precedencia **override por cuenta (`USUARIO`) > override por rol (`ROL`) > política por defecto** (empresas, reportes, accesorios, seguros y catálogos maestros son solo Admin por defecto; personas y sucursales son solo lectura; resto operativo permitido). Soporta reglas permanentes o temporales con expiración automática.
  4. **Clientes:** restringidos a catálogo público, checkout, `/mi-reserva`, `/mi-perfil` y `GET /mis-reservas`. Nunca acceden a `/api/*`.
- **Protección CSRF (`CsrfUtil`):** token por sesión validado con comparación en tiempo constante (`MessageDigest.isEqual`) y rotado tras login. En rutas `@MultipartConfig` (`/vehiculos`, `/incidencias`) se valida explícitamente al inicio de `doPost` porque Tomcat 10.1 no parsea partes multipart dentro de un `Filter`.
- **Cifrado de identificadores (`IdCodec`):** cifra IDs numéricos con **AES/GCM/NoPadding** (IV de 12 bytes, tag de 128 bits y AAD con el nombre de entidad) en URLs públicas y enlaces de comprobantes/reservas para evitar enumeración (IDOR).
- **Prevención de Open Redirect (`UrlSeguraUtil`):** sanitiza `?siguiente=...` aceptando únicamente rutas internas seguras.
- **Privacidad del VIN (`VehiculoIdentificador`):** el `Identificador` (VIN) jamás se proyecta ni renderiza en vistas públicas; solo se expone la `Placa` cuando existe.

---

## 5. Capa de persistencia y base de datos

- **Ciclo de vida:** `JPAListener` inicializa `JPAUtil` al arrancar Tomcat y cierra el `EntityManagerFactory` al detener la aplicación.
- **Estrategia de esquema:** `hibernate.hbm2ddl.auto=none`. El esquema, los procedimientos almacenados y los índices se gestionan mediante scripts SQL versionados localmente (carpeta `sql/`, ignorada por `.gitignore`).
- **Patrón de acceso a datos:**
  - **Procedimientos almacenados (`createStoredProcedureQuery`):** 93 llamadas en `dao/impl/` para búsquedas de catálogo, gestión de imágenes, sesiones, permisos, inspecciones, incidencias y operaciones transaccionales.
  - **Consultas SQL nativas (`createNativeQuery`):** 106 llamadas para reportes, listados con `JOIN` optimizados y búsquedas parametrizadas de APIs internas.
  - **Herencia JPA `JOINED`:** `Vehiculo` actúa como clase base de `VehiculoAlquiler` y `VehiculoVenta`.
- **Centralización de reglas y constantes:**
  - `ReglasNegocioServicio`: concentra validación de VIN (ISO 3779), transiciones de estado, cálculo de penalidades (`10%` leve, `30%` moderado, `60%` grave; evidencia obligatoria desde `30%`), edad mínima de alquiler (21 años) y vigencia de licencia.
  - `IntegracionModulos`: centraliza nombres de estados, tipos de transacción, reglas de separación de venta online (`5%`, mínimo `S/ 1,000.00`) y banderas de integración entre módulos.

---

## 6. Módulos e integraciones externas

- **Catálogo público y visor de imágenes:** `CatalogoServlet` sirve `/catalogo/alquiler`, `/catalogo/venta`, `/catalogo/vehiculo/{token}` y los endpoints JSON internos `?accion=imagenes` y `?accion=accesorios`. La vista `detalle.jsp` incluye carrusel sincronizado con **visor flotante ampliado implícito** al hacer clic sobre la imagen (navegación por flechas o teclado `←`/`→` y cierre con `Esc`, clic en imagen o clic fuera).
- **Autoservicio y documentos PDF:** `CheckoutAlquilerServlet`, `CheckoutVentaServlet` y `MiReservaPublicaServlet` generan códigos legibles (`RA-AAAA-XXXXXX`, `RV-AAAA-XXXXXX`, `PF-AAAA-XXXXXX` mediante `CodigoFormato`) y entregan comprobantes y proformas PDF construidos con **OpenPDF** (`ComprobanteAlquilerPdfServicio`, `ProformaPdfServicio`).
- **Almacenamiento multimedia (`CloudinaryService`):** sube y elimina imágenes mediante la REST API de Cloudinary usando `java.net.http.HttpClient` de Java 17 (firma SHA-1, sin SDK externo pesado).
- **Notificaciones por correo (`CorreoServicio`):** envío *best-effort* con **Jakarta Mail** (deshabilitado por defecto con `mail.habilitado=false` en `mail.properties`), diseñado para nunca revertir ni bloquear una reserva confirmada si el servidor SMTP no está disponible.

---

## 7. Optimizaciones de rendimiento y UX

Como la base de datos corre en **Azure SQL Database** (con latencia de red por consulta), se aplicaron optimizaciones en conexión, caché, base de datos, medios y frontend:

| Optimización | Ubicación | Qué problema resuelve | Configuración / Detalle |
| --- | --- | --- | --- |
| **Pool de conexiones HikariCP** | `pom.xml`, `persistence.xml` | Evita abrir/cerrar una conexión TCP+TLS a Azure SQL en cada operación | `hibernate-hikaricp:6.6.4.Final`, `minimumIdle=2`, `maximumPoolSize=10`, `idleTimeout=300000` (5 min), `connectionTimeout=15000` (15 s) |
| **Caché de filtros del catálogo** | `CatalogoCacheServicio` | Evita 6 consultas secuenciales a Azure SQL al abrir `/catalogo/alquiler` o `/catalogo/venta` | TTL de **5 min** por lista inmutable (`List.copyOf`): sucursales, categorías, marcas, transmisiones, combustibles y condiciones. Invalidación explícita con `CatalogoCacheServicio.invalidar()` en `SucursalServlet`, `CategoriaServlet`, `MarcaServlet` y `ModeloServlet` |
| **Caché breve de sesiones JWT** | `TokenSesionDAO` | Evita ejecutar `sp_tokensesion_activo` en cada solicitud HTTP protegida o con sesión opcional | `ConcurrentHashMap` estático compartido entre `SeguridadFiltro` y `AutenticacionServicio`, TTL de **30 s**, purga automática al superar 500 entradas e invalidación en `registrar`, `revocar`, `revocarTodas` y `limpiarVencidos` |
| **Caché de permisos dinámicos** | `PermisoAccesoServicio` | Evita consultar `Permiso_Acceso` en cada request de trabajadores | TTL de **15 s**, fallback resiliente con aviso único si BD falla e invalidación inmediata (`invalidarCache()`) al modificar o revocar reglas en `/permisos` |
| **Índices SQL de rendimiento** | `sql/indices_rendimiento_catalogo.sql` | Acelera filtrado por modalidad/estado/sucursal/categoría y verificación de traslapes de reservas | Índices idempotentes `IF NOT EXISTS`: `IX_Vehiculo_Catalogo` sobre `Vehiculo(Modalidad, Estado_Vehiculo_ID, Sucursal_Actual_ID, Categoria_ID)` y `IX_Detalle_Reserva_Alquiler_Vehiculo_Reserva` sobre `Detalle_Reserva_Alquiler(Vehiculo_ID, Reserva_ID)` |
| **Optimización de imágenes Cloudinary** | `CloudinaryService`, `Vehiculo`, `alquiler.jsp`, `venta.jsp` | Reduce peso de descarga en las tarjetas del catálogo sin perder calidad visual | `urlOptimizadaTarjeta()` transforma `/image/upload/` a `/image/upload/f_auto,q_auto,w_640,c_limit/` (sin duplicar transformaciones ni alterar URLs externas). Las tarjetas agregan `loading="lazy" decoding="async"` |
| **Carga global sin duplicados y feedback visible** | `topbar.jsp`, `admin-fin.jsp`, `ui-componentes.js`, `estilos.css`, `catalogo.css` | Elimina cargas duplicadas de JS y evita la sensación de interfaz congelada durante consultas remotas | `ui-componentes.js` cargado una sola vez por layout (con guarda `window.__uiComponentesInit`). Barra `.nav-progress` de `3px` con animación continua (`navProgressSlide`, fallback de 30 s) y al navegar/filtrar el catálogo se atenúa `.catalogo-resultados` (`opacity: 0.5; pointer-events: none;`) mostrando el indicador `"Cargando vehículos..."` |

---

## 8. Decisiones de diseño y consideraciones

- **Cachés en memoria para instancia única:** `CatalogoCacheServicio`, `TokenSesionDAO` y `PermisoAccesoServicio` están pensados para un despliegue en un único nodo Tomcat. Si en el futuro se escala horizontalmente a múltiples nodos, bastará reemplazar el respaldo local por Redis o Hazelcast manteniendo las mismas firmas de servicio.
- **Invalidación híbrida (explícita + TTL):** garantiza actualización inmediata tras cambios administrativos en la misma instancia y un límite superior de obsolescencia si ocurren cambios directos en SQL Server.
- **Control total sobre el esquema SQL:** mantener `hbm2ddl.auto=none` y centralizar la lógica crítica de concurrencia/filtros en procedimientos almacenados protege la integridad referencial frente a despliegues accidentales de Hibernate.
- **Resiliencia en integraciones externas:** los fallos de SMTP no revierten transacciones de reserva confirmadas y `CloudinaryService` solo se invoca mediante HTTP estándar de Java 17 sin dependencias pesadas de terceros.
