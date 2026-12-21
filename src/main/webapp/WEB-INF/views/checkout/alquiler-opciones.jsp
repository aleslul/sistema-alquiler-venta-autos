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
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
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
        <div>
            <h1>¿Cómo deseas realizar tu alquiler?</h1>
            <p>Elige si prefieres reservar rápido como invitado o ingresar con tu cuenta de cliente.</p>
        </div>
        <a class="btn btn-secundario btn-sm" href="${ctx}/mi-reserva">Consultar reserva existente</a>
    </div>

    <c:if test="${not empty vehiculo}">
        <div class="vehiculo-resumen-box" style="margin-bottom: 24px;">
            <span class="etiqueta">Vehículo seleccionado · ${vehiculo.categoria}</span>
            <h3><c:out value="${vehiculo.titulo}" /></h3>
            <div class="vehiculo-specs-chips">
                <span class="vehiculo-spec-chip">S/ <fmt:formatNumber value="${vehiculo.tarifaDiaria}" minFractionDigits="2" /> / día</span>
                <span class="vehiculo-spec-chip">Garantía S/ <fmt:formatNumber value="${vehiculo.depositoGarantia}" minFractionDigits="2" /></span>
                <span class="vehiculo-spec-chip"><c:out value="${vehiculo.transmision}" /></span>
                <span class="vehiculo-spec-chip"><c:out value="${vehiculo.combustible}" /></span>
                <span class="vehiculo-spec-chip"><c:out value="${vehiculo.sucursalActualNombre}" /></span>
            </div>
        </div>
    </c:if>

    <c:if test="${esTrabajador}">
        <div class="alerta alerta-aviso-correo">
            Has iniciado sesión con una cuenta de trabajador. Para registrar alquileres en mostrador usa
            <a href="${ctx}/reservas-alquiler/nuevo" style="font-weight: 700;">Reservas de Alquiler</a>,
            o continúa abajo en modo invitado para probar el flujo público.
        </div>
    </c:if>

    <section class="opciones-grid" aria-label="Opciones para reservar alquiler">
        <article class="opcion-card destacada">
            <div>
                <span class="opcion-badge primaria">Rápido · Sin contraseña</span>
                <h2>Continuar como invitado</h2>
                <p style="color: var(--texto-suave); margin: 0 0 14px; font-size: 0.93rem;">
                    Ideal si solo deseas alquilar un vehículo puntual sin crear una cuenta todavía.
                </p>
                <ul class="opcion-lista">
                    <li><span>&#10003;</span> Completa tus datos y licencia en un solo paso.</li>
                    <li><span>&#10003;</span> Recibe tu comprobante oficial en PDF al instante.</li>
                    <li><span>&#10003;</span> Consulta tu reserva cuando quieras con tu código y documento.</li>
                    <li><span>&#10003;</span> Si luego creas cuenta con el mismo correo, heredarás tu historial.</li>
                </ul>
            </div>
            <div>
                <a class="btn" style="width: 100%; text-align: center;"
                   href="${ctx}/checkout/alquiler?modo=invitado<c:if test='${not empty vehiculoParam}'>&amp;vehiculo=${vehiculoParam}</c:if>">
                    Realizar reserva como invitado &rarr;
                </a>
            </div>
        </article>

        <article class="opcion-card">
            <div>
                <span class="opcion-badge">Recomendado · Historial completo</span>
                <h2>Iniciar sesión o crear cuenta</h2>
                <p style="color: var(--texto-suave); margin: 0 0 14px; font-size: 0.93rem;">
                    Tus datos quedan precargados y tendrás acceso permanente a todos tus alquileres y compras.
                </p>
                <ul class="opcion-lista">
                    <li><span>&#10003;</span> Formulario más rápido con tus datos ya guardados.</li>
                    <li><span>&#10003;</span> Panel personal <strong>Mis Reservas</strong> con todo tu historial.</li>
                    <li><span>&#10003;</span> Habilitado también para separar y comprar vehículos.</li>
                    <li><span>&#10003;</span> Regresas automáticamente a este mismo vehículo tras ingresar.</li>
                </ul>
            </div>
            <div style="display: grid; gap: 10px;">
                <a class="btn btn-secundario" style="width: 100%; text-align: center;"
                   href="${ctx}/login?siguiente=${siguienteCodificado}">
                    Iniciar sesión
                </a>
                <a class="btn btn-secundario" style="width: 100%; text-align: center; background: #f4f7ff;"
                   href="${ctx}/registro?siguiente=${siguienteCodificado}">
                    Crear cuenta nueva
                </a>
            </div>
        </article>
    </section>
</main>
</body>
</html>
