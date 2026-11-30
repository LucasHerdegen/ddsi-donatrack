/*
  Modales de confirmación (ver templates/fragments/modal-confirmacion.html).

  Un botón con data-abre-modal="<id>" abre el modal con ese id. Lo cierran
  el fondo, los botones con data-cierra-modal y la tecla Escape.
  Opcionalmente soporta atributos data-modal-action / data-modal-mensaje /
  data-modal-titulo para reutilizar un único modal compartido en listados.
*/
(function () {
  'use strict';

  const FOCUSABLES = [
    'a[href]',
    'button:not([disabled])',
    'input:not([disabled])',
    'select:not([disabled])',
    'textarea:not([disabled])',
    '[tabindex]:not([tabindex="-1"])'
  ].join(', ');

  let abierto = null;
  let disparador = null;
  let elementosInert = [];

  function focusables(modal) {
    return Array.from(modal.querySelectorAll(FOCUSABLES)).filter(function (elemento) {
      return elemento.getClientRects().length > 0;
    });
  }

  function bloquearFondo(modal) {
    elementosInert = [];
    document.querySelectorAll('header, main, footer').forEach(function (region) {
      if (!region.contains(modal) && !region.hasAttribute('inert')) {
        region.setAttribute('inert', '');
        elementosInert.push(region);
      }
    });
    document.body.classList.add('overflow-hidden');
  }

  function liberarFondo() {
    elementosInert.forEach(function (region) {
      region.removeAttribute('inert');
    });
    elementosInert = [];
    document.body.classList.remove('overflow-hidden');
  }

  function aplicarOverrides(modal, boton) {
    const accion = boton.getAttribute('data-modal-action');
    if (accion) {
      const form = modal.querySelector('[data-modal-form], form');
      if (form) {
        form.setAttribute('action', accion);
      }
    }

    const titulo = boton.getAttribute('data-modal-titulo');
    if (titulo) {
      const elTitulo = modal.querySelector('h3');
      if (elTitulo) {
        elTitulo.textContent = titulo;
      }
    }

    const mensaje = boton.getAttribute('data-modal-mensaje');
    if (mensaje) {
      const elMensaje = modal.querySelector('[data-modal-mensaje]');
      if (elMensaje) {
        elMensaje.textContent = mensaje;
      }
    }
  }

  function abrir(modal, boton) {
    abierto = modal;
    disparador = boton;

    if (boton) {
      aplicarOverrides(modal, boton);
    }

    modal.classList.remove('hidden');
    bloquearFondo(modal);

    // Arranca parado en Cancelar y no en Confirmar para evitar envíos accidentales.
    const cancelar = modal.querySelector('button[data-cierra-modal]:not([aria-label="Cerrar diálogo"])')
      || modal.querySelector('[data-cierra-modal]:not(div)');
    const primero = cancelar || focusables(modal)[0];

    if (primero) {
      primero.focus();
    }
  }

  function cerrar(modalObjetivo) {
    const target = abierto || modalObjetivo;
    if (!target) {
      return;
    }

    target.classList.add('hidden');
    abierto = null;
    liberarFondo();

    if (disparador && document.contains(disparador) && disparador.getClientRects().length > 0) {
      disparador.focus();
    }
    disparador = null;
  }

  document.addEventListener('click', function (evento) {
    const apertura = evento.target.closest('[data-abre-modal]');

    if (apertura) {
      const modal = document.getElementById(apertura.getAttribute('data-abre-modal'));

      if (modal) {
        abrir(modal, apertura);
      }

      return;
    }

    const cierre = evento.target.closest('[data-cierra-modal]');
    if (cierre) {
      const dialogPadre = cierre.closest('[role="dialog"]:not(.hidden)');
      if (abierto || dialogPadre) {
        cerrar(dialogPadre);
      }
    }
  });

  document.addEventListener('keydown', function (evento) {
    if (!abierto) {
      return;
    }

    if (evento.key === 'Escape') {
      cerrar();
      return;
    }

    if (evento.key !== 'Tab') {
      return;
    }

    const elementos = focusables(abierto);

    if (elementos.length === 0) {
      return;
    }

    const primero = elementos[0];
    const ultimo = elementos[elementos.length - 1];

    if (evento.shiftKey && document.activeElement === primero) {
      evento.preventDefault();
      ultimo.focus();
    } else if (!evento.shiftKey && document.activeElement === ultimo) {
      evento.preventDefault();
      primero.focus();
    }
  });
})();
