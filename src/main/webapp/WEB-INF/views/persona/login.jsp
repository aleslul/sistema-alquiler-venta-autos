<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar Sesión | Becerra Autos</title>
    <link rel="stylesheet" href="${ctx}/assets/css/estilos.css">
    <link rel="stylesheet" href="${ctx}/assets/css/inicio.css">
    <style>
        .caja-login { max-width: 400px; margin: 40px auto; padding: 30px; text-align: left; }
        .caja-login h1 { text-align: center; font-size: 24px; margin-bottom: 10px; }
        .caja-login .subtitulo { text-align: center; margin-bottom: 25px; border-bottom: none; padding-bottom: 0; }
        .caja-login label { display: block; margin-bottom: 5px; font-weight: 600; font-size: 13px; color: var(--marino); }
        .caja-login input { width: 100%; padding: 10px 14px; margin-bottom: 20px; border: 1.5px solid var(--borde); border-radius: var(--radio-sm); font-family: inherit; }
        .caja-login input:focus { outline: none; border-color: var(--azul); box-shadow: 0 0 0 4px rgba(68,91,219,.15); }
        .btn-bloque { width: 100%; text-align: center; padding: 12px; font-size: 15px; }
    </style>
</head>
<body class="pagina-inicio">
    <main class="tarjeta-inicio caja-login">
        <h1>Becerra Autos</h1>
        <p class="subtitulo">Ingresa con tu correo corporativo o cuenta de cliente</p>
        
        <c:if test="${not empty aviso}">
            <div class="alerta alerta-exito"><c:out value="${aviso}" /></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alerta alerta-error"><c:out value="${error}" /></div>
        </c:if>

        <form method="post" action="${ctx}/login" autocomplete="off">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <label for="correo">Correo Electrónico</label>
            <input type="email" id="correo" name="correo" maxlength="100" value="<c:out value='${correo}'/>" required autofocus>
            
            <label for="contrasena">Contraseña</label>
            <div style="position: relative;">
                <input type="password" id="contrasena" name="contrasena" required style="padding-right: 60px;">
                <span onclick="togglePassword('contrasena', this)" style="position: absolute; right: 12px; top: 12px; cursor: pointer; font-size: 12px; font-weight: 600; color: var(--azul); user-select: none;">Mostrar</span>
            </div>
            
            <button type="submit" class="btn btn-bloque">Iniciar Sesión</button>
        </form>
    </main>
    <script>
        function togglePassword(inputId, btnElement) {
            var input = document.getElementById(inputId);
            if (input.type === "password") {
                input.type = "text";
                btnElement.textContent = "Ocultar";
            } else {
                input.type = "password";
                btnElement.textContent = "Mostrar";
            }
        }
</script>
</body>
</html>