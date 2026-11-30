document.addEventListener("DOMContentLoaded", function () {
    const donacionesMap = window.donacionesMapData;
    const canvas = document.getElementById('donacionesChart');
    const wrapper = document.getElementById('donacionesChartWrapper');
    const fallback = document.getElementById('donacionesChartFallback');

    if (!canvas) {
        return;
    }

    const keys = donacionesMap && typeof donacionesMap === 'object'
        ? Object.keys(donacionesMap).sort()
        : [];

    if (keys.length === 0) {
        if (wrapper) {
            wrapper.classList.add('hidden');
        }
        if (fallback) {
            fallback.classList.remove('hidden');
        }
        return;
    }

    if (typeof Chart === 'undefined') {
        if (wrapper) {
            wrapper.classList.add('hidden');
        }
        if (fallback) {
            fallback.textContent = 'No pudimos cargar el gráfico en este momento.';
            fallback.classList.remove('hidden');
        }
        return;
    }

    const MESES_CORTOS = [
        'Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun',
        'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'
    ];

    function formatearPeriodo(periodo) {
        const match = /^(\d{4})-(\d{2})$/.exec(String(periodo).trim());
        if (!match) {
            return String(periodo);
        }
        const mesIdx = parseInt(match[2], 10) - 1;
        const mesNombre = MESES_CORTOS[mesIdx] || match[2];
        return mesNombre + ' ' + match[1];
    }

    const labels = keys.map(formatearPeriodo);
    const data = keys.map(function (clave) {
        return donacionesMap[clave];
    });
    const reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    const ctx = canvas.getContext('2d');
    new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Donaciones',
                data: data,
                backgroundColor: '#4f46e5',
                borderRadius: 4,
                barPercentage: 0.6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            animation: reduceMotion ? false : undefined,
            plugins: {
                legend: {
                    display: false
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        precision: 0
                    }
                }
            }
        }
    });
});
