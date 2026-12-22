# Sistema de Alquiler y Venta de Autos

Aplicación web empresarial desarrollada en **Java (Jakarta EE 10)** para la gestión integral de alquiler y venta de vehículos, catálogo público, reservas en línea, inspecciones, incidencias, movimientos de flota, reportes y administración con control de acceso dinámico.

## Tecnologías

- **Lenguaje y build:** Java 17, Maven (empaquetado `WAR`)
- **Web:** Jakarta Servlet 6.0, JSP, JSTL 3.0 (desplegable en Apache Tomcat 10.1+)
- **Persistencia:** Hibernate ORM 6.6.4 (JPA 3.0), JDBC SQL Server (`mssql-jdbc`)
- **Seguridad:** JWT (`jjwt` 0.12.6), hashing con BCrypt (`jbcrypt` 0.4), protección CSRF y permisos dinámicos por rol o usuario
- **Utilidades:** Lombok, Jackson (`jackson-databind`), OpenPDF (comprobantes y proformas PDF), Jakarta Mail (notificaciones SMTP opcionales)
- **Pruebas:** JUnit 4

## Estructura del proyecto

```text
sistema-alquiler-venta-autos/
├── pom.xml
├── TODO.md
├── src/
│   ├── main/
│   │   ├── java/com/becerra/alquilerventa/
│   │   │   ├── config/          # Configuración JPA y conexión JDBC
│   │   │   ├── controlador/     # Servlets MVC y endpoints en controlador/api/
│   │   │   ├── dao/             # Interfaces e implementaciones de acceso a datos
│   │   │   ├── modelo/          # Entidades JPA y catálogos de dominio
│   │   │   ├── seguridad/       # Autenticación JWT, cookies, filtro y permisos
│   │   │   ├── servicio/        # Reglas de negocio, cálculos, PDF y correo
│   │   │   └── util/            # Utilidades compartidas (flash, validadores, codecs)
│   │   ├── resources/
│   │   │   ├── META-INF/persistence.xml
│   │   │   ├── db.properties
│   │   │   ├── jwt.properties
│   │   │   ├── cloudinary.properties
│   │   │   └── mail.properties
│   │   └── webapp/
│   │       ├── index.jsp
│   │       ├── assets/          # CSS, JS e íconos SVG
│   │       └── WEB-INF/
│   │           ├── web.xml
│   │           └── views/       # Vistas JSP por módulo
│   └── test/java/               # Pruebas unitarias y de regresión
└── target/                      # Artefactos generados por Maven
```

## Módulos principales

- **Catálogo público:** búsqueda y filtrado de vehículos para alquiler y venta, vista de detalle con galería de imágenes y páginas informativas (`/portal`: FAQ y soporte).
- **Checkout y reservas:** flujo de reserva de alquiler y venta (incluyendo invitado), liquidación, generación de proformas y comprobantes en PDF, consulta pública de reserva y envío opcional por correo.
- **Clientes y perfil:** registro, inicio de sesión, gestión de clientes (natural/jurídico), historial de reservas y perfil de usuario.
- **Flota y operación:** gestión de empresas, sucursales, categorías, marcas, modelos, vehículos, accesorios, seguros, movimientos de flota, inspecciones e incidencias con evidencias.
- **Administración y reportes:** dashboard administrativo, gestión de transacciones, panel de reportes y administración de permisos de acceso (`/permisos`) por rol o cuenta específica (permanentes o temporales).
- **API interna (`/api/*`):** servlets para clientes, reservas y vehículos en venta.

## Requisitos previos

- **JDK 17**
- **Maven 3.8+**
- **Apache Tomcat 10.1+** (compatible con Jakarta Servlet 6.0)
- **SQL Server / Azure SQL Database**

## Configuración

Los archivos de configuración se encuentran en `src/main/resources/`:

| Archivo | Propósito |
| --- | --- |
| `META-INF/persistence.xml` | Unidad de persistencia JPA (`alquilerventaPU`) y propiedades de Hibernate |
| `db.properties` | Credenciales y cadena de conexión JDBC |
| `jwt.properties` | Clave de firma, expiración, emisor y configuración de cookies JWT |
| `cloudinary.properties` | Configuración de Cloudinary para galería de vehículos y evidencias |
| `mail.properties` | Configuración SMTP para notificaciones (deshabilitado por defecto con `mail.habilitado=false`) |

> **Base de datos:** la aplicación trabaja con `hibernate.hbm2ddl.auto=none`, por lo que el esquema y los procedimientos almacenados deben estar creados previamente en la base de datos. Los scripts locales en `sql/` están ignorados por Git (`.gitignore`).

> **Nota de seguridad:** utiliza credenciales propias de tu entorno y evita subir claves reales, contraseñas o secretos al repositorio.

## Compilación y pruebas

Ejecutar las pruebas unitarias:

```bash
mvn test
```

Compilar y generar el archivo `.war`:

```bash
mvn clean package
```

El artefacto resultante se genera en:

```text
target/sistema-alquiler-venta-autos.war
```

## Despliegue

1. Verifica la configuración de base de datos, JWT, Cloudinary y correo en `src/main/resources/`.
2. Genera el paquete con `mvn clean package`.
3. Copia `target/sistema-alquiler-venta-autos.war` al directorio `webapps/` de **Apache Tomcat 10.1+**.
4. Inicia Tomcat y accede a `http://localhost:8080/sistema-alquiler-venta-autos/`.

## Pruebas

La suite de pruebas en `src/test/java/` cubre:

- Regresión JPA y catálogos
- Flujo de acceso público y reglas de permisos
- Cálculos y validaciones de checkout y liquidación
- Generación de comprobantes y proformas PDF
- Reglas de negocio (inspecciones, incidencias y estados)
- Validación de identificadores/VIN, codificación de IDs, URLs seguras y conversión de números a letras
