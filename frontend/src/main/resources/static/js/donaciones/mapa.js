document.addEventListener('DOMContentLoaded', function () {
  const contenedor = document.getElementById('mapa-donaciones');

  if (!contenedor) {
    return;
  }

  let marcadores = [];

  try {
    marcadores = JSON.parse(contenedor.dataset.marcadores || '[]');
  } catch (error) {
    marcadores = [];
  }

  const CENTRO_ARGENTINA = [-38.5, -63.6];
  const ZOOM_PAIS = 4;

  if (typeof L === 'undefined') {
    if (window.carga) {
      window.carga.quitarSkeleton(contenedor);
    }
    contenedor.className = 'rounded-xl border border-slate-200 bg-slate-50 px-4 py-10 text-center text-sm text-slate-600';
    contenedor.textContent = 'No pudimos cargar el mapa en este momento. Verificá tu conexión e intentá nuevamente.';
    return;
  }

  const mapa = L.map(contenedor).setView(CENTRO_ARGENTINA, ZOOM_PAIS);

  const capaDeTiles = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '&copy; OpenStreetMap'
  }).addTo(mapa);

  // Saca el skeleton recién cuando los tiles cargaron. Va antes del return
  // de abajo para que también se vaya cuando no hay marcadores.
  if (window.carga) {
    window.carga.alCargarElMapa(capaDeTiles, contenedor);
  }

  if (marcadores.length === 0) {
    return;
  }

  function escapar(texto) {
    const elemento = document.createElement('div');
    elemento.textContent = texto == null ? '' : texto;

    return elemento.innerHTML;
  }

  function fechaLegible(fecha) {
    if (!fecha) {
      return '';
    }

    const partes = String(fecha).split('-');

    return partes.length === 3 ? partes[2] + '/' + partes[1] + '/' + partes[0] : String(fecha);
  }

  function popupDe(marcador) {
    const cantidad = marcador.donaciones.length;
    const etiqueta = cantidad === 1 ? ' donación entregada' : ' donaciones entregadas';
    const titulo = '<p class="font-semibold text-slate-900">' + escapar(marcador.entidad) + '</p>'
      + '<p class="text-xs text-slate-600 mb-2">'
      + cantidad + etiqueta + '</p>';

    const items = marcador.donaciones.map(function (donacion) {
      const foto = donacion.foto
        ? '<img src="' + escapar(donacion.foto) + '" alt="" onerror="this.remove()" class="w-full h-20 object-cover rounded mb-1">'
        : '';

      return '<li class="border-t border-slate-100 pt-2 mt-2">'
        + foto
        + '<span class="block text-slate-800">' + escapar(donacion.descripcion) + '</span>'
        + '<span class="block text-xs text-slate-600">Entregada el '
        + escapar(fechaLegible(donacion.fechaEntrega)) + '</span>'
        + '</li>';
    }).join('');

    return '<div class="min-w-[14rem] max-w-[16rem]">' + titulo + '<ul>' + items + '</ul></div>';
  }

  const puntos = [];

  marcadores.forEach(function (marcador) {
    const punto = [marcador.latitud, marcador.longitud];

    L.marker(punto)
      .addTo(mapa)
      .bindPopup(popupDe(marcador), { maxWidth: 280 });

    puntos.push(punto);
  });

  mapa.fitBounds(L.latLngBounds(puntos), { padding: [40, 40], maxZoom: 14 });
});
