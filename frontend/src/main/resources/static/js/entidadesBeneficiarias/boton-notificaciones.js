const btnNotificaciones = document.getElementById('btn-notificaciones');
const panelNotificaciones = document.getElementById('panel-notificaciones');

btnNotificaciones.addEventListener('click', function () {
    panelNotificaciones.classList.toggle('hidden');
});

// Cerrar al hacer click fuera
document.addEventListener('click', function (event) {

    if (!btnNotificaciones.contains(event.target) &&
        !panelNotificaciones.contains(event.target)) {

        panelNotificaciones.classList.add('hidden');
    }

});