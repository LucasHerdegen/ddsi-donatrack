const vistaDonaciones = document.getElementById("vista-donaciones");

if (vistaDonaciones) {

    const input = document.getElementById("estado-donacion");
    const tarjetas = document.querySelectorAll(".donacion-card");

    if (input) {
        input.addEventListener("input", function () {

            const busqueda = this.value.trim().toLowerCase();

            tarjetas.forEach(function (tarjeta) {

                const numeroDonacion =
                    tarjeta.dataset.numeroDonacion?.toLowerCase() || "";
                const descripcionDonacion =
                    tarjeta.dataset.descripcion?.toLowerCase() || "";
                const nombreDonacion = "donacion " + numeroDonacion;

                if (numeroDonacion.includes(busqueda) || descripcionDonacion.includes(busqueda) || nombreDonacion.includes(busqueda)) {
                    tarjeta.style.display = "";
                } else {
                    tarjeta.style.display = "none";
                }
            });
        });
    }
}