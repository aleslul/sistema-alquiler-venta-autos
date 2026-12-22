<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mi Perfil y Documentos | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/catalogo.css">
    <style>
        .perfil-grid {
            display: grid;
            grid-template-columns: 1.55fr 1fr;
            gap: 22px;
            align-items: start;
        }
        .perfil-card {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            padding: 20px;
        }
        .perfil-card h2 {
            margin: 0 0 14px;
            font-family: var(--fuente-texto);
            font-size: 16px;
            font-weight: 700;
            color: var(--texto);
        }
        .doc-box {
            border-top: 1px solid #e2e8f0;
            padding: 16px 0 4px;
            margin: 14px 0 8px;
        }
        .doc-box h3 {
            margin: 0 0 12px;
            font-family: var(--fuente-texto);
            font-size: 14px;
            font-weight: 700;
            color: var(--texto);
        }
        .aviso-doc {
            background: #eff6ff;
            border: 1px solid #bfdbfe;
            color: #1d4ed8;
            border-radius: 6px;
            padding: 10px 12px;
            font-size: 13px;
            margin-bottom: 14px;
        }
        @media (max-width: 900px) {
            .perfil-grid { grid-template-columns: 1fr; }
        }
    </style>
</head>
<body class="catalogo-topbar-wrap">

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="mi-perfil" />
</jsp:include>

<main class="catalogo-shell">
    <div class="catalogo-header-bar">
        <div>
            <h1>Mi perfil</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario btn-sm" href="${ctx}/mis-reservas">Mis reservas</a>
            <a class="btn btn-secundario btn-sm" href="${ctx}/catalogo">Catálogo</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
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

    <c:if test="${not empty persona}">
        <div class="perfil-grid">
            <!-- Datos y Documentos -->
            <section class="perfil-card">
                <h2>Datos de la Cuenta y Documentos</h2>

                <c:if test="${esNatural and (empty clienteNatural.licenciaConducir or licenciaPorVencer)}">
                    <div class="aviso-doc">
                        <c:choose>
                            <c:when test="${empty clienteNatural.licenciaConducir}">
                                Registra tu licencia de conducir vigente para agilizar futuros alquileres.
                            </c:when>
                            <c:otherwise>
                                Tu licencia de conducir está vencida o próxima a vencer. Actualízala antes de tu próximo alquiler.
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:if>

                <form class="formulario" method="post" action="${ctx}/mi-perfil" autocomplete="off">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <input type="hidden" name="accion" value="perfil">

                    <c:if test="${esNatural}">
                        <div class="grid-2">
                            <div class="campo">
                                <label for="nombres">Nombres</label>
                                <input type="text" id="nombres" name="nombres" maxlength="100" required
                                       value="${fn:escapeXml(clienteNatural.nombres)}">
                            </div>
                            <div class="campo">
                                <label for="apellidos">Apellidos</label>
                                <input type="text" id="apellidos" name="apellidos" maxlength="100" required
                                       value="${fn:escapeXml(clienteNatural.apellidos)}">
                            </div>
                        </div>
                        <div class="campo">
                            <label for="fechaNacimiento">Fecha de nacimiento</label>
                            <input type="date" id="fechaNacimiento" name="fechaNacimiento" required
                                   value="${clienteNatural.fechaNacimiento}">
                        </div>
                    </c:if>

                    <c:if test="${esJuridico}">
                        <div class="campo">
                            <label for="razonSocial">Razón Social</label>
                            <input type="text" id="razonSocial" name="razonSocial" maxlength="150" required
                                   value="${fn:escapeXml(clienteJuridico.razonSocial)}">
                        </div>
                        <div class="grid-2">
                            <div class="campo">
                                <label for="representanteLegal">Representante Legal</label>
                                <input type="text" id="representanteLegal" name="representanteLegal" maxlength="150" required
                                       value="${fn:escapeXml(clienteJuridico.representanteLegal)}">
                            </div>
                            <div class="campo">
                                <label for="giroNegocio">Giro del negocio</label>
                                <input type="text" id="giroNegocio" name="giroNegocio" maxlength="100"
                                       value="${fn:escapeXml(clienteJuridico.giroNegocio)}">
                            </div>
                        </div>
                    </c:if>

                    <div class="doc-box">
                        <h3>Documentos Importantes</h3>
                        <div class="grid-2">
                            <div class="campo">
                                <label for="tipoDocumentoId">Tipo de Documento</label>
                                <select id="tipoDocumentoId" name="tipoDocumentoId" required>
                                    <c:forEach var="td" items="${tiposDocumento}">
                                        <option value="${td.tipoDocumentoId}" ${td.tipoDocumentoId == persona.tipoDocumentoId ? 'selected' : ''}>
                                            <c:out value="${td.nombre}" />
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="campo">
                                <label for="numeroDocumento">Número de Documento</label>
                                <input type="text" id="numeroDocumento" name="numeroDocumento" maxlength="15" required
                                       value="${fn:escapeXml(persona.numeroDocumento)}">
                            </div>
                        </div>

                        <c:if test="${esNatural}">
                            <div class="grid-2">
                                <div class="campo">
                                    <label for="licenciaConducir">Licencia de Conducir</label>
                                    <input type="text" id="licenciaConducir" name="licenciaConducir" maxlength="9"
                                           placeholder="Ej. Q12345678"
                                           value="${fn:escapeXml(clienteNatural.licenciaConducir)}">
                                </div>
                                <div class="campo">
                                    <label for="fechaVencimientoLicencia">Vencimiento de Licencia</label>
                                    <input type="date" id="fechaVencimientoLicencia" name="fechaVencimientoLicencia"
                                           min="${hoy}"
                                           value="${clienteNatural.fechaVencimientoLicencia}">
                                </div>
                            </div>
                        </c:if>
                    </div>

                    <div class="grid-2">
                        <div class="campo">
                            <label for="correo">Correo Electrónico</label>
                            <input type="email" id="correo" name="correo" maxlength="100" required
                                   value="${fn:escapeXml(persona.correo)}">
                        </div>
                        <div class="campo">
                            <label for="telefono">Teléfono</label>
                            <input type="tel" id="telefono" name="telefono" maxlength="15"
                                   placeholder="Ej. 987654321"
                                   value="${fn:escapeXml(persona.telefono)}">
                        </div>
                    </div>

                    <div class="campo">
                        <label for="direccion">Dirección</label>
                        <input type="text" id="direccion" name="direccion" maxlength="200"
                               value="${fn:escapeXml(persona.direccion)}">
                    </div>

                    <div class="acciones acciones-formulario">
                        <button type="submit" class="btn">Guardar cambios</button>
                    </div>
                </form>
            </section>

            <!-- Cambio de Contraseña -->
            <section class="perfil-card">
                <h2>Seguridad de la Cuenta</h2>
                <form class="formulario" method="post" action="${ctx}/mi-perfil" autocomplete="off">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <input type="hidden" name="accion" value="contrasena">

                    <div class="campo">
                        <label for="contrasenaActual">Contraseña actual</label>
                        <input type="password" id="contrasenaActual" name="contrasenaActual" required>
                    </div>
                    <div class="campo">
                        <label for="contrasenaNueva">Nueva contraseña</label>
                        <input type="password" id="contrasenaNueva" name="contrasenaNueva" minlength="8" maxlength="100"
                               placeholder="Mínimo 8 caracteres" required>
                    </div>
                    <div class="campo">
                        <label for="confirmarContrasena">Confirmar nueva contraseña</label>
                        <input type="password" id="confirmarContrasena" name="confirmarContrasena" minlength="8" maxlength="100"
                               placeholder="Repite la nueva contraseña" required>
                    </div>

                    <div class="acciones acciones-formulario">
                        <button type="submit" class="btn btn-secundario">Actualizar contraseña</button>
                    </div>
                </form>
            </section>
        </div>
    </c:if>
</main>

<jsp:include page="/WEB-INF/views/componentes/footer-publico.jsp" />
</body>
</html>
