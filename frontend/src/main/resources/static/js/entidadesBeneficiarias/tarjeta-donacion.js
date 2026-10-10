const vistaDonaciones = document.getElementById("vista-donaciones");

if (vistaDonaciones) {

    const input = document.getElementById("estado-donacion");
    const tarjetas = document.querySelectorAll(".donacion-card");

    if (input) {
        input.addEventListener("input", function () {

            const numeroBuscado = this.value.trim().toLowerCase();

            tarjetas.forEach(function (tarjeta) {

                const numeroDonacion =
                    tarjeta.dataset.numeroDonacion?.toLowerCase() || "";

                if (numeroDonacion.includes(numeroBuscado)) {
                    tarjeta.style.display = "";
                } else {
                    tarjeta.style.display = "none";
                }
            });
        });
    }
}