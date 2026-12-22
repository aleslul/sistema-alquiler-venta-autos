<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="hayFiltros" value="${not empty filtroQ or not empty filtroEstado or (not empty filtroGrupo and filtroGrupo != 'TODOS')}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Personas | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="personas" />
    <jsp:param name="titulo" value="Personas" />
</jsp:include>

<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Listado de Personas</h1>
        </div>
        <div class="acciones">
            <c:if test="${usuarioActual.admin}">
                <a class="btn" href="${ctx}/personas/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nueva Persona</a>
            </c:if>
        </div>
    </div>

    <!-- ===== Filtros en servidor ===== -->
    <form class="filtros-server" id="formFiltrosPersonas" method="get" action="${ctx}/personas">
        <input type="hidden" name="grupo" id="inputGrupo" value="${fn:escapeXml(filtroGrupo)}">
        <input type="hidden" name="subtipo" id="inputSubtipo" value="${fn:escapeXml(filtroSubtipo)}">

        <div class="filtros-server-fila">
            <span class="filtros-etiqueta">Mostrar</span>
            <div class="segmento" id="filtroGrupo" role="group" aria-label="Filtrar por grupo">
                <button type="button" class="${filtroGrupo == 'TODOS' ? 'activo' : ''}" data-valor="TODOS">Todos</button>
                <button type="button" class="${filtroGrupo == 'CLIENTE' ? 'activo' : ''}" data-valor="CLIENTE">Clientes</button>
                <button type="button" class="${filtroGrupo == 'TRABAJADOR' ? 'activo' : ''}" data-valor="TRABAJADOR">Trabajadores</button>
            </div>

            <div class="subfiltro ${filtroGrupo == 'CLIENTE' ? 'visible' : ''}" id="subfiltroClientes">
                <span class="filtros-etiqueta">Tipo</span>
                <div class="segmento" id="filtroSubtipo" role="group" aria-label="Filtrar subtipo de cliente">
                    <button type="button" class="${filtroSubtipo == 'TODOS' ? 'activo' : ''}" data-valor="TODOS">Todos</button>
                    <button type="button" class="${filtroSubtipo == 'CLIENTE_NATURAL' ? 'activo' : ''}" data-valor="CLIENTE_NATURAL">Naturales</button>
                    <button type="button" class="${filtroSubtipo == 'CLIENTE_JURIDICO' ? 'activo' : ''}" data-valor="CLIENTE_JURIDICO">Jurídicos</button>
                </div>
            </div>
        </div>

        <div class="filtros-server-fila">
            <input type="search" name="q" value="${fn:escapeXml(filtroQ)}"
                   placeholder="Buscar por nombre, documento, correo o código de empleado..."
                   aria-label="Buscar personas" autocomplete="off">

            <select name="estado" id="filtroEstado" aria-label="Filtrar por estado">
                <option value="">Todos los estados</option>
                <option value="Activo" ${filtroEstado == 'Activo' ? 'selected' : ''}>Activo</option>
                <option value="Inactivo" ${filtroEstado == 'Inactivo' ? 'selected' : ''}>Inactivo</option>
            </select>

            <button type="submit" class="btn btn-sm">Buscar</button>
            <c:if test="${hayFiltros}">
                <a class="btn btn-sm btn-secundario" href="${ctx}/personas">Limpiar</a>
            </c:if>
        </div>
    </form>

    <!-- ===== Tabla ===== -->
    <div class="tabla-contenedor">
        <table class="tabla" id="tablaPersonas">
            <thead>
                <tr>
                    <th>#</th>
                    <th>Tipo</th>
                    <th>Nombre / Razón social</th>
                    <th>Documento</th>
                    <th>Contacto</th>
                    <th>Estado</th>
                    <c:if test="${usuarioActual.admin}"><th>Acciones</th></c:if>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${personas}" varStatus="st">
                    <c:choose>
                        <c:when test="${p.codigoTipo == 'TRABAJADOR'}"><c:set var="claseTipo" value="tipo-trabajador" /></c:when>
                        <c:when test="${p.codigoTipo == 'CLIENTE_NATURAL'}"><c:set var="claseTipo" value="tipo-natural" /></c:when>
                        <c:when test="${p.codigoTipo == 'CLIENTE_JURIDICO'}"><c:set var="claseTipo" value="tipo-juridico" /></c:when>
                        <c:otherwise><c:set var="claseTipo" value="tipo-ninguno" /></c:otherwise>
                    </c:choose>
                    <tr>
                        <td class="celda-id">${pagina.desde() + st.index}</td>
                        <td><span class="tipo ${claseTipo}"><c:out value="${p.tipoRegistro}" /></span></td>
                        <td>
                            <span class="celda-principal"><c:out value="${p.nombreCompleto}" /></span>
                            <c:if test="${p.codigoTipo == 'TRABAJADOR'}">
                                <span class="celda-secundaria">Cód. <c:out value="${p.codigoEmpleado}" /></span>
                            </c:if>
                        </td>
                        <td>
                            <c:out value="${p.numeroDocumento}" />
                            <span class="celda-secundaria"><c:out value="${p.nombreTipoDocumento}" /></span>
                        </td>
                        <td>
                            <c:out value="${p.correo}" />
                            <c:if test="${not empty p.telefono}">
                                <span class="celda-secundaria"><c:out value="${p.telefono}" /></span>
                            </c:if>
                        </td>
                        <td>
                            <span class="badge-estado ${p.estadoUsuario == 'Activo' ? 'badge-activo' : 'badge-inactivo'}">
                                <c:out value="${p.estadoUsuario}" />
                            </span>
                        </td>
                        <c:if test="${usuarioActual.admin}">
                            <td>
                                <div class="acciones">
                                    <a class="btn btn-sm btn-secundario" href="${ctx}/personas/${p.token}/editar">Editar</a>
                                    <form method="post" action="${ctx}/personas"
                                          data-confirmar="¿Está seguro de eliminar el registro de ${fn:escapeXml(p.nombreCompleto)}? Esta acción no se puede deshacer."
                                          data-confirmar-titulo="Eliminar persona"
                                          data-confirmar-boton="Sí, eliminar"
                                          data-confirmar-tipo="peligro">
                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                        <input type="hidden" name="accion" value="eliminar">
                                        <input type="hidden" name="token" value="${p.token}">
                                        <button type="submit" class="btn btn-sm btn-peligro">Eliminar</button>
                                    </form>
                                </div>
                            </td>
                        </c:if>
                    </tr>
                </c:forEach>

                <c:if test="${empty personas}">
                    <tr>
                        <td colspan="${usuarioActual.admin ? 7 : 6}" class="ui-vacio">
                            <div class="ui-vacio-icono" aria-hidden="true">
                                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <circle cx="11" cy="11" r="8"></circle>
                                    <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
                                </svg>
                            </div>
                            <p class="ui-vacio-titulo">${hayFiltros ? 'Sin coincidencias' : 'No hay personas registradas'}</p>
                            <p class="ui-vacio-texto">
                                ${hayFiltros ? 'No se encontraron registros que coincidan con los criterios de búsqueda actuales.' : 'Comienza registrando un cliente natural, jurídico o un nuevo trabajador.'}
                            </p>
                            <c:choose>
                                <c:when test="${hayFiltros}">
                                    <a class="btn btn-sm btn-secundario" href="${ctx}/personas">Limpiar filtros</a>
                                </c:when>
                                <c:when test="${usuarioActual.admin}">
                                    <a class="btn btn-sm" href="${ctx}/personas/nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nueva Persona</a>
                                </c:when>
                            </c:choose>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <jsp:include page="/WEB-INF/views/componentes/paginacion.jsp">
        <jsp:param name="baseUrl" value="/personas" />
    </jsp:include>
</div>

<script src="${ctx}/assets/js/personas.js"></script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
