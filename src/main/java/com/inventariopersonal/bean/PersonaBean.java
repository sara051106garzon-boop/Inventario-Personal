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

/**
 * Controlador de la vista de personas.
 * Atiende las acciones del formulario y de la tabla.
 */
@Named("personaBean")
@ViewScoped
public class PersonaBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final long TAMANO_MAXIMO_FOTO = 2 * 1024 * 1024; // 2 MB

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

        if (!identificacionDisponible()) {
            return;
        }

        try {
            if (fotoSubida != null && fotoSubida.getSize() > 0) {
                if (fotoSubida.getSize() > TAMANO_MAXIMO_FOTO) {
                    mensajeError("La foto no puede pesar más de 2 MB.");
                    return;
                }
                String tipo = fotoSubida.getContentType();
                if (tipo == null || !tipo.startsWith("image/")) {
                    mensajeError("El archivo seleccionado debe ser una imagen (JPG o PNG).");
                    return;
                }
                personaActual.setFoto(fotoSubida.getInputStream().readAllBytes());
                personaActual.setFotoNombre(fotoSubida.getSubmittedFileName());
                personaActual.setFotoTipo(tipo);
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
        } catch (IOException e) {
            mensajeError("No se pudo leer la foto seleccionada.");
        } catch (Exception e) {
            mensajeError("No se pudo guardar la persona. Revisa los datos e intenta de nuevo.");
        }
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
