<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Gestión de Permisos | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
    <style>
        .permisos-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 20px;
            margin-bottom: 24px;
        }
        @media (max-width: 960px) {
            .permisos-grid { grid-template-columns: 1fr; }
        }
        .tarjeta-panel {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            padding: 20px;
        }
        .tarjeta-panel h2 {
            margin: 0 0 14px;
            font-size: 1.05rem;
        }
        .badge-completo { background: #dbeafe; color: #1d4ed8; }
        .badge-lectura  { background: #eff6ff; color: #2563eb; border: 1px solid #bfdbfe; }
        .badge-denegado { background: #fee2e2; color: #991b1b; }
        .badge-temporal { background: #e0f2fe; color: #0369a1; }
        .badge-expirado { background: #f1f5f9; color: #475569; }
        .tabla-compacta th, .tabla-compacta td { padding: 8px 10px; font-size: 0.84rem; }
    </style>
</head>
<body class="admin-body">

<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="permisos" />
    <jsp:param name="titulo" value="Permisos" />
</jsp:include>

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Permisos</h1>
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
            <strong>Revise los datos ingresados:</strong>
            <ul class="lista-errores">
                <c:forEach var="e" items="${errores}">
                    <li><c:out value="${e}" /></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <div class="permisos-grid">
        <!-- ===== Formulario para asignar/modificar permiso ===== -->
        <section class="tarjeta-panel">
            <h2>Otorgar o Modificar Permiso</h2>

            <form class="formulario" method="post" action="${ctx}/permisos" style="box-shadow:none; padding:0; border:none;">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="accion" value="guardar">

                <div class="grid-2">
                    <div class="campo">
                        <label for="tipoObjetivo">Aplicar permiso a</label>
                        <select id="tipoObjetivo" name="tipoObjetivo" required>
                            <option value="ROL">Un Rol completo</option>
                            <option value="USUARIO">Una Cuenta específica</option>
                        </select>
                    </div>

                    <div class="campo" id="campoRol">
                        <label for="rolObjetivo">Rol de Trabajador</label>
                        <select id="rolObjetivo" name="rolObjetivo">
                            <option value="">-- Seleccione un rol --</option>
                            <c:forEach var="rol" items="${rolesDelegables}">
                                <option value="${fn:escapeXml(rol)}"><c:out value="${fn:replace(rol, '_', ' ')}" /></option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="campo" id="campoUsuario" style="display:none;">
                        <label for="personaId">Cuenta de Trabajador</label>
                        <select id="personaId" name="personaId">
                            <option value="">-- Seleccione una cuenta --</option>
                            <c:forEach var="tr" items="${trabajadores}">
                                <option value="${tr.personaId()}">
                                    <c:out value="${tr.nombreCompleto()}" /> (<c:out value="${tr.codigoEmpleado()}" /> · <c:out value="${fn:replace(tr.rol(), '_', ' ')}" />)
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="campo">
                        <label for="modulo">Módulo del Sistema</label>
                        <select id="modulo" name="modulo" required>
                            <option value="">-- Seleccione un módulo --</option>
                            <c:forEach var="m" items="${modulos}">
                                <option value="${m.codigo()}">
                                    <c:out value="${m.etiqueta()}" /> (${m.rutaBase()})
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="campo">
                        <label for="nivelAcceso">Nivel de Acceso</label>
                        <select id="nivelAcceso" name="nivelAcceso" required>
                            <option value="COMPLETO">Acceso completo (Lectura y Escritura)</option>
                            <option value="LECTURA">Solo lectura (Consulta y Listado)</option>
                            <option value="DENEGADO">Denegado explícito (Bloquear acceso)</option>
                        </select>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="campo">
                        <label for="duracionTipo">Vigencia del Permiso</label>
                        <select id="duracionTipo" name="duracionTipo" required>
                            <option value="PERMANENTE">Permanente (hasta que un administrador lo cambie)</option>
                            <option value="1H">Temporal — 1 hora</option>
                            <option value="4H">Temporal — 4 horas</option>
                            <option value="24H">Temporal — 24 horas</option>
                            <option value="7D">Temporal — 7 días</option>
                            <option value="PERSONALIZADO">Temporal — Elegir fecha y hora exacta</option>
                        </select>
                    </div>

                    <div class="campo" id="campoFechaExp" style="display:none;">
                        <label for="fechaExpiracion">Válido hasta (fecha y hora)</label>
                        <input type="datetime-local" id="fechaExpiracion" name="fechaExpiracion">
                    </div>
                </div>

                <div class="campo">
                    <label for="motivo">Motivo / Observación (opcional)</label>
                    <input type="text" id="motivo" name="motivo" maxlength="255"
                           placeholder="Ej. Cobertura temporal de cierre mensual o delegación de inventario">
                </div>

                <div class="acciones" style="margin-top: 12px;">
                    <button type="submit" class="btn">Guardar Permiso</button>
                </div>
            </form>
        </section>

        <!-- ===== Referencia de política base por defecto ===== -->
        <section class="tarjeta-panel">
            <h2>Política Base</h2>
            <div class="tabla-contenedor" style="max-height: 410px; overflow-y: auto;">
                <table class="tabla tabla-compacta">
                    <thead>
                        <tr>
                            <th>Módulo</th>
                            <th>Ruta</th>
                            <th>Política por defecto</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="m" items="${modulos}">
                            <tr>
                                <td><strong><c:out value="${m.etiqueta()}" /></strong></td>
                                <td><code><c:out value="${m.rutaBase()}" /></code></td>
                                <td><c:out value="${m.politicaPorDefecto()}" /></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>
    </div>

    <!-- ===== Historial y reglas activas ===== -->
    <section class="tarjeta-panel">
        <h2>Permisos Configurados (${fn:length(permisos)})</h2>

        <div class="tabla-contenedor">
            <table class="tabla tabla-compacta">
                <thead>
                    <tr>
                        <th>Objetivo</th>
                        <th>Módulo</th>
                        <th>Nivel</th>
                        <th>Vigencia</th>
                        <th>Estado</th>
                        <th>Motivo / Otorgado por</th>
                        <th>Acción</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${permisos}">
                        <tr>
                            <td>
                                <c:choose>
                                    <c:when test="${p.tipoObjetivo == 'ROL'}">
                                        <strong>Rol:</strong> <c:out value="${fn:replace(p.rolObjetivo, '_', ' ')}" />
                                    </c:when>
                                    <c:otherwise>
                                        <strong>Cuenta:</strong> <c:out value="${p.nombreObjetivo}" />
                                        <span class="celda-secundaria"><c:out value="${p.correoObjetivo}" /> · <c:out value="${fn:replace(p.rolCuenta, '_', ' ')}" /></span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td><strong><c:out value="${p.modulo}" /></strong></td>
                            <td>
                                <span class="badge ${p.nivelAcceso == 'COMPLETO' ? 'badge-completo' : (p.nivelAcceso == 'LECTURA' ? 'badge-lectura' : 'badge-denegado')}">
                                    <c:out value="${p.nivelAcceso}" />
                                </span>
                            </td>
                            <td>
                                <c:out value="${p.fechaExpiracionFormateada}" />
                                <span class="celda-secundaria">Creado: <c:out value="${p.fechaCreacionFormateada}" /></span>
                            </td>
                            <td>
                                <span class="badge ${p.vigente ? (p.temporal ? 'badge-temporal' : 'badge-completo') : 'badge-expirado'}">
                                    <c:out value="${p.estadoEtiqueta}" />
                                </span>
                            </td>
                            <td>
                                <c:out value="${not empty p.motivo ? p.motivo : '—'}" />
                                <span class="celda-secundaria">Por: <c:out value="${p.nombreAdmin}" /></span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${p.vigente}">
                                        <form method="post" action="${ctx}/permisos" style="margin:0;"
                                              onsubmit="return confirm('¿Revocar este permiso ahora?');">
                                            <input type="hidden" name="csrfToken" value="${csrfToken}">
                                            <input type="hidden" name="accion" value="revocar">
                                            <input type="hidden" name="id" value="${p.permisoAccesoId}">
                                            <button type="submit" class="btn btn-sm btn-peligro">Revocar</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <span style="color:#94a3b8; font-size:0.8rem;">Inactivo</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty permisos}">
                        <tr><td colspan="7" class="vacio">No hay permisos personalizados registrados. Se aplica la política base por defecto.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>

<script>
(function () {
    const selTipo = document.getElementById('tipoObjetivo');
    const campoRol = document.getElementById('campoRol');
    const campoUsuario = document.getElementById('campoUsuario');
    const selRol = document.getElementById('rolObjetivo');
    const selPersona = document.getElementById('personaId');

    const selDuracion = document.getElementById('duracionTipo');
    const campoFechaExp = document.getElementById('campoFechaExp');
    const inputFechaExp = document.getElementById('fechaExpiracion');

    function actualizarObjetivo() {
        const esUsuario = selTipo.value === 'USUARIO';
        campoRol.style.display = esUsuario ? 'none' : 'block';
        campoUsuario.style.display = esUsuario ? 'block' : 'none';
        selRol.required = !esUsuario;
        selPersona.required = esUsuario;
    }

    function actualizarDuracion() {
        const esPersonalizado = selDuracion.value === 'PERSONALIZADO';
        campoFechaExp.style.display = esPersonalizado ? 'block' : 'none';
        inputFechaExp.required = esPersonalizado;
    }

    selTipo.addEventListener('change', actualizarObjetivo);
    selDuracion.addEventListener('change', actualizarDuracion);
    actualizarObjetivo();
    actualizarDuracion();
})();
</script>
<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
