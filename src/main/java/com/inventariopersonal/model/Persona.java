package com.inventariopersonal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Persona que labora en la empresa.
 * Es la entidad JPA que representa la tabla "persona" de MySQL.
 */
@Entity
@Table(name = "persona",
        uniqueConstraints = @UniqueConstraint(name = "uk_persona_identificacion", columnNames = "identificacion"))
public class Persona implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull(message = "Los nombres son obligatorios.")
    @Size(min = 2, max = 100, message = "Los nombres deben tener entre 2 y 100 caracteres.")
    @Column(name = "nombres", nullable = false, length = 100)
    private String nombres;

    @NotNull(message = "Los apellidos son obligatorios.")
    @Size(min = 2, max = 100, message = "Los apellidos deben tener entre 2 y 100 caracteres.")
    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @NotNull(message = "La identificación es obligatoria.")
    @Size(min = 5, max = 20, message = "La identificación debe tener entre 5 y 20 caracteres.")
    @Pattern(regexp = "[0-9A-Za-z]+", message = "La identificación solo puede tener letras y números.")
    @Column(name = "identificacion", nullable = false, length = 20, unique = true)
    private String identificacion;

    @NotNull(message = "La fecha de nacimiento es obligatoria.")
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @NotNull(message = "La ciudad es obligatoria.")
    @Enumerated(EnumType.STRING)
    @Column(name = "ciudad", nullable = false, length = 30)
    private Ciudad ciudad;

    @NotNull(message = "El estado es obligatorio.")
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 10)
    private EstadoPersona estado = EstadoPersona.ACTIVA;

    @Lob
    @Column(name = "foto", columnDefinition = "LONGBLOB")
    private byte[] foto;

    @Column(name = "foto_nombre", length = 150)
    private String fotoNombre;

    @Column(name = "foto_tipo", length = 100)
    private String fotoTipo;

    public Persona() {
        this.estado = EstadoPersona.ACTIVA;
    }

    /**
     * Devuelve una copia de la persona. Se usa para editar sin modificar
     * directamente el objeto que se muestra en la tabla.
     */
    public Persona copia() {
        Persona copia = new Persona();
        copia.id = this.id;
        copia.nombres = this.nombres;
        copia.apellidos = this.apellidos;
        copia.identificacion = this.identificacion;
        copia.fechaNacimiento = this.fechaNacimiento;
        copia.ciudad = this.ciudad;
        copia.estado = this.estado;
        copia.foto = this.foto;
        copia.fotoNombre = this.fotoNombre;
        copia.fotoTipo = this.fotoTipo;
        return copia;
    }

    public boolean estaActiva() {
        return estado == EstadoPersona.ACTIVA;
    }

    public void activar() {
        this.estado = EstadoPersona.ACTIVA;
    }

    public void inactivar() {
        this.estado = EstadoPersona.INACTIVA;
    }

    public String getNombreCompleto() {
        String nombresSeguros = nombres == null ? "" : nombres;
        String apellidosSeguros = apellidos == null ? "" : apellidos;
        return (nombresSeguros + " " + apellidosSeguros).trim();
    }

    public String getFechaNacimientoTexto() {
        return fechaNacimiento == null ? "" : fechaNacimiento.format(FORMATO_FECHA);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Ciudad getCiudad() {
        return ciudad;
    }

    public void setCiudad(Ciudad ciudad) {
        this.ciudad = ciudad;
    }

    public EstadoPersona getEstado() {
        return estado;
    }

    public void setEstado(EstadoPersona estado) {
        this.estado = estado;
    }

    public byte[] getFoto() {
        return foto;
    }

    public void setFoto(byte[] foto) {
        this.foto = foto;
    }

    public String getFotoNombre() {
        return fotoNombre;
    }

    public void setFotoNombre(String fotoNombre) {
        this.fotoNombre = fotoNombre;
    }

    public String getFotoTipo() {
        return fotoTipo;
    }

    public void setFotoTipo(String fotoTipo) {
        this.fotoTipo = fotoTipo;
    }
}
