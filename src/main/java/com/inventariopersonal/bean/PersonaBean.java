package com.inventariopersonal.bean;

import com.inventariopersonal.dao.PersonaDAO;
import com.inventariopersonal.model.Ciudad;
import com.inventariopersonal.model.EstadoPersona;
import com.inventariopersonal.model.Persona;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controlador de la vista de personas.
 * Atiende las acciones del formulario y de la tabla.
 */
@Named("personaBean")
@ViewScoped
public class PersonaBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(PersonaBean.class.getName());
    private static final long TAMANO_MAXIMO_FOTO = 2L * 1024 * 1024; // 2 MB
    private static final int LONGITUD_MAXIMA_NOMBRE_FOTO = 150;
    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of("jpg", "jpeg", "png");

    private transient PersonaDAO personaDAO;

    private List<Persona> personas;
    private Persona personaActual;
    private Persona personaSeleccionada;
    private EstadoPersona filtroEstado;
    private boolean modoEdicion;
    private transient Part fotoSubida;

    @PostConstruct
    public void init() {
        personaDAO = new PersonaDAO();
        personas = new ArrayList<>();
        nuevaPersona();
        cargarPersonas();
    }

    private PersonaDAO dao() {
        if (personaDAO == null) {
            personaDAO = new PersonaDAO();
        }
        return personaDAO;
    }

    // ---------- Acciones de la lista ----------

    public void cargarPersonas() {
        if (filtroEstado == null) {
            personas = dao().listar();
        } else {
            personas = dao().listarPorEstado(filtroEstado);
        }
    }

    public void cambiarFiltro(AjaxBehaviorEvent evento) {
        cargarPersonas();
    }

    public void ver(Persona persona) {
        personaSeleccionada = persona;
    }

    public void prepararEdicion(Persona persona) {
        personaActual = persona.copia();
        modoEdicion = true;
        fotoSubida = null;
    }

    public void cambiarEstado(Persona persona) {
        try {
            if (persona.estaActiva()) {
                persona.inactivar();
            } else {
                persona.activar();
            }
            dao().guardar(persona);
            cargarPersonas();
            mensajeInfo("El estado de " + persona.getNombreCompleto() + " quedó como " + persona.getEstado().getEtiqueta() + ".");
        } catch (Exception e) {
            mensajeError("No se pudo cambiar el estado de la persona.");
        }
    }

    public void eliminar(Persona persona) {
        try {
            dao().eliminar(persona);
            if (personaActual.getId() != null && personaActual.getId().equals(persona.getId())) {
                nuevaPersona();
            }
            cargarPersonas();
            mensajeInfo("Persona eliminada correctamente.");
        } catch (Exception e) {
            mensajeError("No se pudo eliminar la persona.");
        }
    }

    // ---------- Acciones del formulario ----------

    public void nuevaPersona() {
        personaActual = new Persona();
        modoEdicion = false;
        fotoSubida = null;
    }

    public void guardar() {
        if (personaActual.getFechaNacimiento() != null
                && !personaActual.getFechaNacimiento().isBefore(LocalDate.now())) {
            mensajeError("La fecha de nacimiento debe ser anterior a hoy.");
            return;
        }

        try {
            if (!identificacionDisponible()) {
                return;
            }

            if (!aplicarFoto()) {
                return;
            }

            personaActual.setNombres(limpiarTexto(personaActual.getNombres()));
            personaActual.setApellidos(limpiarTexto(personaActual.getApellidos()));
            personaActual.setIdentificacion(limpiarTexto(personaActual.getIdentificacion()));

            boolean eraEdicion = modoEdicion;
            dao().guardar(personaActual);
            cargarPersonas();
            nuevaPersona();

            if (eraEdicion) {
                mensajeInfo("Persona actualizada correctamente.");
            } else {
                mensajeInfo("Persona registrada correctamente.");
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error al guardar la persona", e);
            mensajeError("No se pudo guardar la persona. Revisa los datos e intenta de nuevo.");
        }
    }

    /**
     * Lee y valida la foto seleccionada.
     * Devuelve false cuando hay un error; en ese caso ya se agregó un mensaje
     * claro para el usuario y no se guarda nada.
     * Si no se seleccionó archivo, se conserva la foto actual (edición) o la
     * persona queda sin foto (registro).
     */
    private boolean aplicarFoto() {
        if (fotoSubida == null || fotoSubida.getSize() <= 0) {
            return true;
        }

        if (fotoSubida.getSize() > TAMANO_MAXIMO_FOTO) {
            mensajeError("La foto supera el tamaño máximo de 2 MB. Selecciona una imagen más liviana.");
            return false;
        }

        String nombreOriginal = fotoSubida.getSubmittedFileName();
        String nombre = nombreOriginal == null ? "" : nombreOriginal.trim();
        // Algunos navegadores antiguos envían la ruta completa (C:\fakepath\...).
        int separador = Math.max(nombre.lastIndexOf('/'), nombre.lastIndexOf('\\'));
        if (separador >= 0) {
            nombre = nombre.substring(separador + 1);
        }
        String extension = obtenerExtension(nombre);
        String tipoDeclarado = fotoSubida.getContentType();
        String tipoNormalizado = tipoDeclarado == null ? "" : tipoDeclarado.toLowerCase(Locale.ROOT).trim();

        boolean extensionValida = EXTENSIONES_PERMITIDAS.contains(extension);
        boolean tipoValido = "image/jpeg".equals(tipoNormalizado) || "image/png".equals(tipoNormalizado);

        // Algunos navegadores envían application/octet-stream para .jpeg/.jpg;
        // por eso también se acepta cuando la extensión es válida.
        if (!extensionValida && !tipoValido) {
            mensajeError("El archivo debe ser una imagen JPG, JPEG o PNG.");
            return false;
        }

        try {
            byte[] contenido = fotoSubida.getInputStream().readAllBytes();
            String tipoReal = detectarTipoImagen(contenido);
            if (tipoReal == null) {
                mensajeError("El archivo seleccionado no es una imagen JPG o PNG válida.");
                return false;
            }
            personaActual.setFoto(contenido);
            personaActual.setFotoTipo(tipoReal);
            personaActual.setFotoNombre(recortarNombreFoto(nombre));
            return true;
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudo leer la foto seleccionada", e);
            mensajeError("No se pudo leer la foto seleccionada. Intenta de nuevo con otro archivo.");
            return false;
        }
    }

    private String obtenerExtension(String nombre) {
        if (nombre == null) {
            return "";
        }
        int punto = nombre.lastIndexOf('.');
        if (punto < 0 || punto == nombre.length() - 1) {
            return "";
        }
        return nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * Recorta el nombre del archivo a la longitud de la columna foto_nombre
     * para evitar un error de base de datos con nombres muy largos.
     */
    private String recortarNombreFoto(String nombre) {
        String base = (nombre == null || nombre.isBlank()) ? "foto" : nombre.trim();
        if (base.length() <= LONGITUD_MAXIMA_NOMBRE_FOTO) {
            return base;
        }
        String extension = obtenerExtension(base);
        int corte = LONGITUD_MAXIMA_NOMBRE_FOTO - (extension.isEmpty() ? 0 : extension.length() + 1);
        String recortado = base.substring(0, Math.max(1, corte));
        return extension.isEmpty() ? recortado : recortado + "." + extension;
    }

    /**
     * Detecta el tipo real de la imagen por su firma (magic bytes), sin
     * confiar únicamente en el content-type que envía el navegador.
     */
    private String detectarTipoImagen(byte[] contenido) {
        if (contenido == null || contenido.length < 4) {
            return null;
        }
        // JPEG: FF D8 FF
        if ((contenido[0] & 0xFF) == 0xFF && (contenido[1] & 0xFF) == 0xD8
                && (contenido[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (contenido.length >= 8
                && (contenido[0] & 0xFF) == 0x89 && contenido[1] == 0x50
                && contenido[2] == 0x4E && contenido[3] == 0x47
                && contenido[4] == 0x0D && contenido[5] == 0x0A
                && contenido[6] == 0x1A && contenido[7] == 0x0A) {
            return "image/png";
        }
        return null;
    }

    private boolean identificacionDisponible() {
        String identificacion = limpiarTexto(personaActual.getIdentificacion());
        if (identificacion.isEmpty()) {
            return true;
        }
        Persona existente = dao().buscarPorIdentificacion(identificacion);
        if (existente != null && !existente.getId().equals(personaActual.getId())) {
            mensajeError("Ya existe una persona con la identificación " + identificacion + ".");
            return false;
        }
        return true;
    }

    private String limpiarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private void mensajeInfo(String texto) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Listo", texto));
    }

    private void mensajeError(String texto) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", texto));
    }

    // ---------- Datos para la vista ----------

    public List<Persona> getPersonas() {
        return personas;
    }

    public Persona getPersonaActual() {
        return personaActual;
    }

    public void setPersonaActual(Persona personaActual) {
        this.personaActual = personaActual;
    }

    public Persona getPersonaSeleccionada() {
        return personaSeleccionada;
    }

    public void setPersonaSeleccionada(Persona personaSeleccionada) {
        this.personaSeleccionada = personaSeleccionada;
    }

    public EstadoPersona getFiltroEstado() {
        return filtroEstado;
    }

    public void setFiltroEstado(EstadoPersona filtroEstado) {
        this.filtroEstado = filtroEstado;
    }

    public boolean isModoEdicion() {
        return modoEdicion;
    }

    public Part getFotoSubida() {
        return fotoSubida;
    }

    public void setFotoSubida(Part fotoSubida) {
        this.fotoSubida = fotoSubida;
    }

    public Ciudad[] getCiudades() {
        return Ciudad.values();
    }

    public EstadoPersona[] getEstados() {
        return EstadoPersona.values();
    }

    public String getTituloFormulario() {
        return modoEdicion ? "Editar persona" : "Registrar persona";
    }
}
