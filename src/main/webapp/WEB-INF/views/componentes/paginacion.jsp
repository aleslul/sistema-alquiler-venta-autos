<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Paginación reutilizable en servidor.
  Usa el atributo de request ${pagina} (Pagina<T>) y preserva los filtros
  de consulta sin exponer nunca IDs.
  Parámetros <jsp:param>:
    - baseUrl : ruta relativa (ej. "/personas", "/reservas-venta")
--%>
<c:if test="${not empty pagina and pagina.totalElementos() > 0}">
    <nav class="ui-paginacion" aria-label="Paginación de resultados">
        <div class="ui-paginacion-info">
            Mostrando <strong>${pagina.desde()}–${pagina.hasta()}</strong> de <strong>${pagina.totalElementos()}</strong> registros
            (página <strong>${pagina.paginaActual()}</strong> de <strong>${pagina.totalPaginas()}</strong>)
        </div>

        <c:if test="${pagina.totalPaginas() > 1}">
            <div class="ui-paginacion-controles">
                <c:url var="urlAnterior" value="${param.baseUrl}">
                    <c:if test="${not empty filtroQ}"><c:param name="q" value="${filtroQ}" /></c:if>
                    <c:if test="${not empty filtroTipo}"><c:param name="tipo" value="${filtroTipo}" /></c:if>
                    <c:if test="${not empty filtroTipoId}"><c:param name="tipoId" value="${filtroTipoId}" /></c:if>
                    <c:if test="${not empty filtroResultadoId}"><c:param name="resultadoId" value="${filtroResultadoId}" /></c:if>
                    <c:if test="${not empty filtroSucursalId}"><c:param name="sucursalId" value="${filtroSucursalId}" /></c:if>
                    <c:if test="${not empty filtroGravedadId}"><c:param name="gravedadId" value="${filtroGravedadId}" /></c:if>
                    <c:if test="${not empty filtroEstadoPagoId}"><c:param name="estadoPagoId" value="${filtroEstadoPagoId}" /></c:if>
                    <c:if test="${not empty filtroEstado}"><c:param name="estado" value="${filtroEstado}" /></c:if>
                    <c:if test="${not empty filtroDesde}"><c:param name="desde" value="${filtroDesde}" /></c:if>
                    <c:if test="${not empty filtroHasta}"><c:param name="hasta" value="${filtroHasta}" /></c:if>
                    <c:if test="${not empty filtroGrupo and filtroGrupo != 'TODOS'}"><c:param name="grupo" value="${filtroGrupo}" /></c:if>
                    <c:if test="${not empty filtroSubtipo and filtroSubtipo != 'TODOS'}"><c:param name="subtipo" value="${filtroSubtipo}" /></c:if>
                    <c:param name="pagina" value="${pagina.paginaAnterior()}" />
                </c:url>
                <a class="ui-pag-btn ${pagina.tieneAnterior() ? '' : 'deshabilitado'}" href="${urlAnterior}" aria-label="Página anterior">Anterior</a>

                <c:forEach var="num" items="${pagina.paginasVisibles()}">
                    <c:url var="urlNum" value="${param.baseUrl}">
                        <c:if test="${not empty filtroQ}"><c:param name="q" value="${filtroQ}" /></c:if>
                        <c:if test="${not empty filtroTipo}"><c:param name="tipo" value="${filtroTipo}" /></c:if>
                        <c:if test="${not empty filtroTipoId}"><c:param name="tipoId" value="${filtroTipoId}" /></c:if>
                        <c:if test="${not empty filtroResultadoId}"><c:param name="resultadoId" value="${filtroResultadoId}" /></c:if>
                        <c:if test="${not empty filtroSucursalId}"><c:param name="sucursalId" value="${filtroSucursalId}" /></c:if>
                        <c:if test="${not empty filtroGravedadId}"><c:param name="gravedadId" value="${filtroGravedadId}" /></c:if>
                        <c:if test="${not empty filtroEstadoPagoId}"><c:param name="estadoPagoId" value="${filtroEstadoPagoId}" /></c:if>
                        <c:if test="${not empty filtroEstado}"><c:param name="estado" value="${filtroEstado}" /></c:if>
                        <c:if test="${not empty filtroDesde}"><c:param name="desde" value="${filtroDesde}" /></c:if>
                        <c:if test="${not empty filtroHasta}"><c:param name="hasta" value="${filtroHasta}" /></c:if>
                        <c:if test="${not empty filtroGrupo and filtroGrupo != 'TODOS'}"><c:param name="grupo" value="${filtroGrupo}" /></c:if>
                        <c:if test="${not empty filtroSubtipo and filtroSubtipo != 'TODOS'}"><c:param name="subtipo" value="${filtroSubtipo}" /></c:if>
                        <c:param name="pagina" value="${num}" />
                    </c:url>
                    <a class="ui-pag-btn ${num == pagina.paginaActual() ? 'activa' : ''}"
                       href="${urlNum}"
                       ${num == pagina.paginaActual() ? 'aria-current="page"' : ''}>${num}</a>
                </c:forEach>

                <c:url var="urlSiguiente" value="${param.baseUrl}">
                    <c:if test="${not empty filtroQ}"><c:param name="q" value="${filtroQ}" /></c:if>
                    <c:if test="${not empty filtroTipo}"><c:param name="tipo" value="${filtroTipo}" /></c:if>
                    <c:if test="${not empty filtroTipoId}"><c:param name="tipoId" value="${filtroTipoId}" /></c:if>
                    <c:if test="${not empty filtroResultadoId}"><c:param name="resultadoId" value="${filtroResultadoId}" /></c:if>
                    <c:if test="${not empty filtroSucursalId}"><c:param name="sucursalId" value="${filtroSucursalId}" /></c:if>
                    <c:if test="${not empty filtroGravedadId}"><c:param name="gravedadId" value="${filtroGravedadId}" /></c:if>
                    <c:if test="${not empty filtroEstadoPagoId}"><c:param name="estadoPagoId" value="${filtroEstadoPagoId}" /></c:if>
                    <c:if test="${not empty filtroEstado}"><c:param name="estado" value="${filtroEstado}" /></c:if>
                    <c:if test="${not empty filtroDesde}"><c:param name="desde" value="${filtroDesde}" /></c:if>
                    <c:if test="${not empty filtroHasta}"><c:param name="hasta" value="${filtroHasta}" /></c:if>
                    <c:if test="${not empty filtroGrupo and filtroGrupo != 'TODOS'}"><c:param name="grupo" value="${filtroGrupo}" /></c:if>
                    <c:if test="${not empty filtroSubtipo and filtroSubtipo != 'TODOS'}"><c:param name="subtipo" value="${filtroSubtipo}" /></c:if>
                    <c:param name="pagina" value="${pagina.paginaSiguiente()}" />
                </c:url>
                <a class="ui-pag-btn ${pagina.tieneSiguiente() ? '' : 'deshabilitado'}" href="${urlSiguiente}" aria-label="Página siguiente">Siguiente</a>
            </div>
        </c:if>
    </nav>
</c:if>
