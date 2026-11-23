document.addEventListener("DOMContentLoaded", () => {
  // 1. Filtros por categoría y subcategoría en el listado de necesidades
  const vistaNecesidades = document.getElementById("vista-necesidades");
  if (vistaNecesidades) {
    const filtroCategoria = document.getElementById("filtro-categoria");
    const filtroSubcategoria = document.getElementById("filtro-subcategoria");
    const tarjetas = document.querySelectorAll(".necesidad-card");

    if (filtroCategoria && filtroSubcategoria && tarjetas.length > 0) {
      const categoriasMap = new Map();

      tarjetas.forEach((tarjeta) => {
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

      categoriasMap.forEach((subcategorias, categoria) => {
        const option = document.createElement("option");
        option.value = categoria;
        option.textContent = categoria;
        filtroCategoria.appendChild(option);
      });

      const sinResultados = document.getElementById("sin-resultados-necesidades");
      const btnLimpiarFiltros = document.getElementById("limpiar-filtros-necesidades");

      const aplicarFiltros = () => {
        const categoriaSeleccionada = filtroCategoria.value;
        const subcategoriaSeleccionada = filtroSubcategoria.value;
        let visibles = 0;

        tarjetas.forEach((tarjeta) => {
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
          if (visible) {
            visibles += 1;
          }
        });

        if (sinResultados) {
          sinResultados.classList.toggle("hidden", visibles > 0);
        }
      };

      filtroCategoria.addEventListener("change", () => {
        const seleccionada = filtroCategoria.value;
        filtroSubcategoria.innerHTML = '<option value="">Todas las subcategorías</option>';

        if (seleccionada && categoriasMap.has(seleccionada)) {
          categoriasMap.get(seleccionada).forEach((subcat) => {
            const option = document.createElement("option");
            option.value = subcat;
            option.textContent = subcat;
            filtroSubcategoria.appendChild(option);
          });
        }
        aplicarFiltros();
      });

      filtroSubcategoria.addEventListener("change", aplicarFiltros);

      if (btnLimpiarFiltros) {
        btnLimpiarFiltros.addEventListener("click", () => {
          filtroCategoria.value = "";
          filtroSubcategoria.innerHTML = '<option value="">Todas las subcategorías</option>';
          aplicarFiltros();
          filtroCategoria.focus();
        });
      }
    }
  }

  // 2. Formulario de necesidades: encadenado categoría -> subcategoría, unidad y tipo
  const formularioNecesidad = document.getElementById("necesidadForm");
  if (!formularioNecesidad) {
    return;
  }

  const selectCategoria = formularioNecesidad.querySelector("#categoria");
  const inputSubcategoria = formularioNecesidad.querySelector("#subcategoria");
  const hiddenSubcategoriaId = formularioNecesidad.querySelector("#subcategoriaId");
  const containerSubcategoria = formularioNecesidad.querySelector(".custom-dropdown-container");
  const unidadBadge = document.getElementById("unidad-medida-badge");
  const cantidadUnidad = document.getElementById("unidad-cantidad-sufijo");

  const radiosTipo = formularioNecesidad.querySelectorAll('input[name="tipoNecesidad"]');
  const bloqueExtraordinaria = document.getElementById("bloque-extraordinaria");
  const bloqueRecurrente = document.getElementById("bloque-recurrente");
  const motivoInput = document.getElementById("motivo");
  const fechaLimiteInput = document.getElementById("fechaLimite");
  const periodicidadSelect = document.getElementById("periodicidad");

  const normalizar = (texto) => {
    if (typeof normalizarTexto === "function") {
      return normalizarTexto(texto);
    }
    return (texto || "")
      .toString()
      .toLowerCase()
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "")
      .trim();
  };

  const actualizarUnidad = (unidad, mostrarBadge) => {
    const u = unidad && unidad.trim() ? unidad.trim() : "unidades";
    if (unidadBadge) {
      unidadBadge.textContent = `Unidad de medida: ${u}`;
      unidadBadge.classList.toggle("hidden", !mostrarBadge);
    }
    if (cantidadUnidad) {
      cantidadUnidad.textContent = u;
    }
  };

  const buscarItemSubcategoria = () => {
    if (!containerSubcategoria || !inputSubcategoria) {
      return null;
    }
    const items = Array.from(containerSubcategoria.querySelectorAll(".dropdown-item"));
    const nombreBuscado = normalizar(inputSubcategoria.value);
    const catBuscada = selectCategoria ? normalizar(selectCategoria.value) : "";
    if (!nombreBuscado) {
      return null;
    }
    return items.find((item) => {
      const nombreItem = normalizar(item.getAttribute("data-nombre"));
      const catItem = normalizar(item.getAttribute("data-categoria"));
      const coincideCat = !catBuscada || catItem === catBuscada;
      return coincideCat && nombreItem === nombreBuscado;
    }) || null;
  };

  const sincronizarSubcategoriaSeleccionada = () => {
    const matched = buscarItemSubcategoria();
    if (matched) {
      if (hiddenSubcategoriaId) {
        hiddenSubcategoriaId.value = matched.getAttribute("data-id") || "";
      }
      actualizarUnidad(matched.getAttribute("data-unidad"), true);
    } else {
      if (hiddenSubcategoriaId) {
        hiddenSubcategoriaId.value = "";
      }
      actualizarUnidad("unidades", false);
    }
  };

  const actualizarEstadoSubcategoria = (limpiarSiNoCoincide) => {
    if (!selectCategoria || !inputSubcategoria) {
      return;
    }
    const categoriaSeleccionada = (selectCategoria.value || "").trim();

    if (!categoriaSeleccionada) {
      inputSubcategoria.disabled = true;
      inputSubcategoria.value = "";
      inputSubcategoria.placeholder = "Primero seleccioná una categoría";
      if (hiddenSubcategoriaId) {
        hiddenSubcategoriaId.value = "";
      }
      actualizarUnidad("unidades", false);
      if (typeof cerrarDropdown === "function" && containerSubcategoria) {
        cerrarDropdown(containerSubcategoria);
      }
      return;
    }

    inputSubcategoria.disabled = false;
    inputSubcategoria.placeholder = "Buscar o seleccionar subcategoría...";

    if (limpiarSiNoCoincide && inputSubcategoria.value) {
      const matched = buscarItemSubcategoria();
      if (!matched) {
        inputSubcategoria.value = "";
        if (hiddenSubcategoriaId) {
          hiddenSubcategoriaId.value = "";
        }
        actualizarUnidad("unidades", false);
      } else {
        actualizarUnidad(matched.getAttribute("data-unidad"), true);
      }
    } else if (inputSubcategoria.value) {
      sincronizarSubcategoriaSeleccionada();
    } else {
      actualizarUnidad("unidades", false);
    }

    if (typeof limpiarErrorDropdown === "function" && containerSubcategoria) {
      limpiarErrorDropdown(containerSubcategoria);
    }
  };

  if (selectCategoria) {
    selectCategoria.addEventListener("change", () => actualizarEstadoSubcategoria(true));
    actualizarEstadoSubcategoria(false);
  }

  if (containerSubcategoria) {
    containerSubcategoria.addEventListener("click", (e) => {
      const item = e.target.closest(".dropdown-item");
      if (!item) {
        return;
      }
      if (inputSubcategoria && item.getAttribute("data-nombre")) {
        inputSubcategoria.value = item.getAttribute("data-nombre");
      }
      if (hiddenSubcategoriaId) {
        hiddenSubcategoriaId.value = item.getAttribute("data-id") || "";
      }
      actualizarUnidad(item.getAttribute("data-unidad"), true);
    });
  }

  if (inputSubcategoria) {
    inputSubcategoria.addEventListener("input", sincronizarSubcategoriaSeleccionada);
    inputSubcategoria.addEventListener("change", sincronizarSubcategoriaSeleccionada);
    inputSubcategoria.addEventListener("blur", () => {
      setTimeout(sincronizarSubcategoriaSeleccionada, 220);
    });
  }

  const actualizarTipo = () => {
    if (!bloqueExtraordinaria || !bloqueRecurrente) {
      return;
    }
    const seleccionado = formularioNecesidad.querySelector('input[name="tipoNecesidad"]:checked');
    const esRecurrente = Boolean(seleccionado && seleccionado.value === "RECURRENTE");

    bloqueExtraordinaria.classList.toggle("hidden", esRecurrente);
    bloqueRecurrente.classList.toggle("hidden", !esRecurrente);

    if (motivoInput) {
      motivoInput.disabled = esRecurrente;
    }
    if (fechaLimiteInput) {
      fechaLimiteInput.disabled = esRecurrente;
    }
    if (periodicidadSelect) {
      periodicidadSelect.disabled = !esRecurrente;
    }
  };

  radiosTipo.forEach((radio) => radio.addEventListener("change", actualizarTipo));
  actualizarTipo();
});
