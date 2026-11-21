function normalizarTexto(texto) {
    return (texto || '')
        .toString()
        .toLowerCase()
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .trim();
}

function obtenerNombreSubcategoria(item) {
    if (!item) return '';
    const dataNombre = item.getAttribute('data-nombre');
    if (dataNombre) return dataNombre.trim();
    const spanName = item.querySelector('.subcat-name');
    if (spanName) return spanName.textContent.trim();
    return item.textContent.trim();
}

function obtenerCategoriaSubcategoria(item) {
    if (!item) return '';
    const dataCat = item.getAttribute('data-categoria');
    if (dataCat) return dataCat.trim();
    const spanCat = item.querySelector('.subcat-categoria');
    if (spanCat) return spanCat.textContent.trim();
    return '';
}

function abrirDropdown(container, mostrarTodos = false) {
    const input = container.querySelector('.dropdown-input');
    if (input && input.disabled) return;

    const menu = container.querySelector('.dropdown-menu');
    const icon = container.querySelector('.dropdown-icon');
    const bienItem = container.closest('.bien-item');

    // Cerrar otros dropdowns abiertos
    cerrarTodosDropdowns(container);

    if (bienItem) {
        bienItem.style.zIndex = '40';
    }
    container.style.zIndex = '40';

    if (icon) {
        icon.classList.add('rotate-180');
    }

    if (menu) {
        menu.classList.remove('hidden');
    }

    filtrarOpciones(container, mostrarTodos ? '' : input.value);
}

function cerrarDropdown(container) {
    const menu = container.querySelector('.dropdown-menu');
    const icon = container.querySelector('.dropdown-icon');
    const bienItem = container.closest('.bien-item');

    if (menu) menu.classList.add('hidden');
    if (icon) icon.classList.remove('rotate-180');
    if (bienItem) bienItem.style.zIndex = '';
    container.style.zIndex = '';
}

function cerrarTodosDropdowns(exceptContainer = null) {
    document.querySelectorAll('.custom-dropdown-container').forEach(c => {
        if (c !== exceptContainer) {
            cerrarDropdown(c);
        }
    });
}

function filtrarOpciones(container, filtroTexto) {
    const menu = container.querySelector('.dropdown-menu');
    if (!menu) return;
    const items = menu.querySelectorAll('.dropdown-item');
    const noResults = menu.querySelector('.no-results');
    const busqueda = normalizarTexto(filtroTexto);

    const form = container.closest('form');
    const categoriaSelect = form ? form.querySelector('#categoria') : null;
    const categoriaFiltro = categoriaSelect && categoriaSelect.value ? normalizarTexto(categoriaSelect.value) : '';

    let visibles = 0;
    items.forEach(item => {
        const nombre = normalizarTexto(obtenerNombreSubcategoria(item));
        const categoria = normalizarTexto(obtenerCategoriaSubcategoria(item));
        const alias = normalizarTexto(item.getAttribute('data-alias') || '');

        const coincideCategoria = !categoriaFiltro || categoria === categoriaFiltro;
        const coincideBusqueda = !busqueda || nombre.includes(busqueda) || (!categoriaFiltro && categoria.includes(busqueda)) || alias.includes(busqueda);

        if (coincideCategoria && coincideBusqueda) {
            item.style.display = 'flex';
            visibles++;
        } else {
            item.style.display = 'none';
        }
    });

    if (noResults) {
        if (visibles === 0) {
            noResults.classList.remove('hidden');
        } else {
            noResults.classList.add('hidden');
        }
    }
}

function agregarBien() {
    const container = document.getElementById('bienesContainer');
    const items = container.querySelectorAll('.bien-item');
    
    if (items.length === 0) return; 

    const firstItem = items[0];
    const newItem = firstItem.cloneNode(true);
    
    // Limpiar mensajes de error previos
    const errorMsgs = newItem.querySelectorAll('.error-msg');
    errorMsgs.forEach(msg => msg.remove());

    // Limpiar valores y estilos de error
    const inputs = newItem.querySelectorAll('input');
    inputs.forEach(input => {
        input.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        input.classList.add('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
        if (input.type === 'checkbox') input.checked = false;
        else if (input.type === 'number') input.value = '1';
        else input.value = '';
    });

    // Ocultar dropdowns en el nuevo item y restablecer opciones visibles
    newItem.querySelectorAll('.custom-dropdown-container').forEach(dropdownContainer => {
        dropdownContainer.style.zIndex = '';
        const menu = dropdownContainer.querySelector('.dropdown-menu');
        if (menu) {
            menu.classList.add('hidden');
            menu.querySelectorAll('.dropdown-item').forEach(item => {
                item.style.display = 'flex';
            });
            const noResults = menu.querySelector('.no-results');
            if (noResults) noResults.classList.add('hidden');
        }
        const icon = dropdownContainer.querySelector('.dropdown-icon');
        if (icon) icon.classList.remove('rotate-180');
    });

    newItem.style.zIndex = '';

    const dateInput = newItem.querySelector('input[type="date"]');
    if (dateInput) {
        dateInput.min = obtenerFechaHoy();
    }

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

function obtenerFechaHoy() {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

function mostrarErrorDropdown(container, mensaje) {
    const input = container.querySelector('.dropdown-input');
    if (input) {
        input.classList.add('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        input.classList.remove('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
    }
    let errorP = container.querySelector('.error-msg');
    if (!errorP) {
        errorP = document.createElement('p');
        errorP.className = 'error-msg text-rose-500 text-xs mt-1';
        container.appendChild(errorP);
    }
    errorP.textContent = mensaje;
}

function limpiarErrorDropdown(container) {
    const input = container.querySelector('.dropdown-input');
    if (input) {
        input.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        input.classList.add('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
    }
    const errorP = container.querySelector('.error-msg');
    if (errorP) {
        errorP.remove();
    }
}

const mostrarErrorSubcategoria = mostrarErrorDropdown;
const limpiarErrorSubcategoria = limpiarErrorDropdown;

document.addEventListener('DOMContentLoaded', () => {
    // Establecer fecha mínima para todos los inputs de tipo date
    document.querySelectorAll('input[type="date"]').forEach(input => {
        input.min = obtenerFechaHoy();
    });

    // Cerrar todos los dropdowns si hacemos clic afuera
    document.addEventListener('click', (e) => {
        if (!e.target.closest('.custom-dropdown-container')) {
            cerrarTodosDropdowns();
        }
    });

    // Botón de toggle flecha
    document.addEventListener('click', (e) => {
        const toggleBtn = e.target.closest('.dropdown-toggle-btn');
        if (toggleBtn) {
            e.preventDefault();
            e.stopPropagation();
            const container = toggleBtn.closest('.custom-dropdown-container');
            const input = container.querySelector('.dropdown-input');
            if (input && input.disabled) return;
            const menu = container.querySelector('.dropdown-menu');
            if (menu && menu.classList.contains('hidden')) {
                abrirDropdown(container, true);
                if (input) input.focus();
            } else if (container) {
                cerrarDropdown(container);
            }
        }
    });

    // Abrir al hacer clic en el input
    document.addEventListener('click', (e) => {
        if (e.target.classList.contains('dropdown-input')) {
            if (e.target.disabled) return;
            const container = e.target.closest('.custom-dropdown-container');
            abrirDropdown(container, true);
        }
    });

    // Mostrar menú con todas las opciones al hacer focus
    document.addEventListener('focusin', (e) => {
        if (e.target.classList.contains('dropdown-input')) {
            if (e.target.disabled) return;
            const container = e.target.closest('.custom-dropdown-container');
            abrirDropdown(container, true);
        }
    });

    // Filtrar opciones al escribir y limpiar error
    document.addEventListener('input', (e) => {
        if (e.target.classList.contains('dropdown-input')) {
            const container = e.target.closest('.custom-dropdown-container');
            limpiarErrorDropdown(container);
            abrirDropdown(container, false);
        }
    });

    // Seleccionar una opción
    document.addEventListener('click', (e) => {
        const item = e.target.closest('.dropdown-item');
        if (item) {
            const container = item.closest('.custom-dropdown-container');
            const input = container.querySelector('.dropdown-input');
            const canonicalName = obtenerNombreSubcategoria(item);
            input.value = canonicalName;
            limpiarErrorDropdown(container);
            cerrarDropdown(container);
        }
    });

    // Validar al desenfocar para normalizar mayúsculas/minúsculas y tildes si coincide
    document.addEventListener('focusout', (e) => {
        if (e.target.classList.contains('dropdown-input')) {
            const container = e.target.closest('.custom-dropdown-container');
            setTimeout(() => {
                if (container.contains(document.activeElement)) return;
                
                const val = normalizarTexto(e.target.value);
                if (val) {
                    const menu = container.querySelector('.dropdown-menu');
                    if (menu) {
                        const items = Array.from(menu.querySelectorAll('.dropdown-item'));
                        const matchedItem = items.find(item => {
                            const nombre = normalizarTexto(obtenerNombreSubcategoria(item));
                            const aliasList = (item.getAttribute('data-alias') || '').split(',').map(s => normalizarTexto(s)).filter(Boolean);
                            return nombre === val || aliasList.includes(val);
                        });
                        if (matchedItem) {
                            e.target.value = obtenerNombreSubcategoria(matchedItem);
                            limpiarErrorDropdown(container);
                        }
                    }
                }
                cerrarDropdown(container);
            }, 200);
        }
    });

    // Limpiar error de fecha al seleccionar una válida
    document.addEventListener('input', (e) => {
        if (e.target.type === 'date') {
            const today = obtenerFechaHoy();
            if (!e.target.value || e.target.value >= today) {
                e.target.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
                e.target.classList.add('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
                const errorP = e.target.parentElement.querySelector('.error-msg');
                if (errorP) errorP.remove();
            }
        }
    });

    // Validación al enviar formularios con dropdowns (donación / necesidad)
    document.querySelectorAll('form').forEach(form => {
        if (!form.querySelector('.custom-dropdown-container')) {
            return;
        }

        form.addEventListener('submit', (e) => {
            let hasError = false;
            let firstErrorInput = null;

            // Validar fechas de vencimiento
            const dateInputs = form.querySelectorAll('input[type="date"]');
            const today = obtenerFechaHoy();
            dateInputs.forEach(input => {
                if (input.value && input.value < today) {
                    hasError = true;
                    input.classList.add('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
                    input.classList.remove('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
                    let errorP = input.parentElement.querySelector('.error-msg');
                    if (!errorP) {
                        errorP = document.createElement('p');
                        errorP.className = 'error-msg text-rose-500 text-xs mt-1';
                        input.parentElement.appendChild(errorP);
                    }
                    errorP.textContent = 'La fecha de vencimiento no puede ser anterior a la fecha actual.';
                    if (!firstErrorInput) firstErrorInput = input;
                }
            });

            const dropdownContainers = form.querySelectorAll('.custom-dropdown-container');
            dropdownContainers.forEach(container => {
                const input = container.querySelector('.dropdown-input');
                const menu = container.querySelector('.dropdown-menu');
                const items = Array.from(menu.querySelectorAll('.dropdown-item'));
                const val = normalizarTexto(input.value);
                const isSubcat = input && input.name && input.name.includes('subcategoria');
                const labelText = isSubcat ? 'subcategoría' : 'magnitud';

                const categoriaSelect = form.querySelector('#categoria');
                const categoriaFiltro = categoriaSelect && categoriaSelect.value ? normalizarTexto(categoriaSelect.value) : '';

                if (!val) {
                    hasError = true;
                    mostrarErrorDropdown(container, `La ${labelText} es obligatoria.`);
                    if (!firstErrorInput) firstErrorInput = input;
                    return;
                }

                const matchedItem = items.find(item => {
                    const nombre = normalizarTexto(obtenerNombreSubcategoria(item));
                    const categoria = normalizarTexto(obtenerCategoriaSubcategoria(item));
                    const aliasList = (item.getAttribute('data-alias') || '').split(',').map(s => normalizarTexto(s)).filter(Boolean);
                    const coincideCategoria = !categoriaFiltro || categoria === categoriaFiltro;
                    return coincideCategoria && (nombre === val || aliasList.includes(val));
                });

                if (matchedItem) {
                    input.value = obtenerNombreSubcategoria(matchedItem);
                    limpiarErrorDropdown(container);
                } else {
                    hasError = true;
                    const mensaje = categoriaFiltro
                        ? `Selecciona una ${labelText} válida que pertenezca a la categoría seleccionada.`
                        : `Selecciona una ${labelText} válida de la lista.`;
                    mostrarErrorDropdown(container, mensaje);
                    if (!firstErrorInput) firstErrorInput = input;
                }
            });

            if (hasError) {
                e.preventDefault();
                if (firstErrorInput) {
                    firstErrorInput.focus();
                }
            }
        });
    });
});
