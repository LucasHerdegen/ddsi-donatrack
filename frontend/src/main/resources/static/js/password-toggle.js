(function () {
  'use strict';

  document.addEventListener('click', function (evento) {
    const boton = evento.target.closest('[data-toggle-password]');
    if (!boton) {
      return;
    }

    const targetId = boton.getAttribute('data-toggle-password');
    const input = targetId ? document.getElementById(targetId) : null;
    if (!input) {
      return;
    }

    const mostrar = input.type === 'password';
    input.type = mostrar ? 'text' : 'password';
    boton.setAttribute('aria-pressed', mostrar ? 'true' : 'false');
    boton.setAttribute('aria-label', mostrar ? 'Ocultar contraseña' : 'Mostrar contraseña');

    const iconoMostrar = boton.querySelector('[data-icono-mostrar]');
    const iconoOcultar = boton.querySelector('[data-icono-ocultar]');
    if (iconoMostrar) {
      iconoMostrar.classList.toggle('hidden', mostrar);
    }
    if (iconoOcultar) {
      iconoOcultar.classList.toggle('hidden', !mostrar);
    }
  });
})();
