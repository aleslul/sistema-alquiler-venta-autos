<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Separar Vehículo | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/checkout-moderno.css">
</head>
<body class="checkout-body">

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="venta-web" />
</jsp:include>

<main class="checkout-shell">
    <div class="checkout-header">
        <h1>Separar vehículo</h1>
        <a class="btn btn-secundario btn-sm" href="${ctx}/catalogo/venta">Volver al catálogo</a>
    </div>

    <c:if test="${not empty vehiculo}">
        <div class="vehiculo-resumen-box" style="margin-bottom: 20px;">
            <span class="etiqueta"><c:out value="${vehiculo.condicion()}" /></span>
            <h3><c:out value="${vehiculo.titulo()}" /></h3>
            <div class="vehiculo-specs-chips">
                <span class="vehiculo-spec-chip">Precio: S/ <fmt:formatNumber value="${vehiculo.precioVenta()}" minFractionDigits="2" /></span>
                <span class="vehiculo-spec-chip">Separación (${porcentajeSeparacion}%): S/ <fmt:formatNumber value="${cuotaSeparacion}" minFractionDigits="2" /></span>
                <span class="vehiculo-spec-chip">Saldo en sede: S/ <fmt:formatNumber value="${saldoPendiente}" minFractionDigits="2" /></span>
                <span class="vehiculo-spec-chip">${vehiculo.mesesGarantia()} meses garantía</span>
                <span class="vehiculo-spec-chip"><c:out value="${vehiculo.sucursalActualNombre()}" /></span>
            </div>
        </div>
    </c:if>

    <c:if test="${esTrabajador}">
        <div class="alerta alerta-aviso-correo">
            Sesión de personal activa. Para registrar ventas en mostrador usa
            <a href="${ctx}/reservas-venta/nuevo" style="font-weight: 700;">Reservas de Venta</a>.
        </div>
    </c:if>

    <section class="opciones-grid" aria-label="Opciones para separar vehículo">
        <article class="opcion-card">
            <div>
                <h2>Continuar sin cuenta</h2>
                <p>Separa esta unidad directamente como persona natural o empresa sin crear contraseña.</p>
            </div>
            <div>
                <a class="btn" style="width: 100%;"
                   href="${ctx}/checkout/venta${not empty vehiculo ? '?vehiculo='.concat(vehiculo.token()) : ''}">
                    Continuar como invitado
                </a>
            </div>
        </article>

        <article class="opcion-card">
            <div>
                <h2>Iniciar sesión o crear cuenta</h2>
                <p>Usa tus datos guardados y conserva tus proformas en tu historial personal.</p>
            </div>
            <div style="display: grid; gap: 8px;">
                <a class="btn btn-secundario" style="width: 100%;"
                   href="${ctx}/login?siguiente=${siguienteCodificado}">
                    Iniciar sesión
                </a>
                <a class="btn btn-secundario" style="width: 100%;"
                   href="${ctx}/registro?tipo=natural&amp;siguiente=${siguienteCodificado}">
                    Crear cuenta (Persona natural)
                </a>
                <a class="btn btn-secundario" style="width: 100%;"
                   href="${ctx}/registro?tipo=empresa&amp;siguiente=${siguienteCodificado}">
                    Crear cuenta (Empresa)
                </a>
            </div>
        </article>
    </section>
</main>
</body>
</html>
