package pe.edu.utp.alivio.controller;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.alivio.model.OrigenSolicitud;
import pe.edu.utp.alivio.model.Solicitud;
import pe.edu.utp.alivio.model.TipoServicio;
import pe.edu.utp.alivio.model.TurnoAtencion;
import pe.edu.utp.alivio.repository.SolicitudRepository;
import pe.edu.utp.alivio.service.SolicitudService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminReservaServicioControllerTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private SolicitudService solicitudService;

    @Autowired
    private SolicitudRepository solicitudRepository;

    @Test
    void permiteVerYEliminarUnaReservaPendienteDesdeAdministracion() throws Exception {
        Solicitud reserva = new Solicitud();
        reserva.setNombreContacto("María Pérez");
        reserva.setTelefonoContacto("987654321");
        reserva.setNombrePaciente("Rosa Pérez");
        reserva.setEdadPaciente(78);
        reserva.setTipoServicio(TipoServicio.ADULTO_MAYOR);
        reserva.setDistrito("Surco");
        reserva.setFechaRequerida(LocalDate.now().plusDays(1));
        reserva.setTurno(TurnoAtencion.DOCE_HORAS);
        reserva.setDescripcion("Acompañamiento diario para la familia.");
        reserva.setOrigen(OrigenSolicitud.RESERVA_SERVICIO);
        reserva.setServicioSolicitado("Cuidado y acompañamiento en casa");
        String codigo = solicitudService.crearConSeguimiento(reserva).solicitud().getCodigo();

        mvc.perform(get("/admin/servicios"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Acciones")))
            .andExpect(content().string(containsString(">Ver</button>")))
            .andExpect(content().string(containsString(">Editar</button>")))
            .andExpect(content().string(containsString(">Eliminar</button>")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                containsString("Ver frecuencia y observaciones"))))
            .andExpect(content().string(containsString("badge-pending")))
            .andExpect(content().string(containsString("class=\"admin-contact-phone\"")))
            .andExpect(content().string(containsString("modalVerReservaServicio")))
            .andExpect(content().string(containsString("modalEditarReservaServicio")));

        mvc.perform(get("/admin/servicios/{codigo}", codigo))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/reserva-servicio-detalle"))
            .andExpect(content().string(containsString("Cuidado y acompañamiento en casa")))
            .andExpect(content().string(containsString("Acompañamiento diario para la familia.")));

        mvc.perform(get("/admin/servicios/{codigo}/eliminar", codigo))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/confirmar-eliminacion"));

        mvc.perform(post("/admin/servicios/{codigo}/eliminar", codigo))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("/admin/servicios"));

        assertThat(solicitudRepository.findByCodigo(codigo)).isEmpty();
    }

    @Test
    void editaUnaReservaDesdeElFormularioDelModalSinCambiarSuOrigen() throws Exception {
        Solicitud reserva = new Solicitud();
        reserva.setNombreContacto("María Pérez");
        reserva.setTelefonoContacto("987654321");
        reserva.setNombrePaciente("Rosa Pérez");
        reserva.setEdadPaciente(78);
        reserva.setTipoServicio(TipoServicio.ADULTO_MAYOR);
        reserva.setDistrito("Surco");
        reserva.setFechaRequerida(LocalDate.now().plusDays(1));
        reserva.setTurno(TurnoAtencion.DOCE_HORAS);
        reserva.setDescripcion("Frecuencia: todos los días. Observaciones: requiere apoyo.");
        reserva.setOrigen(OrigenSolicitud.RESERVA_SERVICIO);
        reserva.setServicioSolicitado("Cuidado y acompañamiento en casa");
        String codigo = solicitudService.crearConSeguimiento(reserva).solicitud().getCodigo();

        mvc.perform(post("/admin/servicios/{codigo}/editar", codigo)
                .param("nombreContacto", "María Actualizada")
                .param("telefonoContacto", "912345678")
                .param("nombrePaciente", "Rosa Actualizada")
                .param("edadPaciente", "79")
                .param("tipoServicio", "ADULTO_MAYOR")
                .param("distrito", "Miraflores")
                .param("fechaRequerida", LocalDate.now().plusDays(2).toString())
                .param("turno", "TARDE")
                .param("descripcion", "Frecuencia: fines de semana. Observaciones: actualizar."));
        mvc.perform(get("/admin/servicios"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Frecuencia: fines de semana")));
        assertThat(solicitudRepository.findByCodigo(codigo)).get()
            .satisfies(actualizada -> {
                assertThat(actualizada.getNombrePaciente()).isEqualTo("Rosa Actualizada");
                assertThat(actualizada.getOrigen()).isEqualTo(OrigenSolicitud.RESERVA_SERVICIO);
            });
    }

    @Test
    void noPermiteEliminarUnaReservaEnEvaluacion() throws Exception {
        Solicitud reserva = new Solicitud();
        reserva.setNombreContacto("María Pérez");
        reserva.setTelefonoContacto("987654321");
        reserva.setNombrePaciente("Rosa Pérez");
        reserva.setEdadPaciente(78);
        reserva.setTipoServicio(TipoServicio.ADULTO_MAYOR);
        reserva.setDistrito("Surco");
        reserva.setFechaRequerida(LocalDate.now().plusDays(1));
        reserva.setTurno(TurnoAtencion.MANANA);
        reserva.setDescripcion("Acompañamiento diario para la familia.");
        reserva.setOrigen(OrigenSolicitud.RESERVA_SERVICIO);
        reserva.setServicioSolicitado("Cuidado y acompañamiento en casa");
        String codigo = solicitudService.crearConSeguimiento(reserva).solicitud().getCodigo();
        solicitudService.actualizarEstado(codigo, pe.edu.utp.alivio.model.EstadoSolicitud.EN_EVALUACION);

        mvc.perform(get("/admin/servicios/{codigo}/eliminar", codigo))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/servicios"));

        mvc.perform(post("/admin/servicios/{codigo}/eliminar", codigo))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/servicios"));

        assertThat(solicitudRepository.findByCodigo(codigo)).isPresent();
    }

    @Test
    void vuelveAmostrarElModalConErroresDeValidacionAlEditar() throws Exception {
        Solicitud reserva = new Solicitud();
        reserva.setNombreContacto("María Pérez");
        reserva.setTelefonoContacto("987654321");
        reserva.setNombrePaciente("Rosa Pérez");
        reserva.setEdadPaciente(78);
        reserva.setTipoServicio(TipoServicio.ADULTO_MAYOR);
        reserva.setDistrito("Surco");
        reserva.setFechaRequerida(LocalDate.now().plusDays(1));
        reserva.setTurno(TurnoAtencion.DOCE_HORAS);
        reserva.setDescripcion("Acompañamiento diario para la familia.");
        reserva.setOrigen(OrigenSolicitud.RESERVA_SERVICIO);
        reserva.setServicioSolicitado("Cuidado y acompañamiento en casa");
        String codigo = solicitudService.crearConSeguimiento(reserva).solicitud().getCodigo();

        mvc.perform(post("/admin/servicios/{codigo}/editar", codigo)
                .param("nombreContacto", "")
                .param("telefonoContacto", "123")
                .param("nombrePaciente", "Rosa Pérez")
                .param("tipoServicio", "ADULTO_MAYOR")
                .param("distrito", "Surco")
                .param("fechaRequerida", LocalDate.now().plusDays(1).toString())
                .param("turno", "DOCE_HORAS")
                .param("descripcion", "Acompañamiento diario"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/reservas-servicios"))
            .andExpect(content().string(containsString("Indica el nombre de contacto.")))
            .andExpect(content().string(containsString("data-error-modal=\"true\"")));
    }
}
