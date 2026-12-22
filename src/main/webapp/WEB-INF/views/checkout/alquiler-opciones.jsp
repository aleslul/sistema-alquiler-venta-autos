<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Alquilar Vehículo | Becerra Autos</title>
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
    <jsp:param name="activo" value="alquiler-web" />
</jsp:include>

<main class="checkout-shell">
    <div class="checkout-header">
        <h1>Continuar con tu alquiler</h1>
        <div style="display: flex; gap: 8px; flex-wrap: wrap;">
            <a class="btn btn-secundario btn-sm" href="${ctx}/catalogo/alquiler">Volver al catálogo</a>
            <a class="btn btn-secundario btn-sm" href="${ctx}/mi-reserva">Consultar reserva</a>
        </div>
    </div>

    <c:if test="${not empty vehiculo}">
        <div class="vehiculo-resumen-box" style="margin-bottom: 20px;">
            <span class="etiqueta">${vehiculo.categoria()}</span>
            <h3><c:out value="${vehiculo.titulo()}" /></h3>
            <div class="vehiculo-specs-chips">
                <span class="vehiculo-spec-chip">S/ <fmt:formatNumber value="${vehiculo.tarifaDiaria()}" minFractionDigits="2" /> / día</span>
                <span class="vehiculo-spec-chip">Garantía S/ <fmt:formatNumber value="${vehiculo.depositoGarantia()}" minFractionDigits="2" /></span>
                <span class="vehiculo-spec-chip"><c:out value="${vehiculo.transmision()}" /></span>
                <span class="vehiculo-spec-chip"><c:out value="${vehiculo.combustible()}" /></span>
                <span class="vehiculo-spec-chip"><c:out value="${vehiculo.sucursalActualNombre()}" /></span>
            </div>
        </div>
    </c:if>

    <c:if test="${esTrabajador}">
        <div class="alerta alerta-aviso-correo">
            Sesión de personal activa. Para registrar alquileres en mostrador usa
            <a href="${ctx}/reservas-alquiler/nuevo" style="font-weight: 700;">Reservas de Alquiler</a>.
        </div>
    </c:if>

    <section class="opciones-grid" aria-label="Opciones para reservar alquiler">
        <article class="opcion-card">
            <div>
                <h2>Continuar como invitado</h2>
                <p>Reserva sin crear contraseña ingresando tus datos y licencia directamente.</p>
            </div>
            <div>
                <a class="btn" style="width: 100%;"
                   href="${not empty urlInvitado ? urlInvitado : ctx.concat('/checkout/alquiler?modo=invitado')}">
                    Continuar como invitado
                </a>
            </div>
        </article>

        <article class="opcion-card">
            <div>
                <h2>Iniciar sesión o crear cuenta</h2>
                <p>Accede a tus datos guardados y a tu historial de reservas.</p>
            </div>
            <div style="display: grid; gap: 8px;">
                <a class="btn btn-secundario" style="width: 100%;"
                   href="${ctx}/login?siguiente=${siguienteCodificado}">
                    Iniciar sesión
                </a>
                <a class="btn btn-secundario" style="width: 100%;"
                   href="${ctx}/registro?siguiente=${siguienteCodificado}">
                    Crear cuenta
                </a>
            </div>
        </article>
    </section>
</main>
</body>
</html>
