
const loader = document.getElementById('page-loader');

// Si viene de una confirmación de recepción, mostrar el loader y recargar para obtener datos actualizados
(function () {
    const confirmacionData = sessionStorage.getItem('confirmacion-pendiente');
    if (confirmacionData) {
        sessionStorage.removeItem('confirmacion-pendiente');

        // Mostrar el loader inmediatamente con mensaje informativo
        if (loader) {
            loader.classList.remove('hidden');
            loader.classList.add('flex');
        }

        var loaderText = document.getElementById('page-loader-text');
        if (loaderText) {
            loaderText.textContent = 'Actualizando donaciones...';
        }

        // Esperar a que el backend procese el evento de RabbitMQ y luego recargar
        // para obtener los datos actualizados con el estado ENTREGADA
        setTimeout(function () {
            window.location.reload();
        }, 2000);
    }
})();

    document.querySelectorAll('form').forEach(form => {
    form.addEventListener('submit', () => {
        if (form.checkValidity()) {
            loader.classList.remove('hidden');
            loader.classList.add('flex');
        }
    });
});

    document.querySelectorAll('a[href]').forEach(link => {
    link.addEventListener('click', event => {
        const href = link.getAttribute('href');

        if (
            event.defaultPrevented ||
            event.ctrlKey || event.metaKey || event.shiftKey || event.altKey ||
            link.target === '_blank' ||
            !href || href.startsWith('#') ||
            link.hasAttribute('download')
        ) {
            return;
        }

        loader.classList.remove('hidden');
        loader.classList.add('flex');
    });
});

