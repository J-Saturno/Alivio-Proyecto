package pe.edu.utp.alivio.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import pe.edu.utp.alivio.service.SeguimientoService;
import pe.edu.utp.alivio.service.SeguimientoStream;

@Controller
public class SeguimientoController {
    private final SeguimientoService seguimiento;
    private final SeguimientoStream stream;

    public SeguimientoController(SeguimientoService seguimiento, SeguimientoStream stream) {
        this.seguimiento = seguimiento;
        this.stream = stream;
    }

    @GetMapping("/seguimiento/{token}")
    public String consultar(@PathVariable String token, Model model, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("X-Robots-Tag", "noindex, nofollow");
        var resumen = seguimiento.consultar(token);
        if (resumen.isPresent()) {
            model.addAttribute("resumen", resumen.get());
            model.addAttribute("token", token);
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
        return "seguimiento";
    }

    @GetMapping(value = "/seguimiento/{token}/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> eventos(@PathVariable String token) {
        var resumen = seguimiento.consultar(token);
        if (resumen.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
            .header("Cache-Control", "no-store")
            .header("X-Accel-Buffering", "no")
            .header("Referrer-Policy", "no-referrer")
            .header("X-Robots-Tag", "noindex, nofollow")
            .body(stream.suscribir(resumen.get().codigo(), token));
    }
}
