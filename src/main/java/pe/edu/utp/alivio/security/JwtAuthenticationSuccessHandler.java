package pe.edu.utp.alivio.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class JwtAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    private final JwtUtil jwtUtil;
    private final JwtCookieUtil cookieUtil;

    public JwtAuthenticationSuccessHandler(JwtUtil jwtUtil, JwtCookieUtil cookieUtil) {
        this.jwtUtil = jwtUtil;
        this.cookieUtil = cookieUtil;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String rol = authentication.getAuthorities().stream()
            .findFirst().map(a -> a.getAuthority().replace("ROLE_", "")).orElse("PACIENTE");
        if ("ADMIN".equals(rol)) {
            response.sendRedirect("/admin/solicitudes");
            return;
        }
        String token = jwtUtil.generarToken(authentication.getName(), rol);
        int maxAge = (int) (jwtUtil.getExpirationMs() / 1000);
        response.addHeader("Set-Cookie", cookieUtil.crear(token, maxAge).toString());
        HttpSession previous = request.getSession(false);
        Object solicitud = previous == null ? null : previous.getAttribute("continuarSolicitud");
        Object compra = previous == null ? null : previous.getAttribute("continuarCompra");
        boolean continuarSolicitud = solicitud instanceof Long momentoSolicitud
            && System.currentTimeMillis() - momentoSolicitud < 15 * 60 * 1000;
        boolean continuarCompra = compra instanceof Long momentoCompra
            && System.currentTimeMillis() - momentoCompra < 15 * 60 * 1000;
        if (previous != null) {
            previous.invalidate();
        }
        if (continuarSolicitud) {
            response.sendRedirect("/?abrirSolicitud=true");
            return;
        }
        if (continuarCompra) {
            response.sendRedirect("/productos?continuarCompra=true");
            return;
        }
        request.getSession(true).setAttribute("mensajeInicioSesion",
            "¡Hola, " + authentication.getName()
                + "! Ya estás en tu espacio de cuidado. Explora los servicios disponibles para ti y tu familia.");
        response.sendRedirect("/paciente/inicio");
    }
}
