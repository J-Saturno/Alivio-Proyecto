package pe.edu.utp.alivio.controller;

import jakarta.servlet.http.Cookie;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.SolicitudAlquilerRepository;
import pe.edu.utp.alivio.security.JwtCookieUtil;
import pe.edu.utp.alivio.security.JwtUtil;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class SolicitudAlquilerControllerTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private SolicitudAlquilerRepository repository;

    @Autowired
    private CuentaPacienteRepository cuentas;

    @Autowired
    private JwtUtil jwtUtil;

    @BeforeEach
    void limpiarSolicitudes() {
        repository.deleteAll();
    }

    @Test
    void generaSolicitudConImportesCalculadosEnElServidor() throws Exception {
        mvc.perform(post("/api/solicitudes-alquiler").cookie(cuentaCookie("alquiler-test"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "productoCodigo": "ALV-P002",
                      "nombreContacto": "María Pérez",
                      "telefonoContacto": "912345678",
                      "direccionEntrega": "Av. Principal 123",
                      "plazoMeses": 3,
                      "fechaEntrega": "2030-01-15",
                      "requiereInstalacion": true
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.codigo").value(matchesPattern("ALQ-\\d{4,}")));

        mvc.perform(get("/admin/alquileres"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/alquileres"))
            .andExpect(content().string(containsString("Silla de ruedas reclinable")))
            .andExpect(content().string(containsString("class=\"admin-table-code\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                containsString("<strong>Silla de ruedas reclinable</strong>"))))
            .andExpect(content().string(containsString("600.00")))
            .andExpect(content().string(containsString("<th scope=\"col\">Plazo</th>")))
            .andExpect(content().string(containsString("<th scope=\"col\">Entrega</th>")))
            .andExpect(content().string(containsString("<th scope=\"col\">Total inicial</th>")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                containsString("Plazo y entrega"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                containsString("Total inicial referencial"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                containsString("<div class=\"small text-secondary\">ALV-P002</div>"))))
            .andExpect(content().string(containsString("Acciones")))
            .andExpect(content().string(containsString(">Ver</button>")))
            .andExpect(content().string(containsString(">Editar</button>")))
            .andExpect(content().string(containsString(">Eliminar</button>")))
            .andExpect(content().string(containsString("modalVerAlquiler")))
            .andExpect(content().string(containsString("modalEditarAlquiler")));

        var solicitud = repository.findAllByOrderByFechaSolicitudDesc().getFirst();
        mvc.perform(get("/admin/alquileres/{id}", solicitud.getId()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/alquiler-detalle"))
            .andExpect(content().string(containsString(solicitud.getCodigo())))
            .andExpect(content().string(containsString("Garantía reembolsable")));

        mvc.perform(get("/admin/alquileres/{id}/eliminar", solicitud.getId()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/confirmar-eliminacion"));

        mvc.perform(post("/admin/alquileres/{id}/eliminar", solicitud.getId()))
            .andExpect(status().isFound())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .redirectedUrl("/admin/alquileres"));
        assertThat(repository.findById(solicitud.getId())).isEmpty();
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void actualizaLaSolicitudDeAlquilerDesdeElModalYRecalculaElTotal() throws Exception {
        mvc.perform(post("/api/solicitudes-alquiler").cookie(cuentaCookie("alquiler-edicion"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "productoCodigo": "ALV-P002",
                      "nombreContacto": "María Pérez",
                      "telefonoContacto": "912345678",
                      "direccionEntrega": "Av. Principal 123",
                      "plazoMeses": 3,
                      "fechaEntrega": "2030-01-15",
                      "requiereInstalacion": true
                    }
                    """))
            .andExpect(status().isCreated());

        var solicitud = repository.findAllByOrderByFechaSolicitudDesc().getFirst();
        mvc.perform(post("/admin/alquileres/{id}/editar", solicitud.getId())
                .param("productoCodigo", "ALV-P003")
                .param("nombreContacto", "María Actualizada")
                .param("telefonoContacto", "912345678")
                .param("direccionEntrega", "Nueva dirección 123")
                .param("plazoMeses", "6")
                .param("fechaEntrega", "2030-02-15")
                .param("requiereInstalacion", "false"))
            .andExpect(status().is3xxRedirection())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .redirectedUrl("/admin/alquileres"))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .flash().attributeExists("mensaje"));

        var actualizada = repository.findById(solicitud.getId()).orElseThrow();
        assertThat(actualizada.getProductoCodigo()).isEqualTo("ALV-P003");
        assertThat(actualizada.getNombreContacto()).isEqualTo("María Actualizada");
        assertThat(actualizada.getPlazoMeses()).isEqualTo(6);
        assertThat(actualizada.getEnvioInstalacion()).isEqualByComparingTo("0.00");
        assertThat(actualizada.getTotalInicial()).isEqualByComparingTo("550.00");
    }

    @Test
    void noPermiteSolicitarAlquilerDeUnProductoEnVenta() throws Exception {
        mvc.perform(post("/api/solicitudes-alquiler").cookie(cuentaCookie("alquiler-producto"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "productoCodigo": "ALV-P001",
                      "nombreContacto": "María Pérez",
                      "telefonoContacto": "912345678",
                      "direccionEntrega": "Av. Principal 123",
                      "plazoMeses": 1,
                      "fechaEntrega": "2030-01-15"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value(
                "El producto seleccionado no está disponible para alquiler."));
    }

    @Test
    void devuelveMensajesDelValidadorParaCamposInvalidos() throws Exception {
        mvc.perform(post("/api/solicitudes-alquiler").cookie(cuentaCookie("alquiler-validacion"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "productoCodigo": "ALV-P002",
                      "nombreContacto": "",
                      "telefonoContacto": "123",
                      "direccionEntrega": "",
                      "plazoMeses": 2,
                      "fechaEntrega": null
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errores.nombreContacto")
                .value("Indica el nombre de contacto."))
            .andExpect(jsonPath("$.errores.telefonoContacto")
                .value("Ingresa un celular de nueve dígitos"))
            .andExpect(jsonPath("$.errores.direccionEntrega")
                .value("Indica la dirección de entrega."))
            .andExpect(jsonPath("$.errores.fechaEntrega")
                .value("Selecciona una fecha de entrega."));
    }

    @Test
    void vuelveAmostrarElModalConErroresDeValidacionAlEditar() throws Exception {
        mvc.perform(post("/api/solicitudes-alquiler").cookie(cuentaCookie("alquiler-modal"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "productoCodigo": "ALV-P002",
                      "nombreContacto": "María Pérez",
                      "telefonoContacto": "912345678",
                      "direccionEntrega": "Av. Principal 123",
                      "plazoMeses": 3,
                      "fechaEntrega": "2030-01-15"
                    }
                    """))
            .andExpect(status().isCreated());

        var solicitud = repository.findAllByOrderByFechaSolicitudDesc().getFirst();
        mvc.perform(post("/admin/alquileres/{id}/editar", solicitud.getId())
                .param("productoCodigo", "ALV-P002")
                .param("nombreContacto", "")
                .param("telefonoContacto", "123")
                .param("direccionEntrega", "Av. Principal 123")
                .param("plazoMeses", "3")
                .param("fechaEntrega", "2030-01-15"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/alquileres"))
            .andExpect(content().string(containsString("Indica el nombre de contacto.")))
            .andExpect(content().string(containsString("data-error-modal=\"true\"")));
    }

    @Test
    void requiereCuentaYReflejaElEstadoSoloEnElEspacioDelSolicitante() throws Exception {
        mvc.perform(post("/api/solicitudes-alquiler")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "productoCodigo": "ALV-P002",
                      "nombreContacto": "María Pérez",
                      "telefonoContacto": "912345678",
                      "direccionEntrega": "Av. Principal 123",
                      "plazoMeses": 3,
                      "fechaEntrega": "2030-01-15"
                    }
                    """))
            .andExpect(status().isUnauthorized());

        Cookie cookie = cuentaCookie("alquiler-seguimiento");
        mvc.perform(post("/api/solicitudes-alquiler").cookie(cookie)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "productoCodigo": "ALV-P002",
                      "nombreContacto": "María Pérez",
                      "telefonoContacto": "912345678",
                      "direccionEntrega": "Av. Principal 123",
                      "plazoMeses": 3,
                      "fechaEntrega": "2030-01-15"
                    }
                    """))
            .andExpect(status().isCreated());

        var solicitud = repository.findAllByOrderByFechaSolicitudDesc().getFirst();
        mvc.perform(post("/admin/alquileres/{id}/estado", solicitud.getId())
                .param("estado", "ACEPTADA"))
            .andExpect(status().is3xxRedirection());

        assertThat(repository.findById(solicitud.getId()).orElseThrow().getEstado().name())
            .isEqualTo("ACEPTADA");
        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString(solicitud.getCodigo())))
            .andExpect(content().string(containsString("Aceptada")));

        Cookie otraCuenta = cuentaCookie("alquiler-otra-cuenta");
        mvc.perform(get("/paciente/inicio").cookie(otraCuenta))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.not(
                containsString(solicitud.getCodigo()))));
    }

    private Cookie cuentaCookie(String username) {
        CuentaPaciente cuenta = cuentas.findByUsername(username).orElseGet(() -> {
            CuentaPaciente nueva = new CuentaPaciente();
            nueva.setUsername(username);
            nueva.setPassword("hash-de-prueba");
            nueva.setNombreCompleto("Cuenta de prueba");
            nueva.setEmail(username + "@example.com");
            nueva.setRol("PACIENTE");
            nueva.setActivo(true);
            return cuentas.saveAndFlush(nueva);
        });
        return new Cookie(JwtCookieUtil.COOKIE_NAME, jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));
    }
}
