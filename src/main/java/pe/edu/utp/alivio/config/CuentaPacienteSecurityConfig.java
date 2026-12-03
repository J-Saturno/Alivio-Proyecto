package pe.edu.utp.alivio.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pe.edu.utp.alivio.security.JwtAuthenticationFilter;
import pe.edu.utp.alivio.security.JwtAuthenticationSuccessHandler;
import pe.edu.utp.alivio.security.JwtCookieUtil;
import pe.edu.utp.alivio.security.JwtLogoutSuccessHandler;
import pe.edu.utp.alivio.security.JwtUtil;
import pe.edu.utp.alivio.service.CuentaPacienteDetailsService;

@Configuration
public class CuentaPacienteSecurityConfig {
    @Bean
    JwtUtil jwtUtil(@Value("${alivio.jwt.secret}") String secret,
                    @Value("${alivio.jwt.expiration-ms:2592000000}") long expirationMs) {
        return new JwtUtil(secret, expirationMs);
    }

    @Bean
    JwtCookieUtil jwtCookieUtil(@Value("${alivio.jwt.cookie-secure:false}") boolean secure) {
        return new JwtCookieUtil(secure);
    }

    @Bean
    JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil, JwtCookieUtil cookieUtil,
            CuentaPacienteDetailsService cuentaService) {
        return new JwtAuthenticationFilter(jwtUtil, cookieUtil, cuentaService);
    }

    @Bean
    JwtAuthenticationSuccessHandler jwtAuthenticationSuccessHandler(JwtUtil jwtUtil, JwtCookieUtil cookieUtil) {
        return new JwtAuthenticationSuccessHandler(jwtUtil, cookieUtil);
    }

    @Bean
    JwtLogoutSuccessHandler jwtLogoutSuccessHandler(JwtCookieUtil cookieUtil) {
        return new JwtLogoutSuccessHandler(cookieUtil);
    }
}
