<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Nueva Reserva de Alquiler</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/buscador-select.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/componentes/topbar.jsp">
    <jsp:param name="activo" value="alquiler" />
</jsp:include>
<jsp:include page="/WEB-INF/views/componentes/ui-mensajes.jsp" />
<div class="contenedor">
    <div class="encabezado">
        <div>
            <h1>Nueva Reserva de Alquiler</h1>
            <p class="subtitulo">Consulte disponibilidad y registre el alquiler de múltiples vehículos</p>
        </div>
        <div class="acciones">
            <a class="btn btn-secundario" href="${ctx}/reservas-alquiler">&larr; Volver al listado</a>
        </div>
    </div>

    <c:if test="${not empty error}"><div class="alerta alerta-error"><c:out value="${error}"/></div></c:if>
    <c:if test="${not empty errores}">
        <div class="alerta alerta-error">
            <strong>Revise los siguientes datos:</strong>
            <ul class="lista-errores">
                <c:forEach var="e" items="${errores}"><li><c:out value="${e}"/></li></c:forEach>
            </ul>
        </div>
    </c:if>

    <form class="formulario" method="get" action="${ctx}/reservas-alquiler/nuevo">
        <input type="hidden" name="consultar" value="1">
        <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--marino);">
            <h3>1. Cliente y Fechas</h3>
            <div class="grid-2">
                <div>
                    <jsp:include page="/WEB-INF/views/componentes/buscador-select.jsp">
                        <jsp:param name="id" value="buscadorClienteAlquiler" />
                        <jsp:param name="name" value="clienteToken" />
                        <jsp:param name="label" value="Cliente Titular" />
                        <jsp:param name="endpoint" value="${ctx}/api/clientes" />
                        <jsp:param name="placeholder" value="Buscar por DNI, RUC, nombres o razón social..." />
                        <jsp:param name="required" value="true" />
                        <jsp:param name="valorToken" value="${clienteInicial != null ? clienteInicial.id() : ''}" />
                        <jsp:param name="valorTexto" value="${clienteInicial != null ? clienteInicial.texto() : ''}" />
                        <jsp:param name="valorDetalle" value="${clienteInicial != null ? clienteInicial.detalle() : ''}" />
                        <jsp:param name="ayuda" value="Solo clientes activos (escribe al menos 2 caracteres)." />
                    </jsp:include>
                </div>
                <div class="campo"></div>
            </div>
            <div class="grid-2">
                <div class="campo">
                    <label>Sucursal de Recogida</label>
                    <select name="sucursalRecogidaId" required>
                        <option value="">-- Seleccione --</option>
                        <c:forEach var="s" items="${sucursales}">
                            <option value="${s[0]}" ${param.sucursalRecogidaId == s[0].toString() ? 'selected' : ''}><c:out value="${s[1]}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="campo">
                    <label>Sucursal de Devolución</label>
                    <select name="sucursalDevolucionId" required>
                        <option value="">-- Seleccione --</option>
                        <c:forEach var="s" items="${sucursales}">
                            <option value="${s[0]}" ${param.sucursalDevolucionId == s[0].toString() ? 'selected' : ''}><c:out value="${s[1]}"/></option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="grid-2">
                <div class="campo">
                    <label>Fecha y Hora de Recogida</label>
                    <input type="datetime-local" name="fechaRecogida" value="<c:out value='${param.fechaRecogida}'/>" required>
                </div>
                <div class="campo">
                    <label>Fecha y Hora de Devolución</label>
                    <input type="datetime-local" name="fechaDevolucion" value="<c:out value='${param.fechaDevolucion}'/>" required>
                </div>
            </div>
            <div class="acciones">
                <button type="submit" class="btn">Buscar Disponibilidad</button>
            </div>
        </div>
    </form>

    <c:if test="${buscado}">
    <form class="formulario" method="post" action="${ctx}/reservas-alquiler" id="formReserva">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="clienteToken" value="<c:out value='${clienteTokenActual}'/>">
        <input type="hidden" name="sucursalRecogidaId" value="<c:out value='${param.sucursalRecogidaId}'/>">
        <input type="hidden" name="sucursalDevolucionId" value="<c:out value='${param.sucursalDevolucionId}'/>">
        <input type="hidden" name="fechaRecogida" id="fechaRecogida" value="<c:out value='${param.fechaRecogida}'/>">
        <input type="hidden" name="fechaDevolucion" id="fechaDevolucion" value="<c:out value='${param.fechaDevolucion}'/>">

        <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--azul);">
            <h3>2. Vehículos Disponibles y Conductores</h3>
            <c:choose>
                <c:when test="${empty vehiculos}">
                    <p class="nota" style="color: var(--texto-suave);">No hay vehículos disponibles para ese periodo en la sucursal de recogida.</p>
                </c:when>
                <c:otherwise>
                    <div class="tabla-contenedor">
                        <table class="tabla">
                            <thead>
                            <tr>
                                <th style="text-align:center;">Seleccionar</th>
                                <th><c:out value="${not empty etiquetaIdentificador ? etiquetaIdentificador : 'Placa / Identificador'}"/></th>
                                <th>Vehículo</th>
                                <th>Categoría</th>
                                <th>Transmisión</th>
                                <th>Tarifa/Día</th>
                                <th>Garantía</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="v" items="${vehiculos}">
                                <c:set var="cond" value="${conductores[v.vehiculoId]}" />
                                <tr>
                                    <td style="text-align:center;">
                                        <input type="checkbox" class="chk-veh" name="vehiculoToken" value="${v.token}"
                                               data-tarifa="${v.tarifaDiaria}" data-deposito="${v.depositoGarantia}"
                                               ${seleccionados.contains(v.vehiculoId) ? 'checked' : ''} style="width:18px; height:18px; cursor:pointer;">
                                    </td>
                                    <td><strong><c:out value="${v.identificador}"/></strong></td>
                                    <td><c:out value="${v.marca}"/> <c:out value="${v.modelo}"/></td>
                                    <td><c:out value="${v.categoria}"/> <span class="celda-secundaria">${v.numPasajeros} pas.</span></td>
                                    <td><c:out value="${v.transmision}"/></td>
                                    <td style="color:var(--marino); font-weight:600;">S/ ${v.tarifaDiaria}</td>
                                    <td>S/ ${v.depositoGarantia}</td>
                                </tr>
                                <tr class="fila-conductor" id="cond_${v.token}" style="display:none; background: #fbfdff;">
                                    <td></td>
                                    <td colspan="6" style="padding-bottom: 20px;">
                                        <span style="font-weight:600; color:var(--azul); display:block; margin-bottom:10px;">Datos del Conductor (<c:out value="${v.identificador}"/>)</span>
                                        <div class="grid-2">
                                            <div class="campo"><label>Nombres</label><input type="text" name="nombres_${v.token}" value="<c:out value='${cond.nombres}'/>"></div>
                                            <div class="campo"><label>Apellidos</label><input type="text" name="apellidos_${v.token}" value="<c:out value='${cond.apellidos}'/>"></div>
                                        </div>
                                        <div class="grid-2">
                                            <div class="campo"><label>N° Licencia</label><input type="text" name="licencia_${v.token}" maxlength="9" value="<c:out value='${cond.licencia}'/>"></div>
                                            <div class="campo"><label>Vencimiento Licencia</label><input type="date" name="venc_${v.token}" value="<c:out value='${cond.venc}'/>"></div>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <div class="grid-2">
            <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--azul);">
                <h3>3. Accesorios Extras</h3>
                <c:choose>
                    <c:when test="${empty accesorios}"><p style="color:var(--texto-suave);">No hay accesorios disponibles.</p></c:when>
                    <c:otherwise>
                        <div class="tabla-contenedor">
                            <table class="tabla">
                                <thead><tr><th>Accesorio</th><th>Precio</th><th>Stock</th><th>Cant.</th></tr></thead>
                                <tbody>
                                <c:forEach var="a" items="${accesorios}">
                                    <c:set var="claveAcc" value="acc_${a.accesorioId}"/>
                                    <tr>
                                        <td><c:out value="${a.nombre}"/> <span class="celda-secundaria"><c:out value="${a.tipoCobro}"/></span></td>
                                        <td>S/ ${a.costo}</td>
                                        <td>${a.stockPeriodo}</td>
                                        <td><input type="number" class="num-acc" name="acc_${a.accesorioId}" min="0" max="${a.stockPeriodo}" value="${empty param[claveAcc] ? 0 : param[claveAcc]}" data-costo="${a.costo}" data-tipo="<c:out value='${a.tipoCobro}'/>"></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--azul);">
                <h3>4. Seguro (Por reserva)</h3>
                <div class="campo">
                    <label style="display:flex; align-items:center; gap:8px; font-weight:normal; margin-bottom:10px;">
                        <input type="radio" name="seguroId" value="0" data-costo="0" ${empty param.seguroId or param.seguroId == '0' ? 'checked' : ''} style="width:auto;"> Sin seguro
                    </label>
                    <c:forEach var="s" items="${seguros}">
                        <label style="display:flex; align-items:center; gap:8px; font-weight:normal; margin-bottom:10px;">
                            <input type="radio" name="seguroId" value="${s[0]}" data-costo="${s[2]}" ${param.seguroId == s[0].toString() ? 'checked' : ''} style="width:auto;">
                            <div>
                                <strong><c:out value="${s[1]}"/> (S/ ${s[2]}/día x auto)</strong>
                                <span class="celda-secundaria">Cobertura: S/ <c:out value="${s[3]}"/> | Límite Km: <c:out value="${s[4]}"/></span>
                            </div>
                        </label>
                    </c:forEach>
                </div>
            </div>
        </div>

        <div class="seccion-tipo" style="display:block; border-left: 4px solid #27ae60; background: #ebf7f0;">
            <h3 style="color: #1e8449;">Resumen Financiero y Pago</h3>
            <div style="display:grid; grid-template-columns: 1fr 1fr; gap:10px; max-width: 400px; font-size:14px; color:var(--texto);">
                <div>Días de Alquiler:</div><div style="text-align:right; font-weight:600;" id="rDias">0</div>
                <div>Costo Vehículos:</div><div style="text-align:right; font-weight:600;" id="rVeh">S/ 0.00</div>
                <div>Costo Accesorios:</div><div style="text-align:right; font-weight:600;" id="rAcc">S/ 0.00</div>
                <div>Costo Seguro:</div><div style="text-align:right; font-weight:600;" id="rSeg">S/ 0.00</div>
                <div style="font-weight:700; color:var(--marino); margin-top:8px; border-top:1px solid #c3e6cb; padding-top:8px;">TOTAL ALQUILER:</div>
                <div style="font-weight:700; color:var(--marino); text-align:right; margin-top:8px; border-top:1px solid #c3e6cb; padding-top:8px;" id="rTotal">S/ 0.00</div>
                <div style="font-weight:700; color:#27ae60; margin-top:4px;">Garantía (Reembolsable):</div>
                <div style="font-weight:700; color:#27ae60; text-align:right; margin-top:4px;" id="rDep">S/ 0.00</div>
            </div>
            <p style="font-size:12px; color:#7a5a1c; margin-top:15px;">El monto Total + Garantía será procesado en caja al registrar.</p>
        </div>

        <div class="acciones acciones-formulario">
            <a class="btn btn-secundario" href="${ctx}/reservas-alquiler">Cancelar</a>
            <button type="submit" class="btn btn-exito" data-texto-carga="Registrando...">Registrar y Cobrar</button>
        </div>
    </form>

    <script>
    (function () {
        var form = document.getElementById('formReserva');
        if (!form) return;
        var dinero = function (n) { return 'S/ ' + n.toFixed(2); };

        function dias() {
            var a = new Date(document.getElementById('fechaRecogida').value);
            var b = new Date(document.getElementById('fechaDevolucion').value);
            var ms = b - a;
            return isNaN(ms) || ms <= 0 ? 0 : Math.ceil(ms / 86400000);
        }

        function recalcular() {
            var d = dias(), veh = 0, dep = 0, nVeh = 0, acc = 0, seg = 0;
            
            form.querySelectorAll('.chk-veh').forEach(function (c) {
                var fila = document.getElementById('cond_' + c.value);
                if (fila) fila.style.display = c.checked ? '' : 'none';
                if (c.checked) {
                    nVeh++;
                    veh += parseFloat(c.dataset.tarifa) * d;
                    dep += parseFloat(c.dataset.deposito);
                }
            });
            
            form.querySelectorAll('.num-acc').forEach(function (n) {
                var cant = parseInt(n.value, 10) || 0;
                var porDia = /d.a/i.test(n.dataset.tipo || '');
                acc += cant * parseFloat(n.dataset.costo) * (porDia ? d : 1);
            });
            
            var radio = form.querySelector('input[name="seguroId"]:checked');
            if (radio) seg = parseFloat(radio.dataset.costo) * d * nVeh;

            document.getElementById('rDias').textContent = d;
            document.getElementById('rVeh').textContent = dinero(veh);
            document.getElementById('rAcc').textContent = dinero(acc);
            document.getElementById('rSeg').textContent = dinero(seg);
            document.getElementById('rTotal').textContent = dinero(veh + acc + seg);
            document.getElementById('rDep').textContent = dinero(dep);
        }

        form.addEventListener('change', recalcular);
        form.addEventListener('input', recalcular);
        recalcular();
    })();
    </script>
    </c:if>
</div>
<script src="${ctx}/assets/js/ui-componentes.js"></script>
<script src="${ctx}/assets/js/buscador-select.js"></script>
</body>
</html>