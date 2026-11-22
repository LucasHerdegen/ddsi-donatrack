const inputFotos = document.getElementById("fotos-donacion");
const preview = document.getElementById("preview-imagenes");

if (inputFotos && preview) {

    console.log("✅ formulario-imagenes.js activo");


    let archivosSeleccionados = [];

    inputFotos.addEventListener("change", function () {

        const nuevosArchivos = Array.from(this.files);


        nuevosArchivos.forEach(function (archivo) {


            const yaExiste = archivosSeleccionados.some(
                archivoExistente =>
                    archivoExistente.name === archivo.name &&
                    archivoExistente.size === archivo.size &&
                    archivoExistente.lastModified === archivo.lastModified
            );

            if (!yaExiste && archivo.type.startsWith("image/")) {
                archivosSeleccionados.push(archivo);
            }
        });

        actualizarInput();
        mostrarImagenes();


        inputFotos.value = "";
    });


    function mostrarImagenes() {

        preview.innerHTML = "";

        archivosSeleccionados.forEach(function (archivo, indice) {

            const reader = new FileReader();

            reader.onload = function (e) {

                const contenedor = document.createElement("div");

                contenedor.className =
                    "relative rounded-xl overflow-hidden border border-slate-200 bg-slate-100 aspect-square group";

                contenedor.innerHTML = `

                    <img
                        src="${e.target.result}"
                        alt="Imagen seleccionada"
                        class="w-full h-full object-cover"
                    >

                    <button
                        type="button"
                        data-indice="${indice}"
                        class="absolute top-2 right-2 w-8 h-8
                               flex items-center justify-center
                               rounded-full
                               bg-red-500 text-white
                               hover:bg-red-600
                               shadow-md
                               transition
                               opacity-0 group-hover:opacity-100">

                        ✕

                    </button>
                `;

                preview.appendChild(contenedor);

                const botonEliminar =
                    contenedor.querySelector("button");

                botonEliminar.addEventListener("click", function () {

                    const indice =
                        parseInt(this.dataset.indice);

                    eliminarImagen(indice);
                });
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

    // Intercepta el envío del formulario para mostrar el loader
    const form = document.getElementById("form-confirmar-recepcion");
    const loader = document.getElementById("loader-confirmacion");

    if (form && loader) {
        form.addEventListener("submit", function (e) {
            e.preventDefault();

            if (archivosSeleccionados.length === 0) {
                alert("Debés agregar al menos una foto para confirmar la recepción.");
                return;
            }

            loader.classList.remove("hidden");

            const formData = new FormData();
            archivosSeleccionados.forEach(function (archivo) {
                formData.append("fotos", archivo);
            });

            fetch(form.action, {
                method: "POST",
                body: formData,
                credentials: "same-origin"
            })
            .then(function () {
                // Marcar que viene de una confirmación para que la página de destino
                // muestre el loader y recargue para obtener los datos actualizados
                sessionStorage.setItem("confirmacion-pendiente", "true");

                // Redirigir al listado de donaciones asignadas
                window.location.href = "/entidad/donacionesAsignadas";
            })
            .catch(function () {
                // En caso de error, igualmente redirigir al listado
                window.location.href = "/entidad/donacionesAsignadas";
            });
        });
    }
}