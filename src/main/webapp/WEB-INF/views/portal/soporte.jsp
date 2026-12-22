<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Soporte Técnico y Contacto | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/catalogo.css">
    <style>
        .soporte-grid {
            display: grid;
            grid-template-columns: 1.35fr 1fr;
            gap: 22px;
            align-items: start;
        }
        .soporte-card {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            padding: 20px;
        }
        .soporte-card h2 {
            margin: 0 0 14px;
            font-family: var(--fuente-texto);
            font-size: 16px;
            font-weight: 700;
            color: var(--texto);
        }
        .canal-lista {
            display: flex;
            flex-direction: column;
        }
        .canal-item {
            padding: 12px 0;
            border-bottom: 1px solid #e2e8f0;
        }
        .canal-item:first-child { padding-top: 0; }
        .canal-item:last-child { border-bottom: none; padding-bottom: 0; }
        .canal-item strong {
            display: block;
            font-size: 13.5px;
            color: var(--texto);
            margin-bottom: 2px;
        }
        .canal-item span {
            font-size: 13px;
            color: var(--texto-suave);
        }
        .sedes-lista {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
            gap: 14px;
            margin-top: 12px;
        }
        .sede-mini {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 6px;
            padding: 12px 14px;
        }
        .sede-mini strong { color: var(--texto); display: block; margin-bottom: 4px; font-size: 14px; }
        .sede-mini span { display: block; font-size: 13px; color: var(--texto-suave); }
        @media (max-width: 900px) {
            .soporte-grid { grid-template-columns: 1fr; }
        }
    </style>
</head>
<body class="catalogo-topbar-wrap">

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="soporte" />
</jsp:include>

<main class="catalogo-shell">
    <div class="catalogo-header-bar">
        <div>
            <h1>Soporte</h1>
        </div>
        <a class="btn btn-secundario btn-sm" href="${ctx}/faq">Preguntas frecuentes</a>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty errores}">
        <div class="alerta alerta-error">
            <strong>Revisa los siguientes datos:</strong>
            <ul class="lista-errores">
                <c:forEach var="e" items="${errores}">
                    <li><c:out value="${e}" /></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <div class="soporte-grid">
        <section class="soporte-card">
            <h2>Enviar consulta a Soporte</h2>
            <form class="formulario" method="post" action="${ctx}/soporte" autocomplete="off">
                <input type="hidden" name="csrfToken" value="${csrfToken}">

                <div class="grid-2">
                    <div class="campo">
                        <label for="nombre">Nombre completo</label>
                        <input type="text" id="nombre" name="nombre" maxlength="100" required
                               value="${not empty fNombre ? fn:escapeXml(fNombre) : (not empty usuarioActual ? fn:escapeXml(usuarioActual.nombre) : '')}">
                    </div>
                    <div class="campo">
                        <label for="correo">Correo electrónico</label>
                        <input type="email" id="correo" name="correo" maxlength="100" required
                               value="${not empty fCorreo ? fn:escapeXml(fCorreo) : (not empty usuarioActual ? fn:escapeXml(usuarioActual.correo) : '')}">
                    </div>
                </div>

                <div class="grid-2">
                    <div class="campo">
                        <label for="categoria">Motivo de consulta</label>
                        <select id="categoria" name="categoria" required>
                            <option value="">-- Seleccione --</option>
                            <option value="Alquiler" ${fCategoria == 'Alquiler' ? 'selected' : ''}>Alquiler y disponibilidad</option>
                            <option value="Venta" ${fCategoria == 'Venta' ? 'selected' : ''}>Separación o compra de vehículo</option>
                            <option value="Cuenta" ${fCategoria == 'Cuenta' ? 'selected' : ''}>Mi cuenta y documentos</option>
                            <option value="Incidencia" ${fCategoria == 'Incidencia' ? 'selected' : ''}>Asistencia en ruta / incidencia</option>
                            <option value="Empresa" ${fCategoria == 'Empresa' ? 'selected' : ''}>Cotización corporativa (Empresas)</option>
                            <option value="Otro" ${fCategoria == 'Otro' ? 'selected' : ''}>Otro tema</option>
                        </select>
                    </div>
                    <div class="campo">
                        <label for="codigoReserva">Código de reserva (opcional)</label>
                        <input type="text" id="codigoReserva" name="codigoReserva" maxlength="20"
                               placeholder="Ej. RA-2026-000012"
                               value="${fn:escapeXml(fCodigoReserva)}">
                    </div>
                </div>

                <div class="campo">
                    <label for="mensaje">Mensaje</label>
                    <textarea id="mensaje" name="mensaje" rows="4" maxlength="1000" required
                              placeholder="Cuéntanos en qué podemos ayudarte..."><c:out value="${fMensaje}" /></textarea>
                </div>

                <div class="acciones acciones-formulario">
                    <button type="submit" class="btn">Enviar mensaje</button>
                </div>
            </form>
        </section>

        <aside class="soporte-card">
            <h2>Canales Directos</h2>
            <div class="canal-lista">
                <div class="canal-item">
                    <strong>Central Telefónica</strong>
                    <span>(01) 480-2500 · Lunes a Sábado 08:00 – 20:00</span>
                </div>
                <div class="canal-item">
                    <strong>Asistencia en Ruta 24/7</strong>
                    <span>+51 999 480 250 (Emergencias de alquiler)</span>
                </div>
                <div class="canal-item">
                    <strong>Correo de Soporte</strong>
                    <span>soporte@becerraautos.pe</span>
                </div>
                <div class="canal-item">
                    <strong>Atención a Empresas</strong>
                    <span>corporativo@becerraautos.pe</span>
                </div>
            </div>
        </aside>
    </div>

    <c:if test="${not empty sucursales}">
        <section class="soporte-card" id="sedes" style="margin-top: 22px;">
            <h2>Nuestras Sucursales</h2>
            <div class="sedes-lista">
                <c:forEach var="s" items="${sucursales}">
                    <div class="sede-mini">
                        <strong><c:out value="${s.nombre}" /></strong>
                        <span><c:out value="${s.direccion}" /></span>
                        <span>Horario: <c:out value="${s.horarioAtencion}" /></span>
                    </div>
                </c:forEach>
            </div>
        </section>
    </c:if>
</main>

<jsp:include page="/WEB-INF/views/componentes/footer-publico.jsp" />
</body>
</html>
