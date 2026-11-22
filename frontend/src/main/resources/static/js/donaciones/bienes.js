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

const MAX_FOTO_BYTES = 5 * 1024 * 1024;
const TIPOS_IMAGEN_PERMITIDOS = new Set([
    'image/jpeg',
    'image/jpg',
    'image/png',
    'image/webp',
    'image/gif'
]);
let ignorarProximoFocusDropdown = false;

function agregarBien() {
    const container = document.getElementById('bienesContainer');
    const items = container.querySelectorAll('.bien-item');
    
    if (items.length === 0) return; 

    const firstItem = items[0];
    const newItem = firstItem.cloneNode(true);
    
    // Limpiar mensajes de error previos
    const errorMsgs = newItem.querySelectorAll('.error-msg');
    errorMsgs.forEach(msg => msg.remove());

    // Limpiar valores y estilos de error respetando marcadores hidden de checkboxes Spring
    const inputs = newItem.querySelectorAll('input');
    inputs.forEach(input => {
        input.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        if (input.type !== 'checkbox' && input.type !== 'hidden') {
            input.classList.add('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
        }
        if (input.type === 'checkbox') {
            input.checked = false;
        } else if (input.type === 'hidden') {
            if (input.classList.contains('foto-data-input')) {
                input.value = '';
            }
        } else if (input.type === 'number') {
            input.value = '1';
        } else if (input.type === 'file') {
            input.value = '';
        } else {
            input.value = '';
        }
    });

    // Restablecer vista previa de foto y etiqueta de vencimiento
    const previewWrapper = newItem.querySelector('.foto-preview-wrapper');
    if (previewWrapper) {
        previewWrapper.classList.add('hidden');
    }
    const previewImg = newItem.querySelector('.foto-preview-img');
    if (previewImg) {
        previewImg.removeAttribute('src');
    }
    const vencimientoHint = newItem.querySelector('.vencimiento-hint');
    if (vencimientoHint) {
        vencimientoHint.textContent = '(Opcional)';
    }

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

function quitarFotoBien(button) {
    const fotoContainer = button.closest('.foto-bien-container');
    if (!fotoContainer) return;

    const fileInput = fotoContainer.querySelector('.foto-file-input');
    const dataInput = fotoContainer.querySelector('.foto-data-input');
    const previewWrapper = fotoContainer.querySelector('.foto-preview-wrapper');
    const previewImg = fotoContainer.querySelector('.foto-preview-img');

    if (fileInput) {
        fileInput.value = '';
        fileInput.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        fileInput.classList.add('border-slate-300', 'focus:ring-primary');
    }
    if (dataInput) {
        dataInput.value = '';
    }
    if (previewImg) {
        previewImg.removeAttribute('src');
    }
    if (previewWrapper) {
        previewWrapper.classList.add('hidden');
    }
    const errorP = fotoContainer.querySelector('.error-msg');
    if (errorP) {
        errorP.remove();
    }
}

function mostrarErrorFoto(fotoContainer, mensaje) {
    const fileInput = fotoContainer.querySelector('.foto-file-input');
    if (fileInput) {
        fileInput.classList.add('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        fileInput.classList.remove('border-slate-300', 'focus:ring-primary');
    }
    let errorP = fotoContainer.querySelector('.error-msg');
    if (!errorP) {
        errorP = document.createElement('p');
        errorP.className = 'error-msg text-rose-500 text-xs mt-1';
        fotoContainer.appendChild(errorP);
    }
    errorP.textContent = mensaje;
}

function limpiarErrorFoto(fotoContainer) {
    const fileInput = fotoContainer.querySelector('.foto-file-input');
    if (fileInput) {
        fileInput.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        fileInput.classList.add('border-slate-300', 'focus:ring-primary');
    }
    const errorP = fotoContainer.querySelector('.error-msg');
    if (errorP) {
        errorP.remove();
    }
}

function validarArchivoFoto(file) {
    if (!file) return null;
    const mime = (file.type || '').toLowerCase();
    if (!TIPOS_IMAGEN_PERMITIDOS.has(mime)) {
        return 'La fotografía debe ser una imagen válida (JPG, PNG, WEBP o GIF).';
    }
    if (file.size > MAX_FOTO_BYTES) {
        return 'La fotografía no puede superar los 5 MB.';
    }
    return null;
}

function mostrarErrorFecha(dateInput, mensaje) {
    dateInput.classList.add('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
    dateInput.classList.remove('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
    let errorP = dateInput.parentElement.querySelector('.error-msg');
    if (!errorP) {
        errorP = document.createElement('p');
        errorP.className = 'error-msg text-rose-500 text-xs mt-1';
        dateInput.parentElement.appendChild(errorP);
    }
    errorP.textContent = mensaje;
}

function limpiarErrorFecha(dateInput) {
    dateInput.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
    dateInput.classList.add('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
    const errorP = dateInput.parentElement.querySelector('.error-msg');
    if (errorP) {
        errorP.remove();
    }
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
                input.id = input.id.replace(/bienes\d+/, `bienes${index}`);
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

    // Mostrar menú con todas las opciones al hacer focus (excepto focus programático por error)
    document.addEventListener('focusin', (e) => {
        if (e.target.classList.contains('dropdown-input')) {
            if (e.target.disabled) return;
            if (ignorarProximoFocusDropdown) {
                ignorarProximoFocusDropdown = false;
                return;
            }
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
            const bienItem = e.target.closest('.bien-item');
            const perecederoCheck = bienItem ? bienItem.querySelector('.perecedero-checkbox') : null;
            const esPerecedero = perecederoCheck ? perecederoCheck.checked : false;
            if ((!e.target.value && !esPerecedero) || (e.target.value && e.target.value >= today)) {
                limpiarErrorFecha(e.target);
            }
        }
    });

    // Sincronizar etiqueta y validación de vencimiento al tildar/destildar Es perecedero
    document.addEventListener('change', (e) => {
        if (e.target.classList.contains('perecedero-checkbox')) {
            const bienItem = e.target.closest('.bien-item');
            if (!bienItem) return;
            const hint = bienItem.querySelector('.vencimiento-hint');
            if (hint) {
                hint.textContent = e.target.checked ? '(Obligatorio)' : '(Opcional)';
            }
            const dateInput = bienItem.querySelector('input[type="date"]');
            if (dateInput && !e.target.checked && !dateInput.value) {
                limpiarErrorFecha(dateInput);
            }
        }
    });

    // Vista previa y validación de fotografía por bien
    document.addEventListener('change', (e) => {
        if (!e.target.classList.contains('foto-file-input')) return;
        const fotoContainer = e.target.closest('.foto-bien-container');
        if (!fotoContainer) return;

        const file = e.target.files && e.target.files[0];
        const previewWrapper = fotoContainer.querySelector('.foto-preview-wrapper');
        const previewImg = fotoContainer.querySelector('.foto-preview-img');
        const dataInput = fotoContainer.querySelector('.foto-data-input');

        if (!file) {
            limpiarErrorFoto(fotoContainer);
            return;
        }

        const errorFoto = validarArchivoFoto(file);
        if (errorFoto) {
            e.target.value = '';
            mostrarErrorFoto(fotoContainer, errorFoto);
            if (!dataInput || !dataInput.value) {
                if (previewWrapper) previewWrapper.classList.add('hidden');
                if (previewImg) previewImg.removeAttribute('src');
            }
            return;
        }

        limpiarErrorFoto(fotoContainer);
        const reader = new FileReader();
        reader.onload = (ev) => {
            if (previewImg && ev.target && ev.target.result) {
                previewImg.src = ev.target.result;
            }
            if (previewWrapper) {
                previewWrapper.classList.remove('hidden');
            }
        };
        reader.readAsDataURL(file);
    });

    // Validación al enviar formularios con dropdowns (donación / necesidad)
    document.querySelectorAll('form').forEach(form => {
        if (!form.querySelector('.custom-dropdown-container')) {
            return;
        }

        form.addEventListener('submit', (e) => {
            let hasError = false;
            let firstErrorInput = null;

            // Validar fechas de vencimiento y consistencia con Es perecedero
            const dateInputs = form.querySelectorAll('input[type="date"]');
            const today = obtenerFechaHoy();
            dateInputs.forEach(input => {
                const bienItem = input.closest('.bien-item');
                const perecederoCheck = bienItem ? bienItem.querySelector('.perecedero-checkbox') : null;
                const esPerecedero = perecederoCheck ? perecederoCheck.checked : false;

                if (input.value && input.value < today) {
                    hasError = true;
                    mostrarErrorFecha(input, 'La fecha de vencimiento no puede ser anterior a la fecha actual.');
                    if (!firstErrorInput) firstErrorInput = input;
                } else if (esPerecedero && !input.value) {
                    hasError = true;
                    mostrarErrorFecha(input, 'Un bien perecedero debe tener fecha de vencimiento.');
                    if (!firstErrorInput) firstErrorInput = input;
                } else {
                    limpiarErrorFecha(input);
                }
            });

            // Validar archivos de fotografía seleccionados
            form.querySelectorAll('.foto-file-input').forEach(fileInput => {
                const file = fileInput.files && fileInput.files[0];
                if (!file) return;
                const fotoContainer = fileInput.closest('.foto-bien-container');
                const errorFoto = validarArchivoFoto(file);
                if (errorFoto && fotoContainer) {
                    hasError = true;
                    mostrarErrorFoto(fotoContainer, errorFoto);
                    if (!firstErrorInput) firstErrorInput = fileInput;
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
                cerrarTodosDropdowns();
                if (firstErrorInput) {
                    if (firstErrorInput.classList.contains('dropdown-input')) {
                        ignorarProximoFocusDropdown = true;
                    }
                    firstErrorInput.focus();
                }
            }
        });
    });
});
