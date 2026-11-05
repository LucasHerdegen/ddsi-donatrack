document.addEventListener("DOMContentLoaded", function () {

    const contenedorMapa = document.getElementById("mapa-donaciones");

    if (!contenedorMapa) {
        return;
    }

    const mapa = L.map("mapa-donaciones");

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        attribution: '&copy; OpenStreetMap contributors'
    }).addTo(mapa);

    if (!donaciones || donaciones.length === 0) {
        mapa.setView([-34.6037, -58.3816], 12);
        return;
    }

    function construirPopupEntidad(donacion, tsTexto) {
        return `
            <div class="p-1">
                <p class="font-semibold text-slate-800">
                    Donación #${donacion.id}
                </p>
                <p class="text-sm text-slate-600 mt-1">
                    Patente: ${donacion.patente ?? ""}
                </p>
                <p class="text-xs text-slate-500 mt-1">
                    Última actualización:
                    ${tsTexto ?? donacion.ultimaActualizacion ?? "Sin información"}
                </p>
                <a href="/entidad/donaciones/${donacion.id}/confirmar-recepcion"
                   class="inline-block mt-3 px-4 py-2 rounded-lg text-sm font-medium bg-slate-700 text-white hover:bg-slate-800 transition">
                    Ver donación
                </a>
            </div>
        `;
    }

    const bounds = [];
    const marcadoresPorId = {};
    const donacionesPorPatente = {};

    donaciones.forEach(function (donacion) {
        if (donacion.patente && window.DonaTrackGrpcCamiones) {
            const pNorm = window.DonaTrackGrpcCamiones.normalizarPatente(donacion.patente);
            if (pNorm) {
                donacionesPorPatente[pNorm] = donacionesPorPatente[pNorm] || [];
                donacionesPorPatente[pNorm].push(donacion);
            }
        }

        const lat = donacion.latitud;
        const lon = donacion.longitud;

        if (!Number.isFinite(lat) || !Number.isFinite(lon)) {
            return;
        }

        const marcador = L.marker([lat, lon]).addTo(mapa);
        marcador.bindPopup(construirPopupEntidad(donacion, null));
        marcadoresPorId[donacion.id] = marcador;
        bounds.push([lat, lon]);
    });

    if (bounds.length > 0) {
        mapa.fitBounds(bounds, {
            padding: [40, 40]
        });
    } else {
        mapa.setView([-34.6037, -58.3816], 12);
    }

    if (window.DonaTrackGrpcCamiones && Object.keys(donacionesPorPatente).length > 0) {
        window.DonaTrackGrpcCamiones.seguirCamiones({
            camionId: '',
            onUpdate: function (coord) {
                const pNorm = window.DonaTrackGrpcCamiones.normalizarPatente(coord.patente);
                const lista = pNorm ? donacionesPorPatente[pNorm] : null;
                if (!lista) {
                    return;
                }
                let tsFormateado = coord.timestamp || '';
                try {
                    const fecha = new Date(coord.timestamp);
                    if (!isNaN(fecha.getTime())) {
                        tsFormateado = fecha.toLocaleString('es-AR');
                    }
                } catch (e) {
                    // conservar texto original
                }

                lista.forEach(function (donacion) {
                    const existente = marcadoresPorId[donacion.id];
                    if (existente) {
                        existente.setLatLng([coord.latitud, coord.longitud]);
                        existente.setPopupContent(construirPopupEntidad(donacion, tsFormateado));
                    } else {
                        const nuevo = L.marker([coord.latitud, coord.longitud]).addTo(mapa);
                        nuevo.bindPopup(construirPopupEntidad(donacion, tsFormateado));
                        marcadoresPorId[donacion.id] = nuevo;
                    }

                    const latSpan = document.querySelector('[data-donacion-lat="' + donacion.id + '"]');
                    const lngSpan = document.querySelector('[data-donacion-lng="' + donacion.id + '"]');
                    const tsSpan = document.querySelector('[data-donacion-ts="' + donacion.id + '"]');
                    if (latSpan) latSpan.textContent = coord.latitud.toFixed(5);
                    if (lngSpan) lngSpan.textContent = coord.longitud.toFixed(5);
                    if (tsSpan && tsFormateado) tsSpan.textContent = tsFormateado;
                });
            }
        });
    }
});
