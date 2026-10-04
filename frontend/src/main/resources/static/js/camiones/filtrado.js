document.addEventListener('DOMContentLoaded', () => {
    // 1. Obtener referencias del DOM
    const searchInput = document.querySelector('input[name="patente"]');
    const searchForm = searchInput ? searchInput.closest('form') : null;
    const gridCamiones = document.getElementById('gridCamiones');
    const camionItems = document.querySelectorAll('.camion-item');
    
    // Contenedor de mensaje vacío dinámico (se usa cuando la búsqueda no arroja resultados)
    let emptyStateMsg = document.getElementById('emptyStateMsgJS');
    if (!emptyStateMsg && gridCamiones) {
        emptyStateMsg = document.createElement('div');
        emptyStateMsg.id = 'emptyStateMsgJS';
        // Agregamos col-span-full para que ocupe todo el ancho de la grilla
        emptyStateMsg.className = 'text-center py-16 bg-white rounded-3xl border border-slate-200 shadow-sm hidden col-span-full';
        emptyStateMsg.innerHTML = `
            <div class="mx-auto h-16 w-16 bg-slate-50 rounded-full flex items-center justify-center mb-4">
                <svg class="h-8 w-8 text-slate-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                </svg>
            </div>
            <h3 class="text-xl font-bold text-slate-900 mb-2">No se encontraron coincidencias</h3>
            <p class="text-slate-500 max-w-sm mx-auto">Ningún camión coincide con la patente escrita.</p>
        `;
        gridCamiones.appendChild(emptyStateMsg);
    }

    if (!searchInput || !gridCamiones) return;

    // 2. Prevenir que el formulario recargue la página al presionar Enter o clickear Buscar
    if (searchForm) {
        searchForm.addEventListener('submit', (e) => {
            e.preventDefault();
        });
    }

    // 3. Filtrar las tarjetas en tiempo real al escribir
    searchInput.addEventListener('input', (e) => {
        const searchTerm = e.target.value.toLowerCase().trim();
        let visibleCount = 0;

        camionItems.forEach(item => {
            // Leer la patente desde el data-attribute
            const patente = item.getAttribute('data-patente').toLowerCase();
            
            if (patente.includes(searchTerm)) {
                item.style.display = 'block'; // O usar classList.remove('hidden')
                visibleCount++;
            } else {
                item.style.display = 'none';
            }
        });

        // 4. Alternar mensaje de estado vacío si no hay coincidencias
        if (visibleCount === 0 && camionItems.length > 0) {
            emptyStateMsg.classList.remove('hidden');
        } else if (emptyStateMsg) {
            emptyStateMsg.classList.add('hidden');
        }
    });
});
