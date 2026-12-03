package pe.edu.utp.alivio.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.utp.alivio.service.CuentaPacienteDetailsService;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final JwtCookieUtil cookieUtil;
    private final CuentaPacienteDetailsService cuentaService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, JwtCookieUtil cookieUtil,
            CuentaPacienteDetailsService cuentaService) {
        this.jwtUtil = jwtUtil;
        this.cookieUtil = cookieUtil;
        this.cuentaService = cuentaService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = requestPath(request);
        return path.equals("/admin") || path.startsWith("/admin/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String token = cookieUtil.extraer(request);
        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                var claims = jwtUtil.obtenerClaims(token);
                String username = claims.getSubject();
                String rol = claims.get("rol", String.class);
                if (username != null && jwtUtil.esValido(token, username)
                        && ("PACIENTE".equals(rol) || "CUIDADOR".equals(rol))) {
                    UserDetails cuenta = cuentaService.loadUserByUsername(username);
                    boolean rolActual = cuenta.getAuthorities().stream()
                        .anyMatch(authority -> ("ROLE_" + rol).equals(authority.getAuthority()));
                    if (cuenta.isEnabled() && cuenta.isAccountNonLocked() && rolActual) {
                        var auth = new UsernamePasswordAuthenticationToken(
                            cuenta, null, cuenta.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                        if (!requestPath(request).equals("/cuenta/salir")) {
                            String renovado = jwtUtil.generarToken(username, rol);
                            response.addHeader("Set-Cookie", cookieUtil.crear(renovado,
                                (int) (jwtUtil.getExpirationMs() / 1000)).toString());
                        }
                    }
                }
            } catch (Exception invalidToken) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    private String requestPath(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }
}
