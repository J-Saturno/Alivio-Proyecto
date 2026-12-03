package pe.edu.utp.alivio.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AsignarProfesionalForm {
    @NotBlank(message = "Selecciona una profesional disponible.")
    @Size(max = 20, message = "El código de profesional no es válido.")
    private String profesionalCodigo;

    public String getProfesionalCodigo() {
        return profesionalCodigo;
    }

    public void setProfesionalCodigo(String profesionalCodigo) {
        this.profesionalCodigo = profesionalCodigo == null ? null : profesionalCodigo.trim();
    }
}
