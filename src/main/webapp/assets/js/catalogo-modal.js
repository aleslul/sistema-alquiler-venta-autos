(function () {
    const overlay = document.getElementById('modalVehiculo');
    if (!overlay) return;

    const ctx = overlay.dataset.ctx || '';
    const btnCerrar = overlay.querySelector('.modal-cerrar');
    const visorImg = document.getElementById('modalCarruselImg');
    const visorPlaceholder = document.getElementById('modalCarruselPlaceholder');
    const btnPrev = document.getElementById('modalPrev');
    const btnNext = document.getElementById('modalNext');
    const contador = document.getElementById('modalContador');
    const thumbs = document.getElementById('modalThumbs');

    const elBadge = document.getElementById('modalBadge');
    const elAnio = document.getElementById('modalAnio');
    const elTitulo = document.getElementById('modalTitulo');
    const elSubtitulo = document.getElementById('modalSubtitulo');
    const elSpecs = document.getElementById('modalSpecs');
    const elPrecioEtiqueta = document.getElementById('modalPrecioEtiqueta');
    const elPrecioMonto = document.getElementById('modalPrecioMonto');
    const elPrecioExtra = document.getElementById('modalPrecioExtra');
    const elSubtotalBox = document.getElementById('modalSubtotalBox');
    const elSubtotalLabel = document.getElementById('modalSubtotalLabel');
    const elSubtotalValor = document.getElementById('modalSubtotalValor');
    const elModalCta = document.getElementById('modalCta');
    const elModalCtaNota = document.getElementById('modalCtaNota');

    let listaImagenes = [];
    let indiceActual = 0;

    function mostrarImagen(idx) {
        if (listaImagenes.length === 0) {
            visorImg.style.display = 'none';
            visorPlaceholder.style.display = 'flex';
            btnPrev.style.display = 'none';
            btnNext.style.display = 'none';
            contador.style.display = 'none';
            thumbs.innerHTML = '';
            return;
        }

        indiceActual = (idx + listaImagenes.length) % listaImagenes.length;
        const actual = listaImagenes[indiceActual];

        visorPlaceholder.style.display = 'none';
        visorImg.style.display = 'block';
        visorImg.style.width = 'auto';
        visorImg.style.height = 'auto';
        visorImg.style.maxWidth = '90vw';
        visorImg.style.maxHeight = '82vh';
        visorImg.style.objectFit = 'contain';
        visorImg.src = actual.url;
        visorImg.alt = elTitulo.textContent || 'Imagen del vehículo';
        if (visorImg.parentElement) {
            visorImg.parentElement.style.width = 'fit-content';
            visorImg.parentElement.style.maxWidth = '92vw';
            visorImg.parentElement.style.maxHeight = '90vh';
        }

        const varias = listaImagenes.length > 1;
        btnPrev.style.display = varias ? 'flex' : 'none';
        btnNext.style.display = varias ? 'flex' : 'none';
        contador.style.display = 'inline-block';
        contador.textContent = (indiceActual + 1) + ' / ' + listaImagenes.length;

        thumbs.innerHTML = '';
        if (varias) {
            listaImagenes.forEach((img, i) => {
                const btn = document.createElement('button');
                btn.type = 'button';
                btn.className = 'carrusel-thumb' + (i === indiceActual ? ' activa' : '');
                btn.setAttribute('aria-label', 'Ver imagen ' + (i + 1));
                const el = document.createElement('img');
                el.src = img.url;
                el.alt = 'Miniatura ' + (i + 1);
                btn.appendChild(el);
                btn.addEventListener('click', () => mostrarImagen(i));
                thumbs.appendChild(btn);
            });
        }
    }

    function construirSpecs(card) {
        const d = card.dataset;
        const pares = [];
        if (d.categoria) pares.push(['Categoría', d.categoria]);
        if (d.condicion) pares.push(['Condición', d.condicion]);
        if (d.transmision) pares.push(['Transmisión', d.transmision]);
        if (d.combustible) pares.push(['Combustible', d.combustible]);
        if (d.kilometraje) pares.push(['Kilometraje', d.kilometraje]);
        if (d.pasajeros) pares.push(['Pasajeros', d.pasajeros]);
        if (d.puertas) pares.push(['Puertas', d.puertas]);
        if (d.maletero) pares.push(['Maletero', d.maletero]);
        if (d.aire) pares.push(['Aire Acond.', d.aire]);

        elSpecs.innerHTML = '';
        pares.forEach(([etiqueta, valor]) => {
            const li = document.createElement('li');
            const sp = document.createElement('span');
            sp.textContent = etiqueta;
            const st = document.createElement('strong');
            st.textContent = valor;
            li.appendChild(sp);
            li.appendChild(st);
            elSpecs.appendChild(li);
        });
    }

    async function cargarGaleria(vehiculoId, portadaFallback) {
        listaImagenes = portadaFallback ? [{ url: portadaFallback }] : [];
        mostrarImagen(0);

        if (!vehiculoId) return;
        try {
            const resp = await fetch(ctx + '/catalogo?accion=imagenes&id=' + encodeURIComponent(vehiculoId), {
                headers: { 'Accept': 'application/json' }
            });
            if (!resp.ok) return;
            const data = await resp.json();
            if (Array.isArray(data) && data.length > 0) {
                listaImagenes = data;
                mostrarImagen(0);
            }
        } catch (ignored) {
            // Mantiene la portada ya cargada si falla la red
        }
    }

    function abrirModal(card) {
        const d = card.dataset;
        elBadge.textContent = d.badge || '';
        elAnio.textContent = d.anioTexto || '';
        elTitulo.textContent = d.titulo || '';
        elSubtitulo.textContent = 'Sede: ' + (d.sucursal || '—') + ' · Placa: ' + (d.placa || 'Sin placa');
        elPrecioEtiqueta.textContent = d.precioEtiqueta || '';
        elPrecioMonto.textContent = d.precioMonto || '';
        elPrecioExtra.textContent = d.precioExtra || '';

        if (d.subtotalLabel && d.subtotalValor) {
            elSubtotalLabel.textContent = d.subtotalLabel;
            elSubtotalValor.textContent = d.subtotalValor;
            elSubtotalBox.style.display = 'flex';
        } else {
            elSubtotalBox.style.display = 'none';
        }

        if (elModalCta) {
            if (d.checkoutUrl) {
                elModalCta.href = d.checkoutUrl;
                elModalCta.textContent = d.checkoutTexto || 'Continuar';
                elModalCta.className = (d.checkoutClase || 'btn') + ' modal-cta';
                elModalCta.style.display = 'inline-flex';
            } else {
                elModalCta.style.display = 'none';
            }
        }
        if (elModalCtaNota) {
            elModalCtaNota.textContent = d.checkoutNota || '';
            elModalCtaNota.style.display = d.checkoutNota ? 'block' : 'none';
        }

        construirSpecs(card);

        overlay.classList.add('abierto');
        overlay.setAttribute('aria-hidden', 'false');
        document.body.style.overflow = 'hidden';

        cargarGaleria(d.id, d.portada);
    }

    function cerrarModal() {
        overlay.classList.remove('abierto');
        overlay.setAttribute('aria-hidden', 'true');
        document.body.style.overflow = '';
    }

    document.querySelectorAll('.vehiculo-card').forEach(card => {
        card.addEventListener('click', e => {
            if (e.target.closest('a')) return;
            abrirModal(card);
        });
        card.addEventListener('keydown', e => {
            if (e.target.closest('a, button')) return;
            if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                abrirModal(card);
            }
        });
    });

    btnPrev.addEventListener('click', e => {
        e.stopPropagation();
        mostrarImagen(indiceActual - 1);
    });
    btnNext.addEventListener('click', e => {
        e.stopPropagation();
        mostrarImagen(indiceActual + 1);
    });
    btnCerrar.addEventListener('click', cerrarModal);

    overlay.addEventListener('click', e => {
        if (e.target === overlay) cerrarModal();
    });

    document.addEventListener('keydown', e => {
        if (!overlay.classList.contains('abierto')) return;
        if (e.key === 'Escape') cerrarModal();
        else if (e.key === 'ArrowLeft') mostrarImagen(indiceActual - 1);
        else if (e.key === 'ArrowRight') mostrarImagen(indiceActual + 1);
    });
})();
