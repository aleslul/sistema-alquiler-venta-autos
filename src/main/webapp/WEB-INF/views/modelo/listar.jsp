<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Modelos de Vehículos</title>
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
    <jsp:param name="activo" value="modelos" />
    <jsp:param name="titulo" value="Modelos" />
</jsp:include>

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Modelos de Vehículos</h1>
        </div>
        <div class="acciones">
            <a class="btn" href="${ctx}/modelos?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nuevo Modelo</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <!-- ===== Filtros en tiempo real ===== -->
    <div class="filtros">
        <div class="filtros-fila">
            <span class="filtros-etiqueta">Estado</span>
            <div class="segmento" id="filtroEstado">
                <button type="button" class="activo" data-valor="TODOS">Todos</button>
                <button type="button" data-valor="ACTIVO">Activos</button>
                <button type="button" data-valor="INACTIVO">Inactivos</button>
            </div>

            <div class="buscador">
                <input type="search" id="buscador" placeholder="Buscar por marca o modelo..." autocomplete="off">
            </div>
        </div>
    </div>

    <p class="contador">Mostrando <strong id="contadorFilas">0</strong> de <strong>${fn:length(modelos)}</strong> modelos</p>

    <!-- ===== Tabla ===== -->
    <div class="tabla-contenedor">
        <table class="tabla" id="tablaModelos">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Marca</th>
                    <th>Modelo</th>
                    <th class="num">Vehículos</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="mo" items="${modelos}">
                    <tr data-estado="${mo.activo ? 'ACTIVO' : 'INACTIVO'}"
                        data-texto="${fn:escapeXml(fn:toLowerCase(mo.nombreMarca))} ${fn:escapeXml(fn:toLowerCase(mo.nombre))}">
                        <td class="celda-id">${mo.modeloId}</td>
                        <td><c:out value="${mo.nombreMarca}" /></td>
                        <td><span class="celda-principal"><c:out value="${mo.nombre}" /></span></td>
                        <td class="num">${mo.totalVehiculos}</td>
                        <td>
                            <span class="badge ${mo.activo ? 'badge-activo' : 'badge-inactivo'}">
                                ${mo.activo ? 'Activo' : 'Inactivo'}
                            </span>
                        </td>
                        <td>
                            <div class="acciones">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/modelos?accion=editar&id=${mo.modeloId}">Editar</a>

                                <form method="post" action="${ctx}/modelos" style="margin:0;"
                                      onsubmit="return ${mo.activo} ? confirm('¿Desactivar el modelo ${fn:escapeXml(mo.nombreMarca)} ${fn:escapeXml(mo.nombre)}?') : true;">
                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                    <input type="hidden" name="accion" value="estado">
                                    <input type="hidden" name="id" value="${mo.modeloId}">
                                    <input type="hidden" name="activo" value="${!mo.activo}">
                                    <button type="submit" class="btn btn-sm ${mo.activo ? 'btn-peligro' : 'btn-secundario'}">
                                        ${mo.activo ? 'Desactivar' : 'Activar'}
                                    </button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty modelos and empty error}">
                    <tr><td colspan="6" class="vacio">No hay modelos registrados.</td></tr>
                </c:if>
                <tr id="filaSinResultados" style="display:none;">
                    <td colspan="6" class="vacio">Ningún modelo coincide con los filtros.</td>
                </tr>
            </tbody>
        </table>
    </div>
</div>

<script>
(function () {
    const filas = Array.from(document.querySelectorAll('#tablaModelos tbody tr[data-estado]'));
    const botones = document.querySelectorAll('#filtroEstado button');
    const buscador = document.getElementById('buscador');
    const contador = document.getElementById('contadorFilas');
    const sinResultados = document.getElementById('filaSinResultados');
    let estadoActual = 'TODOS';

    function aplicarFiltros() {
        const texto = buscador.value.trim().toLowerCase();
        let visibles = 0;

        filas.forEach(tr => {
            const coincideEstado = estadoActual === 'TODOS' || tr.dataset.estado === estadoActual;
            const coincideTexto = texto === '' || tr.dataset.texto.includes(texto);
            const mostrar = coincideEstado && coincideTexto;
            tr.style.display = mostrar ? '' : 'none';
            if (mostrar) visibles++;
        });

        contador.textContent = visibles;
        sinResultados.style.display = (filas.length > 0 && visibles === 0) ? '' : 'none';
    }

    botones.forEach(btn => {
        btn.addEventListener('click', () => {
            botones.forEach(b => b.classList.remove('activo'));
            btn.classList.add('activo');
            estadoActual = btn.dataset.valor;
            aplicarFiltros();
        });
    });

    buscador.addEventListener('input', aplicarFiltros);
    aplicarFiltros();
})();
</script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>