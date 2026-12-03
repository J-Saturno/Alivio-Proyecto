package pe.edu.utp.alivio.service;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Emite a la familia cambios confirmados en la base de datos. */
@Component
public class SeguimientoStream {
    private final ConcurrentMap<String, Set<Suscriptor>> suscriptores = new ConcurrentHashMap<>();
    private final SeguimientoService seguimiento;

    public SeguimientoStream(SeguimientoService seguimiento) {
        this.seguimiento = seguimiento;
    }

    public SseEmitter suscribir(String codigo, String token) {
        SseEmitter emitter = new SseEmitter(0L);
        Suscriptor suscriptor = new Suscriptor(token, emitter);
        suscriptores.computeIfAbsent(codigo, ignorado -> ConcurrentHashMap.newKeySet()).add(suscriptor);
        emitter.onCompletion(() -> quitar(codigo, suscriptor));
        emitter.onTimeout(() -> {
            quitar(codigo, suscriptor);
            emitter.complete();
        });
        emitter.onError(error -> quitar(codigo, suscriptor));
        try {
            emitter.send(SseEmitter.event().name("conectado").data("Seguimiento conectado"));
        } catch (IOException error) {
            quitar(codigo, suscriptor);
            emitter.completeWithError(error);
        }
        return emitter;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publicar(SeguimientoService.EstadoSeguimientoActualizado evento) {
        Set<Suscriptor> conexiones = suscriptores.get(evento.codigo());
        if (conexiones == null || conexiones.isEmpty()) return;

        for (Suscriptor suscriptor : conexiones) {
            var resumen = seguimiento.consultar(suscriptor.token());
            if (resumen.isEmpty()) {
                quitar(evento.codigo(), suscriptor);
                suscriptor.emitter().complete();
                continue;
            }
            try {
                var actual = resumen.get();
                suscriptor.emitter().send(SseEmitter.event()
                    .name("estado")
                    .data(new Actualizacion(actual.codigo(), actual.estado().name(), actual.actualizado())));
            } catch (IOException | IllegalStateException error) {
                quitar(evento.codigo(), suscriptor);
                suscriptor.emitter().completeWithError(error);
            }
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void cerrarPorRevocacion(SeguimientoService.SeguimientoRevocado evento) {
        Set<Suscriptor> conexiones = suscriptores.remove(evento.codigo());
        if (conexiones != null) conexiones.forEach(suscriptor -> suscriptor.emitter().complete());
    }

    private void quitar(String codigo, Suscriptor suscriptor) {
        suscriptores.computeIfPresent(codigo, (ignorado, conexiones) -> {
            conexiones.remove(suscriptor);
            return conexiones.isEmpty() ? null : conexiones;
        });
    }

    private record Suscriptor(String token, SseEmitter emitter) {}
    public record Actualizacion(String codigo, String estado, java.time.LocalDateTime actualizado) {}
}
