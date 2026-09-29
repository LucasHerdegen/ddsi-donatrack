document.addEventListener('DOMContentLoaded', function () {
  const contenedor = document.getElementById('mapa-ubicacion');
  const inputLatitud = document.getElementById('latitud');
  const inputLongitud = document.getElementById('longitud');
  const leyenda = document.getElementById('coordenadas-elegidas');

  if (!contenedor || !inputLatitud || !inputLongitud) {
    return;
  }

  const CENTRO_CABA = [-34.6037, -58.3816];

  const mapa = L.map(contenedor).setView(CENTRO_CABA, 12);

  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '&copy; OpenStreetMap'
  }).addTo(mapa);

  let marcador = null;

  function marcar(latitud, longitud) {
    if (marcador) {
      marcador.setLatLng([latitud, longitud]);
    } else {
      marcador = L.marker([latitud, longitud]).addTo(mapa);
    }

    inputLatitud.value = latitud.toFixed(6);
    inputLongitud.value = longitud.toFixed(6);

    if (leyenda) {
      leyenda.textContent = 'Ubicación marcada en ' + latitud.toFixed(5) + ', ' + longitud.toFixed(5);
    }
  }

  if (inputLatitud.value && inputLongitud.value) {
    const latitud = parseFloat(inputLatitud.value);
    const longitud = parseFloat(inputLongitud.value);

    marcar(latitud, longitud);
    mapa.setView([latitud, longitud], 15);
  }

  mapa.on('click', function (evento) {
    marcar(evento.latlng.lat, evento.latlng.lng);
  });
});
