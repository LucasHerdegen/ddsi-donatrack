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


    const bounds = [];


    donaciones.forEach(function (donacion) {

        const lat = donacion.latitud;
        const lon = donacion.longitud;

        if (!Number.isFinite(lat) || !Number.isFinite(lon)) {
            return;
        }

        const marcador = L.marker([lat, lon])
            .addTo(mapa);


        const popup = `
            <div class="p-1">

                <p class="font-semibold text-slate-800">
                    Donación #${donacion.id}
                </p>

                <p class="text-sm text-slate-600 mt-1">
                    Patente: ${donacion.patente}
                </p>

                <p class="text-xs text-slate-500 mt-1">
                    Última actualización:
                    ${donacion.ultimaActualizacion ?? "Sin información"}
                </p>

                <a href="/entidad/donaciones/${donacion.id}/confirmar-recepcion"
                   class="inline-block mt-3 px-4 py-2 rounded-lg text-sm font-medium bg-slate-700 text-white hover:bg-slate-800 transition">
                    Ver donación
                </a>

            </div>
        `;

        marcador.bindPopup(popup);

        bounds.push([lat, lon]);
    });


    if (bounds.length > 0) {
        mapa.fitBounds(bounds, {
            padding: [40, 40]
        });
    }

});
