<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Crear Cuenta | Becerra Autos</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/personas.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/inicio-moderno.css">
</head>
<body class="registro-body">
<main class="registro-shell">
    <div class="registro-topbar">
        <a class="ui-brand" href="${ctx}/login">
            <span class="ui-brand-marca" aria-hidden="true">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                    <circle cx="7.5" cy="17.5" r="1.5"></circle>
                    <circle cx="16.5" cy="17.5" r="1.5"></circle>
                </svg>
            </span>
            <span>Becerra Autos</span>
        </a>
        <a class="btn btn-sm btn-secundario"
           href="${ctx}/login<c:if test='${not empty siguienteCodificado}'>?siguiente=${siguienteCodificado}</c:if>">&larr; Volver a iniciar sesión</a>
    </div>

    <section class="contenedor registro-card">
        <div class="encabezado">
            <div>
                <h1>Crear cuenta de cliente</h1>
                <p class="subtitulo">Regístrate como persona natural o empresa para acceder a nuestro portal</p>
            </div>
        </div>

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

        <form class="formulario" id="formRegistroCliente" method="post" action="${ctx}/registro" autocomplete="off">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <input type="hidden" name="tipoRegistro" id="tipoRegistro" value="${fn:escapeXml(tipoRegistro)}">
            <c:if test="${not empty siguiente}">
                <input type="hidden" name="siguiente" value="<c:out value='${siguiente}'/>">
            </c:if>

            <!-- 1. Selector visual de tipo de cliente -->
            <div class="campo">
                <label>1. ¿Cómo deseas registrarte?</label>
                <div class="tipo-cuenta-grid" role="radiogroup" aria-label="Tipo de cliente">
                    <button type="button"
                            class="tipo-cuenta-opcion ${tipoRegistro == 'CLIENTE_NATURAL' ? 'activo' : ''}"
                            data-tipo="CLIENTE_NATURAL"
                            aria-pressed="${tipoRegistro == 'CLIENTE_NATURAL' ? 'true' : 'false'}">
                        <span class="tipo-cuenta-icono" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                                <circle cx="12" cy="7" r="4"></circle>
                            </svg>
                        </span>
                        <div>
                            <strong>Persona Natural</strong>
                            <span>Para clientes particulares con DNI o documento personal</span>
                        </div>
                    </button>

                    <button type="button"
                            class="tipo-cuenta-opcion ${tipoRegistro == 'CLIENTE_JURIDICO' ? 'activo' : ''}"
                            data-tipo="CLIENTE_JURIDICO"
                            aria-pressed="${tipoRegistro == 'CLIENTE_JURIDICO' ? 'true' : 'false'}">
                        <span class="tipo-cuenta-icono" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="4" y="2" width="16" height="20" rx="2" ry="2"></rect>
                                <line x1="9" y1="22" x2="9" y2="12"></line>
                                <line x1="15" y1="22" x2="15" y2="12"></line>
                                <line x1="9" y1="6" x2="9.01" y2="6"></line>
                                <line x1="15" y1="6" x2="15.01" y2="6"></line>
                            </svg>
                        </span>
                        <div>
                            <strong>Empresa (Cliente Jurídico)</strong>
                            <span>Para compras o alquileres corporativos con RUC</span>
                        </div>
                    </button>
                </div>
            </div>

            <!-- 2. Datos específicos según tipo -->
            <div class="seccion-tipo" data-tipo="CLIENTE_NATURAL" style="display:none; border-left: 4px solid var(--azul);">
                <h3>2. Datos personales</h3>
                <div class="grid-2">
                    <div class="campo">
                        <label for="cn_nombres">Nombres</label>
                        <input type="text" id="cn_nombres" name="cn_nombres" maxlength="100"
                               value="${fn:escapeXml(clienteNatural.nombres)}"
                               pattern="[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]+" title="Solo se permiten letras">
                    </div>
                    <div class="campo">
                        <label for="cn_apellidos">Apellidos</label>
                        <input type="text" id="cn_apellidos" name="cn_apellidos" maxlength="100"
                               value="${fn:escapeXml(clienteNatural.apellidos)}"
                               pattern="[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]+" title="Solo se permiten letras">
                    </div>
                </div>
                <div class="grid-2">
                    <div class="campo">
                        <label for="cn_fechaNacimiento">Fecha de nacimiento</label>
                        <input type="date" id="cn_fechaNacimiento" name="cn_fechaNacimiento"
                               value="${clienteNatural.fechaNacimiento}">
                    </div>
                    <div class="campo">
                        <label for="cn_licencia">Licencia de conducir (opcional)</label>
                        <input type="text" id="cn_licencia" name="cn_licencia" maxlength="9"
                               placeholder="Ej. Q12345678"
                               value="${fn:escapeXml(clienteNatural.licenciaConducir)}"
                               pattern="[a-zA-Z0-9]{8,9}" title="8 o 9 caracteres alfanuméricos">
                    </div>
                </div>
                <div class="campo">
                    <label for="cn_fechaVencLicencia">Vencimiento de licencia (opcional)</label>
                    <input type="date" id="cn_fechaVencLicencia" name="cn_fechaVencLicencia"
                           value="${clienteNatural.fechaVencimientoLicencia}">
                </div>
            </div>

            <div class="seccion-tipo" data-tipo="CLIENTE_JURIDICO" style="display:none; border-left: 4px solid var(--marino);">
                <h3>2. Datos de la empresa</h3>
                <div class="campo">
                    <label for="cj_razonSocial">Razón Social</label>
                    <input type="text" id="cj_razonSocial" name="cj_razonSocial" maxlength="150"
                           placeholder="Ej. Transportes del Norte S.A.C."
                           value="${fn:escapeXml(clienteJuridico.razonSocial)}">
                </div>
                <div class="grid-2">
                    <div class="campo">
                        <label for="cj_representante">Representante Legal</label>
                        <input type="text" id="cj_representante" name="cj_representante" maxlength="150"
                               value="${fn:escapeXml(clienteJuridico.representanteLegal)}"
                               pattern="[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]+" title="Solo se permiten letras">
                    </div>
                    <div class="campo">
                        <label for="cj_giro">Giro del negocio (opcional)</label>
                        <input type="text" id="cj_giro" name="cj_giro" maxlength="100"
                               value="${fn:escapeXml(clienteJuridico.giroNegocio)}">
                    </div>
                </div>
            </div>

            <!-- 3. Documento y contacto -->
            <div class="seccion-tipo" style="display:block; border-left: 4px solid var(--crema);">
                <h3>3. Identificación y contacto</h3>
                <div class="grid-2">
                    <div class="campo">
                        <label for="tipoDocumentoId">Tipo de Documento</label>
                        <select id="tipoDocumentoId" name="tipoDocumentoId" required>
                            <option value="">-- Seleccione --</option>
                            <c:forEach var="td" items="${tiposDocumento}">
                                <option value="${td.tipoDocumentoId}"
                                        data-nombre="${fn:escapeXml(td.nombre)}"
                                        ${td.tipoDocumentoId == persona.tipoDocumentoId ? 'selected' : ''}>
                                    <c:out value="${td.nombre}" />
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="campo">
                        <label for="numeroDocumento">Número de Documento</label>
                        <input type="text" id="numeroDocumento" name="numeroDocumento" required
                               value="${fn:escapeXml(persona.numeroDocumento)}">
                    </div>
                </div>
                <div class="grid-2">
                    <div class="campo">
                        <label for="correo">Correo Electrónico</label>
                        <input type="email" id="correo" name="correo" maxlength="100" required
                               placeholder="correo@ejemplo.com"
                               value="${fn:escapeXml(persona.correo)}">
                    </div>
                    <div class="campo">
                        <label for="telefono">Teléfono (opcional)</label>
                        <input type="tel" id="telefono" name="telefono"
                               placeholder="Ej. 987654321"
                               value="${fn:escapeXml(persona.telefono)}"
                               pattern="[+]?[0-9\s]{9,15}" title="Número válido de 9 a 15 dígitos">
                    </div>
                </div>
                <div class="campo">
                    <label for="direccion">Dirección (opcional)</label>
                    <input type="text" id="direccion" name="direccion" maxlength="200"
                           value="${fn:escapeXml(persona.direccion)}">
                </div>
            </div>

            <!-- 4. Seguridad de acceso -->
            <div class="seccion-tipo" style="display:block; border-left: 4px solid #1e8e5a; background: #eff9f3;">
                <h3 style="color: #18794b;">4. Seguridad de acceso</h3>
                <div class="grid-2">
                    <div class="campo">
                        <label for="contrasena">Contraseña</label>
                        <div class="login-pass-wrap">
                            <input type="password" id="contrasena" name="contrasena"
                                   minlength="8" maxlength="100" required
                                   placeholder="Mínimo 8 caracteres">
                            <button type="button" class="login-pass-toggle" data-toggle-pass="contrasena">Mostrar</button>
                        </div>
                    </div>
                    <div class="campo">
                        <label for="confirmarContrasena">Confirmar Contraseña</label>
                        <div class="login-pass-wrap">
                            <input type="password" id="confirmarContrasena" name="confirmarContrasena"
                                   minlength="8" maxlength="100" required
                                   placeholder="Repite tu contraseña">
                            <button type="button" class="login-pass-toggle" data-toggle-pass="confirmarContrasena">Mostrar</button>
                        </div>
                    </div>
                </div>
                <p id="avisoClave" style="margin: 0; font-size: 12.5px; color: var(--peligro); font-weight: 600;" hidden>
                    Las contraseñas no coinciden.
                </p>
            </div>

            <div class="acciones acciones-formulario">
                <a class="btn btn-secundario"
                   href="${ctx}/login<c:if test='${not empty siguienteCodificado}'>?siguiente=${siguienteCodificado}</c:if>">Cancelar</a>
                <button type="submit" class="btn" data-texto-carga="Creando cuenta...">Crear mi cuenta</button>
            </div>

            <div class="login-registro-box" style="margin-top: 20px;">
                <p>¿Ya tienes una cuenta registrada?
                    <a href="${ctx}/login<c:if test='${not empty siguienteCodificado}'>?siguiente=${siguienteCodificado}</c:if>" style="font-weight: 700;">Inicia sesión aquí</a>
                </p>
            </div>
        </form>
    </section>
</main>

<script src="${ctx}/assets/js/ui-componentes.js"></script>
<script>
(function () {
    var inputTipo = document.getElementById('tipoRegistro');
    var botonesTipo = document.querySelectorAll('.tipo-cuenta-opcion');
    var secciones = document.querySelectorAll('.seccion-tipo[data-tipo]');
    var selectDoc = document.getElementById('tipoDocumentoId');
    var inputDoc = document.getElementById('numeroDocumento');
    var inputNac = document.getElementById('cn_fechaNacimiento');
    var inputVenc = document.getElementById('cn_fechaVencLicencia');
    var pass1 = document.getElementById('contrasena');
    var pass2 = document.getElementById('confirmarContrasena');
    var avisoClave = document.getElementById('avisoClave');

    function actualizarTipo(tipo, sugerirDocumento) {
        inputTipo.value = tipo;
        botonesTipo.forEach(function (b) {
            var activo = b.getAttribute('data-tipo') === tipo;
            b.classList.toggle('activo', activo);
            b.setAttribute('aria-pressed', activo ? 'true' : 'false');
        });

        secciones.forEach(function (s) {
            var visible = s.getAttribute('data-tipo') === tipo;
            s.style.display = visible ? 'block' : 'none';
            s.querySelectorAll('input, select').forEach(function (el) {
                el.disabled = !visible;
                var esReq = el.id === 'cn_nombres' || el.id === 'cn_apellidos' || el.id === 'cn_fechaNacimiento'
                         || el.id === 'cj_razonSocial' || el.id === 'cj_representante';
                el.required = visible && esReq;
            });
        });

        if (sugerirDocumento && selectDoc && !selectDoc.value) {
            var buscado = tipo === 'CLIENTE_JURIDICO' ? 'RUC' : 'DNI';
            Array.prototype.forEach.call(selectDoc.options, function (opt) {
                if ((opt.getAttribute('data-nombre') || '').toUpperCase() === buscado) {
                    selectDoc.value = opt.value;
                }
            });
            validarDocumento();
        }
    }

    function validarDocumento() {
        if (!selectDoc || !selectDoc.value) return;
        var opt = selectDoc.options[selectDoc.selectedIndex];
        var nombre = (opt.getAttribute('data-nombre') || '').toUpperCase();
        if (nombre === 'DNI') {
            inputDoc.pattern = '[0-9]{8}';
            inputDoc.maxLength = 8;
            inputDoc.placeholder = '8 dígitos numéricos';
            inputDoc.title = 'El DNI debe tener exactamente 8 dígitos';
        } else if (nombre === 'RUC') {
            inputDoc.pattern = '[0-9]{11}';
            inputDoc.maxLength = 11;
            inputDoc.placeholder = '11 dígitos numéricos';
            inputDoc.title = 'El RUC debe tener exactamente 11 dígitos';
        } else {
            inputDoc.pattern = '[a-zA-Z0-9]{8,15}';
            inputDoc.maxLength = 15;
            inputDoc.placeholder = '8 a 15 caracteres';
            inputDoc.title = 'Entre 8 y 15 caracteres alfanuméricos';
        }
    }

    function configurarFechas() {
        var hoy = new Date();
        if (inputNac) {
            var max18 = new Date(hoy.getFullYear() - 18, hoy.getMonth(), hoy.getDate());
            inputNac.max = max18.toISOString().split('T')[0];
        }
        if (inputVenc) {
            var manana = new Date(hoy);
            manana.setDate(manana.getDate() + 1);
            inputVenc.min = manana.toISOString().split('T')[0];
        }
    }

    function verificarClaves() {
        if (!pass1 || !pass2 || !avisoClave) return true;
        var distinto = pass2.value.length > 0 && pass1.value !== pass2.value;
        avisoClave.hidden = !distinto;
        pass2.setCustomValidity(distinto ? 'Las contraseñas no coinciden.' : '');
        return !distinto;
    }

    botonesTipo.forEach(function (b) {
        b.addEventListener('click', function () {
            actualizarTipo(b.getAttribute('data-tipo'), true);
        });
    });

    if (selectDoc) {
        selectDoc.addEventListener('change', validarDocumento);
    }

    document.querySelectorAll('[data-toggle-pass]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var target = document.getElementById(btn.getAttribute('data-toggle-pass'));
            if (!target) return;
            var mostrar = target.type === 'password';
            target.type = mostrar ? 'text' : 'password';
            btn.textContent = mostrar ? 'Ocultar' : 'Mostrar';
        });
    });

    if (pass1 && pass2) {
        pass1.addEventListener('input', verificarClaves);
        pass2.addEventListener('input', verificarClaves);
    }

    actualizarTipo(inputTipo.value || 'CLIENTE_NATURAL', !selectDoc.value);
    validarDocumento();
    configurarFechas();
})();
</script>
</body>
</html>
