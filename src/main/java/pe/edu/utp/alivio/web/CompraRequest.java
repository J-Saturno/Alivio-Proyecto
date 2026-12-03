package pe.edu.utp.alivio.web;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.edu.utp.alivio.validacion.Textos;

public record CompraRequest(
    @NotBlank(message = "Indica el nombre de contacto.")
    @Size(max = 100, message = "El nombre de contacto no debe superar los 100 caracteres.")
    @Pattern(regexp = Textos.NOMBRE_O_VACIO, message = "Ingresa un nombre válido.")
    String nombreContacto,
    @NotBlank(message = "Indica el correo de contacto.")
    @Email(message = "Ingresa un correo electrónico válido.")
    @Size(max = 100, message = "El correo no debe superar los 100 caracteres.")
    String correoContacto,
    @NotBlank(message = "Ingresa un celular de nueve dígitos")
    @Pattern(regexp = "9[0-9]{8}", message = "Ingresa un celular de nueve dígitos")
    String telefonoContacto,
    @NotBlank(message = "Indica el distrito de entrega.")
    @Size(max = 80, message = "El distrito no debe superar los 80 caracteres.")
    @Pattern(regexp = Textos.DISTRITO_O_VACIO, message = "Ingresa un distrito válido.")
    String distrito,
    @NotBlank(message = "Indica la dirección de entrega.")
    @Size(max = 250, message = "La dirección no debe superar los 250 caracteres.")
    String direccionEntrega,
    @Size(max = 150, message = "Las indicaciones no deben superar los 150 caracteres.")
    String indicaciones,
    @NotEmpty(message = "Agrega al menos un producto al carrito.")
    @Size(max = 10, message = "El carrito no puede tener más de 10 productos.")
    List<@NotNull(message = "El carrito contiene un producto no válido.") @Valid Item> items
) {
    public CompraRequest {
        nombreContacto = Textos.linea(nombreContacto);
        correoContacto = Textos.linea(correoContacto);
        telefonoContacto = Textos.telefono(telefonoContacto);
        distrito = Textos.linea(distrito);
        direccionEntrega = Textos.linea(direccionEntrega);
        indicaciones = Textos.parrafos(indicaciones);
    }

    public record Item(
        @NotBlank(message = "El código del producto es obligatorio.")
        @Size(max = 20, message = "El código del producto no debe superar los 20 caracteres.")
        String codigo,
        @Min(value = 1, message = "La cantidad mínima por producto es 1.")
        @Max(value = 20, message = "La cantidad máxima por producto es 20.")
        int cantidad
    ) {}
}
