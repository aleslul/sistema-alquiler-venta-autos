<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Preguntas Frecuentes (FAQ) | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/catalogo.css">
    <style>
        .faq-grid {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 20px;
        }
        .faq-grupo {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            padding: 20px;
        }
        .faq-grupo h2 {
            margin: 0 0 12px;
            font-family: var(--fuente-texto);
            font-size: 16px;
            font-weight: 700;
            color: var(--texto);
        }
        .faq-item {
            border-top: 1px solid #e6eef9;
            padding: 12px 0;
        }
        .faq-item:first-of-type { border-top: none; padding-top: 0; }
        .faq-item summary {
            cursor: pointer;
            font-weight: 600;
            font-size: 14px;
            color: #0f2147;
            list-style: none;
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 12px;
        }
        .faq-item summary::-webkit-details-marker { display: none; }
        .faq-item summary .ico {
            color: #1d4ed8;
            flex-shrink: 0;
        }
        .faq-item .faq-ico-minus { display: none; }
        .faq-item[open] .faq-ico-plus { display: none; }
        .faq-item[open] .faq-ico-minus { display: inline-block; }
        .faq-item p {
            margin: 8px 0 0;
            font-size: 13.5px;
            color: #5c6f94;
            line-height: 1.55;
        }
        @media (max-width: 860px) {
            .faq-grid { grid-template-columns: 1fr; }
        }
    </style>
</head>
<body class="catalogo-topbar-wrap">

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="faq" />
</jsp:include>

<main class="catalogo-shell">
    <div class="catalogo-header-bar">
        <div>
            <h1>Preguntas frecuentes</h1>
        </div>
        <a class="btn btn-secundario btn-sm" href="${ctx}/soporte">Contactar soporte</a>
    </div>

    <div class="faq-grid">
        <section class="faq-grupo">
            <h2>Alquiler de Vehículos</h2>
            <details class="faq-item" open>
                <summary>¿Necesito crear una cuenta para alquilar un auto?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>No es obligatorio. Puedes reservar en modo invitado ingresando tus datos y licencia una sola vez, o crear una cuenta para guardar tu historial y precargar tu información en futuros viajes.</p>
            </details>
            <details class="faq-item">
                <summary>¿Cuáles son los requisitos mínimos para alquilar?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>El conductor debe ser mayor de 21 años, presentar documento de identidad vigente (DNI, CE o Pasaporte) y licencia de conducir vigente hasta la fecha de devolución del vehículo.</p>
            </details>
            <details class="faq-item">
                <summary>¿Puedo agregar silla de bebé, GPS u otros accesorios?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>Sí. En la página de detalle de cada vehículo puedes elegir el plan de seguro y agregar accesorios disponibles en la sucursal seleccionada, viendo el costo total actualizado al instante.</p>
            </details>
            <details class="faq-item">
                <summary>¿El depósito de garantía es reembolsable?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>Sí. El depósito de garantía se devuelve íntegramente al finalizar el alquiler, siempre que el vehículo sea devuelto en las condiciones registradas en la inspección de entrega.</p>
            </details>
        </section>

        <section class="faq-grupo">
            <h2>Compra y Separación de Autos</h2>
            <details class="faq-item" open>
                <summary>¿Cómo funciona la separación online?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>Al abonar la cuota de separación (5% del valor del vehículo, mínimo S/ 1,000), la unidad queda bloqueada de inmediato a tu nombre y puedes descargar tu Proforma Comercial oficial en PDF.</p>
            </details>
            <details class="faq-item">
                <summary>¿La cuota de separación es reembolsable?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>No. La cuota de separación bloquea el inventario de forma exclusiva y no es reembolsable en caso de desistimiento, pero se descuenta al 100% del precio final al liquidar en concesionario.</p>
            </details>
            <details class="faq-item">
                <summary>¿Los vehículos en venta incluyen garantía?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>Sí. Cada unidad detalla en su ficha los meses de garantía vigentes (nuevos y seminuevos certificados) y pasa una inspección técnica pre-entrega antes de la firma.</p>
            </details>
            <details class="faq-item">
                <summary>¿Puedo comprar a nombre de mi empresa con RUC?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>Sí. Registra una cuenta como Empresa (Cliente Jurídico) con tu RUC y razón social para emitir la proforma corporativa y gestionar todas tus operaciones desde un solo perfil.</p>
            </details>
        </section>

        <section class="faq-grupo">
            <h2>Cuenta y Documentos</h2>
            <details class="faq-item">
                <summary>¿Cómo actualizo mi licencia de conducir o teléfono?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>Haz clic en tu nombre en la esquina superior derecha y selecciona <strong>Mi Perfil y Documentos</strong>. Ahí puedes actualizar tu licencia, fecha de vencimiento, dirección y contraseña.</p>
            </details>
            <details class="faq-item">
                <summary>Alquilé como invitado y luego creé cuenta, ¿pierdo mi historial?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>No. Si creas tu cuenta usando el mismo documento o correo electrónico, el sistema vincula automáticamente tus reservas anteriores dentro de <strong>Mis Reservas</strong>.</p>
            </details>
        </section>

        <section class="faq-grupo">
            <h2>Comprobantes y Asistencia</h2>
            <details class="faq-item">
                <summary>¿Dónde descargo mi comprobante o proforma en PDF?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>Al confirmar tu operación puedes descargarlo inmediatamente. Además, puedes consultarlo cuando quieras en <strong>Consultar reserva</strong> (con tu código y documento) o desde <strong>Mis Reservas</strong>.</p>
            </details>
            <details class="faq-item">
                <summary>¿Qué hago ante una incidencia en ruta?<svg width="16" height="16" class="ico faq-ico-plus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg><svg width="16" height="16" class="ico faq-ico-minus" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-minus"/></svg></summary>
                <p>Comunícate con nuestra línea de soporte técnico 24/7 desde la sección <a href="${ctx}/soporte">Soporte</a> indicando tu código de reserva para asistencia inmediata.</p>
            </details>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/componentes/footer-publico.jsp" />
</body>
</html>
