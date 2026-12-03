package pe.edu.utp.alivio.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pe.edu.utp.alivio.validacion.Textos;

public class NotaRevisionForm {
    @NotBlank(message = "Registra una nota de revisión.")
    @Size(max = 500, message = "La nota de revisión no debe superar los 500 caracteres.")
    private String notaRevision;

    public String getNotaRevision() {
        return notaRevision;
    }

    public void setNotaRevision(String notaRevision) {
        this.notaRevision = Textos.parrafos(notaRevision);
    }
}
