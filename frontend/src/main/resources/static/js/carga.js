/*
  Indicadores de carga de las vistas públicas.

  Cubre las tres esperas que existen de verdad en un sitio renderizado en
  el servidor. Las listas y los textos no entran acá: ya vienen dentro del
  HTML, no hay nada que esperar.

    1. Lo que el navegador pide DESPUÉS del HTML: las imágenes remotas y
       los mapas de Leaflet. Se tapan con un skeleton.
    2. Lo que dispara la persona: enviar un formulario o buscar una
       dirección. Se marca en el botón.
    3. Navegar de una página a otra, que es la única espera que tienen las
       páginas sin nada asincrónico (legal y privacidad). Barra de progreso.

  Se carga con defer desde los dos layouts, así que termina de ejecutarse
  antes del DOMContentLoaded que esperan mapa.js y mapa-ubicacion.js.
*/
(function () {
  'use strict';

  // Red de seguridad para los mapas: si los tiles no llegan nunca (sin
  // internet), es mejor mostrar el mapa vacío que un skeleton eterno.
  const ESPERA_MAXIMA = 8000;

  function quitarSkeleton(contenedor) {
    if (!contenedor) {
      return;
    }

    contenedor.querySelectorAll('[data-skeleton]').forEach(function (skeleton) {
      skeleton.remove();
    });

    contenedor.setAttribute('aria-busy', 'false');
  }

  /* ---------- 1a. Mapas de Leaflet ---------- */

  // El skeleton se va cuando los tiles terminaron de cargar, no cuando
  // Leaflet arrancó: entre una cosa y la otra el mapa se ve en blanco.
  function alCargarElMapa(capaDeTiles, contenedor) {
    let resuelto = false;

    function terminar() {
      if (resuelto) {
        return;
      }

      resuelto = true;
      quitarSkeleton(contenedor);
    }

    capaDeTiles.on('load', terminar);
    setTimeout(terminar, ESPERA_MAXIMA);
  }

  /* ---------- 1b. Imágenes remotas ---------- */

  function prepararImagenes() {
    document.querySelectorAll('[data-skeleton-imagen]').forEach(function (contenedor) {
      const imagen = contenedor.querySelector('img');

      if (!imagen) {
        quitarSkeleton(contenedor);
        return;
      }

      // Si vino del cache, el load ya ocurrió y no se vuelve a disparar:
      // sin este chequeo el skeleton se quedaría puesto para siempre.
      if (imagen.complete) {
        quitarSkeleton(contenedor);
        return;
      }

      imagen.addEventListener('load', function () {
        quitarSkeleton(contenedor);
      });

      // Si la imagen falla también hay que sacarlo: dejarlo pulsando
      // haría parecer que todavía está en camino.
      imagen.addEventListener('error', function () {
        quitarSkeleton(contenedor);
      });
    });
  }

  /* ---------- 2. Botones que disparan una llamada ---------- */

  // El [data-icono] es opcional: si el botón ya tenía un ícono propio, el
  // spinner lo reemplaza en vez de sumarse al lado.
  function ocupar(boton) {
    if (!boton) {
      return;
    }

    const spinner = boton.querySelector('[data-spinner]');
    const icono = boton.querySelector('[data-icono]');

    if (spinner) {
      spinner.classList.remove('hidden');
    }

    if (icono) {
      icono.classList.add('hidden');
    }

    boton.disabled = true;
    boton.setAttribute('aria-busy', 'true');
  }

  function liberar(boton) {
    if (!boton) {
      return;
    }

    const spinner = boton.querySelector('[data-spinner]');
    const icono = boton.querySelector('[data-icono]');

    if (spinner) {
      spinner.classList.add('hidden');
    }

    if (icono) {
      icono.classList.remove('hidden');
    }

    boton.disabled = false;
    boton.setAttribute('aria-busy', 'false');
  }

  function prepararFormularios() {
    // La carga al enviar se gestiona en burbujeo a nivel document junto con
    // prepararBarra() para ejecutarse después de las validaciones del formulario.
  }

  /* ---------- 3. Barra de progreso al navegar ---------- */

  function prepararBarra() {
    const barra = document.querySelector('[data-barra-navegacion]');

    // Llega al 90% y espera: el 100% lo marca la página nueva al
    // reemplazar a esta. Fingir que terminó antes sería mentir.
    function arrancar() {
      if (!barra) {
        return;
      }
      barra.classList.remove('opacity-0');
      barra.style.width = '90%';
    }

    function reiniciar() {
      if (barra) {
        barra.classList.add('opacity-0');
        barra.style.width = '0%';
      }
    }

    document.addEventListener('click', function (evento) {
      if (!barra || evento.defaultPrevented || evento.button !== 0) {
        return;
      }

      if (evento.metaKey || evento.ctrlKey || evento.shiftKey || evento.altKey) {
        return;
      }

      const enlace = evento.target.closest('a[href]');

      if (!enlace || enlace.hasAttribute('download')) {
        return;
      }

      if (enlace.target && enlace.target !== '_self') {
        return;
      }

      const destino = new URL(enlace.href, window.location.href);

      if (destino.origin !== window.location.origin) {
        return;
      }

      // Los enlaces anclados de legal.html no navegan a ninguna parte:
      // saltan dentro de la misma página y no hay nada que esperar.
      if (destino.pathname === window.location.pathname
        && destino.search === window.location.search) {
        return;
      }

      arrancar();
    });

    document.addEventListener('submit', function (evento) {
      if (evento.defaultPrevented) {
        return;
      }

      arrancar();

      const formulario = evento.target;
      const submitter = evento.submitter && evento.submitter.hasAttribute('data-boton-carga')
        ? evento.submitter
        : (formulario && formulario.querySelector ? formulario.querySelector('[data-boton-carga]') : null);

      ocupar(submitter);
    });

    // Al volver con el botón atrás la página puede salir del cache tal
    // como quedó: con la barra al 90% y el botón de enviar deshabilitado.
    // Sin esto, el formulario queda muerto después de un "volver".
    window.addEventListener('pageshow', function () {
      reiniciar();

      document.querySelectorAll('[data-boton-carga]').forEach(liberar);
    });
  }

  /* ---------- Arranque ---------- */

  // Lo expuesto es lo que necesitan mapa.js y mapa-ubicacion.js, que
  // corren después en su propio DOMContentLoaded.
  window.carga = {
    quitarSkeleton: quitarSkeleton,
    alCargarElMapa: alCargarElMapa,
    ocupar: ocupar,
    liberar: liberar
  };

  document.addEventListener('DOMContentLoaded', function () {
    prepararImagenes();
    prepararFormularios();
    prepararBarra();
  });
})();
