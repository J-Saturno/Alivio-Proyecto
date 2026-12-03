package pe.edu.utp.alivio.controller;

import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.alivio.service.ReservaServicioService;
import pe.edu.utp.alivio.service.SolicitudValidationException;
import pe.edu.utp.alivio.web.ReservaServicioForm;

@RestController
@RequestMapping("/api/reservas-servicios")
public class ReservaServicioController {
    private final ReservaServicioService reservaServicioService;

    public ReservaServicioController(ReservaServicioService reservaServicioService) {
        this.reservaServicioService = reservaServicioService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody ReservaServicioForm form,
            BindingResult binding) {
        if (binding.hasErrors()) {
            return ResponseEntity.badRequest().body(errorRespuesta(binding));
        }
        try {
            var registro = reservaServicioService.crear(form);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "codigo", registro.solicitud().getCodigo(),
                "mensaje", "Tu solicitud fue registrada correctamente. Nos contactaremos contigo para coordinar la atención.",
                "seguimientoUrl", "/seguimiento/" + registro.token()
            ));
        } catch (SolicitudValidationException error) {
            String mensaje = error.getErrores().values().stream().findFirst()
                .orElse("Revisa los datos de la reserva e inténtalo nuevamente.");
            return ResponseEntity.badRequest().body(Map.of("error", mensaje, "errores", error.getErrores()));
        } catch (IllegalArgumentException error) {
            return ResponseEntity.badRequest().body(Map.of("error", error.getMessage()));
        }
    }

    private Map<String, Object> errorRespuesta(BindingResult binding) {
        Map<String, String> errores = new java.util.LinkedHashMap<>();
        binding.getFieldErrors().forEach(error ->
            errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
        String mensaje = errores.values().stream().findFirst()
            .orElse("Revisa los datos de la reserva e inténtalo nuevamente.");
        return Map.of("error", mensaje, "errores", errores);
    }
}
