package pe.edu.utp.alivio.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeguimientoConfig {
    @Bean
    Clock seguimientoClock() { return Clock.system(ZoneId.of("America/Lima")); }
}
