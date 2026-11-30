document.addEventListener("DOMContentLoaded", function () {

    const contenedorMapa = document.getElementById("mapa-donaciones");

    if (!contenedorMapa) {
        return;
    }

    const estadoBadge = document.getElementById("estado-telemetria-entidad");
    const estadoPunto = document.getElementById("estado-telemetria-entidad-punto");
    const estadoTexto = document.getElementById("estado-telemetria-entidad-texto");

    function actualizarEstadoTelemetria(estado) {
        if (!estadoBadge || !estadoPunto || !estadoTexto) return;
        estadoBadge.classList.remove(
            "hidden",
            "border-emerald-200", "bg-emerald-50", "text-emerald-900",
            "border-amber-200", "bg-amber-50", "text-amber-900",
            "border-rose-200", "bg-rose-50", "text-rose-900",
            "border-slate-200", "bg-slate-50", "text-slate-700"
        );
        estadoPunto.className = "w-2 h-2 rounded-full";

        if (estado === "connected") {
            estadoBadge.classList.add("border-emerald-200", "bg-emerald-50", "text-emerald-900");
            estadoPunto.classList.add("bg-emerald-500");
            estadoTexto.textContent = "Seguimiento en vivo";
        } else if (estado === "reconnecting") {
            estadoBadge.classList.add("border-amber-200", "bg-amber-50", "text-amber-900");
            estadoPunto.classList.add("bg-amber-500");
            estadoTexto.textContent = "Reconectando en vivo...";
        } else if (estado === "closed") {
            estadoBadge.classList.add("border-rose-200", "bg-rose-50", "text-rose-900");
            estadoPunto.classList.add("bg-rose-500");
            estadoTexto.textContent = "Sin conexión en vivo";
        } else {
            estadoBadge.classList.add("border-slate-200", "bg-slate-50", "text-slate-700");
            estadoPunto.classList.add("bg-indigo-500");
            estadoTexto.textContent = "Conectando en vivo...";
        }
    }

    if (typeof L === "undefined") {
        contenedorMapa.className = "w-full rounded-xl border border-slate-200 bg-slate-50 px-4 py-12 text-center text-sm text-slate-600";
        contenedorMapa.textContent = "No pudimos cargar el mapa en este momento.";
        return;
    }

    function escaparHtml(valor) {
        const div = document.createElement("div");
        div.textContent = valor == null ? "" : String(valor);
        return div.innerHTML;
    }

    function formatearTimestampArgentina(valor) {
        if (!valor) {
            return '';
        }
        try {
            const fecha = new Date(valor);
            if (isNaN(fecha.getTime())) {
                return String(valor);
            }
            const partes = new Intl.DateTimeFormat('es-AR', {
                timeZone: 'America/Argentina/Buenos_Aires',
                day: '2-digit',
                month: '2-digit',
                year: 'numeric',
                hour: '2-digit',
                minute: '2-digit',
                second: '2-digit',
                hour12: false
            }).formatToParts(fecha);
            const mapaPartes = {};
            partes.forEach(function (parte) {
                mapaPartes[parte.type] = parte.value;
            });
            return mapaPartes.day + '/' + mapaPartes.month + '/' + mapaPartes.year
                + ' ' + mapaPartes.hour + ':' + mapaPartes.minute + ':' + mapaPartes.second;
        } catch (e) {
            return String(valor);
        }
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
        const razon = escaparHtml((ent && ent.razonSocial) ? ent.razonSocial : "Mi Sede");
        const barrio = (ent && ent.ubicacion && ent.ubicacion.barrio) ? escaparHtml(ent.ubicacion.barrio) : "";
        return `
            <div style="font-family: Inter, system-ui, sans-serif; min-width: 170px; padding: 2px;">
                <strong style="color: #0f172a; font-size: 13px;">🏛️ Sede: ${razon}</strong>
                ${barrio ? `<div style="font-size: 11px; color: #475569; margin-top: 2px;">Barrio: ${barrio}</div>` : ''}
                <div style="font-size: 11px; color: #047857; font-weight: 600; margin-top: 4px; border-top: 1px solid #f1f5f9; padding-top: 4px;">
                    📍 Punto de recepción de donaciones
                </div>
            </div>
        `;
    }

    function construirPopupCamion(donacion, tsTexto) {
        const patente = donacion.patente
            ? `🚚 Camión en tránsito: ${escaparHtml(donacion.patente)}`
            : "🚚 Camión en camino";
        const ts = escaparHtml(tsTexto || formatearTimestampArgentina(donacion.ultimaActualizacion) || "En tiempo real");
        const idEsc = escaparHtml(donacion.id);
        return `
            <div style="font-family: Inter, system-ui, sans-serif; min-width: 180px; padding: 2px;">
                <strong style="color: #0f172a; font-size: 13px;">Donación #${idEsc}</strong>
                <div style="font-size: 11px; color: #1d4ed8; font-weight: 600; margin-top: 3px;">${patente}</div>
                <div style="font-size: 10px; color: #475569; margin-top: 3px;">Última actualización: ${ts}</div>
                <div style="margin-top: 6px; border-top: 1px solid #f1f5f9; padding-top: 5px;">
                    <a href="/entidad/donaciones/${encodeURIComponent(donacion.id)}/confirmar-recepcion"
                       style="display: inline-block; padding: 6px 10px; font-size: 11px; font-weight: 600; background: #4f46e5; color: #fff; border-radius: 6px; text-decoration: none;">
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

    setTimeout(function () {
        mapa.invalidateSize();
    }, 100);
    window.addEventListener("load", function () {
        mapa.invalidateSize();
    });

    // 4. Suscripción gRPC-Web para actualización en tiempo real de los camiones
    if (window.DonaTrackGrpcCamiones && Object.keys(donacionesPorPatente).length > 0) {
        window.DonaTrackGrpcCamiones.seguirCamiones({
            camionId: '',
            onStatusChange: actualizarEstadoTelemetria,
            onUpdate: function (coord) {
                const pNorm = window.DonaTrackGrpcCamiones.normalizarPatente(coord.patente);
                const lista = pNorm ? donacionesPorPatente[pNorm] : null;
                if (!lista) {
                    return;
                }
                const tsFormateado = formatearTimestampArgentina(coord.timestamp) || coord.timestamp || '';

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
