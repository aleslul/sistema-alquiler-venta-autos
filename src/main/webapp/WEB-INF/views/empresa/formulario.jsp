<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esEdicion" value="${empresa.empresaId > 0}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${esEdicion ? 'Editar' : 'Nueva'} Empresa</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <style>
        .formulario textarea {
            width: 100%;
            padding: 10px 13px;
            font-family: inherit;
            font-size: 14px;
            color: var(--texto);
            background: #fbfdff;
            border: 1.5px solid var(--borde);
            border-radius: var(--radio-sm);
            resize: vertical;
        }
        .formulario textarea:focus {
            outline: none;
            background: var(--blanco);
            border-color: var(--azul);
            box-shadow: 0 0 0 4px rgba(68, 91, 219, .15);
        }
        .separador {
            margin: 30px 0 22px;
            border: 0;
            border-top: 1px solid var(--borde);
        }
    </style>
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="empresas" />
    <jsp:param name="titulo" value="Empresa" />
</jsp:include>

<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>${esEdicion ? 'Editar Empresa' : 'Nueva Empresa'}</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/empresas">Volver</a>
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
            <strong>Revise los siguientes datos:</strong>
            <ul class="lista-errores">
                <c:forEach var="err" items="${errores}">
                    <li><c:out value="${err}" /></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <form class="formulario" method="post" action="${ctx}/empresas">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="empresaId" value="${esEdicion ? empresa.empresaId : ''}">

        <div class="grid-2">
            <div class="campo">
                <label for="razonSocial">Razón Social</label>
                <input type="text" id="razonSocial" name="razonSocial" maxlength="150" required
                       value="${fn:escapeXml(empresa.razonSocial)}">
            </div>
            <div class="campo">
                <label for="ruc">RUC (11 dígitos)</label>
                <input type="text" id="ruc" name="ruc" maxlength="11" pattern="\d{11}" required
                       value="${fn:escapeXml(empresa.ruc)}">
            </div>
        </div>

        <div class="campo">
            <label for="logoUrl">URL del Logo (opcional)</label>
            <input type="text" id="logoUrl" name="logoUrl" maxlength="255" placeholder="Ej. assets/img/logo.png"
                   value="${fn:escapeXml(empresa.logoUrl)}">
        </div>

        <div class="campo">
            <label for="descripcionNosotros">Descripción / Nosotros (opcional)</label>
            <textarea id="descripcionNosotros" name="descripcionNosotros" rows="3"><c:out value="${empresa.descripcionNosotros}" /></textarea>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/empresas">Cancelar</a>
            <button type="submit" class="btn">${esEdicion ? 'Actualizar Empresa' : 'Registrar Empresa'}</button>
        </div>
    </form>

    <!-- ===== Sección de Directorio (solo en edición) ===== -->
    <c:if test="${esEdicion}">
        <hr class="separador">
        <h2 style="margin-bottom: 14px;">Directorio</h2>

        <div class="tabla-contenedor" style="margin-bottom: 22px;">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>Orden</th>
                        <th>Nombre completo</th>
                        <th>Cargo</th>
                        <th>Correo corporativo</th>
                        <th>Acción</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="m" items="${directorio}">
                        <tr>
                            <td class="celda-id">${m.ordenJerarquico}</td>
                            <td>
                                <span class="celda-principal"><c:out value="${m.nombres} ${m.apellidos}" /></span>
                                <c:if test="${not empty m.fotoUrl}">
                                    <span class="celda-secundaria">Foto: <c:out value="${m.fotoUrl}" /></span>
                                </c:if>
                            </td>
                            <td><c:out value="${m.nombreCargo}" /></td>
                            <td><c:out value="${m.correoCorporativo}" /></td>
                            <td>
                                <form method="post" action="${ctx}/empresas" onsubmit="return confirm('¿Quitar a ${m.nombres} ${m.apellidos} del directorio?');">
                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                    <input type="hidden" name="accion" value="eliminarMiembro">
                                    <input type="hidden" name="empresaId" value="${empresa.empresaId}">
                                    <input type="hidden" name="miembroId" value="${m.miembroId}">
                                    <button type="submit" class="btn btn-sm btn-peligro">Quitar</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty directorio}">
                        <tr><td colspan="5" class="vacio">Aún no hay miembros registrados en el directorio.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>

        <div class="seccion-tipo">
            <h3>Agregar miembro al directorio</h3>
            <form class="formulario" method="post" action="${ctx}/empresas">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="accion" value="agregarMiembro">
                <input type="hidden" name="empresaId" value="${empresa.empresaId}">

                <div class="grid-2">
                    <div class="campo">
                        <label for="nombres">Nombres</label>
                        <input type="text" id="nombres" name="nombres" maxlength="100" required>
                    </div>
                    <div class="campo">
                        <label for="apellidos">Apellidos</label>
                        <input type="text" id="apellidos" name="apellidos" maxlength="100" required>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="campo">
                        <label for="cargoId">Cargo</label>
                        <select id="cargoId" name="cargoId" required>
                            <option value="">-- Seleccione un cargo --</option>
                            <c:forEach var="c" items="${cargos}">
                                <option value="${c.cargoId}"><c:out value="${c.nombre}" /></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="campo">
                        <label for="ordenJerarquico">Orden Jerárquico</label>
                        <input type="number" id="ordenJerarquico" name="ordenJerarquico" min="1" value="1" required>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="campo">
                        <label for="correoCorporativo">Correo Corporativo (opcional)</label>
                        <input type="email" id="correoCorporativo" name="correoCorporativo" maxlength="100">
                    </div>
                    <div class="campo">
                        <label for="fotoUrl">URL de Foto (opcional)</label>
                        <input type="text" id="fotoUrl" name="fotoUrl" maxlength="255">
                    </div>
                </div>

                <div class="acciones acciones-formulario" style="margin-top: 12px;">
                    <button type="submit" class="btn"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Agregar Miembro</button>
                </div>
            </form>
        </div>
    </c:if>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>