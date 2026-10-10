
const loader = document.getElementById('page-loader');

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

