<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<%-- Resolvemos dinámicamente los IDs de 'Disponible' e 'Inactivo' desde la BD --%>
<c:set var="idDisponible" value="1" />
<c:set var="idInactivo" value="6" />
<c:forEach var="ev" items="${estadosVehiculo}">
    <c:if test="${ev.nombre == 'Disponible'}"><c:set var="idDisponible" value="${ev.estadoVehiculoId}" /></c:if>
    <c:if test="${ev.nombre == 'Inactivo'}"><c:set var="idInactivo" value="${ev.estadoVehiculoId}" /></c:if>
</c:forEach>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Flota de Vehículos</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
</head>
<body>
<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Flota de Vehículos</h1>
            <p class="subtitulo">Gestión de unidades en modalidad de alquiler y venta</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/index.jsp">Inicio</a>
            <a class="btn btn-secundario" href="${ctx}/categorias">Categorías</a>
            <a class="btn btn-secundario" href="${ctx}/marcas">Marcas</a>
            <a class="btn btn-secundario" href="${ctx}/modelos">Modelos</a>
            <a class="btn" href="${ctx}/vehiculos?accion=nuevo">+ Nuevo Vehículo</a>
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
            <span class="filtros-etiqueta">Modalidad</span>
            <div class="segmento" id="filtroModalidad">
                <button type="button" class="activo" data-valor="TODOS">Todos</button>
                <button type="button" data-valor="Alquiler">Alquiler</button>
                <button type="button" data-valor="Venta">Venta</button>
            </div>

            <div class="buscador">
                <input type="search" id="buscador" placeholder="Buscar por placa, marca, modelo, categoría o sucursal..." autocomplete="off">
            </div>
        </div>
    </div>

    <p class="contador">Mostrando <strong id="contadorFilas">0</strong> de <strong>${fn:length(vehiculos)}</strong> vehículos</p>

    <!-- ===== Tabla ===== -->
    <div class="tabla-contenedor">
        <table class="tabla" id="tablaVehiculos">
            <thead>
                <tr>
                    <th>Placa</th>
                    <th>Marca / Modelo</th>
                    <th>Año</th>
                    <th>Categoría</th>
                    <th>Especificaciones</th>
                    <th>Sucursal</th>
                    <th>Modalidad y Detalle</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="v" items="${vehiculos}">
                    <tr data-modalidad="${fn:escapeXml(v.modalidad)}"
                        data-texto="${fn:escapeXml(fn:toLowerCase(v.placa))} ${fn:escapeXml(fn:toLowerCase(v.nombreMarca))} ${fn:escapeXml(fn:toLowerCase(v.nombreModelo))} ${fn:escapeXml(fn:toLowerCase(v.nombreCategoria))} ${fn:escapeXml(fn:toLowerCase(v.nombreSucursal))} ${fn:escapeXml(fn:toLowerCase(v.nombreEstado))}">
                        <td><strong><c:out value="${v.placa}" /></strong></td>
                        <td>
                            <span class="celda-principal"><c:out value="${v.nombreMarca}" /></span>
                            <span class="celda-secundaria"><c:out value="${v.nombreModelo}" /></span>
                        </td>
                        <td>${v.anio}</td>
                        <td><c:out value="${v.nombreCategoria}" /></td>
                        <td>
                            <c:out value="${v.nombreTransmision}" />
                            <span class="celda-secundaria">
                                <c:out value="${v.nombreCombustible}" /> · ${v.numPasajeros} pas. · ${v.numPuertas} ptas.
                            </span>
                        </td>
                        <td><c:out value="${v.nombreSucursal}" /></td>
                        <td>
                            <span class="celda-principal"><c:out value="${v.modalidad}" /></span>
                            <span class="celda-secundaria">
                                <fmt:formatNumber value="${v.kilometrajeActual}" groupingUsed="true" /> km
                            </span>
                            <c:if test="${v.venta and v.precioVenta != null}">
                                <span class="celda-secundaria">
                                    S/ <fmt:formatNumber value="${v.precioVenta}" minFractionDigits="2" maxFractionDigits="2" />
                                    <c:if test="${not empty v.nombreCondicion}"> · <c:out value="${v.nombreCondicion}" /></c:if>
                                </span>
                            </c:if>
                            <c:if test="${v.alquiler and v.depositoGarantiaBase != null}">
                                <span class="celda-secundaria">
                                    Garantía: S/ <fmt:formatNumber value="${v.depositoGarantiaBase}" minFractionDigits="2" maxFractionDigits="2" />
                                </span>
                            </c:if>
                        </td>
                        <td>
                            <span class="badge ${v.nombreEstado == 'Disponible' ? 'badge-activo' : 'badge-inactivo'}">
                                <c:out value="${v.nombreEstado}" />
                            </span>
                        </td>
                        <td>
                            <div class="acciones">
                                <a class="btn btn-sm btn-secundario" href="${ctx}/vehiculos?accion=editar&id=${v.vehiculoId}">Editar</a>

                                <form method="post" action="${ctx}/vehiculos" style="margin:0;"
                                      onsubmit="return ${!v.inactivo} ? confirm('¿Desactivar el vehículo con placa ${fn:escapeXml(v.placa)}?') : true;">
                                    <input type="hidden" name="accion" value="estado">
                                    <input type="hidden" name="id" value="${v.vehiculoId}">
                                    <input type="hidden" name="estadoVehiculoId" value="${v.inactivo ? idDisponible : idInactivo}">
                                    <button type="submit" class="btn btn-sm ${v.inactivo ? 'btn-secundario' : 'btn-peligro'}">
                                        ${v.inactivo ? 'Reactivar' : 'Desactivar'}
                                    </button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty vehiculos and empty error}">
                    <tr><td colspan="9" class="vacio">No hay vehículos registrados.</td></tr>
                </c:if>
                <tr id="filaSinResultados" style="display:none;">
                    <td colspan="9" class="vacio">Ningún vehículo coincide con los filtros.</td>
                </tr>
            </tbody>
        </table>
    </div>
</div>

<script>
(function () {
    const filas = Array.from(document.querySelectorAll('#tablaVehiculos tbody tr[data-modalidad]'));
    const botones = document.querySelectorAll('#filtroModalidad button');
    const buscador = document.getElementById('buscador');
    const contador = document.getElementById('contadorFilas');
    const sinResultados = document.getElementById('filaSinResultados');
    let modalidadActual = 'TODOS';

    function aplicarFiltros() {
        const texto = buscador.value.trim().toLowerCase();
        let visibles = 0;

        filas.forEach(tr => {
            const coincideMod = modalidadActual === 'TODOS' || tr.dataset.modalidad === modalidadActual;
            const coincideTexto = texto === '' || tr.dataset.texto.includes(texto);
            const mostrar = coincideMod && coincideTexto;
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
            modalidadActual = btn.dataset.valor;
            aplicarFiltros();
        });
    });

    buscador.addEventListener('input', aplicarFiltros);
    aplicarFiltros();
})();
</script>
</body>
</html>