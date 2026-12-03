package pe.edu.utp.alivio.controller;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import pe.edu.utp.alivio.model.EstadoSolicitud;
import pe.edu.utp.alivio.model.Profesional;
import pe.edu.utp.alivio.model.Solicitud;
import pe.edu.utp.alivio.model.TipoProfesional;
import pe.edu.utp.alivio.model.TipoServicio;
import pe.edu.utp.alivio.model.TurnoAtencion;
import pe.edu.utp.alivio.service.ProfesionalService;
import pe.edu.utp.alivio.service.SolicitudService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@org.springframework.transaction.annotation.Transactional
@AutoConfigureMockMvc
class AdminSolicitudControllerTest {
    @Autowired MockMvc mvc;
    @Autowired SolicitudService solicitudes;
    @Autowired ProfesionalService profesionales;

    @Test
    void filtraTablaPeroCuentaTodasLasSolicitudes() throws Exception {
        Solicitud una = solicitud("Ana Primera");
        Solicitud otra = solicitud("Beatriz Segunda");
        long pendientes = solicitudes.listar("", null).stream()
            .filter(s -> s.getEstado() == EstadoSolicitud.PENDIENTE).count();

        mvc.perform(get("/admin/solicitudes").param("q", una.getCodigo()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/solicitudes"))
            .andExpect(model().attribute("pendientes", pendientes))
            .andExpect(model().attributeExists("estados"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(una.getNombrePaciente())))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(otra.getNombrePaciente()))));

        mvc.perform(get("/admin/solicitudes").param("estado", "FINALIZADA"))
            .andExpect(status().isOk())
            .andExpect(model().attribute("pendientes", pendientes))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(una.getNombrePaciente()))));
    }

    @Test
    void evaluaYAsignaSoloUnaProfesionalDisponible() throws Exception {
        Solicitud solicitud = solicitud("Paciente Asignable");
        Profesional profesional = profesionales.registrar(new Profesional(null, "Elena Disponible",
            TipoProfesional.LICENCIADA, "987654321", "Surco", TipoServicio.ADULTO_MAYOR, true));

        mvc.perform(get("/admin/solicitudes").param("q", solicitud.getCodigo()))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Profesional compatible")));

        mvc.perform(post("/admin/solicitudes/{codigo}/asignar", solicitud.getCodigo())
            .param("profesionalCodigo", profesional.getCodigo()))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attributeExists("error"));
        assertThat(solicitudes.buscarPorCodigo(solicitud.getCodigo()).getEstado()).isEqualTo(EstadoSolicitud.PENDIENTE);

        mvc.perform(post("/admin/solicitudes/{codigo}/estado", solicitud.getCodigo())
            .param("estado", "EN_EVALUACION"))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attributeExists("mensaje"));
        mvc.perform(get("/admin/solicitudes/{codigo}/candidatas", solicitud.getCodigo()))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString(profesional.getCodigo())))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Elena Disponible")));
        mvc.perform(post("/admin/solicitudes/{codigo}/asignar", solicitud.getCodigo())
            .param("profesionalCodigo", profesional.getCodigo()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/solicitudes"))
            .andExpect(flash().attributeExists("mensaje"));
        assertThat(solicitudes.buscarPorCodigo(solicitud.getCodigo()).getEstado()).isEqualTo(EstadoSolicitud.ASIGNADA);
        assertThat(solicitudes.buscarPorCodigo(solicitud.getCodigo()).getProfesionalAsignado().getCodigo())
            .isEqualTo(profesional.getCodigo());
    }

    @Test
    void entregaSoloCandidatasCompatiblesParaLaSolicitudEnEvaluacion() throws Exception {
        Solicitud solicitud = solicitud("Paciente Selección");
        solicitudes.actualizarEstado(solicitud.getCodigo(), EstadoSolicitud.EN_EVALUACION);
        Profesional compatible = profesionales.registrar(new Profesional(null, "Ana Compatible",
            TipoProfesional.TECNICA, "987654321", "Surco, Miraflores", TipoServicio.ADULTO_MAYOR, true));
        profesionales.registrar(new Profesional(null, "Rosa Otra Zona",
            TipoProfesional.TECNICA, "912345678", "San Borja", TipoServicio.ADULTO_MAYOR, true));

        mvc.perform(get("/admin/solicitudes/{codigo}/candidatas", solicitud.getCodigo()))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString(compatible.getCodigo())))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Ana Compatible")))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Rosa Otra Zona"))));
    }

    @Test
    void postDirectoNoPuedeAsignarProfesionalFueraDeZona() throws Exception {
        Solicitud solicitud = solicitud("Paciente Zona");
        solicitudes.actualizarEstado(solicitud.getCodigo(), EstadoSolicitud.EN_EVALUACION);
        Profesional profesional = profesionales.registrar(new Profesional(null, "Ana Lejana",
            TipoProfesional.TECNICA, "987654321", "San Borja", TipoServicio.ADULTO_MAYOR, true));

        mvc.perform(post("/admin/solicitudes/{codigo}/asignar", solicitud.getCodigo())
            .param("profesionalCodigo", profesional.getCodigo()))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attributeExists("error"));
        assertThat(solicitudes.buscarPorCodigo(solicitud.getCodigo()).getEstado())
            .isEqualTo(EstadoSolicitud.EN_EVALUACION);
    }

    @Test
    void rechazaSaltosYValoresDeEstadoNoValidosSinErrorTecnico() throws Exception {
        Solicitud solicitud = solicitud("Paciente Protegido");
        mvc.perform(post("/admin/solicitudes/{codigo}/estado", solicitud.getCodigo())
            .param("estado", "FINALIZADA"))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attributeExists("error"));
        MvcResult respuesta = mvc.perform(post("/admin/solicitudes/{codigo}/estado", solicitud.getCodigo())
            .param("estado", "INVENTADO"))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attributeExists("error"))
            .andReturn();
        assertThat(respuesta.getFlashMap().get("error").toString()).doesNotContain("Exception", "INVENTADO");
        assertThat(solicitudes.buscarPorCodigo(solicitud.getCodigo()).getEstado()).isEqualTo(EstadoSolicitud.PENDIENTE);
    }

    @Test
    void detalleIncluyeDatosPermitidosYAccionesDelFlujo() throws Exception {
        Solicitud solicitud = solicitud("Paciente Modal");
        mvc.perform(get("/admin/solicitudes").param("q", solicitud.getCodigo()))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("modalSolicitudDetalle")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-paciente=\"Paciente Modal\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-descripcion=\"Necesita acompañamiento\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-codigo=\"" + solicitud.getCodigo() + "\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-form=\"estado\"")));
    }

    @Test
    void combinaBusquedaYEstadoEnLaTabla() throws Exception {
        Solicitud pendiente = solicitud("Paciente Filtro Único");
        Solicitud evaluada = solicitud("Paciente Filtro Evaluada");
        solicitudes.actualizarEstado(evaluada.getCodigo(), EstadoSolicitud.EN_EVALUACION);

        mvc.perform(get("/admin/solicitudes")
            .param("q", pendiente.getCodigo()).param("estado", "PENDIENTE"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Paciente Filtro Único")))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Paciente Filtro Evaluada"))));

        mvc.perform(get("/admin/solicitudes")
            .param("q", pendiente.getCodigo()).param("estado", "EN_EVALUACION"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("No hay solicitudes que coincidan")))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Paciente Filtro Único"))));
    }

    @Test
    void codigoInexistenteMuestraMensajeAmigable() throws Exception {
        mvc.perform(post("/admin/solicitudes/SOL-999/estado").param("estado", "FINALIZADA"))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attribute("error", "Solicitud no encontrada"));
        mvc.perform(post("/admin/solicitudes/SOL-999/asignar").param("profesionalCodigo", "PRO-999"))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attribute("error", "Solicitud no encontrada"));
    }

    @Test
    void muestraErroresDeValidacionEnElModalDeEdicion() throws Exception {
        Solicitud solicitud = solicitud("Paciente con errores");

        mvc.perform(post("/admin/solicitudes/{codigo}/editar", solicitud.getCodigo())
                .param("desdeModal", "true")
                .param("nombreContacto", "")
                .param("telefonoContacto", "123")
                .param("nombrePaciente", "Paciente con errores")
                .param("edadPaciente", "72")
                .param("tipoServicio", "ADULTO_MAYOR")
                .param("distrito", "Surco")
                .param("fechaRequerida", LocalDate.now().plusDays(1).toString())
                .param("turno", "MANANA")
                .param("descripcion", "Necesita acompañamiento"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/solicitudes"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Indica el nombre de contacto.")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-error-modal=\"true\"")));
    }

    @Test
    void validaConSpringLosCamposDeAsignacionYEstado() throws Exception {
        Solicitud solicitud = solicitud("Paciente con acciones inválidas");

        mvc.perform(post("/admin/solicitudes/{codigo}/asignar", solicitud.getCodigo()))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attribute("error", "Selecciona una profesional disponible."));

        mvc.perform(post("/admin/solicitudes/{codigo}/estado", solicitud.getCodigo()))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attribute("error", "Selecciona un estado válido."));
    }

    private Solicitud solicitud(String paciente) {
        return solicitudes.crear(new Solicitud(null, "Contacto " + paciente, "912345678", paciente, 72,
            TipoServicio.ADULTO_MAYOR, "Surco", LocalDate.now().plusDays(1), TurnoAtencion.MANANA,
            "Necesita acompañamiento", null, null));
    }
}
