package pe.edu.utp.alivio.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.alivio.model.*;
import pe.edu.utp.alivio.service.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class AdminVerificacionControllerTest {
    @Autowired MockMvc mvc;
    @Autowired ProfesionalService profesionales;
    @Autowired VerificacionService verificaciones;

    @Test void muestraPendienteYEnlacePrivadoDesdeProfesionales() throws Exception {
        String codigo = profesional();
        mvc.perform(get("/admin/profesionales")).andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("PENDIENTE")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("badge badge-verification")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-bs-target=\"#modalVerificacionProfesional\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-codigo=\"" + codigo + "\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"formVerificacionProfesional\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(">Revisar</button>")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString(">Activar</button>"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString(">Desactivar</button>"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Historial de revisiones"))))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("No disponible")));
        mvc.perform(get(ruta(codigo))).andExpect(status().isOk()).andExpect(view().name("admin/verificaciones"))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Historial de revisiones"))));
    }

    @Test void aprobadaUsaElMismoColorDeVerificacion() throws Exception {
        String codigo = profesional();
        mvc.perform(post(ruta(codigo)).principal(() -> "coordinador-prueba")
                .param("resultado", "APROBADA")
                .param("identidadComprobada", "true")
                .param("credencialComprobada", "true")
                .param("referenciasComprobadas", "true")
                .param("notaEvidencia", "Revisión de prueba"))
            .andExpect(status().is3xxRedirection());

        mvc.perform(get("/admin/profesionales"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("APROBADA")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("badge badge-verification")));
    }

    @Test void rechazaAprobacionIncompletaYConservaDatos() throws Exception {
        String codigo = profesional();
        mvc.perform(post(ruta(codigo)).principal(() -> "coordinador-prueba")
            .param("resultado", "APROBADA").param("identidadComprobada", "true")
            .param("referenciaCredencial", "Referencia ficticia").param("notaEvidencia", "Nota de prueba"))
            .andExpect(status().isOk()).andExpect(model().attributeHasErrors("verificacionForm"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Referencia ficticia")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Nota de prueba")));
        assertThat(verificaciones.estaVerificada(codigo)).isFalse();
    }

    @Test void conservaValoresMalformadosConMensajesYNoAceptaAutorDelFormulario() throws Exception {
        String codigo = profesional();
        mvc.perform(post(ruta(codigo)).principal(() -> "coordinador-prueba")
            .param("resultado", "OTRO").param("aniosExperiencia", "muchos").param("notaEvidencia", "Prueba"))
            .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("verificacionForm", "resultado", "aniosExperiencia"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("muchos")));
        mvc.perform(post(ruta(codigo)).principal(() -> "coordinador-prueba")
            .param("resultado", "RECHAZADA").param("notaEvidencia", "Prueba ficticia")
            .param("revisor", "autor-falso").param("fecha", "2000-01-01"))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/profesionales"));
        assertThat(verificaciones.estadosActuales()).containsEntry(codigo, "RECHAZADA");
        mvc.perform(get("/admin/profesionales"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("badge badge-verification")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("title=\"Registrar verificación\""))));
    }

    @Test void errorDelModalRegresaAlListadoYReabreLaRevision() throws Exception {
        String codigo = profesional();
        var resultado = mvc.perform(post(ruta(codigo)).principal(() -> "coordinador-prueba")
                .param("desdeModal", "true")
                .param("resultado", "APROBADA")
                .param("identidadComprobada", "true"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/profesionales"))
            .andExpect(flash().attributeExists("verificacionForm", "codigoModalVerificacion",
                "errorVerificacion"))
            .andReturn();

        mvc.perform(get("/admin/profesionales").flashAttrs(resultado.getFlashMap()))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-error-modal=\"verificacion\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Para aprobar confirma identidad")));
    }

    @Test void guardaLaRevisionDesdeElModalYRegresaAProfesionales() throws Exception {
        String codigo = profesional();
        mvc.perform(post(ruta(codigo)).principal(() -> "coordinador-prueba")
                .param("desdeModal", "true")
                .param("resultado", "RECHAZADA")
                .param("notaEvidencia", "Revisión de prueba"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/profesionales"))
            .andExpect(flash().attribute("mensaje", "Verificación registrada correctamente"));
        assertThat(verificaciones.estaVerificada(codigo)).isTrue();
        mvc.perform(get("/admin/profesionales"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("badge badge-verification")));
        mvc.perform(get(ruta(codigo)))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/profesionales"))
            .andExpect(flash().attribute("error",
                "Esta profesional ya cuenta con una verificación y no puede revisarse nuevamente"));
        mvc.perform(post(ruta(codigo)).principal(() -> "coordinador-prueba")
                .param("desdeModal", "true")
                .param("resultado", "APROBADA")
                .param("identidadComprobada", "true")
                .param("credencialComprobada", "true")
                .param("referenciasComprobadas", "true")
                .param("notaEvidencia", "Segunda revisión"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/profesionales"))
            .andExpect(flash().attribute("error",
                "Esta profesional ya cuenta con una verificación y no puede revisarse nuevamente"));
    }

    @Test void noRegistraSinPrincipal() throws Exception {
        String codigo = profesional();
        mvc.perform(post(ruta(codigo)).param("resultado", "RECHAZADA"))
            .andExpect(status().isOk()).andExpect(model().attributeHasErrors("verificacionForm"));
        assertThat(verificaciones.estaVerificada(codigo)).isFalse();
    }
    private String ruta(String codigo) { return "/admin/profesionales/" + codigo + "/verificaciones"; }
    private String profesional() {
        return profesionales.registrar(new Profesional(null, "Profesional ficticia", TipoProfesional.TECNICA,
            "987654321", "Surco", TipoServicio.ADULTO_MAYOR, false)).getCodigo();
    }
}
