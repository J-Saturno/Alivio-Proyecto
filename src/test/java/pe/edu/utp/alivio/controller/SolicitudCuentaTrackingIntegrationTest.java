package pe.edu.utp.alivio.controller;

import java.time.LocalDate;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.security.JwtCookieUtil;
import pe.edu.utp.alivio.security.JwtUtil;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "alivio.admin.security.enabled=true",
    "alivio.admin.username=coordinador",
    "alivio.admin.password=clave-de-prueba"
})
@AutoConfigureMockMvc
@Transactional
class SolicitudCuentaTrackingIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired CuentaPacienteRepository cuentas;
    @Autowired JwtUtil jwtUtil;

    @Test
    void solicitudEnviadaConSesionSeAgregaAutomaticamenteAMiCuidado() throws Exception {
        CuentaPaciente cuenta = new CuentaPaciente();
        cuenta.setUsername("solicitud-cuenta");
        cuenta.setPassword("hash-de-prueba");
        cuenta.setNombreCompleto("Cuenta de solicitud");
        cuenta.setEmail("solicitud-cuenta@example.com");
        cuenta.setRol("PACIENTE");
        cuenta.setActivo(true);
        cuentas.saveAndFlush(cuenta);
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));

        var inicio = mvc.perform(get("/").cookie(cookie))
            .andExpect(status().isOk())
            .andReturn();
        CsrfToken csrf = (CsrfToken) inicio.getRequest().getAttribute("_csrf");
        MockHttpSession session = (MockHttpSession) inicio.getRequest().getSession(false);
        var registro = mvc.perform(post("/solicitudes").session(session).cookie(cookie)
            .param(csrf.getParameterName(), csrf.getToken())
            .param("nombreContacto", "María Pérez")
            .param("telefonoContacto", "987654321")
            .param("nombrePaciente", "Rosa Pérez")
            .param("tipoServicio", "ADULTO_MAYOR")
            .param("distrito", "Surco")
            .param("fechaRequerida", LocalDate.now().plusDays(1).toString())
            .param("turno", "MANANA")
            .param("descripcion", "Apoyo con movilidad"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"))
            .andExpect(flash().attributeExists("solicitudCreada", "enlaceSeguimiento"))
            .andExpect(flash().attribute("seguimientoEnCuenta", true))
            .andReturn();

        String codigo = (String) registro.getFlashMap().get("solicitudCreada");
        assertThat(codigo).isNotBlank();
        mvc.perform(get("/").session(session).cookie(cookie).flashAttrs(registro.getFlashMap()))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "/paciente/seguimiento/" + codigo)));
        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString(codigo)))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Pendiente")));
    }
}
