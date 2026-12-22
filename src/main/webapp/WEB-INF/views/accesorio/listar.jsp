<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Accesorios y Stock por Sucursal</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
</head>
<body class="admin-body">
<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="accesorios" />
    <jsp:param name="titulo" value="Accesorios" />
</jsp:include>

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Accesorios y Stock por Sucursal</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/sucursales">Sucursales</a>
            <a class="btn" href="${ctx}/accesorios?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Nuevo Accesorio</a>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <!-- ===== 1. Catálogo de Accesorios ===== -->
    <h2 style="margin-bottom: 12px;">Catálogo de Accesorios</h2>
    <div class="tabla-contenedor" style="margin-bottom: 30px;">
        <table class="tabla">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Nombre</th>
                    <th>Tipo de Cobro</th>
                    <th>Costo</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="a" items="${accesorios}">
                    <tr>
                        <td class="celda-id">${a.accesorioId}</td>
                        <td><span class="celda-principal"><c:out value="${a.nombre}" /></span></td>
                        <td><c:out value="${a.nombreTipoCobro}" /></td>
                        <td>${a.costo}</td>
                        <td>
                            <div class="acciones">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/accesorios?accion=editar&id=${a.accesorioId}">Editar</a>
                                <form method="post" action="${ctx}/accesorios" onsubmit="return confirm('¿Eliminar el accesorio ${a.nombre}?');">
                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                    <input type="hidden" name="accion" value="eliminar">
                                    <input type="hidden" name="id" value="${a.accesorioId}">
                                    <button type="submit" class="btn btn-sm btn-peligro">Eliminar</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty accesorios}">
                    <tr><td colspan="5" class="vacio">No hay accesorios registrados en el catálogo.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <!-- ===== 2. Stock por Sucursal ===== -->
    <h2 style="margin-bottom: 12px;">Stock por Sucursal</h2>

    <form method="get" action="${ctx}/accesorios" class="filtros" style="flex-direction: row; align-items: center;">
        <label for="filtroSucursal" class="filtros-etiqueta">Filtrar sucursal:</label>
        <select id="filtroSucursal" name="sucursalId" onchange="this.form.submit()" style="max-width: 280px; padding: 8px 12px; border-radius: 8px; border: 1px solid var(--borde);">
            <option value="0">-- Todas las sucursales --</option>
            <c:forEach var="s" items="${sucursales}">
                <option value="${s.sucursalId}" ${s.sucursalId == sucursalFiltro ? 'selected' : ''}>
                    <c:out value="${s.nombre}" />
                </option>
            </c:forEach>
        </select>
    </form>

    <div class="tabla-contenedor" style="margin-bottom: 24px;">
        <table class="tabla">
            <thead>
                <tr>
                    <th>Sucursal</th>
                    <th>Accesorio</th>
                    <th>Stock Total</th>
                    <th>Stock Disponible</th>
                    <th>Acción</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="st" items="${stocks}">
                    <tr>
                        <td><c:out value="${st.nombreSucursal}" /></td>
                        <td><span class="celda-principal"><c:out value="${st.nombreAccesorio}" /></span></td>
                        <td>${st.stockTotal}</td>
                        <td>
                            <span class="badge ${st.stockDisponible > 0 ? 'badge-activo' : 'badge-inactivo'}">
                                ${st.stockDisponible}
                            </span>
                        </td>
                        <td>
                            <form method="post" action="${ctx}/accesorios" onsubmit="return confirm('¿Quitar este accesorio del stock de la sucursal?');">
                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                <input type="hidden" name="accion" value="eliminarStock">
                                <input type="hidden" name="sucursalId" value="${st.sucursalId}">
                                <input type="hidden" name="accesorioId" value="${st.accesorioId}">
                                <button type="submit" class="btn btn-sm btn-peligro">Quitar</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty stocks}">
                    <tr><td colspan="5" class="vacio">No hay stock asignado para el filtro seleccionado.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <div class="seccion-tipo">
        <h3>Asignar / Actualizar Stock en Sucursal</h3>
        <form class="formulario" method="post" action="${ctx}/accesorios">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <input type="hidden" name="accion" value="guardarStock">
            <div class="grid-2">
                <div class="campo">
                    <label for="stockSucursalId">Sucursal</label>
                    <select id="stockSucursalId" name="sucursalId" required>
                        <option value="">-- Seleccione --</option>
                        <c:forEach var="s" items="${sucursales}">
                            <option value="${s.sucursalId}" ${s.sucursalId == sucursalFiltro ? 'selected' : ''}>
                                <c:out value="${s.nombre}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="campo">
                    <label for="stockAccesorioId">Accesorio</label>
                    <select id="stockAccesorioId" name="accesorioId" required>
                        <option value="">-- Seleccione --</option>
                        <c:forEach var="a" items="${accesorios}">
                            <option value="${a.accesorioId}"><c:out value="${a.nombre}" /></option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="campo">
                <label for="stockTotal">Stock Total</label>
                <input type="number" id="stockTotal" name="stockTotal" min="0" value="1" required>
            </div>
            <div class="acciones acciones-formulario" style="margin-top: 10px;">
                <button type="submit" class="btn">Guardar Stock</button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>