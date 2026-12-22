<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mis Reservas | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
</head>
<body>

<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="mis-reservas" />
</jsp:include>

<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Mis Reservas</h1>
        </div>
        <div class="acciones">
            <a class="btn" href="${ctx}/catalogo/alquiler">Alquilar</a>
            <a class="btn btn-secundario" href="${ctx}/catalogo/venta">Comprar</a>
            <a class="btn btn-secundario" href="${ctx}/catalogo">Catálogo</a>
        </div>
    </div>

    <section style="margin-bottom: 24px;">
        <h2 style="font-size: 16px; font-weight: 700; margin: 0 0 10px; color: var(--texto);">Separaciones y compras</h2>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>N° Reserva</th>
                        <th>Vehículo</th>
                        <th>Modalidad / Sede</th>
                        <th>Precio</th>
                        <th>Separación / Saldo</th>
                        <th>Entrega</th>
                        <th>Estado</th>
                        <th>Proforma</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="v" items="${ventas}">
                    <c:choose>
                        <c:when test="${v.estado() == 'Confirmada'}"><c:set var="claseV" value="badge-confirmada" /></c:when>
                        <c:when test="${v.estado() == 'Finalizada'}"><c:set var="claseV" value="badge-finalizada" /></c:when>
                        <c:when test="${v.estado() == 'Cancelada'}"><c:set var="claseV" value="badge-cancelada" /></c:when>
                        <c:otherwise><c:set var="claseV" value="badge-pendiente" /></c:otherwise>
                    </c:choose>
                    <tr>
                        <td><span class="codigo-pill"><c:out value="${v.codigo()}" /></span></td>
                        <td>
                            <span class="celda-principal"><c:out value="${v.vehiculo()}" /></span>
                            <span class="celda-secundaria"><c:out value="${v.identificador()}" /></span>
                        </td>
                        <td>
                            <c:out value="${v.modalidad()}" />
                            <span class="celda-secundaria"><c:out value="${v.sucursal()}" /></span>
                        </td>
                        <td style="font-weight: 600; color: var(--marino);">S/ ${v.precioAcordado()}</td>
                        <td>
                            <strong style="color: #18794b;">S/ ${v.separacion()}</strong>
                            <span class="celda-secundaria">Saldo: S/ ${v.saldo()}</span>
                        </td>
                        <td><c:out value="${v.entregaPactada()}" /></td>
                        <td><span class="badge-estado ${claseV}"><c:out value="${v.estado()}" /></span></td>
                        <td>
                            <c:if test="${v.estado() != 'Cancelada'}">
                                <a class="btn btn-sm btn-proforma" href="${ctx}/mis-reservas/${v.token()}/proforma.pdf" target="_blank" rel="noopener">
                                    <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-download"/></svg>Proforma
                                </a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty ventas}">
                    <tr><td colspan="8" class="vacio">Aún no registras separaciones o compras de vehículos.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>

    <section>
        <h2 style="font-size: 16px; font-weight: 700; margin: 0 0 10px; color: var(--texto);">Alquileres</h2>
        <div class="tabla-contenedor">
            <table class="tabla">
                <thead>
                    <tr>
                        <th>N° Reserva</th>
                        <th>Vehículos</th>
                        <th>Recogida / Devolución</th>
                        <th>Sucursales</th>
                        <th>Total / Garantía</th>
                        <th>Estado</th>
                        <th>Comprobante</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="a" items="${alquileres}">
                    <c:choose>
                        <c:when test="${a.estado() == 'Confirmada'}"><c:set var="claseA" value="badge-confirmada" /></c:when>
                        <c:when test="${a.estado() == 'Finalizada'}"><c:set var="claseA" value="badge-finalizada" /></c:when>
                        <c:when test="${a.estado() == 'Cancelada'}"><c:set var="claseA" value="badge-cancelada" /></c:when>
                        <c:when test="${a.estado() == 'En curso'}"><c:set var="claseA" value="badge-en-curso" /></c:when>
                        <c:otherwise><c:set var="claseA" value="badge-pendiente" /></c:otherwise>
                    </c:choose>
                    <tr>
                        <td><span class="codigo-pill"><c:out value="${a.codigo()}" /></span></td>
                        <td><c:out value="${a.vehiculos()}" /></td>
                        <td>
                            <c:out value="${a.recogida()}" />
                            <span class="celda-secundaria">Hasta: <c:out value="${a.devolucion()}" /></span>
                        </td>
                        <td>
                            <c:out value="${a.sucursalRecogida()}" />
                            <span class="celda-secundaria">Dev.: <c:out value="${a.sucursalDevolucion()}" /></span>
                        </td>
                        <td>
                            <strong style="color: var(--marino);">S/ ${a.montoTotal()}</strong>
                            <span class="celda-secundaria" style="color: #18794b;">Garantía: S/ ${a.deposito()}</span>
                        </td>
                        <td><span class="badge-estado ${claseA}"><c:out value="${a.estado()}" /></span></td>
                        <td>
                            <c:if test="${a.estado() != 'Cancelada'}">
                                <a class="btn btn-sm btn-proforma" href="${ctx}/mis-reservas/${a.token()}/comprobante.pdf" target="_blank" rel="noopener">
                                    <svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-download"/></svg>Comprobante
                                </a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty alquileres}">
                    <tr><td colspan="7" class="vacio">Aún no registras reservas de alquiler.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>

</body>
</html>
