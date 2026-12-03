package pe.edu.utp.alivio.web;

import java.time.LocalDate;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import pe.edu.utp.alivio.validacion.Textos;

public class ReservaServicioForm {
    @NotBlank(message = "Selecciona un servicio del catálogo.")
    @Size(max = 100, message = "El nombre del servicio no debe superar los 100 caracteres.")
    private String servicioNombre;

    @NotBlank(message = "Selecciona una modalidad de turno.")
    @Pattern(regexp = "DIA|NOCHE", message = "Selecciona un turno válido.")
    private String turno;

    @NotBlank(message = "Selecciona la frecuencia de atención.")
    @Pattern(regexp = "DIARIA|LUNES_A_VIERNES|FINES_DE_SEMANA|UNA_VEZ",
        message = "Selecciona una frecuencia válida.")
    private String frecuencia;

    @NotBlank(message = "Indica el distrito del servicio.")
    @Size(max = 80, message = "El distrito no debe superar los 80 caracteres.")
    @Pattern(regexp = Textos.DISTRITO_O_VACIO, message = "Ingresa un distrito válido.")
    private String distrito;

    @NotNull(message = "Selecciona una fecha estimada de inicio.")
    @FutureOrPresent(message = "Selecciona hoy o una fecha posterior.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @NotBlank(message = "Selecciona una preferencia para asignar al profesional.")
    @Pattern(regexp = "AUTOMATICA|CONTACTAR", message = "Selecciona una preferencia válida.")
    private String profesionalPreferido;

    @NotBlank(message = "Indica el nombre de la persona que recibirá la atención.")
    @Size(max = 100, message = "El nombre no debe superar los 100 caracteres.")
    @Pattern(regexp = Textos.NOMBRE_O_VACIO, message = "Ingresa un nombre válido.")
    private String nombreCompleto;

    @NotBlank(message = "Ingresa un celular de nueve dígitos que empiece con 9.")
    @Pattern(regexp = "9[0-9]{8}", message = "Ingresa un celular de nueve dígitos que empiece con 9.")
    private String telefono;

    @Size(max = 150, message = "Las observaciones deben tener como máximo 150 caracteres.")
    private String observaciones;

    public String getServicioNombre() {
        return servicioNombre;
    }

    public void setServicioNombre(String servicioNombre) {
        this.servicioNombre = Textos.linea(servicioNombre);
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = Textos.linea(turno);
    }

    public String getFrecuencia() {
        return frecuencia;
    }

    public void setFrecuencia(String frecuencia) {
        this.frecuencia = Textos.linea(frecuencia);
    }

    public String getDistrito() {
        return distrito;
    }

    public void setDistrito(String distrito) {
        this.distrito = Textos.linea(distrito);
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getProfesionalPreferido() {
        return profesionalPreferido;
    }

    public void setProfesionalPreferido(String profesionalPreferido) {
        this.profesionalPreferido = Textos.linea(profesionalPreferido);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = Textos.linea(nombreCompleto);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Textos.telefono(telefono);
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = Textos.parrafos(observaciones);
    }
}
