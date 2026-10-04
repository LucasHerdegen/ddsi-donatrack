function agregarBien() {
    const container = document.getElementById('bienesContainer');
    const items = container.querySelectorAll('.bien-item');
    
    if (items.length === 0) return; 

    const firstItem = items[0];
    const newItem = firstItem.cloneNode(true);
    
    // Limpiar valores
    const inputs = newItem.querySelectorAll('input');
    inputs.forEach(input => {
        if (input.type === 'checkbox') input.checked = false;
        else if (input.type === 'number') input.value = '1';
        else input.value = '';
    });

    container.appendChild(newItem);
    reindexarBienes();
}

function eliminarBien(button) {
    const container = document.getElementById('bienesContainer');
    const items = container.querySelectorAll('.bien-item');
    if (items.length <= 1) {
        alert("La donación debe tener al menos un bien.");
        return;
    }
    
    button.closest('.bien-item').remove();
    reindexarBienes();
}

function reindexarBienes() {
    const container = document.getElementById('bienesContainer');
    const items = container.querySelectorAll('.bien-item');
    
    items.forEach((item, index) => {
        // Actualizar título
        item.querySelector('.bien-title').textContent = 'Bien #' + (index + 1);
        
        // Actualizar los atributos name e id
        const inputs = item.querySelectorAll('input, select, textarea');
        inputs.forEach(input => {
            if (input.name) {
                input.name = input.name.replace(/bienes\[\d+\]/, `bienes[${index}]`);
            }
            if (input.id) {
                input.id = input.id.replace(/\d+/, index);
            }
        });
        
        // Mostrar botón de eliminar solo si no es el primer elemento
        const deleteBtn = item.querySelector('.delete-btn');
        if (deleteBtn) {
            deleteBtn.style.display = index === 0 ? 'none' : 'block';
        }
    });
}

document.addEventListener('DOMContentLoaded', () => {
    // Cerrar todos los dropdowns si hacemos clic afuera
    document.addEventListener('click', (e) => {
        if (!e.target.closest('.custom-dropdown-container')) {
            document.querySelectorAll('.dropdown-menu').forEach(menu => menu.classList.add('hidden'));
        }
    });

    // Mostrar menú al hacer focus
    document.addEventListener('focusin', (e) => {
        if (e.target.classList.contains('dropdown-input')) {
            const container = e.target.closest('.custom-dropdown-container');
            const menu = container.querySelector('.dropdown-menu');
            
            // Ocultar otros
            document.querySelectorAll('.dropdown-menu').forEach(m => {
                if (m !== menu) m.classList.add('hidden');
            });
            menu.classList.remove('hidden');
        }
    });

    // Filtrar opciones al escribir
    document.addEventListener('input', (e) => {
        if (e.target.classList.contains('dropdown-input')) {
            const val = e.target.value.toLowerCase();
            const container = e.target.closest('.custom-dropdown-container');
            const menu = container.querySelector('.dropdown-menu');
            const items = menu.querySelectorAll('.dropdown-item');
            
            menu.classList.remove('hidden');
            items.forEach(item => {
                const text = item.textContent.toLowerCase();
                if (text.includes(val)) {
                    item.style.display = 'block';
                } else {
                    item.style.display = 'none';
                }
            });
        }
    });

    // Seleccionar una opción
    document.addEventListener('click', (e) => {
        if (e.target.classList.contains('dropdown-item')) {
            const container = e.target.closest('.custom-dropdown-container');
            const input = container.querySelector('.dropdown-input');
            input.value = e.target.textContent;
            
            // Ocultar menu
            const menu = container.querySelector('.dropdown-menu');
            menu.classList.add('hidden');
        }
    });
});
