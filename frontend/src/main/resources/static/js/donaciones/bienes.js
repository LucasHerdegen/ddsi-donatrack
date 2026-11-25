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
    if (input) {
        input.setAttribute('aria-expanded', 'true');
    }

    filtrarOpciones(container, mostrarTodos ? '' : input.value);
}

function cerrarDropdown(container) {
    const input = container.querySelector('.dropdown-input');
    const menu = container.querySelector('.dropdown-menu');
    const icon = container.querySelector('.dropdown-icon');
    const bienItem = container.closest('.bien-item');

    if (menu) {
        menu.classList.add('hidden');
        menu.querySelectorAll('.dropdown-item').forEach(opt => {
            opt.classList.remove('bg-indigo-100', 'ring-1', 'ring-primary/40');
            opt.removeAttribute('data-highlighted');
        });
    }
    if (input) {
        input.setAttribute('aria-expanded', 'false');
    }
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
const MAX_TOTAL_FOTOS_BYTES = 25 * 1024 * 1024;
const UMBRAL_COMPRESION_BYTES = 700 * 1024;
const MAX_DIMENSION_FOTO_PX = 1600;
const CALIDAD_COMPRESION_JPEG = 0.82;
const TIPOS_IMAGEN_PERMITIDOS = new Set([
    'image/jpeg',
    'image/jpg',
    'image/png',
    'image/webp',
    'image/gif'
]);
const optimizacionesFotosPendientes = new Set();
let ignorarProximoFocusDropdown = false;

let dropdownAriaCounter = 0;

function mostrarMensajeListaBienes(mensaje) {
    const feedback = document.getElementById('bienesFeedbackAlert');
    if (!feedback) return;
    if (!mensaje) {
        feedback.textContent = '';
        feedback.classList.add('hidden');
        return;
    }
    feedback.textContent = mensaje;
    feedback.classList.remove('hidden');
}

function inicializarAriaDropdown(container) {
    if (!container) return;
    const input = container.querySelector('.dropdown-input');
    const menu = container.querySelector('.dropdown-menu');
    if (!input || !menu) return;

    if (!menu.id) {
        dropdownAriaCounter += 1;
        menu.id = 'dropdown-menu-' + dropdownAriaCounter;
    }

    input.setAttribute('role', 'combobox');
    input.setAttribute('aria-autocomplete', 'list');
    input.setAttribute('aria-controls', menu.id);
    if (!input.hasAttribute('aria-expanded')) {
        input.setAttribute('aria-expanded', 'false');
    }
    menu.setAttribute('role', 'listbox');

    menu.querySelectorAll('.dropdown-item').forEach((item, idx) => {
        item.setAttribute('role', 'option');
        if (!item.id) {
            item.id = menu.id + '-opt-' + idx;
        }
        if (!item.hasAttribute('aria-selected')) {
            item.setAttribute('aria-selected', 'false');
        }
    });
}

function obtenerOpcionesVisibles(container) {
    const menu = container.querySelector('.dropdown-menu');
    if (!menu) return [];
    return Array.from(menu.querySelectorAll('.dropdown-item')).filter(
        el => el.style.display !== 'none'
    );
}

function resaltarOpcionDropdown(container, indice) {
    const input = container.querySelector('.dropdown-input');
    const menu = container.querySelector('.dropdown-menu');
    if (!menu) return;

    const visibles = obtenerOpcionesVisibles(container);
    menu.querySelectorAll('.dropdown-item').forEach(opt => {
        opt.classList.remove('bg-indigo-100', 'ring-1', 'ring-primary/40');
        opt.setAttribute('aria-selected', 'false');
        opt.removeAttribute('data-highlighted');
    });

    if (visibles.length === 0 || indice < 0 || indice >= visibles.length) {
        if (input) input.removeAttribute('aria-activedescendant');
        return;
    }

    const objetivo = visibles[indice];
    if (!objetivo.id) {
        objetivo.id = (menu.id || 'dropdown') + '-opt-' + indice;
    }
    objetivo.classList.add('bg-indigo-100', 'ring-1', 'ring-primary/40');
    objetivo.setAttribute('aria-selected', 'true');
    objetivo.setAttribute('data-highlighted', 'true');
    if (input) {
        input.setAttribute('aria-activedescendant', objetivo.id);
    }
    objetivo.scrollIntoView({ block: 'nearest' });
}

function agregarBien() {
    const container = document.getElementById('bienesContainer');
    const items = container.querySelectorAll('.bien-item');

    if (items.length === 0) return;

    mostrarMensajeListaBienes('');

    const firstItem = items[0];
    const newItem = firstItem.cloneNode(true);

    // Limpiar mensajes de error previos
    const errorMsgs = newItem.querySelectorAll('.error-msg');
    errorMsgs.forEach(msg => msg.remove());

    // Limpiar valores y estilos de error respetando marcadores hidden de checkboxes Spring
    const inputs = newItem.querySelectorAll('input');
    inputs.forEach(input => {
        input.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        input.removeAttribute('aria-invalid');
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
        delete previewImg.dataset.objectUrl;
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
                item.classList.remove('bg-indigo-100', 'ring-1', 'ring-primary/40');
                item.removeAttribute('data-highlighted');
                item.setAttribute('aria-selected', 'false');
            });
            const noResults = menu.querySelector('.no-results');
            if (noResults) noResults.classList.add('hidden');
        }
        const icon = dropdownContainer.querySelector('.dropdown-icon');
        if (icon) icon.classList.remove('rotate-180');
        const ddInput = dropdownContainer.querySelector('.dropdown-input');
        if (ddInput) ddInput.setAttribute('aria-expanded', 'false');
    });

    newItem.style.zIndex = '';

    const dateInput = newItem.querySelector('input[type="date"]');
    if (dateInput) {
        dateInput.min = obtenerFechaHoy();
    }

    container.appendChild(newItem);
    reindexarBienes();

    const primerCampo = newItem.querySelector('input[type="text"]');
    if (primerCampo) {
        primerCampo.focus();
    }
}

function revocarPreviewObjectUrl(previewImg) {
    if (!previewImg) return;
    const prevUrl = previewImg.dataset.objectUrl;
    if (prevUrl) {
        URL.revokeObjectURL(prevUrl);
        delete previewImg.dataset.objectUrl;
    }
}

function mostrarPreviewFoto(previewImg, previewWrapper, file) {
    if (!previewImg || !file) return;
    revocarPreviewObjectUrl(previewImg);
    const objectUrl = URL.createObjectURL(file);
    previewImg.dataset.objectUrl = objectUrl;
    previewImg.src = objectUrl;
    if (previewWrapper) {
        previewWrapper.classList.remove('hidden');
    }
}

function optimizarImagenCliente(file) {
    const mime = (file && file.type ? file.type : '').toLowerCase();
    if (!file || mime === 'image/gif' || file.size <= UMBRAL_COMPRESION_BYTES) {
        return Promise.resolve(file);
    }
    if (typeof DataTransfer === 'undefined') {
        return Promise.resolve(file);
    }

    return new Promise((resolve) => {
        const tempUrl = URL.createObjectURL(file);
        const img = new Image();
        img.onload = () => {
            URL.revokeObjectURL(tempUrl);
            try {
                let width = img.naturalWidth || img.width;
                let height = img.naturalHeight || img.height;
                if (!width || !height) {
                    resolve(file);
                    return;
                }
                const maxSide = Math.max(width, height);
                if (maxSide > MAX_DIMENSION_FOTO_PX) {
                    const scale = MAX_DIMENSION_FOTO_PX / maxSide;
                    width = Math.max(1, Math.round(width * scale));
                    height = Math.max(1, Math.round(height * scale));
                }
                const canvas = document.createElement('canvas');
                canvas.width = width;
                canvas.height = height;
                const ctx = canvas.getContext('2d');
                if (!ctx) {
                    resolve(file);
                    return;
                }
                ctx.fillStyle = '#ffffff';
                ctx.fillRect(0, 0, width, height);
                ctx.drawImage(img, 0, 0, width, height);
                canvas.toBlob((blob) => {
                    if (!blob || blob.size >= file.size) {
                        resolve(file);
                        return;
                    }
                    const baseName = (file.name || 'foto').replace(/\.[^.]+$/, '');
                    const optimized = new File([blob], baseName + '.jpg', {
                        type: 'image/jpeg',
                        lastModified: Date.now()
                    });
                    resolve(optimized);
                }, 'image/jpeg', CALIDAD_COMPRESION_JPEG);
            } catch (err) {
                resolve(file);
            }
        };
        img.onerror = () => {
            URL.revokeObjectURL(tempUrl);
            resolve(file);
        };
        img.src = tempUrl;
    });
}

function calcularPesoTotalFotos(form) {
    let total = 0;
    form.querySelectorAll('.foto-file-input').forEach(fileInput => {
        const file = fileInput.files && fileInput.files[0];
        if (file) {
            total += file.size;
        }
    });
    return total;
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
        revocarPreviewObjectUrl(previewImg);
        previewImg.removeAttribute('src');
    }
    if (previewWrapper) {
        previewWrapper.classList.add('hidden');
    }
    const errorP = fotoContainer.querySelector('.error-msg');
    if (errorP) {
        errorP.remove();
    }
    mostrarMensajeListaBienes('');
}

function mostrarErrorFoto(fotoContainer, mensaje) {
    const fileInput = fotoContainer.querySelector('.foto-file-input');
    if (fileInput) {
        fileInput.classList.add('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        fileInput.classList.remove('border-slate-300', 'focus:ring-primary');
        fileInput.setAttribute('aria-invalid', 'true');
    }
    let errorP = fotoContainer.querySelector('.error-msg');
    if (!errorP) {
        errorP = document.createElement('p');
        errorP.className = 'error-msg text-rose-600 text-xs mt-1';
        errorP.setAttribute('role', 'alert');
        fotoContainer.appendChild(errorP);
    }
    errorP.textContent = mensaje;
}

function limpiarErrorFoto(fotoContainer) {
    const fileInput = fotoContainer.querySelector('.foto-file-input');
    if (fileInput) {
        fileInput.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        fileInput.classList.add('border-slate-300', 'focus:ring-primary');
        fileInput.setAttribute('aria-invalid', 'false');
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

const MENSAJE_VENCIMIENTO_PASADO =
    'La fecha de vencimiento no puede ser anterior a la fecha actual.';

function mostrarErrorCampo(input, mensaje) {
    input.classList.add('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
    input.classList.remove('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
    input.setAttribute('aria-invalid', 'true');
    let errorP = input.parentElement.querySelector('.error-msg');
    if (!errorP) {
        errorP = document.createElement('p');
        errorP.className = 'error-msg text-rose-600 text-xs mt-1';
        errorP.setAttribute('role', 'alert');
        input.parentElement.appendChild(errorP);
    }
    errorP.textContent = mensaje;
}

function limpiarErrorCampo(input) {
    input.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
    input.classList.add('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
    input.setAttribute('aria-invalid', 'false');
    const errorP = input.parentElement.querySelector('.error-msg');
    if (errorP) {
        errorP.remove();
    }
}

function eliminarBien(button) {
    const container = document.getElementById('bienesContainer');
    const items = container.querySelectorAll('.bien-item');
    if (items.length <= 1) {
        mostrarMensajeListaBienes('La donación debe tener al menos un bien.');
        return;
    }

    mostrarMensajeListaBienes('');
    const bienItem = button.closest('.bien-item');
    if (bienItem) {
        revocarPreviewObjectUrl(bienItem.querySelector('.foto-preview-img'));
        bienItem.remove();
    }
    reindexarBienes();
}

function reindexarBienes() {
    const container = document.getElementById('bienesContainer');
    const items = container.querySelectorAll('.bien-item');
    const ocultarEliminar = items.length <= 1;

    items.forEach((item, index) => {
        const titleEl = item.querySelector('.bien-title');
        if (titleEl) {
            titleEl.textContent = 'Bien #' + (index + 1);
        }

        const inputs = item.querySelectorAll('input, select, textarea');
        inputs.forEach(input => {
            if (input.name) {
                input.name = input.name.replace(/bienes\[\d+\]/, `bienes[${index}]`);
            }
            if (input.id) {
                input.id = input.id.replace(/bienes\d+/, `bienes${index}`);
            }
        });

        item.querySelectorAll('label[for]').forEach(label => {
            const target = label.getAttribute('for');
            if (target && /bienes\d+/.test(target)) {
                label.setAttribute('for', target.replace(/bienes\d+/, `bienes${index}`));
            }
        });

        item.querySelectorAll('.custom-dropdown-container').forEach((dd, ddIdx) => {
            const menu = dd.querySelector('.dropdown-menu');
            const ddInput = dd.querySelector('.dropdown-input');
            if (menu) {
                const base = ddIdx === 0 ? 'dropdown-subcat-' : 'dropdown-mag-';
                menu.id = base + index;
                menu.querySelectorAll('.dropdown-item').forEach((opt, optIdx) => {
                    opt.id = menu.id + '-opt-' + optIdx;
                });
            }
            inicializarAriaDropdown(dd);
            if (ddInput && menu) {
                ddInput.setAttribute('aria-controls', menu.id);
            }
        });

        const deleteBtn = item.querySelector('.delete-btn');
        if (deleteBtn) {
            deleteBtn.style.display = '';
            deleteBtn.classList.toggle('hidden', ocultarEliminar);
            deleteBtn.setAttribute('aria-label', 'Eliminar bien ' + (index + 1));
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
        input.setAttribute('aria-invalid', 'true');
    }
    let errorP = container.querySelector('.error-msg');
    if (!errorP) {
        errorP = document.createElement('p');
        errorP.className = 'error-msg text-rose-600 text-xs mt-1';
        errorP.setAttribute('role', 'alert');
        container.appendChild(errorP);
    }
    errorP.textContent = mensaje;
}

function limpiarErrorDropdown(container) {
    const input = container.querySelector('.dropdown-input');
    if (input) {
        input.classList.remove('border-rose-500', 'focus:ring-rose-500', 'focus:border-rose-500');
        input.classList.add('border-slate-300', 'focus:ring-primary', 'focus:border-primary');
        input.setAttribute('aria-invalid', 'false');
    }
    const errorP = container.querySelector('.error-msg');
    if (errorP) {
        errorP.remove();
    }
}

const mostrarErrorSubcategoria = mostrarErrorDropdown;
const limpiarErrorSubcategoria = limpiarErrorDropdown;

document.addEventListener('DOMContentLoaded', () => {
    // Establecer fecha mínima para todos los inputs de tipo date e inicializar comboboxes ARIA
    document.querySelectorAll('input[type="date"]').forEach(input => {
        input.min = obtenerFechaHoy();
    });
    document.querySelectorAll('.custom-dropdown-container').forEach(inicializarAriaDropdown);
    if (document.getElementById('bienesContainer')) {
        reindexarBienes();
    }

    // Navegación con teclado (ArrowUp, ArrowDown, Enter, Escape) en comboboxes
    document.addEventListener('keydown', (e) => {
        if (!e.target.classList || !e.target.classList.contains('dropdown-input')) {
            return;
        }
        const container = e.target.closest('.custom-dropdown-container');
        if (!container || e.target.disabled) return;
        const menu = container.querySelector('.dropdown-menu');
        if (!menu) return;

        const estaAbierto = !menu.classList.contains('hidden');

        if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
            e.preventDefault();
            if (!estaAbierto) {
                abrirDropdown(container, !e.target.value);
            }
            const visibles = obtenerOpcionesVisibles(container);
            if (visibles.length === 0) return;

            const actualIdx = visibles.findIndex(opt => opt.getAttribute('data-highlighted') === 'true');
            let siguienteIdx;
            if (e.key === 'ArrowDown') {
                siguienteIdx = actualIdx < 0 ? 0 : (actualIdx + 1) % visibles.length;
            } else {
                siguienteIdx = actualIdx <= 0 ? visibles.length - 1 : actualIdx - 1;
            }
            resaltarOpcionDropdown(container, siguienteIdx);
        } else if (e.key === 'Enter' && estaAbierto) {
            const visibles = obtenerOpcionesVisibles(container);
            const marcada = visibles.find(opt => opt.getAttribute('data-highlighted') === 'true');
            if (marcada) {
                e.preventDefault();
                marcada.click();
                e.target.dispatchEvent(new Event('change', { bubbles: true }));
            }
        } else if (e.key === 'Escape' && estaAbierto) {
            e.preventDefault();
            e.stopPropagation();
            cerrarDropdown(container);
        }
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

    // Limpiar errores inline al corregir campos en #donacionForm
    document.addEventListener('input', (e) => {
        if (e.target.matches('#donacionForm #descripcion, #donacionForm input[name$=".descripcion"]')
            && e.target.value.trim()) {
            limpiarErrorCampo(e.target);
        }
        if (e.target.matches('#donacionForm input[name$=".cantidad"]')) {
            const val = e.target.value.trim();
            const num = Number(val);
            if (val !== '' && Number.isInteger(num) && num >= 1) {
                limpiarErrorCampo(e.target);
            }
        }
        if (e.target.type === 'date') {
            const today = obtenerFechaHoy();
            const bienItem = e.target.closest('.bien-item');
            const perecederoCheck = bienItem ? bienItem.querySelector('.perecedero-checkbox') : null;
            const esPerecedero = perecederoCheck ? perecederoCheck.checked : false;
            if ((!e.target.value && !esPerecedero) || (e.target.value && e.target.value >= today)) {
                limpiarErrorCampo(e.target);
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
                limpiarErrorCampo(dateInput);
            }
        }
    });

    // Vista previa, optimización automática y validación de fotografía por bien
    document.addEventListener('change', (e) => {
        if (!e.target.classList.contains('foto-file-input')) return;
        const fileInput = e.target;
        const fotoContainer = fileInput.closest('.foto-bien-container');
        if (!fotoContainer) return;

        const file = fileInput.files && fileInput.files[0];
        const previewWrapper = fotoContainer.querySelector('.foto-preview-wrapper');
        const previewImg = fotoContainer.querySelector('.foto-preview-img');
        const dataInput = fotoContainer.querySelector('.foto-data-input');

        if (!file) {
            limpiarErrorFoto(fotoContainer);
            return;
        }

        const errorFoto = validarArchivoFoto(file);
        if (errorFoto) {
            fileInput.value = '';
            mostrarErrorFoto(fotoContainer, errorFoto);
            if (!dataInput || !dataInput.value) {
                if (previewWrapper) previewWrapper.classList.add('hidden');
                if (previewImg) {
                    revocarPreviewObjectUrl(previewImg);
                    previewImg.removeAttribute('src');
                }
            }
            return;
        }

        limpiarErrorFoto(fotoContainer);
        mostrarMensajeListaBienes('');
        mostrarPreviewFoto(previewImg, previewWrapper, file);

        const tareaOptimizacion = optimizarImagenCliente(file).then((optimizada) => {
            if (!fileInput.isConnected || !optimizada || optimizada === file) {
                return;
            }
            const actual = fileInput.files && fileInput.files[0];
            if (actual !== file) {
                return;
            }
            try {
                const dt = new DataTransfer();
                dt.items.add(optimizada);
                fileInput.files = dt.files;
                mostrarPreviewFoto(previewImg, previewWrapper, optimizada);
            } catch (err) {
                // Conservar archivo original si el navegador impide asignar fileInput.files
            }
        }).finally(() => {
            optimizacionesFotosPendientes.delete(tareaOptimizacion);
        });
        optimizacionesFotosPendientes.add(tareaOptimizacion);
    });

    // El atributo min bloquea el envío antes de que se dispare el evento submit.
    document.getElementById('donacionForm')?.addEventListener('invalid', (e) => {
        const input = e.target;
        let mensaje;
        if (input.classList.contains('fecha-vencimiento-input') && input.validity.rangeUnderflow) {
            mensaje = MENSAJE_VENCIMIENTO_PASADO;
        } else if (input.matches('input[name$=".cantidad"]')) {
            mensaje = input.validity.rangeUnderflow
                ? 'La cantidad debe ser mayor a 0.'
                : 'Ingresá una cantidad entera mayor a 0.';
        }
        if (!mensaje) return;

        e.preventDefault();
        mostrarErrorCampo(input, mensaje);
        if (input === e.currentTarget.querySelector(':invalid')) {
            input.focus();
        }
    }, true);

    // Validación al enviar formularios con dropdowns (donación)
    document.querySelectorAll('form').forEach(form => {
        if (form.id === 'necesidadForm' || !form.querySelector('.custom-dropdown-container')) {
            return;
        }

        form.addEventListener('submit', (e) => {
            let hasError = false;
            let firstErrorInput = null;

            // Validación unificada en español para el formulario de recepción de donaciones
            if (form.id === 'donacionForm') {
                const descGeneral = form.querySelector('#descripcion');
                if (descGeneral) {
                    if (!descGeneral.value.trim()) {
                        hasError = true;
                        mostrarErrorCampo(descGeneral, 'La descripción general es obligatoria.');
                        if (!firstErrorInput) firstErrorInput = descGeneral;
                    } else {
                        limpiarErrorCampo(descGeneral);
                    }
                }

                form.querySelectorAll('.bien-item').forEach(bienItem => {
                    const descBien = bienItem.querySelector('input[name$=".descripcion"]');
                    if (descBien) {
                        if (!descBien.value.trim()) {
                            hasError = true;
                            mostrarErrorCampo(descBien, 'La descripción del bien es obligatoria.');
                            if (!firstErrorInput) firstErrorInput = descBien;
                        } else {
                            limpiarErrorCampo(descBien);
                        }
                    }

                    const cantInput = bienItem.querySelector('input[name$=".cantidad"]');
                    if (cantInput) {
                        const rawVal = cantInput.value.trim();
                        const numVal = Number(rawVal);
                        if (rawVal === '' || !Number.isFinite(numVal) || !Number.isInteger(numVal)) {
                            hasError = true;
                            mostrarErrorCampo(cantInput, 'Ingresá una cantidad entera mayor a 0.');
                            if (!firstErrorInput) firstErrorInput = cantInput;
                        } else if (numVal < 1) {
                            hasError = true;
                            mostrarErrorCampo(cantInput, 'La cantidad debe ser mayor a 0.');
                            if (!firstErrorInput) firstErrorInput = cantInput;
                        } else {
                            limpiarErrorCampo(cantInput);
                        }
                    }
                });
            }

            // Validar fechas respetando campos deshabilitados y distinción fechaLimite vs fechaVencimiento
            const dateInputs = form.querySelectorAll('input[type="date"]');
            const today = obtenerFechaHoy();
            dateInputs.forEach(input => {
                if (input.disabled) {
                    limpiarErrorCampo(input);
                    return;
                }
                const bienItem = input.closest('.bien-item');
                const perecederoCheck = bienItem ? bienItem.querySelector('.perecedero-checkbox') : null;
                const esPerecedero = perecederoCheck ? perecederoCheck.checked : false;
                const esFechaLimite = input.id === 'fechaLimite' || input.name === 'fechaLimite';

                if (input.value && input.value < today) {
                    hasError = true;
                    mostrarErrorCampo(
                        input,
                        esFechaLimite
                            ? 'La fecha límite no puede ser anterior a la fecha actual.'
                            : MENSAJE_VENCIMIENTO_PASADO
                    );
                    if (!firstErrorInput) firstErrorInput = input;
                } else if (esPerecedero && !input.value) {
                    hasError = true;
                    mostrarErrorCampo(input, 'Un bien perecedero debe tener fecha de vencimiento.');
                    if (!firstErrorInput) firstErrorInput = input;
                } else {
                    limpiarErrorCampo(input);
                }
            });

            // Validar archivos de fotografía seleccionados y peso acumulado del lote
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

            if (form.id === 'donacionForm' && !hasError && optimizacionesFotosPendientes.size > 0) {
                e.preventDefault();
                Promise.all(Array.from(optimizacionesFotosPendientes)).then(() => {
                    if (typeof form.requestSubmit === 'function') {
                        form.requestSubmit();
                    } else {
                        form.submit();
                    }
                });
                return;
            }

            if (form.id === 'donacionForm' && calcularPesoTotalFotos(form) > MAX_TOTAL_FOTOS_BYTES) {
                hasError = true;
                mostrarMensajeListaBienes(
                    'El peso total de las fotografías adjuntas supera el máximo permitido de 25 MB. '
                        + 'Reducí el tamaño o la cantidad de imágenes antes de enviar.');
            }

            const dropdownContainers = form.querySelectorAll('.custom-dropdown-container');
            dropdownContainers.forEach(container => {
                const input = container.querySelector('.dropdown-input');
                if (!input || input.disabled) {
                    limpiarErrorDropdown(container);
                    return;
                }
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
                        ? `Seleccioná una ${labelText} válida que pertenezca a la categoría seleccionada.`
                        : `Seleccioná una ${labelText} válida de la lista.`;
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
