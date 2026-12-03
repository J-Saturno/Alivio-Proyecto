package pe.edu.utp.alivio.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;

import jakarta.servlet.http.HttpServletRequest;

public class JwtCookieUtil {
    public static final String COOKIE_NAME = "alivio_paciente";
    private final boolean secure;

    public JwtCookieUtil(@Value("${alivio.jwt.cookie-secure:false}") boolean secure) {
        this.secure = secure;
    }

    public ResponseCookie crear(String token, int maxAge) {
        return ResponseCookie.from(COOKIE_NAME, token)
            .httpOnly(true)
            .secure(secure)
            .sameSite("Lax")
            .path("/")
            .maxAge(maxAge)
            .build();
    }

    public ResponseCookie expirar() {
        return ResponseCookie.from(COOKIE_NAME, "")
            .httpOnly(true)
            .secure(secure)
            .sameSite("Lax")
            .path("/")
            .maxAge(0)
            .build();
    }

    public String extraer(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (jakarta.servlet.http.Cookie cookie : request.getCookies()) {
            if (COOKIE_NAME.equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }
}
