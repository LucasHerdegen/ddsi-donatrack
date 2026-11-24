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

  // 2. Formulario aumentar cantidad: validación cliente en español
  const aumentarCantidadForm = document.getElementById("aumentarCantidadForm");
  if (aumentarCantidadForm) {
    const cantidadAumentoInput = aumentarCantidadForm.querySelector("#cantidadSolicitada");
    const cantidadActual = Number(aumentarCantidadForm.getAttribute("data-cantidad-actual") || "0");
    const contenedorAumento = cantidadAumentoInput ? cantidadAumentoInput.parentElement : null;

    const limpiarErrorAumento = () => {
      if (!cantidadAumentoInput || !contenedorAumento) {
        return;
      }
      cantidadAumentoInput.classList.remove("border-rose-500", "focus:ring-rose-500", "focus:border-rose-500");
      cantidadAumentoInput.classList.add("border-slate-300", "focus:ring-primary", "focus:border-primary");
      cantidadAumentoInput.setAttribute("aria-invalid", "false");
      contenedorAumento.querySelectorAll('[data-error-campo="cantidadSolicitada"], .error-msg').forEach((el) => {
        el.remove();
      });
    };

    const mostrarErrorAumento = (mensaje) => {
      if (!cantidadAumentoInput || !contenedorAumento) {
        return;
      }
      cantidadAumentoInput.classList.add("border-rose-500", "focus:ring-rose-500", "focus:border-rose-500");
      cantidadAumentoInput.classList.remove("border-slate-300", "focus:ring-primary", "focus:border-primary");
      cantidadAumentoInput.setAttribute("aria-invalid", "true");
      let errorP = contenedorAumento.querySelector('[data-error-campo="cantidadSolicitada"], .error-msg');
      if (!errorP) {
        errorP = document.createElement("p");
        errorP.setAttribute("role", "alert");
        contenedorAumento.appendChild(errorP);
      }
      errorP.setAttribute("data-error-campo", "cantidadSolicitada");
      errorP.className = "error-msg mt-1 text-sm text-rose-600";
      errorP.textContent = mensaje;
    };

    if (cantidadAumentoInput) {
      cantidadAumentoInput.addEventListener("input", limpiarErrorAumento);
    }

    aumentarCantidadForm.addEventListener("submit", (e) => {
      if (!cantidadAumentoInput) {
        return;
      }
      const raw = (cantidadAumentoInput.value || "").trim();
      const num = Number(raw);
      let mensaje = null;
      if (!raw) {
        mensaje = "Ingresá la nueva cantidad solicitada";
      } else if (!Number.isFinite(num) || !Number.isInteger(num)) {
        mensaje = "Ingresá una cantidad entera mayor a 0";
      } else if (num < 1) {
        mensaje = "La cantidad debe ser mayor a 0";
      } else if (num <= cantidadActual) {
        mensaje = `La nueva cantidad debe ser mayor a la actual (${cantidadActual})`;
      }

      if (mensaje) {
        e.preventDefault();
        mostrarErrorAumento(mensaje);
        cantidadAumentoInput.focus();
      } else {
        limpiarErrorAumento();
      }
    });
  }

  // 3. Formulario de necesidades: encadenado categoría -> subcategoría, unidad y tipo
  const formularioNecesidad = document.getElementById("necesidadForm");
  if (!formularioNecesidad) {
    return;
  }

  const nombreInput = formularioNecesidad.querySelector("#nombre");
  const descripcionInput = formularioNecesidad.querySelector("#descripcion");
  const selectCategoria = formularioNecesidad.querySelector("#categoria");
  const inputSubcategoria = formularioNecesidad.querySelector("#subcategoria");
  const hiddenSubcategoriaId = formularioNecesidad.querySelector("#subcategoriaId");
  const containerSubcategoria = formularioNecesidad.querySelector(".custom-dropdown-container");
  const cantidadInput = formularioNecesidad.querySelector("#cantidadSolicitada");
  const campoCantidad = document.getElementById("campo-cantidad-solicitada");
  const unidadBadge = document.getElementById("unidad-medida-badge");
  const cantidadUnidad = document.getElementById("unidad-cantidad-sufijo");

  const radiosTipo = formularioNecesidad.querySelectorAll('input[name="tipoNecesidad"]');
  const bloqueExtraordinaria = document.getElementById("bloque-extraordinaria");
  const bloqueRecurrente = document.getElementById("bloque-recurrente");
  const motivoInput = document.getElementById("motivo");
  const fechaLimiteInput = document.getElementById("fechaLimite");
  const periodicidadSelect = document.getElementById("periodicidad");

  const PERIODICIDADES_VALIDAS = new Set(["SEMANAL", "QUINCENAL", "MENSUAL"]);

  const obtenerContenedorCampo = (input, campo) => {
    if (campo === "cantidadSolicitada" && campoCantidad) {
      return campoCantidad;
    }
    return input ? input.parentElement : null;
  };

  const limpiarErrorCampoNecesidad = (input, campo) => {
    if (!input) {
      return;
    }
    input.classList.remove("border-rose-500", "focus:ring-rose-500", "focus:border-rose-500");
    input.classList.add("border-slate-300", "focus:ring-primary", "focus:border-primary");
    input.setAttribute("aria-invalid", "false");
    const contenedor = obtenerContenedorCampo(input, campo);
    if (contenedor) {
      contenedor.querySelectorAll(`[data-error-campo="${campo}"], .error-msg`).forEach((el) => {
        el.remove();
      });
    }
  };

  const mostrarErrorCampoNecesidad = (input, campo, mensaje) => {
    if (!input) {
      return;
    }
    input.classList.add("border-rose-500", "focus:ring-rose-500", "focus:border-rose-500");
    input.classList.remove("border-slate-300", "focus:ring-primary", "focus:border-primary");
    input.setAttribute("aria-invalid", "true");
    const contenedor = obtenerContenedorCampo(input, campo);
    if (!contenedor) {
      return;
    }
    const existentes = contenedor.querySelectorAll(`[data-error-campo="${campo}"], .error-msg`);
    let errorP = existentes[0] || null;
    existentes.forEach((el, idx) => {
      if (idx > 0) {
        el.remove();
      }
    });
    if (!errorP) {
      errorP = document.createElement("p");
      errorP.setAttribute("role", "alert");
      contenedor.appendChild(errorP);
    }
    errorP.setAttribute("data-error-campo", campo);
    errorP.className = "error-msg mt-1 text-sm text-rose-600";
    errorP.textContent = mensaje;
  };

  const obtenerFechaHoyLocal = () => {
    if (typeof obtenerFechaHoy === "function") {
      return obtenerFechaHoy();
    }
    const now = new Date();
    const y = now.getFullYear();
    const m = String(now.getMonth() + 1).padStart(2, "0");
    const d = String(now.getDate()).padStart(2, "0");
    return `${y}-${m}-${d}`;
  };

  const limpiarErroresSubcategoria = () => {
    if (!containerSubcategoria) {
      return;
    }
    if (typeof limpiarErrorDropdown === "function") {
      limpiarErrorDropdown(containerSubcategoria);
    }
    containerSubcategoria.querySelectorAll(".error-msg").forEach((el) => el.remove());
  };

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

    if (limpiarSiNoCoincide) {
      limpiarErroresSubcategoria();
    }
  };

  if (selectCategoria) {
    selectCategoria.addEventListener("change", () => {
      limpiarErrorCampoNecesidad(selectCategoria, "categoria");
      actualizarEstadoSubcategoria(true);
    });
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
      limpiarErroresSubcategoria();
      actualizarUnidad(item.getAttribute("data-unidad"), true);
    });
  }

  if (inputSubcategoria) {
    inputSubcategoria.addEventListener("input", () => {
      limpiarErroresSubcategoria();
      sincronizarSubcategoriaSeleccionada();
    });
    inputSubcategoria.addEventListener("change", sincronizarSubcategoriaSeleccionada);
    inputSubcategoria.addEventListener("blur", () => {
      setTimeout(sincronizarSubcategoriaSeleccionada, 220);
    });
  }

  if (nombreInput) {
    nombreInput.addEventListener("input", () => {
      limpiarErrorCampoNecesidad(nombreInput, "nombre");
    });
  }
  if (descripcionInput) {
    descripcionInput.addEventListener("input", () => {
      limpiarErrorCampoNecesidad(descripcionInput, "descripcion");
    });
  }
  if (cantidadInput) {
    cantidadInput.addEventListener("input", () => {
      limpiarErrorCampoNecesidad(cantidadInput, "cantidadSolicitada");
    });
  }
  if (motivoInput) {
    motivoInput.addEventListener("input", () => {
      limpiarErrorCampoNecesidad(motivoInput, "motivo");
    });
  }
  if (fechaLimiteInput) {
    fechaLimiteInput.addEventListener("input", () => {
      limpiarErrorCampoNecesidad(fechaLimiteInput, "fechaLimite");
    });
    fechaLimiteInput.addEventListener("change", () => {
      limpiarErrorCampoNecesidad(fechaLimiteInput, "fechaLimite");
    });
  }
  if (periodicidadSelect) {
    periodicidadSelect.addEventListener("change", () => {
      limpiarErrorCampoNecesidad(periodicidadSelect, "periodicidad");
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
      if (esRecurrente) {
        limpiarErrorCampoNecesidad(motivoInput, "motivo");
      }
    }
    if (fechaLimiteInput) {
      fechaLimiteInput.disabled = esRecurrente;
      if (esRecurrente) {
        limpiarErrorCampoNecesidad(fechaLimiteInput, "fechaLimite");
      }
    }
    if (periodicidadSelect) {
      periodicidadSelect.disabled = !esRecurrente;
      if (!esRecurrente) {
        limpiarErrorCampoNecesidad(periodicidadSelect, "periodicidad");
      }
    }
  };

  radiosTipo.forEach((radio) => radio.addEventListener("change", actualizarTipo));
  actualizarTipo();

  formularioNecesidad.addEventListener("submit", (e) => {
    let tieneError = false;
    let primerCampoInvalido = null;
    const registrarPrimerError = (el) => {
      tieneError = true;
      if (!primerCampoInvalido && el && !el.disabled) {
        primerCampoInvalido = el;
      }
    };

    if (nombreInput) {
      const nombreTrimmed = nombreInput.value ? nombreInput.value.trim() : "";
      if (!nombreTrimmed) {
        mostrarErrorCampoNecesidad(nombreInput, "nombre", "Ingresá el nombre de la necesidad");
        registrarPrimerError(nombreInput);
      } else if (nombreTrimmed.length > 120) {
        mostrarErrorCampoNecesidad(
          nombreInput,
          "nombre",
          "El nombre no puede superar los 120 caracteres"
        );
        registrarPrimerError(nombreInput);
      } else {
        limpiarErrorCampoNecesidad(nombreInput, "nombre");
      }
    }

    if (descripcionInput) {
      if (!descripcionInput.value || !descripcionInput.value.trim()) {
        mostrarErrorCampoNecesidad(descripcionInput, "descripcion", "Ingresá una descripción");
        registrarPrimerError(descripcionInput);
      } else {
        limpiarErrorCampoNecesidad(descripcionInput, "descripcion");
      }
    }

    const categoriaElegida = selectCategoria ? (selectCategoria.value || "").trim() : "";
    if (selectCategoria) {
      if (!categoriaElegida) {
        mostrarErrorCampoNecesidad(selectCategoria, "categoria", "Seleccioná una categoría");
        registrarPrimerError(selectCategoria);
      } else {
        limpiarErrorCampoNecesidad(selectCategoria, "categoria");
      }
    }

    if (inputSubcategoria && !inputSubcategoria.disabled) {
      const matched = buscarItemSubcategoria();
      if (!matched) {
        if (typeof mostrarErrorDropdown === "function" && containerSubcategoria) {
          mostrarErrorDropdown(
            containerSubcategoria,
            "Seleccioná una subcategoría válida de la lista"
          );
        }
        registrarPrimerError(inputSubcategoria);
      } else {
        sincronizarSubcategoriaSeleccionada();
        limpiarErroresSubcategoria();
      }
    } else {
      limpiarErroresSubcategoria();
    }

    if (cantidadInput) {
      const valorRaw = (cantidadInput.value || "").trim();
      const numero = Number(valorRaw);
      if (!valorRaw) {
        mostrarErrorCampoNecesidad(
          cantidadInput,
          "cantidadSolicitada",
          "Ingresá la cantidad solicitada"
        );
        registrarPrimerError(cantidadInput);
      } else if (!Number.isFinite(numero) || !Number.isInteger(numero)) {
        mostrarErrorCampoNecesidad(
          cantidadInput,
          "cantidadSolicitada",
          "Ingresá una cantidad entera mayor a 0"
        );
        registrarPrimerError(cantidadInput);
      } else if (numero < 1) {
        mostrarErrorCampoNecesidad(
          cantidadInput,
          "cantidadSolicitada",
          "La cantidad debe ser mayor a 0"
        );
        registrarPrimerError(cantidadInput);
      } else {
        limpiarErrorCampoNecesidad(cantidadInput, "cantidadSolicitada");
      }
    }

    const seleccionado = formularioNecesidad.querySelector('input[name="tipoNecesidad"]:checked');
    const esRecurrente = Boolean(seleccionado && seleccionado.value === "RECURRENTE");

    if (esRecurrente) {
      if (periodicidadSelect) {
        const valorPer = (periodicidadSelect.value || "").trim().toUpperCase();
        if (!PERIODICIDADES_VALIDAS.has(valorPer)) {
          mostrarErrorCampoNecesidad(
            periodicidadSelect,
            "periodicidad",
            "Seleccioná una periodicidad válida (Semanal, Quincenal o Mensual)"
          );
          registrarPrimerError(periodicidadSelect);
        } else {
          limpiarErrorCampoNecesidad(periodicidadSelect, "periodicidad");
        }
      }
    } else {
      if (motivoInput && !motivoInput.disabled) {
        if (!motivoInput.value || !motivoInput.value.trim()) {
          mostrarErrorCampoNecesidad(
            motivoInput,
            "motivo",
            "Indicá el motivo puntual o emergencia de esta necesidad extraordinaria"
          );
          registrarPrimerError(motivoInput);
        } else {
          limpiarErrorCampoNecesidad(motivoInput, "motivo");
        }
      }
      if (fechaLimiteInput && !fechaLimiteInput.disabled) {
        const hoy = obtenerFechaHoyLocal();
        if (fechaLimiteInput.value && fechaLimiteInput.value < hoy) {
          mostrarErrorCampoNecesidad(
            fechaLimiteInput,
            "fechaLimite",
            "La fecha límite no puede ser anterior a la fecha actual."
          );
          registrarPrimerError(fechaLimiteInput);
        } else {
          limpiarErrorCampoNecesidad(fechaLimiteInput, "fechaLimite");
        }
      }
    }

    if (tieneError) {
      e.preventDefault();
      if (typeof cerrarTodosDropdowns === "function") {
        cerrarTodosDropdowns();
      }
      if (primerCampoInvalido && document.activeElement !== primerCampoInvalido) {
        if (primerCampoInvalido === inputSubcategoria
            && typeof ignorarProximoFocusDropdown !== "undefined") {
          ignorarProximoFocusDropdown = true;
        }
        primerCampoInvalido.focus();
      }
    }
  });
});
