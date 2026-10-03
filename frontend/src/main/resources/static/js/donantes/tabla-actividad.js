document.addEventListener("DOMContentLoaded", function() {
    var donacionesMap = window.donacionesMapData;

    if (donacionesMap) {
        var labels = Object.keys(donacionesMap).sort();
        var data = labels.map(function(label) {
            return donacionesMap[label];
        });

        var ctx = document.getElementById('donacionesChart').getContext('2d');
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
    }
});
