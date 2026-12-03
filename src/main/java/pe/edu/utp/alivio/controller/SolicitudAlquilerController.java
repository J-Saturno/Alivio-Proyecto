package pe.edu.utp.alivio.controller;

import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.alivio.model.SolicitudAlquiler;
import pe.edu.utp.alivio.service.SolicitudAlquilerService;
import pe.edu.utp.alivio.web.SolicitudAlquilerForm;

@RestController
@RequestMapping("/api/solicitudes-alquiler")
public class SolicitudAlquilerController {
    private final SolicitudAlquilerService solicitudAlquilerService;

    public SolicitudAlquilerController(SolicitudAlquilerService solicitudAlquilerService) {
        this.solicitudAlquilerService = solicitudAlquilerService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody SolicitudAlquilerForm form,
            BindingResult binding, Authentication authentication) {
        if (!esCuentaPaciente(authentication)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Inicia sesión para guardar tu solicitud de alquiler en Mi espacio."));
        }
        if (binding.hasErrors()) {
            Map<String, String> errores = new java.util.LinkedHashMap<>();
            binding.getFieldErrors().forEach(error ->
                errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
            binding.getGlobalErrors().forEach(error ->
                errores.putIfAbsent("general", error.getDefaultMessage()));
            String mensaje = errores.values().stream().findFirst()
                .orElse("Revisa los datos del alquiler e inténtalo nuevamente.");
            return ResponseEntity.badRequest().body(Map.of("error", mensaje, "errores", errores));
        }
        try {
            SolicitudAlquiler solicitud = solicitudAlquilerService.crear(form, authentication.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "codigo", solicitud.getCodigo(),
                "mensaje", "Tu solicitud de alquiler fue generada. Nuestro equipo se comunicará contigo."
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
