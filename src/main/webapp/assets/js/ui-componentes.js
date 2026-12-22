(function () {
    "use strict";

    if (window.__uiComponentesInit) return;
    window.__uiComponentesInit = true;

    /* ---------- Sprite de íconos ---------- */
    var _spriteUrl = (function () {
        var script = document.querySelector('script[src*="/assets/js/ui-componentes.js"]');
        if (script && script.src) {
            return script.src.replace(/\/assets\/js\/ui-componentes\.js.*$/, "/assets/icons/icons.svg");
        }
        return "/assets/icons/icons.svg";
    })();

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
            : '<svg width="16" height="16" class="ico" aria-hidden="true"><use href="' + _spriteUrl + '#ico-check"/></svg>';

        toast.innerHTML =
            '<span class="ui-toast-icono" aria-hidden="true">' + icono + '</span>' +
            '<div class="ui-toast-cuerpo">' +
                '<strong class="ui-toast-titulo">' + (esError ? "Atención" : "Operación exitosa") + '</strong>' +
                '<p class="ui-toast-texto"></p>' +
            '</div>' +
            '<button type="button" class="ui-toast-cerrar" aria-label="Cerrar notificación"><svg width="16" height="16" class="ico" aria-hidden="true"><use href="' + _spriteUrl + '#ico-x"/></svg></button>';

        toast.querySelector(".ui-toast-texto").textContent = texto || "";
        contenedor.appendChild(toast);
        prepararToast(toast);
    }

    /* ---------- Barra de progreso superior ---------- */
    var _progressTimer = null;

    function obtenerBarraProgreso() {
        var bar = document.getElementById("uiNavProgress");
        if (!bar) {
            bar = document.createElement("div");
            bar.id = "uiNavProgress";
            bar.className = "nav-progress";
            bar.setAttribute("aria-hidden", "true");
            document.body.appendChild(bar);
        }
        return bar;
    }

    function obtenerIndicadorCatalogo() {
        var ind = document.getElementById("uiCatalogoCargando");
        if (!ind) {
            ind = document.createElement("div");
            ind.id = "uiCatalogoCargando";
            ind.className = "catalogo-loading-indicator";
            ind.setAttribute("role", "status");
            ind.setAttribute("aria-live", "polite");
            ind.hidden = true;
            ind.innerHTML = '<span class="spinner-btn" aria-hidden="true"></span><span>Cargando vehículos...</span>';
            document.body.appendChild(ind);
        }
        return ind;
    }

    function esRutaCatalogo(pathname) {
        if (!pathname) return false;
        return /\/catalogo\/(alquiler|venta|vehiculo\/[^/]+)\/?$/i.test(pathname);
    }

    function mostrarEstadoCargaCatalogo() {
        if (!document.body) return;
        document.querySelectorAll(".catalogo-resultados").forEach(function (el) {
            el.classList.add("cargando");
            el.setAttribute("aria-busy", "true");
        });
        var ind = obtenerIndicadorCatalogo();
        ind.hidden = false;
    }

    function limpiarEstadoCargaCatalogo() {
        document.querySelectorAll(".catalogo-resultados.cargando").forEach(function (el) {
            el.classList.remove("cargando");
            el.removeAttribute("aria-busy");
        });
        var ind = document.getElementById("uiCatalogoCargando");
        if (ind) {
            ind.hidden = true;
        }
    }

    function iniciarBarraProgreso() {
        if (!document.body) return;
        var bar = obtenerBarraProgreso();
        if (_progressTimer) {
            clearTimeout(_progressTimer);
            _progressTimer = null;
        }
        bar.classList.remove("completada", "activa");
        void bar.offsetWidth;
        bar.classList.add("activa");
        // Fallback prolongado para evitar que la barra desaparezca en consultas lentas (ej. Azure SQL)
        _progressTimer = setTimeout(finalizarBarraProgreso, 30000);
    }

    function finalizarBarraProgreso() {
        if (_progressTimer) {
            clearTimeout(_progressTimer);
            _progressTimer = null;
        }
        var bar = document.getElementById("uiNavProgress");
        if (!bar || !bar.classList.contains("activa")) return;
        bar.classList.add("completada");
        bar.classList.remove("activa");
    }

    function inicializarBarraNavegacion() {
        document.addEventListener("click", function (ev) {
            if (ev.defaultPrevented || ev.button !== 0) return;
            if (ev.metaKey || ev.ctrlKey || ev.shiftKey || ev.altKey) return;

            var link = ev.target && ev.target.closest ? ev.target.closest("a[href]") : null;
            if (!link) return;

            var target = (link.getAttribute("target") || "").toLowerCase();
            if (target && target !== "_self") return;
            if (link.hasAttribute("download")) return;

            var rawHref = (link.getAttribute("href") || "").trim();
            if (!rawHref || rawHref.charAt(0) === "#") return;
            if (/^(javascript|mailto|tel):/i.test(rawHref)) return;

            var url;
            try {
                url = new URL(link.href, window.location.href);
            } catch (e) {
                return;
            }
            if (url.origin !== window.location.origin) return;
            if (url.pathname === window.location.pathname && url.search === window.location.search && url.hash) return;

            iniciarBarraProgreso();
            if (esRutaCatalogo(url.pathname)) {
                mostrarEstadoCargaCatalogo();
            }
        });

        window.addEventListener("pageshow", function (ev) {
            finalizarBarraProgreso();
            limpiarEstadoCargaCatalogo();
            if (ev.persisted) {
                document.querySelectorAll("form[data-enviando]").forEach(function (f) {
                    delete f.dataset.enviando;
                });
                document.querySelectorAll("button.cargando, input.cargando").forEach(function (btn) {
                    btn.classList.remove("cargando");
                    btn.disabled = false;
                    if (btn.dataset.textoOriginal) {
                        btn.innerHTML = btn.dataset.textoOriginal;
                        delete btn.dataset.textoOriginal;
                    }
                });
            }
        });
    }

    /* ---------- Anti doble-envío ---------- */
    function activarCargaEnBoton(form) {
        if (!form) return;
        if (form.dataset.sinBloqueo === "true") return;
        if ((form.getAttribute("target") || "").toLowerCase() === "_blank") return;

        var botones = form.querySelectorAll('button[type="submit"], button:not([type]), input[type="submit"]');
        botones.forEach(function (btn) {
            if (btn.disabled || btn.classList.contains("cargando")) return;
            btn.classList.add("cargando");
            if (btn.tagName === "BUTTON") {
                btn.dataset.textoOriginal = btn.innerHTML;
                var texto = btn.dataset.textoCarga || btn.textContent.trim();
                btn.innerHTML = '<span class="spinner-btn" aria-hidden="true"></span>';
                if (texto) {
                    btn.appendChild(document.createTextNode(" " + texto));
                }
            }
            setTimeout(function () { btn.disabled = true; }, 0);
        });
    }

    /* ---------- Modal de confirmación y manejo global de formularios ---------- */
    var _abrirModalConfirmacion = null;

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

        _abrirModalConfirmacion = abrirModal;
    }

    function inicializarEnvioFormularios() {
        document.addEventListener("submit", function (ev) {
            var form = ev.target;
            if (!form || form.tagName !== "FORM") return;
            if (ev.defaultPrevented) return;

            if (form.dataset.confirmar && form.dataset.confirmado !== "1" && _abrirModalConfirmacion) {
                ev.preventDefault();
                _abrirModalConfirmacion(form);
                return;
            }

            var metodo = (form.getAttribute("method") || "get").toLowerCase();
            if (metodo === "post") {
                if (form.dataset.enviando === "1") {
                    ev.preventDefault();
                    return;
                }
                form.dataset.enviando = "1";
                activarCargaEnBoton(form);
            } else if ((form.getAttribute("target") || "").toLowerCase() !== "_blank") {
                iniciarBarraProgreso();
                var actionUrl = null;
                try {
                    actionUrl = new URL(form.getAttribute("action") || window.location.href, window.location.href);
                } catch (e) {
                    actionUrl = null;
                }
                if (form.classList.contains("catalogo-aside-form") || (actionUrl && esRutaCatalogo(actionUrl.pathname))) {
                    mostrarEstadoCargaCatalogo();
                }
            }
        });
    }

    /* ---------- Visor flotante de imagen adaptable ---------- */
    var _lightboxEl = null;
    var _lbImagenes = [];
    var _lbIdx = 0;
    var _lbFocoPrevio = null;

    function asegurarLightbox() {
        if (_lightboxEl) return _lightboxEl;
        var el = document.createElement("div");
        el.id = "uiLightbox";
        el.className = "ui-lightbox";
        el.setAttribute("role", "dialog");
        el.setAttribute("aria-modal", "true");
        el.setAttribute("aria-label", "Imagen ampliada");
        el.hidden = true;
        el.innerHTML =
            '<button type="button" class="ui-lightbox-cerrar" aria-label="Cerrar imagen ampliada">' +
                '<svg class="ico" width="18" height="18" aria-hidden="true"><use href="' + _spriteUrl + '#ico-x"/></svg>' +
            '</button>' +
            '<button type="button" class="ui-lightbox-nav ui-lightbox-prev" aria-label="Imagen anterior" hidden>' +
                '<svg class="ico" width="18" height="18" aria-hidden="true"><use href="' + _spriteUrl + '#ico-chevron-left"/></svg>' +
            '</button>' +
            '<div class="ui-lightbox-frame">' +
                '<img class="ui-lightbox-img" src="" alt="">' +
            '</div>' +
            '<button type="button" class="ui-lightbox-nav ui-lightbox-next" aria-label="Imagen siguiente" hidden>' +
                '<svg class="ico" width="18" height="18" aria-hidden="true"><use href="' + _spriteUrl + '#ico-chevron-right"/></svg>' +
            '</button>' +
            '<span class="ui-lightbox-contador" hidden></span>';

        document.body.appendChild(el);

        var btnCerrar = el.querySelector(".ui-lightbox-cerrar");
        var btnPrev = el.querySelector(".ui-lightbox-prev");
        var btnNext = el.querySelector(".ui-lightbox-next");
        var img = el.querySelector(".ui-lightbox-img");

        btnCerrar.addEventListener("click", cerrarLightbox);
        img.addEventListener("click", cerrarLightbox);
        btnPrev.addEventListener("click", function (ev) { ev.stopPropagation(); mostrarEnLightbox(_lbIdx - 1); });
        btnNext.addEventListener("click", function (ev) { ev.stopPropagation(); mostrarEnLightbox(_lbIdx + 1); });
        el.addEventListener("click", function (ev) {
            if (ev.target === el) cerrarLightbox();
        });
        document.addEventListener("keydown", function (ev) {
            if (!_lightboxEl || _lightboxEl.hidden) return;
            if (ev.key === "Escape") {
                ev.preventDefault();
                cerrarLightbox();
            } else if (ev.key === "ArrowLeft" && _lbImagenes.length > 1) {
                ev.preventDefault();
                mostrarEnLightbox(_lbIdx - 1);
            } else if (ev.key === "ArrowRight" && _lbImagenes.length > 1) {
                ev.preventDefault();
                mostrarEnLightbox(_lbIdx + 1);
            }
        });

        _lightboxEl = el;
        return el;
    }

    function mostrarEnLightbox(i) {
        if (!_lightboxEl || !_lbImagenes.length) return;
        _lbIdx = ((i % _lbImagenes.length) + _lbImagenes.length) % _lbImagenes.length;
        var item = _lbImagenes[_lbIdx];
        var img = _lightboxEl.querySelector(".ui-lightbox-img");
        var btnPrev = _lightboxEl.querySelector(".ui-lightbox-prev");
        var btnNext = _lightboxEl.querySelector(".ui-lightbox-next");
        var cont = _lightboxEl.querySelector(".ui-lightbox-contador");
        img.src = item.url;
        img.alt = item.alt || "Imagen ampliada";
        var varias = _lbImagenes.length > 1;
        btnPrev.hidden = !varias;
        btnNext.hidden = !varias;
        cont.hidden = !varias;
        if (varias) {
            cont.textContent = (_lbIdx + 1) + " / " + _lbImagenes.length;
        }
    }

    function abrirLightbox(imagenes, indiceInicial) {
        if (!Array.isArray(imagenes) || !imagenes.length) return;
        var el = asegurarLightbox();
        _lbImagenes = imagenes.map(function (it) {
            return typeof it === "string" ? { url: it, alt: "Imagen ampliada" } : it;
        });
        _lbFocoPrevio = document.activeElement;
        el.hidden = false;
        document.body.style.overflow = "hidden";
        mostrarEnLightbox(indiceInicial || 0);
        el.querySelector(".ui-lightbox-cerrar").focus();
    }

    function cerrarLightbox() {
        if (!_lightboxEl || _lightboxEl.hidden) return;
        _lightboxEl.hidden = true;
        document.body.style.overflow = "";
        if (_lbFocoPrevio && typeof _lbFocoPrevio.focus === "function") {
            _lbFocoPrevio.focus();
        }
        _lbFocoPrevio = null;
    }

    function inicializarLightboxDelegado() {
        document.addEventListener("click", function (ev) {
            var trigger = ev.target.closest("[data-lightbox-src], img.ui-img-ampliable");
            if (!trigger) return;
            ev.preventDefault();
            var grupo = trigger.getAttribute("data-lightbox-grupo");
            var lista = [];
            var idx = 0;
            if (grupo) {
                var nodos = Array.from(document.querySelectorAll('[data-lightbox-grupo="' + grupo.replace(/"/g, '\\"') + '"]'));
                nodos.forEach(function (n, pos) {
                    var u = n.getAttribute("data-lightbox-src") || n.getAttribute("src") || n.getAttribute("href");
                    if (u) {
                        if (n === trigger) idx = lista.length;
                        lista.push({ url: u, alt: n.getAttribute("alt") || "Imagen ampliada" });
                    }
                });
            } else {
                var src = trigger.getAttribute("data-lightbox-src") || trigger.getAttribute("src") || trigger.getAttribute("href");
                if (src) lista.push({ url: src, alt: trigger.getAttribute("alt") || "Imagen ampliada" });
            }
            if (lista.length > 0) abrirLightbox(lista, idx);
        });
    }

    function iniciar() {
        document.querySelectorAll(".ui-toast").forEach(prepararToast);
        inicializarModalConfirmacion();
        inicializarEnvioFormularios();
        inicializarBarraNavegacion();
        inicializarLightboxDelegado();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", iniciar);
    } else {
        iniciar();
    }

    window.UiComponentes = {
        mostrarToast: mostrarToast,
        activarCargaEnBoton: activarCargaEnBoton,
        iniciarBarraProgreso: iniciarBarraProgreso,
        finalizarBarraProgreso: finalizarBarraProgreso,
        mostrarEstadoCargaCatalogo: mostrarEstadoCargaCatalogo,
        limpiarEstadoCargaCatalogo: limpiarEstadoCargaCatalogo,
        abrirLightbox: abrirLightbox,
        cerrarLightbox: cerrarLightbox
    };
})();
