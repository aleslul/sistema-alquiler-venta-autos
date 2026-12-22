(function () {
    const STORAGE_TREE = 'becerra_adm_tree_v1';
    const STORAGE_COLLAPSE = 'becerra_adm_sidebar_collapsed';

    const body = document.body;
    const btnCollapse = document.getElementById('admCollapseBtn');
    const btnMobile = document.getElementById('admMobileTrigger');
    const backdrop = document.getElementById('admBackdrop');
    const groups = document.querySelectorAll('.adm-tree-group');

    function leerGruposGuardados() {
        try {
            const raw = localStorage.getItem(STORAGE_TREE);
            return raw ? JSON.parse(raw) : null;
        } catch (e) {
            return null;
        }
    }

    function guardarEstadoGrupos() {
        try {
            const estado = {};
            groups.forEach(g => {
                const key = g.dataset.group;
                if (key) estado[key] = g.classList.contains('abierto');
            });
            localStorage.setItem(STORAGE_TREE, JSON.stringify(estado));
        } catch (e) {
            // noop
        }
    }

    // Restaurar estado del tree menu manteniendo siempre abierto el grupo activo
    const guardado = leerGruposGuardados();
    groups.forEach(g => {
        const key = g.dataset.group;
        const tieneActivo = g.querySelector('.adm-subitem.activo') !== null;
        const toggle = g.querySelector('.adm-tree-toggle');
        if (tieneActivo) {
            g.classList.add('abierto');
        } else if (guardado && key && typeof guardado[key] === 'boolean') {
            g.classList.toggle('abierto', guardado[key]);
        }
        if (toggle) {
            toggle.setAttribute('aria-expanded', g.classList.contains('abierto') ? 'true' : 'false');
            toggle.addEventListener('click', () => {
                if (body.classList.contains('sidebar-colapsado') && window.innerWidth > 980) {
                    body.classList.remove('sidebar-colapsado');
                    try { localStorage.setItem(STORAGE_COLLAPSE, '0'); } catch (e) {}
                    g.classList.add('abierto');
                    toggle.setAttribute('aria-expanded', 'true');
                    guardarEstadoGrupos();
                    return;
                }
                const abierto = g.classList.toggle('abierto');
                toggle.setAttribute('aria-expanded', abierto ? 'true' : 'false');
                guardarEstadoGrupos();
            });
        }
    });

    // Colapso escritorio
    try {
        if (localStorage.getItem(STORAGE_COLLAPSE) === '1' && window.innerWidth > 980) {
            body.classList.add('sidebar-colapsado');
        }
    } catch (e) {}

    if (btnCollapse) {
        btnCollapse.addEventListener('click', () => {
            const col = body.classList.toggle('sidebar-colapsado');
            try { localStorage.setItem(STORAGE_COLLAPSE, col ? '1' : '0'); } catch (e) {}
        });
    }

    // Drawer móvil
    function cerrarMovil() {
        body.classList.remove('sidebar-movil-abierto');
    }

    if (btnMobile) {
        btnMobile.addEventListener('click', () => {
            body.classList.toggle('sidebar-movil-abierto');
        });
    }
    if (backdrop) {
        backdrop.addEventListener('click', cerrarMovil);
    }
    document.addEventListener('keydown', e => {
        if (e.key === 'Escape') cerrarMovil();
    });
})();
