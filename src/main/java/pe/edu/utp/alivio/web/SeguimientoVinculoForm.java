package pe.edu.utp.alivio.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SeguimientoVinculoForm {
    @NotBlank(message = "Pega el enlace de seguimiento.")
    @Size(max = 2048, message = "El enlace de seguimiento es demasiado largo.")
    private String enlaceSeguimiento;

    public String getEnlaceSeguimiento() {
        return enlaceSeguimiento;
    }

    public void setEnlaceSeguimiento(String enlaceSeguimiento) {
        this.enlaceSeguimiento = enlaceSeguimiento == null ? null : enlaceSeguimiento.trim();
    }
}
