/* Funciones sencillas de JavaScript para detalles que PrimeFaces no cubre. */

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
