package pe.edu.utp.alivio.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;

import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.security.JwtAuthenticationFilter;
import pe.edu.utp.alivio.security.JwtAuthenticationSuccessHandler;
import pe.edu.utp.alivio.security.JwtLogoutSuccessHandler;
import pe.edu.utp.alivio.service.CuentaPacienteDetailsService;

@Configuration
public class AdminSecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            JwtAuthenticationFilter jwtFilter,
            @Value("${alivio.admin.security.enabled:true}") boolean enabled,
            CuentaPacienteDetailsService accountDetails,
            JwtAuthenticationSuccessHandler loginSuccess,
            JwtLogoutSuccessHandler logoutSuccess) throws Exception {
        if (!enabled) {
            return http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
        }
        var csrfRequestHandler = new XorCsrfTokenRequestAttributeHandler();
        csrfRequestHandler.setCsrfRequestAttributeName(null);
        return http.csrf(csrf -> csrf.csrfTokenRequestHandler(csrfRequestHandler))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/cuenta/ingresar", "/cuenta/registro", "/admin/ingresar").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/paciente/**").hasAnyRole("PACIENTE", "CUIDADOR")
                .requestMatchers("/cuenta/salir").authenticated()
                .anyRequest().permitAll())
            .userDetailsService(accountDetails)
            .formLogin(form -> form.loginPage("/cuenta/ingresar")
                .loginProcessingUrl("/cuenta/ingresar")
                .successHandler(loginSuccess)
                .permitAll())
            .logout(logout -> logout
                .logoutRequestMatcher(request -> "POST".equals(request.getMethod())
                    && ("/cuenta/salir".equals(request.getRequestURI().substring(request.getContextPath().length()))
                        || "/admin/salir".equals(request.getRequestURI().substring(request.getContextPath().length()))))
                .logoutSuccessHandler(logoutSuccess))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    @ConditionalOnProperty(name = "alivio.admin.security.enabled", havingValue = "true", matchIfMissing = true)
    CommandLineRunner initializeAdminAccount(CuentaPacienteRepository cuentas,
            BCryptPasswordEncoder passwordEncoder,
            @Value("${alivio.admin.username:}") String username,
            @Value("${alivio.admin.password:}") String password) {
        return args -> {
            if (username.isBlank() || password.isBlank()) {
                throw new IllegalStateException(
                    "Configura alivio.admin.username y alivio.admin.password para iniciar Alivio");
            }
            CuentaPaciente cuenta = cuentas.findByUsername(username).orElse(null);
            if (cuenta != null && !"ADMIN".equals(cuenta.getRol())) {
                throw new IllegalStateException(
                    "El usuario administrativo configurado ya existe con un rol distinto de ADMIN");
            }
            if (cuenta == null) {
                cuenta = new CuentaPaciente();
                cuenta.setUsername(username);
                cuenta.setNombreCompleto("Administración Alivio");
                cuenta.setEmail("admin@alivio.local");
                cuenta.setRol("ADMIN");
                cuenta.setActivo(true);
                cuenta.setPassword(passwordEncoder.encode(password));
                cuentas.save(cuenta);
            } else if (!passwordEncoder.matches(password, cuenta.getPassword())) {
                cuenta.setPassword(passwordEncoder.encode(password));
                cuentas.save(cuenta);
            }
        };
    }

    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
