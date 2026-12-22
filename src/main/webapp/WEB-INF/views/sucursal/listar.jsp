<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sucursales | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
    <style>
        .grid-sucursales {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
            gap: 18px;
        }
        .card-sucursal {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            padding: 18px;
            display: flex;
            flex-direction: column;
            gap: 12px;
            transition: border-color 0.16s ease;
        }
        .card-sucursal:hover {
            border-color: var(--adm-blue-400);
        }
        .card-suc-top {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 8px;
        }
        .card-empresa {
            font-size: 12px;
            font-weight: 700;
            color: var(--adm-blue-700);
            text-transform: uppercase;
            letter-spacing: 0.03em;
        }
        .card-titulo {
            margin: 0;
            font-size: 18px;
            font-weight: 700;
            color: var(--adm-ink);
        }
        .card-info {
            display: flex;
            flex-direction: column;
            gap: 8px;
            font-size: 13.5px;
            color: var(--adm-muted);
            padding-top: 10px;
            border-top: 1px solid #edf3fc;
        }
        .info-item strong {
            color: var(--adm-ink);
            font-weight: 600;
        }
        .card-acciones {
            margin-top: auto;
            padding-top: 12px;
            border-top: 1px solid #edf3fc;
            display: flex;
            gap: 8px;
        }
        .card-acciones form { margin: 0; flex: 1; display: flex; }
        .card-acciones .btn { flex: 1; text-align: center; }
        .vacio-suc {
            grid-column: 1 / -1;
            text-align: center;
            padding: 36px 20px;
            background: #ffffff;
            border: 1px dashed #cbd5e1;
            border-radius: 8px;
            color: var(--adm-muted);
        }
    </style>
</head>
<body class="admin-body">

<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="sucursales" />
    <jsp:param name="titulo" value="Sucursales" />
</jsp:include>

<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Sucursales</h1>
        </div>
        <div class="acciones">
            <c:if test="${usuarioActual.admin}">
                <a class="btn" href="${ctx}/sucursales?accion=nuevo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Registrar Sede</a>
            </c:if>
        </div>
    </div>

    <c:if test="${not empty mensaje}">
        <div class="alerta alerta-exito"><c:out value="${mensaje}" /></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta alerta-error"><c:out value="${error}" /></div>
    </c:if>

    <div class="grid-sucursales">
        <c:forEach var="s" items="${sucursales}">
            <div class="card-sucursal">
                <div class="card-suc-top">
                    <span class="card-empresa"><c:out value="${s.nombreEmpresa}" /> · #${s.sucursalId}</span>
                    <span class="badge ${s.estadoSucursal == 'Activo' || s.estadoSucursal == 'Activa' ? 'badge-activo' : 'badge-inactivo'}">
                        <c:out value="${s.estadoSucursal}" />
                    </span>
                </div>

                <h3 class="card-titulo"><c:out value="${s.nombre}" /></h3>

                <div class="card-info">
                    <div class="info-item">
                        <strong>Dirección:</strong> <c:out value="${s.direccion}" />
                    </div>
                    <div class="info-item">
                        <strong>Horario:</strong> <c:out value="${s.horarioAtencion}" />
                    </div>
                </div>

                <c:if test="${usuarioActual.admin}">
                    <div class="card-acciones">
                        <a class="btn btn-sm btn-secundario" href="${ctx}/sucursales?accion=editar&id=${s.sucursalId}">Editar</a>
                        <form method="post" action="${ctx}/sucursales" onsubmit="return confirm('¿Eliminar definitivamente la sucursal ${s.nombre}?');">
                            <input type="hidden" name="csrfToken" value="${csrfToken}">
                            <input type="hidden" name="accion" value="eliminar">
                            <input type="hidden" name="id" value="${s.sucursalId}">
                            <button type="submit" class="btn btn-sm btn-peligro">Dar de Baja</button>
                        </form>
                    </div>
                </c:if>
            </div>
        </c:forEach>

        <c:if test="${empty sucursales and empty error}">
            <div class="vacio-suc">No hay sucursales registradas.</div>
        </c:if>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
