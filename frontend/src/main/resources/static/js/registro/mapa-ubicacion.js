document.addEventListener('DOMContentLoaded', function () {
  const contenedor = document.getElementById('mapa-ubicacion');
  const inputLatitud = document.getElementById('latitud');
  const inputLongitud = document.getElementById('longitud');

  if (!contenedor || !inputLatitud || !inputLongitud) {
    return;
  }

  const selectProvincia = document.getElementById('provincia');
  const inputCiudad = document.getElementById('ciudad');
  const inputBarrio = document.getElementById('barrio');
  const inputCalle = document.getElementById('calle');
  const inputAltura = document.getElementById('altura');
  const botonBuscar = document.getElementById('buscar-direccion');
  const estado = document.getElementById('estado-busqueda');

  const CENTRO_ARGENTINA = [-38.5, -63.6];
  const ZOOM_PAIS = 4;
  const ZOOM_DIRECCION = 17;

  const GEOREF = 'https://apis.datos.gob.ar/georef/api/direcciones';
  const NOMINATIM = 'https://nominatim.openstreetmap.org/search';

  const mapa = L.map(contenedor).setView(CENTRO_ARGENTINA, ZOOM_PAIS);

  const capaDeTiles = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '&copy; OpenStreetMap'
  }).addTo(mapa);

  if (window.carga) {
    window.carga.alCargarElMapa(capaDeTiles, contenedor);
  }

  let marcador = null;

  function avisar(mensaje, tono) {
    if (!estado) {
      return;
    }

    const colores = { error: 'text-rose-600', alerta: 'text-amber-700', ok: 'text-emerald-700' };

    estado.textContent = mensaje;
    estado.className = 'mt-2 text-xs ' + (colores[tono] || 'text-slate-500');
  }

  function guardar(latitud, longitud) {
    inputLatitud.value = latitud.toFixed(6);
    inputLongitud.value = longitud.toFixed(6);
  }

  function marcar(latitud, longitud) {
    if (marcador) {
      marcador.setLatLng([latitud, longitud]);
    } else {
      marcador = L.marker([latitud, longitud], { draggable: true }).addTo(mapa);
      marcador.on('dragend', function () {
        const posicion = marcador.getLatLng();
        guardar(posicion.lat, posicion.lng);
        avisar('Ubicación ajustada a mano.', 'ok');
      });
    }

    guardar(latitud, longitud);
    mapa.setView([latitud, longitud], ZOOM_DIRECCION);
  }

  function valor(campo) {
    return campo ? campo.value.trim() : '';
  }

  function provinciaElegida() {
    if (!selectProvincia || !selectProvincia.value) {
      return '';
    }

    return selectProvincia.options[selectProvincia.selectedIndex].text;
  }

  function direccionEscrita() {
    const calle = valor(inputCalle);
    const altura = valor(inputAltura);

    return altura ? calle + ' ' + altura : calle;
  }

  async function pedirJson(url) {
    const respuesta = await fetch(url, { headers: { 'Accept': 'application/json' } });

    if (!respuesta.ok) {
      throw new Error('respuesta ' + respuesta.status);
    }

    return respuesta.json();
  }

  async function buscarEnGeoref() {
    const parametros = new URLSearchParams({ direccion: direccionEscrita(), max: '1' });
    const provincia = provinciaElegida();
    const ciudad = valor(inputCiudad);

    if (provincia) {
      parametros.set('provincia', provincia);
    }
    if (ciudad) {
      parametros.set('localidad', ciudad);
    }

    const datos = await pedirJson(GEOREF + '?' + parametros.toString());
    const direcciones = datos.direcciones || [];

    if (direcciones.length === 0 || !direcciones[0].ubicacion) {
      return null;
    }

    const encontrada = direcciones[0];

    return {
      latitud: encontrada.ubicacion.lat,
      longitud: encontrada.ubicacion.lon,
      descripcion: encontrada.nomenclatura || direccionEscrita(),
      fuente: 'Georef'
    };
  }

  async function buscarEnNominatim() {
    const partes = [direccionEscrita(), valor(inputBarrio), valor(inputCiudad), provinciaElegida(), 'Argentina'];
    const parametros = new URLSearchParams({
      format: 'jsonv2',
      limit: '1',
      countrycodes: 'ar',
      q: partes.filter(function (parte) { return parte; }).join(', ')
    });

    const resultados = await pedirJson(NOMINATIM + '?' + parametros.toString());

    if (resultados.length === 0) {
      return null;
    }

    return {
      latitud: parseFloat(resultados[0].lat),
      longitud: parseFloat(resultados[0].lon),
      descripcion: resultados[0].display_name,
      fuente: 'OpenStreetMap'
    };
  }

  async function buscarDireccion() {
    if (!valor(inputCalle)) {
      avisar('Escribí al menos la calle para poder ubicarla.', 'error');
      return;
    }

    // El aviso de texto sigue siendo lo que anuncia el estado por
    // aria-live; el spinner es la señal visual sobre el mismo botón.
    if (window.carga) {
      window.carga.ocupar(botonBuscar);
    } else {
      botonBuscar.disabled = true;
    }

    avisar('Buscando la dirección…');

    try {
      let encontrada = null;

      try {
        encontrada = await buscarEnGeoref();
      } catch (error) {
        encontrada = null;
      }

      if (!encontrada) {
        encontrada = await buscarEnNominatim();
      }

      if (!encontrada) {
        avisar('No encontramos esa dirección. Marcá el punto en el mapa haciendo clic.', 'error');
        return;
      }

      marcar(encontrada.latitud, encontrada.longitud);
      avisar('Encontramos: ' + encontrada.descripcion
        + '. Si el punto no es exacto, arrastrá el marcador.', 'ok');
    } catch (error) {
      avisar('No pudimos buscar la dirección ahora. Marcá el punto en el mapa haciendo clic.', 'error');
    } finally {
      if (window.carga) {
        window.carga.liberar(botonBuscar);
      } else {
        botonBuscar.disabled = false;
      }
    }
  }

  if (botonBuscar) {
    botonBuscar.addEventListener('click', buscarDireccion);
  }

  [inputCiudad, inputBarrio, inputCalle, inputAltura].forEach(function (campo) {
    if (!campo) {
      return;
    }

    campo.addEventListener('keydown', function (evento) {
      if (evento.key === 'Enter') {
        evento.preventDefault();
        buscarDireccion();
      }
    });
  });

  mapa.on('click', function (evento) {
    marcar(evento.latlng.lat, evento.latlng.lng);
    avisar('Ubicación marcada a mano.', 'ok');
  });

  if (inputLatitud.value && inputLongitud.value) {
    marcar(parseFloat(inputLatitud.value), parseFloat(inputLongitud.value));
  }
});
