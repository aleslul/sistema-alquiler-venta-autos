(function () {
    "use strict";

    /* ---------- Toasts ---------- */
    function cerrarToast(toast) {
        if (!toast || toast.classList.contains("saliendo")) return;
        toast.classList.add("saliendo");
        setTimeout(function () {
            if (toast.parentNode) toast.parentNode.removeChild(toast);
        }, 240);
    }

    function prepararToast(toast) {
        var btnCerrar = toast.querySelector(".ui-toast-cerrar");
        if (btnCerrar) {
            btnCerrar.addEventListener("click", function () { cerrarToast(toast); });
        }
        var timer = setTimeout(function () { cerrarToast(toast); }, 5500);
        toast.addEventListener("mouseenter", function () { clearTimeout(timer); });
        toast.addEventListener("mouseleave", function () {
            timer = setTimeout(function () { cerrarToast(toast); }, 2500);
        });
    }

    function mostrarToast(tipo, texto) {
        var contenedor = document.getElementById("uiToasts");
        if (!contenedor) {
            contenedor = document.createElement("div");
            contenedor.id = "uiToasts";
            contenedor.className = "ui-toasts";
            contenedor.setAttribute("aria-live", "polite");
            document.body.appendChild(contenedor);
        }

        var esError = tipo === "error";
        var toast = document.createElement("div");
        toast.className = "ui-toast " + (esError ? "ui-toast-error" : "ui-toast-exito");
        toast.setAttribute("role", esError ? "alert" : "status");

        var icono = esError
            ? '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="8" x2="12" y2="12"></line><line x1="12" y1="16" x2="12.01" y2="16"></line></svg>'
            : '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"></polyline></svg>';

        toast.innerHTML =
            '<span class="ui-toast-icono" aria-hidden="true">' + icono + '</span>' +
            '<div class="ui-toast-cuerpo">' +
                '<strong class="ui-toast-titulo">' + (esError ? "Atención" : "Operación exitosa") + '</strong>' +
                '<p class="ui-toast-texto"></p>' +
            '</div>' +
            '<button type="button" class="ui-toast-cerrar" aria-label="Cerrar notificación">&times;</button>';

        toast.querySelector(".ui-toast-texto").textContent = texto || "";
        contenedor.appendChild(toast);
        prepararToast(toast);
    }

    /* ---------- Anti doble-envío ---------- */
    function activarCargaEnBoton(form) {
        if (!form) return;
        if (form.dataset.sinBloqueo === "true") return;
        if ((form.getAttribute("target") || "").toLowerCase() === "_blank") return;

        var botones = form.querySelectorAll('button[type="submit"], input[type="submit"]');
        botones.forEach(function (btn) {
            if (btn.disabled) return;
            btn.disabled = true;
            btn.classList.add("cargando");
            if (btn.tagName === "BUTTON") {
                var textoCarga = btn.dataset.textoCarga || "Procesando...";
                btn.dataset.textoOriginal = btn.innerHTML;
                btn.innerHTML = '<span class="ui-spinner" aria-hidden="true"></span> ' + textoCarga;
            }
        });
    }

    /* ---------- Modal de confirmación propio ---------- */
    function inicializarModalConfirmacion() {
        var backdrop = document.getElementById("uiModalConfirm");
        if (!backdrop) return;

        var elTitulo = document.getElementById("uiModalTitulo");
        var elMensaje = document.getElementById("uiModalMensaje");
        var elIcono = document.getElementById("uiModalIcono");
        var btnCancelar = document.getElementById("uiModalCancelar");
        var btnAceptar = document.getElementById("uiModalAceptar");

        var formularioPendiente = null;
        var elementoAnterior = null;

        function cerrarModal() {
            backdrop.hidden = true;
            formularioPendiente = null;
            if (elementoAnterior && typeof elementoAnterior.focus === "function") {
                elementoAnterior.focus();
            }
            elementoAnterior = null;
        }

        function abrirModal(form) {
            formularioPendiente = form;
            elementoAnterior = document.activeElement;

            var titulo = form.dataset.confirmarTitulo || "Confirmar acción";
            var mensaje = form.dataset.confirmar || "¿Desea continuar con esta operación?";
            var textoBoton = form.dataset.confirmarBoton || "Confirmar";
            var tipo = form.dataset.confirmarTipo || "peligro";

            elTitulo.textContent = titulo;
            elMensaje.textContent = mensaje;
            btnAceptar.textContent = textoBoton;

            elIcono.className = "ui-modal-icono " + (tipo === "exito" ? "exito" : (tipo === "primario" ? "primario" : ""));
            btnAceptar.className = "btn " + (tipo === "exito" ? "btn-exito" : (tipo === "peligro" ? "btn-peligro" : ""));

            backdrop.hidden = false;
            btnAceptar.focus();
        }

        btnCancelar.addEventListener("click", cerrarModal);

        backdrop.addEventListener("click", function (ev) {
            if (ev.target === backdrop) cerrarModal();
        });

        document.addEventListener("keydown", function (ev) {
            if (ev.key === "Escape" && !backdrop.hidden) {
                ev.preventDefault();
                cerrarModal();
            }
        });

        btnAceptar.addEventListener("click", function () {
            if (!formularioPendiente) return;
            var form = formularioPendiente;
            form.dataset.confirmado = "1";
            cerrarModal();
            activarCargaEnBoton(form);
            form.submit();
        });

        document.addEventListener("submit", function (ev) {
            var form = ev.target;
            if (!form || form.tagName !== "FORM") return;

            if (form.dataset.confirmar && form.dataset.confirmado !== "1") {
                ev.preventDefault();
                abrirModal(form);
                return;
            }

            if ((form.getAttribute("method") || "get").toLowerCase() === "post") {
                activarCargaEnBoton(form);
            }
        });
    }

    function iniciar() {
        document.querySelectorAll(".ui-toast").forEach(prepararToast);
        inicializarModalConfirmacion();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", iniciar);
    } else {
        iniciar();
    }

    window.UiComponentes = {
        mostrarToast: mostrarToast,
        activarCargaEnBoton: activarCargaEnBoton
    };
})();
