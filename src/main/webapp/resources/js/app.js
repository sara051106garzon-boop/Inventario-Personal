/* Funciones sencillas de JavaScript para detalles que PrimeFaces no cubre. */

/*
 * Valida la foto antes de enviarla para avisar de inmediato si el formato
 * o el tamaño no son válidos. El servidor vuelve a validar de todos modos.
 */
function validarArchivoFoto(input) {
    if (!input.files || input.files.length === 0) {
        return;
    }

    var archivo = input.files[0];
    var nombre = (archivo.name || "").toLowerCase();
    var extensionValida = /\.(jpe?g|png)$/.test(nombre);
    var tamanoMaximo = 2 * 1024 * 1024;

    if (!extensionValida) {
        window.alert("Selecciona una imagen con extensión .jpg, .jpeg o .png.");
        input.value = "";
        return;
    }

    if (archivo.size > tamanoMaximo) {
        window.alert("La foto supera el tamaño máximo de 2 MB. Selecciona una imagen más liviana.");
        input.value = "";
    }
}

function irAlFormulario() {
    var panel = document.querySelector(".panel-formulario");
    if (!panel) {
        return;
    }
    panel.scrollIntoView({ behavior: "smooth", block: "start" });
    panel.classList.add("resaltado");
    window.setTimeout(function () {
        panel.classList.remove("resaltado");
    }, 1200);
}
