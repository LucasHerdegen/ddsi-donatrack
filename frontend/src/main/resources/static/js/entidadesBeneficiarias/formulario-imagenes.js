const inputFotos = document.getElementById("fotos-donacion");
const preview = document.getElementById("preview-imagenes");
const dropzoneFotos = document.getElementById("dropzone-fotos-donacion");
const errorFotos = document.getElementById("error-fotos-recepcion");
const formRecepcion = document.getElementById("form-confirmar-recepcion");

const MIMES_IMAGEN_PERMITIDOS = new Set([
    "image/png",
    "image/jpeg",
    "image/jpg",
    "image/webp"
]);
const MAX_FOTOS_CONFIRMACION = 10;
const MAX_FOTO_BYTES = 5 * 1024 * 1024;

if (inputFotos && preview) {
    let archivosSeleccionados = [];

    function mostrarError(mensaje) {
        if (!errorFotos) return;
        if (!mensaje) {
            errorFotos.textContent = "";
            errorFotos.classList.add("hidden");
            return;
        }
        errorFotos.textContent = mensaje;
        errorFotos.classList.remove("hidden");
    }

    function agregarArchivos(fileList) {
        const nuevosArchivos = Array.from(fileList || []);
        let mensajeError = "";

        nuevosArchivos.forEach(function (archivo) {
            const mime = archivo.type ? archivo.type.trim().toLowerCase() : "";
            if (!MIMES_IMAGEN_PERMITIDOS.has(mime)) {
                mensajeError = "Solo se permiten imágenes en formato PNG, JPG, JPEG o WebP.";
                return;
            }
            if (archivo.size > MAX_FOTO_BYTES) {
                mensajeError = "Cada imagen debe pesar como máximo 5 MB.";
                return;
            }
            const yaExiste = archivosSeleccionados.some(
                archivoExistente =>
                    archivoExistente.name === archivo.name &&
                    archivoExistente.size === archivo.size &&
                    archivoExistente.lastModified === archivo.lastModified
            );
            if (yaExiste) {
                return;
            }
            if (archivosSeleccionados.length >= MAX_FOTOS_CONFIRMACION) {
                mensajeError = "Podés adjuntar como máximo 10 fotos por entrega.";
                return;
            }
            archivosSeleccionados.push(archivo);
        });

        if (mensajeError) {
            mostrarError(mensajeError);
        } else if (archivosSeleccionados.length > 0) {
            mostrarError("");
        }

        actualizarInput();
        mostrarImagenes();
    }

    inputFotos.addEventListener("change", function () {
        agregarArchivos(this.files);
    });

    if (dropzoneFotos) {
        ["dragenter", "dragover"].forEach(function (evName) {
            dropzoneFotos.addEventListener(evName, function (e) {
                e.preventDefault();
                dropzoneFotos.classList.add("border-primary", "bg-indigo-50/40");
            });
        });
        ["dragleave", "drop"].forEach(function (evName) {
            dropzoneFotos.addEventListener(evName, function (e) {
                e.preventDefault();
                dropzoneFotos.classList.remove("border-primary", "bg-indigo-50/40");
            });
        });
        dropzoneFotos.addEventListener("drop", function (e) {
            if (e.dataTransfer && e.dataTransfer.files) {
                agregarArchivos(e.dataTransfer.files);
            }
        });
    }

    function mostrarImagenes() {
        preview.innerHTML = "";

        archivosSeleccionados.forEach(function (archivo, indice) {
            const reader = new FileReader();

            reader.onload = function (e) {
                const contenedor = document.createElement("div");
                contenedor.className =
                    "relative rounded-xl overflow-hidden border border-slate-200 bg-slate-100 aspect-square group";

                const img = document.createElement("img");
                img.src = e.target.result;
                img.alt = "Foto seleccionada: " + (archivo.name || ("imagen " + (indice + 1)));
                img.className = "w-full h-full object-cover";

                const botonEliminar = document.createElement("button");
                botonEliminar.type = "button";
                botonEliminar.setAttribute("aria-label", "Quitar imagen " + (archivo.name || (indice + 1)));
                botonEliminar.setAttribute("title", "Quitar imagen");
                botonEliminar.className =
                    "absolute top-1.5 right-1.5 min-w-[44px] min-h-[44px] flex items-center justify-center rounded-full bg-rose-600/95 text-white hover:bg-rose-700 shadow-md transition-opacity opacity-95 hover:opacity-100 focus:opacity-100 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white";
                botonEliminar.innerHTML =
                    '<svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">'
                    + '<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M6 18L18 6M6 6l12 12"/>'
                    + '</svg>';
                botonEliminar.addEventListener("click", function () {
                    eliminarImagen(indice);
                });

                contenedor.appendChild(img);
                contenedor.appendChild(botonEliminar);
                preview.appendChild(contenedor);
            };

            reader.readAsDataURL(archivo);
        });
    }

    function eliminarImagen(indice) {
        archivosSeleccionados.splice(indice, 1);
        actualizarInput();
        mostrarImagenes();
    }

    function actualizarInput() {
        const dataTransfer = new DataTransfer();
        archivosSeleccionados.forEach(function (archivo) {
            dataTransfer.items.add(archivo);
        });
        inputFotos.files = dataTransfer.files;
    }

    if (formRecepcion) {
        formRecepcion.addEventListener("submit", function (e) {
            if (archivosSeleccionados.length === 0) {
                e.preventDefault();
                mostrarError("Debés agregar al menos una foto para confirmar la recepción.");
                inputFotos.focus();
                return;
            }
            mostrarError("");
            actualizarInput();
        });
    }
}