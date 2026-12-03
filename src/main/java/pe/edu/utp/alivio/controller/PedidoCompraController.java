package pe.edu.utp.alivio.controller;

import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import pe.edu.utp.alivio.model.PedidoCompra;
import pe.edu.utp.alivio.service.PedidoCompraService;
import pe.edu.utp.alivio.web.CompraRequest;

@RestController
public class PedidoCompraController {
    private final PedidoCompraService pedidos;

    public PedidoCompraController(PedidoCompraService pedidos) {
        this.pedidos = pedidos;
    }

    @PostMapping("/api/compras")
    public ResponseEntity<Map<String, Object>> registrar(@Valid @RequestBody CompraRequest solicitud,
            BindingResult binding, Authentication authentication) {
        if (!esCuentaPaciente(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Inicia sesión para guardar tu compra en Mi espacio."));
        }
        if (binding.hasErrors()) {
            Map<String, String> errores = new java.util.LinkedHashMap<>();
            binding.getFieldErrors().forEach(error ->
                errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
            String mensaje = errores.values().stream().findFirst()
                .orElse("Revisa los productos de tu carrito e inténtalo nuevamente.");
            return ResponseEntity.badRequest().body(Map.of("error", mensaje, "errores", errores));
        }
        try {
            PedidoCompra pedido = pedidos.registrar(authentication.getName(), solicitud);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "codigo", pedido.getCodigo(),
                "mensaje", "Tu compra quedó registrada. Nuestro equipo confirmará disponibilidad y coordinará el pago."
            ));
        } catch (IllegalArgumentException error) {
            return ResponseEntity.badRequest().body(Map.of("error", error.getMessage()));
        }
    }

    private boolean esCuentaPaciente(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
            && authentication.getAuthorities().stream().anyMatch(authority ->
                authority.getAuthority().equals("ROLE_PACIENTE")
                    || authority.getAuthority().equals("ROLE_CUIDADOR"));
    }
}
