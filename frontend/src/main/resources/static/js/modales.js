/*
  Modales de confirmación (ver templates/fragments/modal-confirmacion.html).

  Un botón con data-abre-modal="<id>" abre el modal con ese id. Lo cierran
  el fondo, el botón Cancelar —los dos marcados con data-cierra-modal— y la
  tecla Escape.

  La mitad del archivo es manejo del foco, y no es adorno: un modal que no
  lo maneja se puede "atravesar" con el tabulador y deja de bloquear nada
  para quien no usa mouse.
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

  function focusables(modal) {
    return Array.from(modal.querySelectorAll(FOCUSABLES)).filter(function (elemento) {
      return elemento.getClientRects().length > 0;
    });
  }

  function abrir(modal, boton) {
    abierto = modal;
    disparador = boton;

    modal.classList.remove('hidden');

    // Arranca parado en Cancelar y no en Confirmar: si alguien abrió con
    // Enter y lo vuelve a apretar por inercia, cancela en vez de confirmar.
    const cancelar = modal.querySelector('[data-cierra-modal]:not(div)');
    const primero = cancelar || focusables(modal)[0];

    if (primero) {
      primero.focus();
    }
  }

  function cerrar() {
    if (!abierto) {
      return;
    }

    abierto.classList.add('hidden');
    abierto = null;

    // Devolver el foco al botón que lo abrió: si no, queda en el <body> y
    // quien navega con teclado tiene que recorrer la página de nuevo.
    if (disparador) {
      disparador.focus();
      disparador = null;
    }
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

    if (abierto && evento.target.closest('[data-cierra-modal]')) {
      cerrar();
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

    // Al llegar a la punta, el tabulador vuelve al otro extremo del modal
    // en vez de seguir hacia el resto de la página.
    if (evento.shiftKey && document.activeElement === primero) {
      evento.preventDefault();
      ultimo.focus();
    } else if (!evento.shiftKey && document.activeElement === ultimo) {
      evento.preventDefault();
      primero.focus();
    }
  });
})();
