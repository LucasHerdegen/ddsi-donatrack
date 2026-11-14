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
