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

  function calcularAnchoPopup() {
    const anchoMapa = contenedor.clientWidth || 320;
    return Math.max(150, Math.min(248, anchoMapa - 112));
  }

  function calcularAltoListaPopup() {
    const altoMapa = contenedor.clientHeight || 288;
    return Math.max(100, Math.min(168, altoMapa - 140));
  }

  function popupDe(marcador) {
    const cantidad = marcador.donaciones.length;
    const etiqueta = cantidad === 1 ? ' donación entregada' : ' donaciones entregadas';
    const titulo = '<p class="font-semibold text-slate-900" style="margin:0;font-weight:600;color:#0f172a;line-height:1.25;">'
      + escapar(marcador.entidad) + '</p>'
      + '<p class="text-xs text-slate-600 mb-2" style="margin:2px 0 8px 0;font-size:12px;color:#475569;line-height:1.25;">'
      + cantidad + etiqueta + '</p>';

    const items = marcador.donaciones.map(function (donacion) {
      const foto = donacion.foto
        ? '<img src="' + escapar(donacion.foto) + '" alt="" height="80" onerror="this.remove()" '
          + 'class="w-full h-20 object-cover rounded mb-1" '
          + 'style="display:block;width:100%;height:80px;object-fit:cover;border-radius:4px;margin-bottom:4px;">'
        : '';

      return '<li class="border-t border-slate-100 pt-2 mt-2" style="border-top:1px solid #f1f5f9;padding-top:8px;margin-top:8px;">'
        + foto
        + '<span class="block text-slate-800" style="display:block;color:#1e293b;line-height:1.3;">'
        + escapar(donacion.descripcion) + '</span>'
        + '<span class="block text-xs text-slate-600" style="display:block;font-size:12px;color:#475569;line-height:1.3;">Entregada el '
        + escapar(fechaLegible(donacion.fechaEntrega)) + '</span>'
        + '</li>';
    }).join('');

    const ancho = calcularAnchoPopup();
    const altoLista = calcularAltoListaPopup();

    return '<div style="width:' + ancho + 'px;max-width:100%;min-width:0;box-sizing:border-box;">'
      + titulo
      + '<ul data-popup-lista class="overflow-y-auto pr-1" style="list-style:none;margin:0;padding:0 4px 0 0;max-height:'
      + altoLista + 'px;overflow-y:auto;">'
      + items
      + '</ul></div>';
  }

  function opcionesPopup() {
    const ancho = calcularAnchoPopup();
    return {
      maxWidth: ancho,
      minWidth: Math.min(160, ancho),
      autoPanPaddingTopLeft: L.point(48, 16),
      autoPanPaddingBottomRight: L.point(16, 16)
    };
  }

  const puntos = [];
  const marcadoresLeaflet = [];

  marcadores.forEach(function (marcador) {
    const punto = [marcador.latitud, marcador.longitud];

    const m = L.marker(punto)
      .addTo(mapa)
      .bindPopup(function () {
        return popupDe(marcador);
      }, opcionesPopup());

    marcadoresLeaflet.push(m);
    puntos.push(punto);
  });

  function actualizarOpcionesPopups() {
    const opciones = opcionesPopup();
    marcadoresLeaflet.forEach(function (m) {
      const popup = m.getPopup();
      if (popup) {
        popup.options.maxWidth = opciones.maxWidth;
        popup.options.minWidth = opciones.minWidth;
        if (popup.isOpen()) {
          const nodo = popup.getElement();
          const lista = nodo ? nodo.querySelector('[data-popup-lista]') : null;
          if (lista) {
            lista.style.maxHeight = calcularAltoListaPopup() + 'px';
          }
          popup.update();
        }
      }
    });
  }

  mapa.on('resize', actualizarOpcionesPopups);

  mapa.fitBounds(L.latLngBounds(puntos), { padding: [40, 40], maxZoom: 14 });
});
