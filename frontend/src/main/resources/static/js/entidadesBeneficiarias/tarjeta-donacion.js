const vistaDonaciones = document.getElementById("vista-donaciones");

if (vistaDonaciones) {
    const input = document.getElementById("estado-donacion");
    const tarjetas = document.querySelectorAll(".donacion-card");
    const sinResultados = document.getElementById("sin-resultados-donaciones");
    const btnLimpiar = document.getElementById("limpiar-busqueda-donaciones");

    function normalizar(texto) {
        return (texto || "")
            .toString()
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .trim();
    }

    function filtrar() {
        const busqueda = normalizar(input ? input.value : "");
        let visibles = 0;

        tarjetas.forEach(function (tarjeta) {
            const numeroDonacion = normalizar(tarjeta.dataset.numeroDonacion);
            const descripcionDonacion = normalizar(tarjeta.dataset.descripcion);
            const estadoDonacion = normalizar(tarjeta.dataset.estado);
            const nombreDonacion = "donacion " + numeroDonacion;

            const coincide = !busqueda
                || numeroDonacion.includes(busqueda)
                || descripcionDonacion.includes(busqueda)
                || estadoDonacion.includes(busqueda)
                || nombreDonacion.includes(busqueda);

            tarjeta.style.display = coincide ? "" : "none";
            if (coincide) {
                visibles += 1;
            }
        });

        if (sinResultados) {
            sinResultados.classList.toggle("hidden", tarjetas.length === 0 || visibles > 0);
        }
    }

    if (input) {
        input.addEventListener("input", filtrar);
    }

    if (btnLimpiar && input) {
        btnLimpiar.addEventListener("click", function () {
            input.value = "";
            filtrar();
            input.focus();
        });
    }
}