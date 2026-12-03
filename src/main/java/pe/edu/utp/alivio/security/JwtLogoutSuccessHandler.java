package pe.edu.utp.alivio.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtLogoutSuccessHandler implements LogoutSuccessHandler {
    private final JwtCookieUtil cookieUtil;

    public JwtLogoutSuccessHandler(JwtCookieUtil cookieUtil) {
        this.cookieUtil = cookieUtil;
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                Authentication authentication) throws IOException, ServletException {
        response.addHeader("Set-Cookie", cookieUtil.expirar().toString());
        String rutaIngreso = request.getRequestURI().startsWith("/admin/")
            ? "/" : "/cuenta/ingresar?salida";
        response.sendRedirect(rutaIngreso);
    }
}
