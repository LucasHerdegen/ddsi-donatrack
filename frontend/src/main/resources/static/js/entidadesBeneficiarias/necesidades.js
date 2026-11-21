const vistaNecesidades = document.getElementById("vista-necesidades");

if (vistaNecesidades) {
    const filtroCategoria = document.getElementById("filtro-categoria");
    const filtroSubcategoria = document.getElementById("filtro-subcategoria");
    const tarjetas = document.querySelectorAll(".necesidad-card");

    // Recopilar categorías y subcategorías únicas desde las tarjetas
    const categoriasMap = new Map();

    tarjetas.forEach(function (tarjeta) {
        const categoria = tarjeta.dataset.categoria || "";
        const subcategoria = tarjeta.dataset.subcategoria || "";

        if (categoria) {
            if (!categoriasMap.has(categoria)) {
                categoriasMap.set(categoria, new Set());
            }
            if (subcategoria) {
                categoriasMap.get(categoria).add(subcategoria);
            }
        }
    });

    // Poblar el selector de categorías
    categoriasMap.forEach(function (subcategorias, categoria) {
        const option = document.createElement("option");
        option.value = categoria;
        option.textContent = categoria;
        filtroCategoria.appendChild(option);
    });

    // Al cambiar categoría, poblar subcategorías
    filtroCategoria.addEventListener("change", function () {
        const seleccionada = this.value;

        // Limpiar subcategorías
        filtroSubcategoria.innerHTML = '<option value="">Todas las subcategorías</option>';

        if (seleccionada && categoriasMap.has(seleccionada)) {
            categoriasMap.get(seleccionada).forEach(function (subcat) {
                const option = document.createElement("option");
                option.value = subcat;
                option.textContent = subcat;
                filtroSubcategoria.appendChild(option);
            });
        }

        aplicarFiltros();
    });

    // Al cambiar subcategoría, aplicar filtros
    filtroSubcategoria.addEventListener("change", function () {
        aplicarFiltros();
    });

    function aplicarFiltros() {
        const categoriaSeleccionada = filtroCategoria.value;
        const subcategoriaSeleccionada = filtroSubcategoria.value;

        tarjetas.forEach(function (tarjeta) {
            const categoria = tarjeta.dataset.categoria || "";
            const subcategoria = tarjeta.dataset.subcategoria || "";

            let visible = true;

            if (categoriaSeleccionada && categoria !== categoriaSeleccionada) {
                visible = false;
            }

            if (subcategoriaSeleccionada && subcategoria !== subcategoriaSeleccionada) {
                visible = false;
            }

            tarjeta.style.display = visible ? "" : "none";
        });
    }
}

// Gestión de categoría y subcategoría en el formulario de necesidad
const formularioNecesidad = document.getElementById("necesidadForm");
if (formularioNecesidad) {
    const selectCategoria = formularioNecesidad.querySelector("#categoria");
    const inputSubcategoria = formularioNecesidad.querySelector("#subcategoria");
    const containerSubcategoria = formularioNecesidad.querySelector(".custom-dropdown-container");

    function actualizarEstadoSubcategoria(limpiarSiNoCoincide) {
        if (!selectCategoria || !inputSubcategoria) return;

        const categoriaSeleccionada = (selectCategoria.value || "").trim();

        if (!categoriaSeleccionada) {
            inputSubcategoria.disabled = true;
            inputSubcategoria.value = "";
            inputSubcategoria.placeholder = "Primero seleccioná una categoría";
            if (typeof cerrarDropdown === "function" && containerSubcategoria) {
                cerrarDropdown(containerSubcategoria);
            }
        } else {
            inputSubcategoria.disabled = false;
            inputSubcategoria.placeholder = "Buscar o seleccionar subcategoría...";

            if (limpiarSiNoCoincide && inputSubcategoria.value) {
                const menu = containerSubcategoria ? containerSubcategoria.querySelector(".dropdown-menu") : null;
                if (menu) {
                    const items = Array.from(menu.querySelectorAll(".dropdown-item"));
                    const valorActual = typeof normalizarTexto === "function"
                        ? normalizarTexto(inputSubcategoria.value)
                        : inputSubcategoria.value.trim().toLowerCase();
                    const pertenece = items.some(item => {
                        const nombre = typeof obtenerNombreSubcategoria === "function"
                            ? normalizarTexto(obtenerNombreSubcategoria(item))
                            : item.getAttribute("data-nombre")?.trim().toLowerCase();
                        const categoria = typeof obtenerCategoriaSubcategoria === "function"
                            ? normalizarTexto(obtenerCategoriaSubcategoria(item))
                            : item.getAttribute("data-categoria")?.trim().toLowerCase();
                        const catFiltro = typeof normalizarTexto === "function"
                            ? normalizarTexto(categoriaSeleccionada)
                            : categoriaSeleccionada.toLowerCase();
                        return nombre === valorActual && categoria === catFiltro;
                    });
                    if (!pertenece) {
                        inputSubcategoria.value = "";
                    }
                }
            }
            if (typeof limpiarErrorDropdown === "function" && containerSubcategoria) {
                limpiarErrorDropdown(containerSubcategoria);
            }
        }
    }

    if (selectCategoria) {
        selectCategoria.addEventListener("change", function () {
            actualizarEstadoSubcategoria(true);
        });

        // Inicializar estado al cargar la página
        actualizarEstadoSubcategoria(false);
    }
}

