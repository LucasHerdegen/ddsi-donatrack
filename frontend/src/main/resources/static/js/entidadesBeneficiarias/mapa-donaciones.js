document.addEventListener("DOMContentLoaded", function () {

    const contenedorMapa = document.getElementById("mapa-donaciones");

    if (!contenedorMapa) {
        return;
    }

    const mapa = L.map("mapa-donaciones");

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap contributors'
    }).addTo(mapa);

    // Iconos diferenciados para la sede y los camiones
    const iconoEntidad = L.divIcon({
        className: '',
        html: "<div style='font-size:24px;line-height:24px;filter:drop-shadow(0 2px 4px rgba(0,0,0,.4));'>🏛️</div>",
        iconSize: [26, 26],
        iconAnchor: [13, 20],
        popupAnchor: [0, -20]
    });

    const iconoCamion = L.divIcon({
        className: '',
        html: "<div style='font-size:22px;line-height:22px;filter:drop-shadow(0 1px 2px rgba(0,0,0,.4));'>🚚</div>",
        iconSize: [24, 24],
        iconAnchor: [12, 12],
        popupAnchor: [0, -12]
    });

    function construirPopupSede(ent) {
        const razon = (ent && ent.razonSocial) ? ent.razonSocial : "Mi Sede";
        const barrio = (ent && ent.ubicacion && ent.ubicacion.barrio) ? ent.ubicacion.barrio : "";
        return `
            <div style="font-family: Inter, system-ui, sans-serif; min-width: 170px; padding: 2px;">
                <strong style="color: #0f172a; font-size: 13px;">🏛️ Sede: ${razon}</strong>
                ${barrio ? `<div style="font-size: 11px; color: #64748b; margin-top: 2px;">Barrio: ${barrio}</div>` : ''}
                <div style="font-size: 11px; color: #059669; font-weight: 600; margin-top: 4px; border-top: 1px solid #f1f5f9; padding-top: 4px;">
                    📍 Punto de recepción de donaciones
                </div>
            </div>
        `;
    }

    function construirPopupCamion(donacion, tsTexto) {
        const patente = donacion.patente ? `🚚 Camión en tránsito: ${donacion.patente}` : "🚚 Camión en camino";
        const ts = tsTexto || donacion.ultimaActualizacion || "En tiempo real";
        return `
            <div style="font-family: Inter, system-ui, sans-serif; min-width: 180px; padding: 2px;">
                <strong style="color: #0f172a; font-size: 13px;">Donación #${donacion.id}</strong>
                <div style="font-size: 11px; color: #2563eb; font-weight: 600; margin-top: 3px;">${patente}</div>
                <div style="font-size: 10px; color: #64748b; margin-top: 3px;">Última actualización: ${ts}</div>
                <div style="margin-top: 6px; border-top: 1px solid #f1f5f9; padding-top: 5px;">
                    <a href="/entidad/donaciones/${donacion.id}/confirmar-recepcion"
                       style="display: inline-block; padding: 4px 8px; font-size: 11px; font-weight: 600; background: #4f46e5; color: #fff; border-radius: 6px; text-decoration: none;">
                        Confirmar recepción
                    </a>
                </div>
            </div>
        `;
    }

    const bounds = [];
    const marcadoresPorId = {};
    const donacionesPorPatente = {};
    const lineasRuta = {};
    let sedeCoord = null;

    // 1. Dibujar sede de la entidad si está disponible
    if (typeof entidad === 'object' && entidad !== null && entidad.ubicacion) {
        const sLat = entidad.ubicacion.latitud;
        const sLon = entidad.ubicacion.longitud;
        if (Number.isFinite(sLat) && Number.isFinite(sLon) && sLat !== 0 && sLon !== 0) {
            sedeCoord = [sLat, sLon];
            const marcadorSede = L.marker(sedeCoord, { icon: iconoEntidad, zIndexOffset: 500 }).addTo(mapa);
            marcadorSede.bindPopup(construirPopupSede(entidad));
            bounds.push(sedeCoord);
        }
    }

    function actualizarLineaRuta(donacionId, lat, lon) {
        if (!sedeCoord) return;
        const linea = lineasRuta[donacionId];
        if (linea) {
            linea.setLatLngs([[lat, lon], sedeCoord]);
        } else {
            lineasRuta[donacionId] = L.polyline([[lat, lon], sedeCoord], {
                color: '#2563eb',
                weight: 2,
                opacity: 0.7,
                dashArray: '6 6'
            }).addTo(mapa);
        }
    }

    // 2. Dibujar camiones de donaciones en camino
    const listaDonaciones = Array.isArray(donaciones) ? donaciones : [];

    listaDonaciones.forEach(function (donacion) {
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

        const marcador = L.marker([lat, lon], { icon: iconoCamion, zIndexOffset: 1000 }).addTo(mapa);
        marcador.bindPopup(construirPopupCamion(donacion, null));
        marcadoresPorId[donacion.id] = marcador;
        actualizarLineaRuta(donacion.id, lat, lon);
        bounds.push([lat, lon]);
    });

    // 3. Ajustar vista según puntos disponibles (sede y/o camiones)
    if (bounds.length > 1) {
        mapa.fitBounds(bounds, {
            padding: [50, 50],
            maxZoom: 15
        });
    } else if (bounds.length === 1) {
        mapa.setView(bounds[0], 14);
    } else {
        mapa.setView([-34.6037, -58.3816], 12);
    }

    // 4. Suscripción gRPC-Web para actualización en tiempo real de los camiones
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
                        tsFormateado = fecha.toLocaleTimeString('es-AR', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
                    }
                } catch (e) {
                    // conservar texto original
                }

                lista.forEach(function (donacion) {
                    const existente = marcadoresPorId[donacion.id];
                    if (existente) {
                        existente.setLatLng([coord.latitud, coord.longitud]);
                        existente.setPopupContent(construirPopupCamion(donacion, tsFormateado));
                    } else {
                        const nuevo = L.marker([coord.latitud, coord.longitud], { icon: iconoCamion, zIndexOffset: 1000 }).addTo(mapa);
                        nuevo.bindPopup(construirPopupCamion(donacion, tsFormateado));
                        marcadoresPorId[donacion.id] = nuevo;
                    }

                    actualizarLineaRuta(donacion.id, coord.latitud, coord.longitud);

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
