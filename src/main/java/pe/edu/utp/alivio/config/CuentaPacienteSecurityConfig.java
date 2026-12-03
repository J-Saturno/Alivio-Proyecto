package pe.edu.utp.alivio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import pe.edu.utp.alivio.security.JwtAuthenticationFilter;
import pe.edu.utp.alivio.security.JwtAuthenticationSuccessHandler;
import pe.edu.utp.alivio.security.JwtLogoutSuccessHandler;
import pe.edu.utp.alivio.service.CuentaPacienteDetailsService;
import pe.edu.utp.alivio.security.JwtUtil;
import pe.edu.utp.alivio.security.JwtCookieUtil;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class CuentaPacienteSecurityConfig {
    @Bean
    JwtUtil jwtUtil(
            @Value("${alivio.jwt.secret:alivio-desarrollo-cambiar-para-produccion-2026}") String secret,
            @Value("${alivio.jwt.expiration-ms:2592000000}") long expirationMs) {
        return new JwtUtil(secret, expirationMs);
    }

    @Bean
    JwtCookieUtil jwtCookieUtil(
            @Value("${alivio.jwt.cookie-secure:false}") boolean secure) {
        return new JwtCookieUtil(secure);
    }

    @Bean
    JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil, JwtCookieUtil cookieUtil) {
        return new JwtAuthenticationFilter(jwtUtil, cookieUtil);
    }

    @Bean
    JwtAuthenticationSuccessHandler jwtAuthenticationSuccessHandler(
            JwtUtil jwtUtil, JwtCookieUtil cookieUtil) {
        return new JwtAuthenticationSuccessHandler(jwtUtil, cookieUtil);
    }

    @Bean
    JwtLogoutSuccessHandler jwtLogoutSuccessHandler(JwtCookieUtil cookieUtil) {
        return new JwtLogoutSuccessHandler(cookieUtil);
    }

    @Bean
    @Order(1)
    SecurityFilterChain cuentaSecurityFilterChain(
            HttpSecurity http,
            CuentaPacienteDetailsService cuentaService,
            JwtAuthenticationFilter jwtFilter,
            JwtAuthenticationSuccessHandler loginSuccess,
            JwtLogoutSuccessHandler logoutSuccess) throws Exception {
        http.securityMatcher("/cuenta/**", "/paciente/**")
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/cuenta/ingresar", "/cuenta/registro").permitAll()
                .requestMatchers("/paciente/**").hasAnyRole("PACIENTE", "CUIDADOR")
                .requestMatchers("/cuenta/salir").authenticated())
            .userDetailsService(cuentaService)
            .formLogin(form -> form
                .loginPage("/cuenta/ingresar")
                .loginProcessingUrl("/cuenta/ingresar")
                .successHandler(loginSuccess)
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/cuenta/salir")
                .logoutSuccessHandler(logoutSuccess)
                .permitAll())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
