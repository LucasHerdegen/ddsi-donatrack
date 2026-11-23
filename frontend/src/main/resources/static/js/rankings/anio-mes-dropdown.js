const NOMBRES_MESES = {
    1: 'Enero',
    2: 'Febrero',
    3: 'Marzo',
    4: 'Abril',
    5: 'Mayo',
    6: 'Junio',
    7: 'Julio',
    8: 'Agosto',
    9: 'Septiembre',
    10: 'Octubre',
    11: 'Noviembre',
    12: 'Diciembre'
};

function actualizarEstadoControles(habilitado) {
    const anioSelect = document.getElementById('anioSelect');
    const mesSelect = document.getElementById('mesSelect');
    const botonBuscar = document.getElementById('rankingSearchSubmit');
    if (anioSelect) {
        anioSelect.disabled = !habilitado;
    }
    if (mesSelect) {
        mesSelect.disabled = !habilitado;
    }
    if (botonBuscar) {
        botonBuscar.disabled = !habilitado;
    }
}

function inicializarDropdowns() {
    const anioSelect = document.getElementById('anioSelect');
    const mesSelect = document.getElementById('mesSelect');

    if (!anioSelect || !mesSelect) {
        return;
    }

    const rankingsExistentes = window.rankingsExistentes || [];
    if (!rankingsExistentes || rankingsExistentes.length === 0) {
        anioSelect.innerHTML = '<option value="" disabled selected>Sin años disponibles</option>';
        mesSelect.innerHTML = '<option value="" disabled selected>Sin meses disponibles</option>';
        actualizarEstadoControles(false);
        return;
    }

    actualizarEstadoControles(true);

    const anioActual = window.anioActual !== undefined && window.anioActual !== null
        ? window.anioActual
        : (anioSelect.value ? parseInt(anioSelect.value, 10) : null);

    const mesActual = window.mesActual !== undefined && window.mesActual !== null
        ? window.mesActual
        : (mesSelect.value ? parseInt(mesSelect.value, 10) : null);

    // Años únicos ordenados de forma descendente
    const aniosDisponibles = [...new Set(rankingsExistentes.map(r => r.anio))].sort((a, b) => b - a);

    anioSelect.innerHTML = '';
    aniosDisponibles.forEach(y => {
        const opt = document.createElement('option');
        opt.value = y;
        opt.textContent = y;
        if (y == anioActual) {
            opt.selected = true;
        }
        anioSelect.appendChild(opt);
    });

    if (!anioSelect.value && aniosDisponibles.length > 0) {
        anioSelect.value = aniosDisponibles[0];
    }

    actualizarMeses(mesActual);
}

function actualizarMeses(mesDeseado) {
    const anioSelect = document.getElementById('anioSelect');
    const mesSelect = document.getElementById('mesSelect');

    if (!anioSelect || !mesSelect) {
        return;
    }

    const rankingsExistentes = window.rankingsExistentes || [];
    if (!rankingsExistentes || rankingsExistentes.length === 0) {
        mesSelect.innerHTML = '<option value="" disabled selected>Sin meses disponibles</option>';
        return;
    }

    const anioSeleccionado = parseInt(anioSelect.value, 10);
    const mesPreviamenteSeleccionado = mesDeseado !== undefined ? mesDeseado : parseInt(mesSelect.value, 10);

    const mesesDisponibles = [...new Set(
        rankingsExistentes
            .filter(r => r.anio === anioSeleccionado)
            .map(r => r.mes)
    )].sort((a, b) => a - b);

    mesSelect.innerHTML = '';
    if (mesesDisponibles.length === 0) {
        mesSelect.innerHTML = '<option value="" disabled selected>Sin meses disponibles</option>';
        return;
    }

    mesesDisponibles.forEach(m => {
        const opt = document.createElement('option');
        opt.value = m;
        opt.textContent = NOMBRES_MESES[m] || ('Mes ' + m);
        if (m == mesPreviamenteSeleccionado) {
            opt.selected = true;
        }
        mesSelect.appendChild(opt);
    });

    if (!mesSelect.value && mesesDisponibles.length > 0) {
        mesSelect.value = mesesDisponibles[0];
    }
}

function buscarRanking() {
    const mesSelect = document.getElementById('mesSelect');
    const anioSelect = document.getElementById('anioSelect');
    if (!mesSelect || !anioSelect) {
        return;
    }
    const mes = mesSelect.value;
    const anio = anioSelect.value;
    if (mes && anio) {
        window.location.href = `/rankings?mes=${mes}&anio=${anio}`;
    }
}

// Exponer funciones en window para compatibilidad con llamadas en línea
window.actualizarMeses = actualizarMeses;
window.buscarRanking = buscarRanking;
window.inicializarDropdowns = inicializarDropdowns;

document.addEventListener('DOMContentLoaded', function () {
    const anioSelect = document.getElementById('anioSelect');
    if (anioSelect) {
        anioSelect.addEventListener('change', function () {
            actualizarMeses();
        });
    }

    const form = document.getElementById('rankingSearchForm');
    if (form) {
        form.addEventListener('submit', function (event) {
            event.preventDefault();
            buscarRanking();
        });
    }

    inicializarDropdowns();
});

if (document.readyState === 'interactive' || document.readyState === 'complete') {
    inicializarDropdowns();
}
