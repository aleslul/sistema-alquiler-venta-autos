<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- Contenedor de Toasts para mensajes flash --%>
<div class="ui-toasts" id="uiToasts" aria-live="polite" aria-atomic="true">
    <c:if test="${not empty mensaje}">
        <div class="ui-toast ui-toast-exito" role="status">
            <span class="ui-toast-icono" aria-hidden="true">
                <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons/icons.svg#ico-check"/></svg>
            </span>
            <div class="ui-toast-cuerpo">
                <strong class="ui-toast-titulo">Operación exitosa</strong>
                <p class="ui-toast-texto"><c:out value="${mensaje}" /></p>
            </div>
            <button type="button" class="ui-toast-cerrar" aria-label="Cerrar notificación"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons/icons.svg#ico-x"/></svg></button>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="ui-toast ui-toast-error" role="alert">
            <span class="ui-toast-icono" aria-hidden="true">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="12" cy="12" r="10"></circle>
                    <line x1="12" y1="8" x2="12" y2="12"></line>
                    <line x1="12" y1="16" x2="12.01" y2="16"></line>
                </svg>
            </span>
            <div class="ui-toast-cuerpo">
                <strong class="ui-toast-titulo">Atención</strong>
                <p class="ui-toast-texto"><c:out value="${error}" /></p>
            </div>
            <button type="button" class="ui-toast-cerrar" aria-label="Cerrar notificación"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icons/icons.svg#ico-x"/></svg></button>
        </div>
    </c:if>
</div>

<%-- Modal de confirmación accesible (reemplaza confirm()) --%>
<div class="ui-modal-backdrop" id="uiModalConfirm" role="dialog" aria-modal="true" aria-labelledby="uiModalTitulo" aria-describedby="uiModalMensaje" hidden>
    <div class="ui-modal">
        <div class="ui-modal-header">
            <span class="ui-modal-icono" id="uiModalIcono" aria-hidden="true">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path>
                    <line x1="12" y1="9" x2="12" y2="13"></line>
                    <line x1="12" y1="17" x2="12.01" y2="17"></line>
                </svg>
            </span>
            <div>
                <h3 class="ui-modal-titulo" id="uiModalTitulo">Confirmar acción</h3>
                <p class="ui-modal-mensaje" id="uiModalMensaje"></p>
            </div>
        </div>
        <div class="ui-modal-acciones">
            <button type="button" class="btn btn-secundario" id="uiModalCancelar">Cancelar</button>
            <button type="button" class="btn btn-peligro" id="uiModalAceptar">Confirmar</button>
        </div>
    </div>
</div>
