/* ============================================================
   Controles de filtros en servidor para /personas
   Reemplaza el antiguo filtrado en el navegador: actualiza los
   parámetros de consulta (grupo, subtipo, estado, q) y envía el
   formulario GET para que el servidor filtre y pagine (20/pág).
   ============================================================ */
(function () {
    "use strict";

    var form = document.getElementById("formFiltrosPersonas");
    if (!form) return;

    var inputGrupo = document.getElementById("inputGrupo");
    var inputSubtipo = document.getElementById("inputSubtipo");
    var selectEstado = document.getElementById("filtroEstado");
    var subfiltro = document.getElementById("subfiltroClientes");

    function enviarFiltros() {
        form.submit();
    }

    document.querySelectorAll("#filtroGrupo button").forEach(function (boton) {
        boton.addEventListener("click", function () {
            var valor = boton.getAttribute("data-valor") || "TODOS";
            if (inputGrupo) inputGrupo.value = valor;
            if (valor !== "CLIENTE" && inputSubtipo) {
                inputSubtipo.value = "TODOS";
            }
            if (subfiltro) {
                subfiltro.classList.toggle("visible", valor === "CLIENTE");
            }
            enviarFiltros();
        });
    });

    document.querySelectorAll("#filtroSubtipo button").forEach(function (boton) {
        boton.addEventListener("click", function () {
            if (inputSubtipo) inputSubtipo.value = boton.getAttribute("data-valor") || "TODOS";
            enviarFiltros();
        });
    });

    if (selectEstado) {
        selectEstado.addEventListener("change", enviarFiltros);
    }
})();
