package pe.edu.utp.alivio.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.alivio.repository.ProfesionalRepository;
import pe.edu.utp.alivio.repository.PostulacionRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PostulacionControllerTest {
    @Autowired MockMvc mvc;
    @Autowired PostulacionRepository postulaciones;
    @Autowired ProfesionalRepository profesionales;

    @Test
    void muestraErroresSpringCuandoSeEnviaLaPostulacionVacia() throws Exception {
        mvc.perform(multipart("/postulaciones"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("novalidate")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Indica tu nombre completo")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Selecciona tu tipo profesional")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Indica tu celular")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Indica tu zona de cobertura")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Selecciona tu especialidad")));
    }

    @Test
    void postulacionPdfQuedaPendienteSinSerAsignable() throws Exception {
        long antes = profesionales.count();
        mvc.perform(multipart("/postulaciones")
            .file(pdf("cv.pdf", "%PDF-1.4\nCurriculum"))
            .param("nombreCompleto", "María Valdez")
            .param("tipoProfesional", "TECNICA")
            .param("telefono", "987654321")
            .param("zonaCobertura", "Surco")
            .param("especialidad", "ADULTO_MAYOR"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/postular"));
        assertThat(postulaciones.findAll()).anySatisfy(p -> {
            assertThat(p.getNombreCompleto()).isEqualTo("María Valdez");
            assertThat(p.getEstado().name()).isEqualTo("PENDIENTE");
        });
        mvc.perform(get("/admin/postulaciones"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("badge badge-pending")));
        assertThat(profesionales.count()).isEqualTo(antes);
    }

    @Test
    void rechazaArchivoQueNoEsPdf() throws Exception {
        long antes = postulaciones.count();
        mvc.perform(multipart("/postulaciones")
            .file(pdf("cv.pdf", "un archivo falso"))
            .param("nombreCompleto", "Ana Rojas")
            .param("tipoProfesional", "TECNICA")
            .param("telefono", "987654321")
            .param("zonaCobertura", "Surco")
            .param("especialidad", "ADULTO_MAYOR"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("PDF")));
        assertThat(postulaciones.count()).isEqualTo(antes);
    }

    @Test
    void administradorAceptaUnaSolaVezYDescargaCv() throws Exception {
        mvc.perform(multipart("/postulaciones")
            .file(pdf("cv.pdf", "%PDF-1.4\nCurriculum"))
            .param("nombreCompleto", "Lucía Carranza")
            .param("tipoProfesional", "LICENCIADA")
            .param("telefono", "912345678")
            .param("zonaCobertura", "Miraflores")
            .param("especialidad", "CURACIONES_POSTOPERATORIO"));
        var postulacion = postulaciones.findAll().stream()
            .filter(p -> p.getNombreCompleto().equals("Lucía Carranza")).findFirst().orElseThrow();
        mvc.perform(get("/admin/postulaciones"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Lucía Carranza")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Acciones")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("modalVerPostulacion")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("modalEditarPostulacion")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("modalConfirmarEliminacion")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-postulation-cv")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("data-review-cv"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString(">Verificada por llamada<"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Motivo del rechazo"))));
        mvc.perform(get("/admin/postulaciones/{id}/cv", postulacion.getId()))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("attachment")));
        long antes = profesionales.count();
        mvc.perform(post("/admin/postulaciones/{id}/aceptar", postulacion.getId())
            .param("notaRevision", "Verificada por llamada"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/admin/postulaciones/{id}/aceptar", postulacion.getId())
            .param("notaRevision", "Verificada por llamada"))
            .andExpect(status().is3xxRedirection());
        assertThat(profesionales.count()).isEqualTo(antes + 1);
        assertThat(profesionales.findAll().stream()
            .filter(p -> p.getNombreCompleto().equals("Lucía Carranza"))
            .findFirst().orElseThrow().isDisponible()).isFalse();
        mvc.perform(get("/admin/postulaciones"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("ACEPTADA")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("badge badge-accepted")));
    }

    @Test
    void editarPostulacionAceptadaActualizaDatosYProfesionalVinculado() throws Exception {
        mvc.perform(multipart("/postulaciones")
            .file(pdf("cv.pdf", "%PDF-1.4\nCurriculum"))
            .param("nombreCompleto", "Lucía Carranza")
            .param("tipoProfesional", "LICENCIADA")
            .param("telefono", "912345678")
            .param("zonaCobertura", "Miraflores")
            .param("especialidad", "CURACIONES_POSTOPERATORIO"));
        var postulacion = postulaciones.findAll().stream()
            .filter(p -> p.getNombreCompleto().equals("Lucía Carranza")).findFirst().orElseThrow();
        mvc.perform(post("/admin/postulaciones/{id}/aceptar", postulacion.getId())
            .param("notaRevision", "Nota original"))
            .andExpect(status().is3xxRedirection());

        var aceptada = postulaciones.findById(postulacion.getId()).orElseThrow();
        Long profesionalId = aceptada.getProfesionalCreadaId();
        mvc.perform(post("/admin/postulaciones/{id}/editar", postulacion.getId())
                .param("nombreCompleto", "Lucía Carranza Díaz")
                .param("tipoProfesional", "TECNICA")
                .param("telefono", "987654321")
                .param("zonaCobertura", "Ate, Miraflores")
                .param("especialidad", "ADULTO_MAYOR")
                .param("notaRevision", "Nota actualizada"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/postulaciones"));

        var actualizada = postulaciones.findById(postulacion.getId()).orElseThrow();
        var profesional = profesionales.findById(profesionalId).orElseThrow();
        assertThat(actualizada.getNombreCompleto()).isEqualTo("Lucía Carranza Díaz");
        assertThat(actualizada.getEstado().name()).isEqualTo("ACEPTADA");
        assertThat(actualizada.getNotaRevision()).isEqualTo("Nota actualizada");
        assertThat(profesional.getNombreCompleto()).isEqualTo("Lucía Carranza Díaz");
        assertThat(profesional.getTipoProfesional().name()).isEqualTo("TECNICA");
        assertThat(profesional.getTelefono()).isEqualTo("987654321");
        assertThat(profesional.getZonaCobertura()).isEqualTo("Ate, Miraflores");
        assertThat(profesional.getEspecialidad().name()).isEqualTo("ADULTO_MAYOR");
        assertThat(profesional.isDisponible()).isFalse();
    }

    @Test
    void eliminarPostulacionAceptadaConservaProfesionalCreada() throws Exception {
        mvc.perform(multipart("/postulaciones")
            .file(pdf("cv.pdf", "%PDF-1.4\nCurriculum"))
            .param("nombreCompleto", "María Luna")
            .param("tipoProfesional", "TECNICA")
            .param("telefono", "965432189")
            .param("zonaCobertura", "Callao")
            .param("especialidad", "ADULTO_MAYOR"));
        var postulacion = postulaciones.findAll().stream()
            .filter(p -> p.getNombreCompleto().equals("María Luna")).findFirst().orElseThrow();
        mvc.perform(post("/admin/postulaciones/{id}/aceptar", postulacion.getId())
            .param("notaRevision", "Revisión completada"))
            .andExpect(status().is3xxRedirection());
        Long profesionalId = postulaciones.findById(postulacion.getId()).orElseThrow()
            .getProfesionalCreadaId();

        mvc.perform(post("/admin/postulaciones/{id}/eliminar", postulacion.getId()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/postulaciones"));

        assertThat(postulaciones.findById(postulacion.getId())).isEmpty();
        assertThat(profesionales.findById(profesionalId)).isPresent();
    }

    @Test
    void muestraErroresSpringEnElModalCuandoLaNotaDeRevisionEstaVacia() throws Exception {
        mvc.perform(multipart("/postulaciones")
            .file(pdf("cv.pdf", "%PDF-1.4\nCurriculum"))
            .param("nombreCompleto", "Lucía Carranza")
            .param("tipoProfesional", "LICENCIADA")
            .param("telefono", "912345678")
            .param("zonaCobertura", "Miraflores")
            .param("especialidad", "CURACIONES_POSTOPERATORIO"));
        var postulacion = postulaciones.findAll().stream()
            .filter(p -> p.getNombreCompleto().equals("Lucía Carranza")).findFirst().orElseThrow();

        mvc.perform(post("/admin/postulaciones/{id}/aceptar", postulacion.getId())
                .param("notaRevision", ""))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/postulaciones"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Registra una nota de revisión.")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-error-modal=\"true\"")));
    }

    @Test
    void rechazoNoCreaProfesional() throws Exception {
        mvc.perform(multipart("/postulaciones")
            .file(pdf("cv.pdf", "%PDF-1.4\nCurriculum"))
            .param("nombreCompleto", "Rosa Medina")
            .param("tipoProfesional", "TECNICA")
            .param("telefono", "965432189")
            .param("zonaCobertura", "Callao")
            .param("especialidad", "ADULTO_MAYOR"));
        var postulacion = postulaciones.findAll().stream()
            .filter(p -> p.getNombreCompleto().equals("Rosa Medina")).findFirst().orElseThrow();
        long antes = profesionales.count();
        mvc.perform(post("/admin/postulaciones/{id}/rechazar", postulacion.getId())
            .param("notaRevision", "No cumplió requisitos"))
            .andExpect(status().is3xxRedirection());
        assertThat(postulaciones.findById(postulacion.getId()).orElseThrow().getEstado().name()).isEqualTo("RECHAZADA");
        mvc.perform(get("/admin/postulaciones"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("badge badge-rejected")));
        assertThat(profesionales.count()).isEqualTo(antes);
    }

    private MockMultipartFile pdf(String name, String content) {
        return new MockMultipartFile("cv", name, "application/pdf", content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
