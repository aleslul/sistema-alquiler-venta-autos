(function () {
    "use strict";

    function inicializarBuscador(contenedor) {
        if (!contenedor || contenedor.dataset.inicializado === "1") return;
        contenedor.dataset.inicializado = "1";

        var urlBase = contenedor.dataset.url || "";
        var minChars = parseInt(contenedor.dataset.minChars || "2", 10);
        var debounceMs = parseInt(contenedor.dataset.debounce || "250", 10);
        var esObligatorio = contenedor.dataset.required === "true";

        var inputHidden = contenedor.querySelector(".buscador-select-valor");
        var cajaInput = contenedor.querySelector(".buscador-select-caja");
        var inputTexto = contenedor.querySelector(".buscador-select-input");
        var lista = contenedor.querySelector(".buscador-select-lista");
        var chip = contenedor.querySelector(".buscador-select-chip");
        var chipTexto = contenedor.querySelector(".buscador-select-chip-texto");
        var chipDetalle = contenedor.querySelector(".buscador-select-chip-detalle");
        var btnLimpiar = contenedor.querySelector(".buscador-select-limpiar");
        var msgError = contenedor.querySelector(".buscador-select-error");

        var timerId = null;
        var controller = null;
        var resultados = [];
        var indiceActivo = -1;
        var abierta = false;

        function limpiarError() {
            contenedor.classList.remove("invalido");
            if (msgError) {
                msgError.hidden = true;
                msgError.textContent = "";
            }
        }

        function mostrarError(texto) {
            contenedor.classList.add("invalido");
            if (msgError) {
                msgError.textContent = texto;
                msgError.hidden = false;
            }
        }

        function abrirLista() {
            abierta = true;
            lista.hidden = false;
            inputTexto.setAttribute("aria-expanded", "true");
        }

        function cerrarLista() {
            abierta = false;
            lista.hidden = true;
            indiceActivo = -1;
            inputTexto.setAttribute("aria-expanded", "false");
            inputTexto.removeAttribute("aria-activedescendant");
        }

        function mostrarEstado(mensaje, esError) {
            resultados = [];
            indiceActivo = -1;
            lista.innerHTML = "";
            var li = document.createElement("li");
            li.className = "buscador-select-estado" + (esError ? " error" : "");
            li.setAttribute("role", "status");
            li.textContent = mensaje;
            lista.appendChild(li);
            abrirLista();
        }

        function actualizarResaltado() {
            var opciones = lista.querySelectorAll(".buscador-select-opcion");
            opciones.forEach(function (el, idx) {
                var activo = idx === indiceActivo;
                el.classList.toggle("activa", activo);
                el.setAttribute("aria-selected", activo ? "true" : "false");
                if (activo) {
                    inputTexto.setAttribute("aria-activedescendant", el.id);
                    el.scrollIntoView({ block: "nearest" });
                }
            });
            if (indiceActivo < 0) {
                inputTexto.removeAttribute("aria-activedescendant");
            }
        }

        function renderizarResultados(items) {
            resultados = Array.isArray(items) ? items : [];
            indiceActivo = -1;
            lista.innerHTML = "";

            if (resultados.length === 0) {
                mostrarEstado("Sin resultados", false);
                return;
            }

            var prefijoId = lista.id || ("bs_" + Math.random().toString(36).slice(2, 8));
            resultados.forEach(function (item, idx) {
                var li = document.createElement("li");
                li.id = prefijoId + "_opt_" + idx;
                li.className = "buscador-select-opcion";
                li.setAttribute("role", "option");
                li.setAttribute("aria-selected", "false");

                var spanTexto = document.createElement("span");
                spanTexto.className = "buscador-select-opcion-texto";
                spanTexto.textContent = item.texto || "";

                li.appendChild(spanTexto);

                if (item.detalle) {
                    var spanDetalle = document.createElement("span");
                    spanDetalle.className = "buscador-select-opcion-detalle";
                    spanDetalle.textContent = item.detalle;
                    li.appendChild(spanDetalle);
                }

                li.addEventListener("mousedown", function (ev) {
                    ev.preventDefault();
                    seleccionar(item);
                });

                li.addEventListener("mouseenter", function () {
                    indiceActivo = idx;
                    actualizarResaltado();
                });

                lista.appendChild(li);
            });

            abrirLista();
        }

        function seleccionar(item, silencioso) {
            if (!item || !item.id) return;
            inputHidden.value = item.id;
            chipTexto.textContent = item.texto || "";
            chipDetalle.textContent = item.detalle || "";
            chipDetalle.hidden = !item.detalle;

            cajaInput.hidden = true;
            chip.hidden = false;
            inputTexto.value = "";
            cerrarLista();
            limpiarError();

            if (!silencioso) {
                contenedor.dispatchEvent(new CustomEvent("buscador:seleccion", {
                    bubbles: true,
                    detail: { item: item }
                }));
            }
        }

        function limpiar(enfocar) {
            if (controller) {
                controller.abort();
                controller = null;
            }
            inputHidden.value = "";
            chip.hidden = true;
            cajaInput.hidden = false;
            inputTexto.value = "";
            cerrarLista();
            limpiarError();

            contenedor.dispatchEvent(new CustomEvent("buscador:limpiar", { bubbles: true }));

            if (enfocar) {
                inputTexto.focus();
            }
        }

        function ejecutarBusqueda(termino) {
            if (controller) {
                controller.abort();
            }
            controller = new AbortController();
            mostrarEstado("Buscando...", false);

            var separador = urlBase.indexOf("?") === -1 ? "?" : "&";
            var url = urlBase + separador + "q=" + encodeURIComponent(termino);

            fetch(url, {
                method: "GET",
                credentials: "same-origin",
                headers: { "Accept": "application/json" },
                signal: controller.signal
            })
                .then(function (resp) {
                    if (resp.status === 401) {
                        throw new Error("Tu sesión expiró. Recarga la página para volver a ingresar.");
                    }
                    if (resp.status === 403) {
                        throw new Error("No tienes permisos para consultar este catálogo.");
                    }
                    if (!resp.ok) {
                        throw new Error("No se pudo completar la búsqueda.");
                    }
                    return resp.json();
                })
                .then(function (data) {
                    renderizarResultados(data);
                })
                .catch(function (err) {
                    if (err && err.name === "AbortError") return;
                    mostrarEstado(err && err.message ? err.message : "Error de conexión al buscar.", true);
                });
        }

        inputTexto.addEventListener("focus", function () {
            var q = inputTexto.value.trim();
            if (q.length < minChars) {
                mostrarEstado("Escribe para buscar...", false);
            } else if (resultados.length > 0) {
                abrirLista();
            }
        });

        inputTexto.addEventListener("input", function () {
            limpiarError();
            var q = inputTexto.value.trim();
            if (timerId) clearTimeout(timerId);

            if (q.length < minChars) {
                if (controller) controller.abort();
                mostrarEstado("Escribe para buscar...", false);
                return;
            }

            timerId = setTimeout(function () {
                ejecutarBusqueda(q);
            }, debounceMs);
        });

        inputTexto.addEventListener("keydown", function (ev) {
            if (ev.key === "ArrowDown") {
                ev.preventDefault();
                if (!abierta && resultados.length > 0) abrirLista();
                if (resultados.length > 0) {
                    indiceActivo = (indiceActivo + 1) % resultados.length;
                    actualizarResaltado();
                }
            } else if (ev.key === "ArrowUp") {
                ev.preventDefault();
                if (resultados.length > 0) {
                    indiceActivo = indiceActivo <= 0 ? resultados.length - 1 : indiceActivo - 1;
                    actualizarResaltado();
                }
            } else if (ev.key === "Enter") {
                if (abierta && indiceActivo >= 0 && resultados[indiceActivo]) {
                    ev.preventDefault();
                    seleccionar(resultados[indiceActivo]);
                }
            } else if (ev.key === "Escape") {
                if (abierta) {
                    ev.preventDefault();
                    cerrarLista();
                }
            }
        });

        btnLimpiar.addEventListener("click", function () {
            limpiar(true);
        });

        document.addEventListener("click", function (ev) {
            if (!contenedor.contains(ev.target)) {
                cerrarLista();
            }
        });

        var form = contenedor.closest("form");
        if (form && esObligatorio) {
            form.addEventListener("submit", function (ev) {
                if (!inputHidden.value || !inputHidden.value.trim()) {
                    ev.preventDefault();
                    mostrarError("Seleccione una opción de la lista antes de continuar.");
                    if (cajaInput.hidden) {
                        limpiar(true);
                    } else {
                        inputTexto.focus();
                    }
                }
            });
        }

        // Restaurar selección previa (por ejemplo tras un error de validación del servidor)
        var tokenInicial = contenedor.dataset.inicialToken || "";
        var textoInicial = contenedor.dataset.inicialTexto || "";
        var detalleInicial = contenedor.dataset.inicialDetalle || "";
        if (tokenInicial && textoInicial) {
            seleccionar({ id: tokenInicial, texto: textoInicial, detalle: detalleInicial }, true);
        }
    }

    function iniciarTodos() {
        document.querySelectorAll("[data-buscador-select]").forEach(inicializarBuscador);
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", iniciarTodos);
    } else {
        iniciarTodos();
    }

    window.BuscadorSelect = {
        inicializar: inicializarBuscador,
        iniciarTodos: iniciarTodos
    };
})();
