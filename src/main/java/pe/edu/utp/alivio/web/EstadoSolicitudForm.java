package pe.edu.utp.alivio.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class EstadoSolicitudForm {
    @NotBlank(message = "Selecciona un estado válido.")
    @Pattern(regexp = "EN_EVALUACION|EN_ATENCION|FINALIZADA|CANCELADA",
        message = "Selecciona un estado válido.")
    private String estado;

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado == null ? null : estado.trim();
    }
}
