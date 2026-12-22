<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%--
  Fragmento reutilizable de selector con búsqueda remota (vanilla JS).
  Parámetros esperados vía <jsp:param>:
    - id           : ID base único en la página (ej. "buscadorCliente")
    - name         : Nombre del input hidden que enviará el token opaco (ej. "clienteToken")
    - label        : Texto del <label>
    - endpoint     : URL completa del endpoint GET JSON (ej. "${ctx}/api/clientes")
    - placeholder  : Texto guía del input
    - required     : "true" o "false"
    - valorToken   : Token inicial si ya hay un registro seleccionado
    - valorTexto   : Texto principal del chip inicial
    - valorDetalle : Texto secundario del chip inicial
    - ayuda        : Texto de ayuda opcional debajo del campo
--%>
<c:set var="_bsId" value="${param.id}" />
<c:set var="_bsListaId" value="${param.id}_lista" />
<div class="campo">
    <label for="${_bsId}_input"><c:out value="${param.label}" /></label>
    <div class="buscador-select"
         id="${_bsId}"
         data-buscador-select
         data-url="${fn:escapeXml(param.endpoint)}"
         data-min-chars="2"
         data-debounce="250"
         data-required="${param.required == 'true' ? 'true' : 'false'}"
         data-inicial-token="${fn:escapeXml(param.valorToken)}"
         data-inicial-texto="${fn:escapeXml(param.valorTexto)}"
         data-inicial-detalle="${fn:escapeXml(param.valorDetalle)}">

        <input type="hidden"
               class="buscador-select-valor"
               name="${fn:escapeXml(param.name)}"
               value="${fn:escapeXml(param.valorToken)}">

        <div class="buscador-select-caja">
            <input type="text"
                   id="${_bsId}_input"
                   class="buscador-select-input"
                   role="combobox"
                   aria-autocomplete="list"
                   aria-expanded="false"
                   aria-controls="${_bsListaId}"
                   autocomplete="off"
                   placeholder="${fn:escapeXml(param.placeholder)}">
            <span class="buscador-select-icono" aria-hidden="true">
                <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons/icons.svg#ico-search"/></svg>
            </span>
        </div>

        <div class="buscador-select-chip" hidden>
            <div class="buscador-select-chip-info">
                <span class="buscador-select-chip-texto"></span>
                <span class="buscador-select-chip-detalle"></span>
            </div>
            <button type="button"
                    class="buscador-select-limpiar"
                    aria-label="Quitar selección"
                    title="Quitar selección"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons/icons.svg#ico-x"/></svg></button>
        </div>

        <ul id="${_bsListaId}"
            class="buscador-select-lista"
            role="listbox"
            hidden></ul>

        <p class="buscador-select-error" role="alert" hidden></p>
        <c:if test="${not empty param.ayuda}">
            <p class="buscador-select-ayuda"><c:out value="${param.ayuda}" /></p>
        </c:if>
    </div>
</div>
