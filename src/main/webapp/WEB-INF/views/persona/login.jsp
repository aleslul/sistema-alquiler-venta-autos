<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar Sesión | Becerra Autos</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/ui-componentes.css">
    <link rel="stylesheet" href="${ctx}/assets/css/inicio-moderno.css">
</head>
<body class="login-body">
    <main class="login-card">
        <section class="login-form-panel">
            <div style="margin-bottom: 16px;">
                <a href="${ctx}/catalogo" class="ui-brand" style="display: inline-flex; font-size: 15px;">
                    <span class="ui-brand-marca" aria-hidden="true">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M5 17h14v-5l-2-5H7l-2 5v5z"></path>
                            <circle cx="7.5" cy="17.5" r="1.5"></circle>
                            <circle cx="16.5" cy="17.5" r="1.5"></circle>
                        </svg>
                    </span>
                    <span>Becerra Autos</span>
                </a>
            </div>
            <h1>Iniciar sesión</h1>

            <c:if test="${not empty aviso}">
                <div class="alerta alerta-exito"><c:out value="${aviso}" /></div>
            </c:if>
            <c:if test="${not empty error}">
                <div class="alerta alerta-error"><c:out value="${error}" /></div>
            </c:if>

            <form method="post" action="${ctx}/login" autocomplete="off">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <c:if test="${not empty siguiente}">
                    <input type="hidden" name="siguiente" value="<c:out value='${siguiente}'/>">
                </c:if>

                <div class="login-campo">
                    <label for="correo">Correo Electrónico</label>
                    <input type="email" id="correo" name="correo" maxlength="100"
                           placeholder="nombre@becerraautos.pe"
                           value="<c:out value='${correo}'/>" required autofocus>
                </div>

                <div class="login-campo">
                    <label for="contrasena">Contraseña</label>
                    <div class="login-pass-wrap">
                        <input type="password" id="contrasena" name="contrasena"
                               placeholder="Ingresa tu contraseña" required>
                        <button type="button" class="login-pass-toggle" id="btnTogglePass"
                                aria-label="Mostrar u ocultar contraseña">Mostrar</button>
                    </div>
                </div>

                <button type="submit" class="btn login-submit" data-texto-carga="Ingresando...">Iniciar Sesión</button>
            </form>

            <div class="login-registro-box">
                <p>¿No tienes cuenta?</p>
                <a class="btn btn-secundario login-registro-btn"
                   href="${ctx}/registro<c:if test='${not empty siguienteCodificado}'>?siguiente=${siguienteCodificado}</c:if>">Crear cuenta</a>
                <div style="margin-top: 14px; display: flex; justify-content: center; gap: 12px; flex-wrap: wrap; font-size: 0.82rem;">
                    <a href="${ctx}/catalogo/alquiler">Alquiler</a>
                    <span style="color: #cbd5e1;">·</span>
                    <a href="${ctx}/catalogo/venta">Venta</a>
                    <span style="color: #cbd5e1;">·</span>
                    <a href="${ctx}/mi-reserva">Consultar reserva</a>
                </div>
            </div>
        </section>
    </main>

    <script src="${ctx}/assets/js/ui-componentes.js"></script>
    <script>
    (function () {
        var btn = document.getElementById('btnTogglePass');
        var input = document.getElementById('contrasena');
        if (btn && input) {
            btn.addEventListener('click', function () {
                var mostrar = input.type === 'password';
                input.type = mostrar ? 'text' : 'password';
                btn.textContent = mostrar ? 'Ocultar' : 'Mostrar';
            });
        }
    })();
    </script>
</body>
</html>
