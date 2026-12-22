<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="esEdicion" value="${sucursal.sucursalId > 0}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${esEdicion ? 'Actualizar' : 'Registrar'} Sucursal | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin-layout.css">
    <style>
        .horario-box {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            padding: 14px;
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
            gap: 12px;
            margin-bottom: 10px;
        }
        .bloque-contactos {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            padding: 16px;
            margin-top: 16px;
        }
        .bloque-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 10px;
            margin-bottom: 12px;
        }
        .bloque-header h3 {
            margin: 0;
            font-size: 15px;
        }
        .fila-contacto {
            display: grid;
            grid-template-columns: 1fr 1.4fr auto;
            gap: 10px;
            align-items: center;
            margin-bottom: 10px;
        }
        .hint-vacio {
            color: var(--adm-muted);
            font-size: 13px;
            margin: 4px 0 0;
        }
        @media (max-width: 650px) {
            .fila-contacto { grid-template-columns: 1fr; }
        }
    </style>
</head>
<body class="admin-body">

<jsp:include page="/WEB-INF/views/layout/admin-inicio.jsp">
    <jsp:param name="activo" value="sucursales" />
    <jsp:param name="titulo" value="${esEdicion ? 'Editar Sucursal' : 'Nueva Sucursal'}" />
</jsp:include>

<div class="contenedor contenedor-angosto">
    <div class="encabezado">
        <div>
            <h1>${esEdicion ? 'Actualizar Sucursal' : 'Registrar Sucursal'}</h1>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/sucursales">Volver</a>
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
                <c:forEach var="e" items="${errores}">
                    <li><c:out value="${e}" /></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <form class="formulario" method="post" action="${ctx}/sucursales">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="sucursalId" value="${esEdicion ? sucursal.sucursalId : ''}">

        <div class="grid-2">
            <div class="campo">
                <label for="empresaId">Empresa</label>
                <select id="empresaId" name="empresaId" required>
                    <option value="">-- Seleccionar --</option>
                    <c:forEach var="emp" items="${empresas}">
                        <option value="${emp.empresaId}" ${emp.empresaId == sucursal.empresaId ? 'selected' : ''}>
                            <c:out value="${emp.razonSocial}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="campo">
                <label for="nombre">Nombre de Sede</label>
                <input type="text" id="nombre" name="nombre" maxlength="100" placeholder="Ej. Agencia Norte (Aeropuerto)" required value="${fn:escapeXml(sucursal.nombre)}">
            </div>
        </div>

        <div class="grid-2">
            <div class="campo">
                <label for="direccion">Dirección</label>
                <input type="text" id="direccion" name="direccion" maxlength="200" placeholder="Ubicación física exacta" required value="${fn:escapeXml(sucursal.direccion)}">
            </div>

            <div class="campo">
                <label for="estadoSucursalId">Estado Operativo</label>
                <select id="estadoSucursalId" name="estadoSucursalId" required>
                    <option value="">-- Seleccionar --</option>
                    <c:forEach var="es" items="${estadosSucursal}">
                        <option value="${es.estadoSucursalId}" ${es.estadoSucursalId == sucursal.estadoSucursalId ? 'selected' : ''}>
                            <c:out value="${es.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="campo">
            <label>Horario de Atención</label>
            <div class="horario-box">
                <div class="campo" style="margin:0;">
                    <label for="selectDias">Días</label>
                    <select id="selectDias" onchange="actualizarHorarioFinal()">
                        <option value="L-V">Lunes a Viernes</option>
                        <option value="L-S">Lunes a Sábado</option>
                        <option value="L-D">Lunes a Domingo (24h)</option>
                        <option value="Fines de semana">Fines de Semana</option>
                    </select>
                </div>
                <div class="campo" style="margin:0;">
                    <label for="horaApertura">Apertura</label>
                    <input type="time" id="horaApertura" value="08:00" onchange="actualizarHorarioFinal()">
                </div>
                <div class="campo" style="margin:0;">
                    <label for="horaCierre">Cierre</label>
                    <input type="time" id="horaCierre" value="18:00" onchange="actualizarHorarioFinal()">
                </div>
            </div>
            <input type="text" id="horarioAtencion" name="horarioAtencion" required
                   value="${fn:escapeXml(sucursal.horarioAtencion)}"
                   placeholder="Ej. L-V: 08:00 a 18:00"
                   style="font-weight: 600; color: var(--adm-blue-700);">
        </div>

        <div class="bloque-contactos">
            <div class="bloque-header">
                <h3>Teléfonos de Contacto</h3>
                <button type="button" class="btn btn-sm" onclick="agregarFilaTelefono()"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Añadir Teléfono</button>
            </div>

            <div id="listaTelefonos">
                <c:forEach var="t" items="${telefonos}">
                    <div class="fila-contacto">
                        <select name="tipoTelefonoId" required>
                            <option value="">-- Tipo --</option>
                            <c:forEach var="tt" items="${tiposTelefono}">
                                <option value="${tt.tipoTelefonoId}" ${tt.tipoTelefonoId == t.tipoTelefonoId ? 'selected' : ''}>
                                    <c:out value="${tt.nombre}" />
                                </option>
                            </c:forEach>
                        </select>
                        <input type="text" name="telefono" maxlength="20" placeholder="Ej. 074-234567 / 987654321" value="${fn:escapeXml(t.telefono)}" required>
                        <button type="button" class="btn btn-sm btn-peligro" onclick="quitarFila(this, 'listaTelefonos', 'vacioTelefonos')" aria-label="Quitar teléfono"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-x"/></svg></button>
                    </div>
                </c:forEach>
            </div>
            <p id="vacioTelefonos" class="hint-vacio" style="${not empty telefonos ? 'display:none;' : ''}">
                Sin teléfonos registrados.
            </p>
        </div>

        <div class="bloque-contactos">
            <div class="bloque-header">
                <h3>Correos por Área</h3>
                <button type="button" class="btn btn-sm" onclick="agregarFilaCorreo()"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-plus"/></svg>Añadir Correo</button>
            </div>

            <div id="listaCorreos">
                <c:forEach var="c" items="${correos}">
                    <div class="fila-contacto">
                        <select name="tipoAreaId" required>
                            <option value="">-- Área --</option>
                            <c:forEach var="ta" items="${tiposArea}">
                                <option value="${ta.tipoAreaId}" ${ta.tipoAreaId == c.tipoAreaId ? 'selected' : ''}>
                                    <c:out value="${ta.nombre}" />
                                </option>
                            </c:forEach>
                        </select>
                        <input type="email" name="correo" maxlength="100" placeholder="Ej. ventas@empresa.pe" value="${fn:escapeXml(c.correo)}" required>
                        <button type="button" class="btn btn-sm btn-peligro" onclick="quitarFila(this, 'listaCorreos', 'vacioCorreos')" aria-label="Quitar correo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-x"/></svg></button>
                    </div>
                </c:forEach>
            </div>
            <p id="vacioCorreos" class="hint-vacio" style="${not empty correos ? 'display:none;' : ''}">
                Sin correos registrados.
            </p>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/sucursales">Cancelar</a>
            <button type="submit" class="btn">${esEdicion ? 'Guardar Cambios' : 'Registrar Sucursal'}</button>
        </div>
    </form>
</div>

<template id="tplTelefono">
    <div class="fila-contacto">
        <select name="tipoTelefonoId" required>
            <option value="">-- Tipo --</option>
            <c:forEach var="tt" items="${tiposTelefono}">
                <option value="${tt.tipoTelefonoId}"><c:out value="${tt.nombre}" /></option>
            </c:forEach>
        </select>
        <input type="text" name="telefono" maxlength="20" placeholder="Ej. 074-234567 / 987654321" required>
        <button type="button" class="btn btn-sm btn-peligro" onclick="quitarFila(this, 'listaTelefonos', 'vacioTelefonos')" aria-label="Quitar teléfono"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-x"/></svg></button>
    </div>
</template>

<template id="tplCorreo">
    <div class="fila-contacto">
        <select name="tipoAreaId" required>
            <option value="">-- Área --</option>
            <c:forEach var="ta" items="${tiposArea}">
                <option value="${ta.tipoAreaId}"><c:out value="${ta.nombre}" /></option>
            </c:forEach>
        </select>
        <input type="email" name="correo" maxlength="100" placeholder="Ej. ventas@empresa.pe" required>
        <button type="button" class="btn btn-sm btn-peligro" onclick="quitarFila(this, 'listaCorreos', 'vacioCorreos')" aria-label="Quitar correo"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="${ctx}/assets/icons/icons.svg#ico-x"/></svg></button>
    </div>
</template>

<script>
function actualizarHorarioFinal() {
    const dias = document.getElementById('selectDias').value;
    const apertura = document.getElementById('horaApertura').value;
    const cierre = document.getElementById('horaCierre').value;
    if (apertura && cierre) {
        document.getElementById('horarioAtencion').value = dias + ": " + apertura + " a " + cierre;
    }
}

function agregarFilaTelefono() {
    const tpl = document.getElementById('tplTelefono').content.cloneNode(true);
    document.getElementById('listaTelefonos').appendChild(tpl);
    document.getElementById('vacioTelefonos').style.display = 'none';
}

function agregarFilaCorreo() {
    const tpl = document.getElementById('tplCorreo').content.cloneNode(true);
    document.getElementById('listaCorreos').appendChild(tpl);
    document.getElementById('vacioCorreos').style.display = 'none';
}

function quitarFila(boton, contenedorId, vacioId) {
    boton.parentElement.remove();
    const contenedor = document.getElementById(contenedorId);
    if (contenedor.children.length === 0) {
        document.getElementById(vacioId).style.display = 'block';
    }
}

window.addEventListener('DOMContentLoaded', () => {
    const inputHorario = document.getElementById('horarioAtencion');
    const val = inputHorario.value ? inputHorario.value.trim() : "";

    if (!val || val.length < 5 || !val.includes(" a ")) {
        actualizarHorarioFinal();
    } else {
        try {
            const partes = val.split(" a ");
            const cierre = partes[1].trim();
            const subPartes = partes[0].split(":");
            if (subPartes.length >= 2) {
                document.getElementById('selectDias').value = subPartes[0].trim();
                document.getElementById('horaApertura').value = subPartes[1].trim();
                document.getElementById('horaCierre').value = cierre;
            }
        } catch (e) {
            actualizarHorarioFinal();
        }
    }
});
</script>

<jsp:include page="/WEB-INF/views/layout/admin-fin.jsp" />
</body>
</html>
