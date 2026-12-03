package pe.edu.utp.alivio.web;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.edu.utp.alivio.validacion.Textos;

public class SolicitudAlquilerForm {
    @NotBlank(message = "Indica el producto que deseas alquilar.")
    @Size(max = 20, message = "El código del producto no debe superar los 20 caracteres.")
    private String productoCodigo;

    @NotBlank(message = "Indica el nombre de contacto.")
    @Size(max = 100, message = "El nombre de contacto no debe superar los 100 caracteres.")
    @Pattern(regexp = Textos.NOMBRE_O_VACIO, message = "Ingresa un nombre válido.")
    private String nombreContacto;

    @NotBlank(message = "Ingresa un celular de nueve dígitos")
    @Pattern(regexp = "9[0-9]{8}", message = "Ingresa un celular de nueve dígitos")
    private String telefonoContacto;

    @NotBlank(message = "Indica la dirección de entrega.")
    @Size(max = 250, message = "La dirección no debe superar los 250 caracteres.")
    private String direccionEntrega;

    @NotNull(message = "Selecciona un plazo.")
    private Integer plazoMeses;

    @NotNull(message = "Selecciona una fecha de entrega.")
    @FutureOrPresent(message = "Selecciona hoy o una fecha posterior.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaEntrega;

    private boolean requiereInstalacion;

    @AssertTrue(message = "Selecciona un plazo válido.")
    public boolean isPlazoValido() {
        return plazoMeses == null || List.of(1, 3, 6, 12).contains(plazoMeses);
    }

    public String getProductoCodigo() {
        return productoCodigo;
    }

    public void setProductoCodigo(String productoCodigo) {
        this.productoCodigo = productoCodigo == null ? null : productoCodigo.trim();
    }

    public String getNombreContacto() {
        return nombreContacto;
    }

    public void setNombreContacto(String nombreContacto) {
        this.nombreContacto = Textos.linea(nombreContacto);
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = Textos.telefono(telefonoContacto);
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = Textos.linea(direccionEntrega);
    }

    public Integer getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(Integer plazoMeses) {
        this.plazoMeses = plazoMeses;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public boolean isRequiereInstalacion() {
        return requiereInstalacion;
    }

    public void setRequiereInstalacion(boolean requiereInstalacion) {
        this.requiereInstalacion = requiereInstalacion;
    }
}
