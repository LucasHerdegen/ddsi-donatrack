const menuBtn = document.getElementById('menu-entidad-btn');
const menu = document.getElementById('menu-entidad');

if (menuBtn && menu) {
    menuBtn.addEventListener('click', function (e) {
        e.stopPropagation();
        menu.classList.toggle('hidden');
    });

    document.addEventListener('click', function (e) {
        if (!menu.contains(e.target) && !menuBtn.contains(e.target)) {
            menu.classList.add('hidden');
        }
    });

    menu.querySelectorAll('[data-abre-modal]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            menu.classList.add('hidden');
        });
    });
}
