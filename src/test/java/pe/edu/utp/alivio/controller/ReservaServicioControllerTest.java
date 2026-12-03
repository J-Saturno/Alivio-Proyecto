package pe.edu.utp.alivio.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.alivio.model.OrigenSolicitud;
import pe.edu.utp.alivio.repository.SolicitudRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ReservaServicioControllerTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private SolicitudRepository solicitudRepository;

    @Test
    void confirmaYGuardaUnaReservaDeServicioConSuSeguimiento() throws Exception {
        mvc.perform(post("/api/reservas-servicios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "servicioNombre": "Movilización activa y pasiva en el hogar",
                      "turno": "DIA",
                      "frecuencia": "FINES_DE_SEMANA",
                      "distrito": "Ate",
                      "fechaInicio": "2030-01-15",
                      "profesionalPreferido": "AUTOMATICA",
                      "nombreCompleto": "María Pérez",
                      "telefono": "912000001",
                      "observaciones": "Necesita apoyo para caminar"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.codigo").value(org.hamcrest.Matchers.matchesPattern("SOL-\\d{3,}")))
            .andExpect(jsonPath("$.mensaje").value(
                org.hamcrest.Matchers.containsString("Nos contactaremos contigo")))
            .andExpect(jsonPath("$.seguimientoUrl").value(
                org.hamcrest.Matchers.startsWith("/seguimiento/")));

        var solicitud = solicitudRepository.findAll().stream()
            .filter(registro -> "912000001".equals(registro.getTelefonoContacto()))
            .findFirst()
            .orElseThrow();
        assertTrue(solicitud.getDescripcion().contains("Frecuencia: Fines de semana"));
        assertTrue(solicitud.getDescripcion().contains("Costo estimado por turno: S/ 50.00"));
        assertTrue(solicitud.getDescripcion().contains("Necesita apoyo para caminar"));
        assertEquals(OrigenSolicitud.RESERVA_SERVICIO, solicitud.getOrigen());

        mvc.perform(get("/admin/servicios"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/reservas-servicios"))
            .andExpect(content().string(containsString("Reservas de servicios")))
            .andExpect(content().string(containsString("class=\"admin-table-code\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                containsString("<strong>Movilización activa y pasiva en el hogar</strong>"))))
            .andExpect(content().string(containsString("Movilización activa y pasiva en el hogar")));
    }

    @Test
    void rechazaUnServicioQueNoPerteneceAlCatalogo() throws Exception {
        mvc.perform(post("/api/reservas-servicios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "servicioNombre": "Servicio inventado",
                      "turno": "DIA",
                      "frecuencia": "UNA_VEZ",
                      "distrito": "Ate",
                      "fechaInicio": "2030-01-15",
                      "profesionalPreferido": "AUTOMATICA",
                      "nombreCompleto": "María Pérez",
                      "telefono": "912000002"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("El servicio seleccionado no está disponible."));
    }

    @Test
    void devuelveMensajesDelValidadorParaCamposInvalidos() throws Exception {
        mvc.perform(post("/api/reservas-servicios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "servicioNombre": "Movilización activa y pasiva en el hogar",
                      "turno": "DIA",
                      "frecuencia": "DIARIA",
                      "distrito": "",
                      "fechaInicio": "2020-01-15",
                      "profesionalPreferido": "AUTOMATICA",
                      "nombreCompleto": "María Pérez",
                      "telefono": "123"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errores.telefono")
                .value("Ingresa un celular de nueve dígitos que empiece con 9."))
            .andExpect(jsonPath("$.errores.distrito").value("Indica el distrito del servicio."))
            .andExpect(jsonPath("$.errores.fechaInicio").value("Selecciona hoy o una fecha posterior."));
    }
}
