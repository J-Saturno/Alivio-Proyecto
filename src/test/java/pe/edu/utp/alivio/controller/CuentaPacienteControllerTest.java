package pe.edu.utp.alivio.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.alivio.security.JwtCookieUtil;
import pe.edu.utp.alivio.security.JwtUtil;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.PedidoCompraRepository;
import pe.edu.utp.alivio.repository.SolicitudAlquilerRepository;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.EstadoSolicitud;
import pe.edu.utp.alivio.model.EstadoSolicitudAlquiler;
import pe.edu.utp.alivio.model.Solicitud;
import pe.edu.utp.alivio.model.TipoServicio;
import pe.edu.utp.alivio.model.TurnoAtencion;
import pe.edu.utp.alivio.service.SolicitudService;

import jakarta.servlet.http.Cookie;
import java.time.LocalDate;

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
class CuentaPacienteControllerTest {
    @Autowired MockMvc mvc;
    @Autowired CuentaPacienteRepository cuentas;
    @Autowired PedidoCompraRepository pedidos;
    @Autowired SolicitudAlquilerRepository solicitudesAlquiler;
    @Autowired JwtUtil jwtUtil;
    @Autowired SolicitudService solicitudes;

    @Test
    @Transactional
    void registraCuentaConRolPacientePorDefectoSinSelectorDeTipo() throws Exception {
        mvc.perform(get("/cuenta/registro"))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Tipo de cuenta"))));

        mvc.perform(post("/cuenta/registro").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("nombreCompleto", "Luis Pérez")
                .param("email", "luis@example.com")
                .param("username", "luis-perez")
                .param("password", "cuidado123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/cuenta/ingresar"));

        var cuenta = cuentas.findByUsername("luis-perez").orElseThrow();
        assertThat(cuenta.getRol()).isEqualTo("PACIENTE");
    }

    @Test
    @Transactional
    void registraPacienteConDatosNormalizados() throws Exception {
        mvc.perform(post("/cuenta/registro").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("nombreCompleto", "  María   López  ")
                .param("email", " maria@example.com ")
                .param("username", "maria-lopez")
                .param("password", "cuidado123")
                .param("rol", "PACIENTE"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/cuenta/ingresar"));

        var cuenta = cuentas.findByUsername("maria-lopez").orElseThrow();
        assertThat(cuenta.getNombreCompleto()).isEqualTo("María López");
        assertThat(cuenta.getEmail()).isEqualTo("maria@example.com");
        assertThat(cuenta.isEnabled()).isTrue();
    }

    @Test
    void rechazaNombreNoValidoYUsuarioDuplicado() throws Exception {
        mvc.perform(post("/cuenta/registro").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("nombreCompleto", "1234")
                .param("username", "pa")
                .param("email", "ana@example.com")
                .param("password", "cuidado123")
                .param("rol", "PACIENTE"))
            .andExpect(status().isOk())
            .andExpect(view().name("cuenta/registro"))
            .andExpect(model().attributeHasFieldErrors("cuenta", "nombreCompleto", "username"))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Volver al login")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("novalidate")));
    }

    @Test
    void springValidationExigeCorreoYContrasenaDeTresCaracteres() throws Exception {
        mvc.perform(post("/cuenta/registro").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("nombreCompleto", "Ana García")
                .param("username", "ana.cuidado")
                .param("password", "ab")
                .param("rol", "PACIENTE"))
            .andExpect(status().isOk())
            .andExpect(view().name("cuenta/registro"))
            .andExpect(model().attributeHasFieldErrors("cuenta", "email", "password"))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("El correo electrónico es obligatorio")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("La contraseña debe tener al menos 3 caracteres")));
    }

    @Test
    void sesionPacientePermaneceEnInicioYNoPermiteEntrarAAdministracion() throws Exception {
        guardarCuenta("luis-perez");
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME, jwtUtil.generarToken("luis-perez", "PACIENTE"));

        mvc.perform(get("/").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Mi espacio")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("href=\"/paciente/inicio\"")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Cerrar sesión")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("href=\"/admin/solicitudes\">Administración</a>"))))
            .andExpect(header().string("Set-Cookie",
                org.hamcrest.Matchers.containsString("Max-Age=2592000")));

        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("href=\"/\"")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("href=\"/admin/solicitudes\">Administración</a>"))));

        mvc.perform(get("/admin/solicitudes").cookie(cookie))
            .andExpect(result ->
                assertThat(result.getResponse().getStatus()).isIn(302, 403));

        mvc.perform(post("/cuenta/salir").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()).cookie(cookie))
            .andExpect(redirectedUrl("/cuenta/ingresar?salida"))
            .andExpect(header().string("Set-Cookie",
                org.hamcrest.Matchers.containsString("Max-Age=0")));
    }

    @Test
    @Transactional
    void registraPedidoYLoMuestraSoloEnElEspacioDeLaCuentaQueLoRealizo() throws Exception {
        CuentaPaciente cuenta = guardarCuenta("compra-propia");
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));
        var catalogo = mvc.perform(get("/productos").cookie(cookie))
            .andExpect(status().isOk())
            .andReturn();
        var csrf = (org.springframework.security.web.csrf.CsrfToken)
            catalogo.getRequest().getAttribute("_csrf");

        var respuesta = mvc.perform(post("/api/compras")
                .session((MockHttpSession) catalogo.getRequest().getSession(false))
                .cookie(cookie)
                .param(csrf.getParameterName(), csrf.getToken())
                .contentType("application/json")
                .content("""
                    {
                      "nombreContacto":"Ana Ruiz",
                      "correoContacto":"ana.contacto@example.com",
                      "telefonoContacto":"987654321",
                      "distrito":"San Borja",
                      "direccionEntrega":"Av. Los Álamos 123",
                      "indicaciones":"Tocar el timbre",
                      "items":[{"codigo":"ALV-P001","cantidad":2}]
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.codigo").isNotEmpty())
            .andReturn();

        var matcher = java.util.regex.Pattern.compile("\"codigo\":\"([^\"]+)\"")
            .matcher(respuesta.getResponse().getContentAsString());
        assertThat(matcher.find()).isTrue();
        String codigo = matcher.group(1);
        assertThat(pedidos.listarParaCuenta(cuenta.getUsername()))
            .singleElement()
            .satisfies(pedido -> {
                assertThat(pedido.getNombreContacto()).isEqualTo("Ana Ruiz");
                assertThat(pedido.getCorreoContacto()).isEqualTo("ana.contacto@example.com");
                assertThat(pedido.getTelefonoContacto()).isEqualTo("987654321");
                assertThat(pedido.getDireccionEntrega()).isEqualTo("Av. Los Álamos 123");
            });
        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Compras realizadas")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString(codigo)))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("data-bs-target=\"#modalPedido-" + codigo + "\"")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("id=\"modalPedido-" + codigo + "\"")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Ver detalles")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Silla de ruedas estándar")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("S/ 900.00")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Av. Los Álamos 123")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Pendiente de confirmación")));

        var pedidoActualizado = pedidos.listarParaCuenta(cuenta.getUsername()).get(0);
        pedidoActualizado.setEstado("EN_PREPARACION");
        pedidos.saveAndFlush(pedidoActualizado);
        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("En preparación")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(
                    "modalOcultarPedido-" + codigo))));
        mvc.perform(post("/paciente/registros/ocultar").cookie(cookie)
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("tipo", "PEDIDO")
                .param("codigo", codigo))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attribute("errorRegistroOculto",
                "Solo puedes quitar pedidos entregados o cancelados."));

        pedidoActualizado.setEstado("ENTREGADO");
        pedidos.saveAndFlush(pedidoActualizado);
        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("modalOcultarPedido-" + codigo)));

        mvc.perform(post("/paciente/registros/ocultar").cookie(cookie)
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("tipo", "PEDIDO")
                .param("codigo", codigo))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attribute("mensajeRegistroOculto",
                "Se quitó de Mi espacio. El registro seguirá disponible para el equipo de Alivio."));

        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(codigo))));
        assertThat(pedidos.listarParaCuenta(cuenta.getUsername()))
            .anySatisfy(pedido -> assertThat(pedido.getCodigo()).isEqualTo(codigo));

        CuentaPaciente otraCuenta = guardarCuenta("otra-cuenta");
        Cookie otraCookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(otraCuenta.getUsername(), "PACIENTE"));
        mvc.perform(get("/paciente/inicio").cookie(otraCookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(codigo))));
    }

    @Test
    @Transactional
    void muestraSolicitudesDeAlquilerEnResumenConDetallesEnModal() throws Exception {
        CuentaPaciente cuenta = guardarCuenta("alquiler-mis-espacio");
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));
        var catalogo = mvc.perform(get("/productos").cookie(cookie))
            .andExpect(status().isOk())
            .andReturn();
        var csrf = (org.springframework.security.web.csrf.CsrfToken)
            catalogo.getRequest().getAttribute("_csrf");
        var respuesta = mvc.perform(post("/api/solicitudes-alquiler")
                .session((MockHttpSession) catalogo.getRequest().getSession(false))
                .cookie(cookie)
                .param(csrf.getParameterName(), csrf.getToken())
                .contentType("application/json")
                .content("""
                    {
                      "productoCodigo":"ALV-P002",
                      "nombreContacto":"Ana Ruiz",
                      "telefonoContacto":"987654321",
                      "direccionEntrega":"Av. Los Álamos 123",
                      "plazoMeses":3,
                      "fechaEntrega":"2030-01-15",
                      "requiereInstalacion":true
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();

        var matcher = java.util.regex.Pattern.compile("\"codigo\":\"([^\"]+)\"")
            .matcher(respuesta.getResponse().getContentAsString());
        assertThat(matcher.find()).isTrue();
        String codigo = matcher.group(1);

        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("data-bs-target=\"#modalAlquiler-" + codigo + "\"")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("id=\"modalAlquiler-" + codigo + "\"")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Silla de ruedas reclinable")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("3 meses")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("15/01/2030")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("S/ 600.00")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(
                    "modalOcultarAlquiler-" + codigo))));

        var solicitudAlquiler = solicitudesAlquiler.findAllByCuentaUsernameOrderByFechaSolicitudDesc(
            cuenta.getUsername()).get(0);
        solicitudAlquiler.setEstado(EstadoSolicitudAlquiler.RECHAZADA);
        solicitudesAlquiler.saveAndFlush(solicitudAlquiler);
        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("modalOcultarAlquiler-" + codigo)));

        mvc.perform(post("/paciente/registros/ocultar").cookie(cookie)
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("tipo", "ALQUILER")
                .param("codigo", codigo))
            .andExpect(status().is3xxRedirection());

        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(codigo))));
        assertThat(solicitudesAlquiler.findAllByCuentaUsernameOrderByFechaSolicitudDesc(cuenta.getUsername()))
            .anySatisfy(alquiler -> assertThat(alquiler.getCodigo()).isEqualTo(codigo));
    }

    @Test
    @Transactional
    void soloPermiteOcultarSeguimientosFinalizadosYConservaLaSolicitud() throws Exception {
        CuentaPaciente cuenta = guardarCuenta("ocultar-seguimiento");
        var registro = solicitudes.crearConSeguimiento(solicitud(), cuenta);
        String codigo = registro.solicitud().getCodigo();
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));

        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(
                    "modalOcultarSeguimiento-" + codigo))))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString(codigo)));

        mvc.perform(post("/paciente/registros/ocultar").cookie(cookie)
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("tipo", "SEGUIMIENTO")
                .param("codigo", codigo))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attribute("errorRegistroOculto",
                "Solo puedes quitar solicitudes finalizadas o canceladas."));

        solicitudes.actualizarEstado(codigo, EstadoSolicitud.CANCELADA);
        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("modalOcultarSeguimiento-" + codigo)));

        mvc.perform(post("/paciente/registros/ocultar").cookie(cookie)
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("tipo", "SEGUIMIENTO")
                .param("codigo", codigo))
            .andExpect(status().is3xxRedirection());

        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(codigo))));
        assertThat(solicitudes.buscarPorCodigo(codigo).getEstado()).isEqualTo(EstadoSolicitud.CANCELADA);
    }

    @Test
    @Transactional
    void validaLosDatosDeContactoYEntregaAntesDeRegistrarLaCompra() throws Exception {
        CuentaPaciente cuenta = guardarCuenta("compra-validacion");
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));
        var catalogo = mvc.perform(get("/productos").cookie(cookie))
            .andExpect(status().isOk())
            .andReturn();
        var csrf = (org.springframework.security.web.csrf.CsrfToken)
            catalogo.getRequest().getAttribute("_csrf");

        mvc.perform(post("/api/compras")
                .session((MockHttpSession) catalogo.getRequest().getSession(false))
                .cookie(cookie)
                .param(csrf.getParameterName(), csrf.getToken())
                .contentType("application/json")
                .content("""
                    {"correoContacto":"correo-invalido","telefonoContacto":"123","items":[{"codigo":"ALV-P001","cantidad":1}]}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.errores.nombreContacto").value("Indica el nombre de contacto."))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.errores.telefonoContacto").value("Ingresa un celular de nueve dígitos"))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.errores.correoContacto").value("Ingresa un correo electrónico válido."))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.errores.direccionEntrega").value("Indica la dirección de entrega."));
    }

    @Test
    void exigeUnaCuentaParaRegistrarUnPedido() throws Exception {
        mvc.perform(post("/api/compras")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType("application/json")
                .content("""
                    {"items":[{"codigo":"ALV-P001","cantidad":1}]}
                    """))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void alIniciarSesionParaComprarRegresaAlCatalogoConElCarritoPreservado() throws Exception {
        mvc.perform(post("/cuenta/registro").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("nombreCompleto", "Ana García")
                .param("email", "ana.compra@example.com")
                .param("username", "ana-compra")
                .param("password", "abc"))
            .andExpect(status().is3xxRedirection());

        MockHttpSession session = (MockHttpSession) mvc.perform(get("/cuenta/ingresar")
                .param("continuar", "compra"))
            .andExpect(status().isOk())
            .andExpect(model().attribute("continuarCompra", true))
            .andReturn().getRequest().getSession(false);
        var inicioSesion = mvc.perform(post("/cuenta/ingresar").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()).session(session)
                .param("username", "ana-compra")
                .param("password", "abc"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/productos?continuarCompra=true"))
            .andReturn();

        mvc.perform(get("/productos").param("continuarCompra", "true")
                .cookie(inicioSesion.getResponse().getCookie(JwtCookieUtil.COOKIE_NAME)))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("tu carrito sigue guardado")));
    }

    @Test
    @Transactional
    void permiteVincularUnSeguimientoExistenteSinCrearOtraSolicitud() throws Exception {
        CuentaPaciente cuenta = guardarCuenta("vincular-seguimiento");
        var registro = solicitudes.crearConSeguimiento(solicitud());
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));

        mvc.perform(post("/paciente/seguimiento/vincular").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()).cookie(cookie)
                .param("enlaceSeguimiento", "/seguimiento/" + registro.token()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/paciente/inicio"))
            .andExpect(flash().attribute("mensajeSeguimiento",
                "Seguimiento agregado a Mi cuidado."));

        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString(registro.solicitud().getCodigo())))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Ver historial de estados")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString(
                    "/paciente/seguimiento/" + registro.solicitud().getCodigo())));

        mvc.perform(get("/paciente/seguimiento/{codigo}", registro.solicitud().getCodigo()).cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString(registro.solicitud().getCodigo())))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Volver al inicio")));
    }

    @Test
    @Transactional
    void muestraErroresSpringAlEnviarUnEnlaceDeSeguimientoVacio() throws Exception {
        CuentaPaciente cuenta = guardarCuenta("seguimiento-vacio");
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));
        var vinculacion = mvc.perform(post("/paciente/seguimiento/vincular").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
               .cookie(cookie)
               .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
               .param("enlaceSeguimiento", ""))
            .andExpect(redirectedUrl("/paciente/inicio"))
            .andReturn();

        mvc.perform(get("/paciente/inicio")
               .session((MockHttpSession) vinculacion.getRequest().getSession(false))
               .cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
               .string(org.hamcrest.Matchers.containsString("Pega el enlace de seguimiento.")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
               .string(org.hamcrest.Matchers.containsString("novalidate")));
    }

    @Test
    @Transactional
    void inicioDeSesionEntregaCookieHttpOnlyJWT() throws Exception {
        mvc.perform(post("/cuenta/registro").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("nombreCompleto", "Ana García")
                .param("email", "ana@example.com")
                .param("username", "ana.cuidado")
                .param("password", "abc")
                .param("rol", "CUIDADOR"))
            .andExpect(status().is3xxRedirection());

        var inicioSesion = mvc.perform(post("/cuenta/ingresar").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("username", "ana.cuidado")
                .param("password", "abc"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/paciente/inicio"))
            .andExpect(header().string("Set-Cookie",
                org.hamcrest.Matchers.allOf(
                    org.hamcrest.Matchers.containsString("alivio_paciente="),
                    org.hamcrest.Matchers.containsString("HttpOnly"),
                    org.hamcrest.Matchers.containsString("SameSite=Lax"),
                    org.hamcrest.Matchers.containsString("Max-Age=2592000"))));
        MockHttpSession sesion = (MockHttpSession) inicioSesion.andReturn().getRequest().getSession(false);
        Cookie cookie = inicioSesion.andReturn().getResponse().getCookie(JwtCookieUtil.COOKIE_NAME);
        mvc.perform(get("/paciente/inicio").session(sesion))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/cuenta/ingresar"));

        mvc.perform(get("/paciente/inicio").session(sesion).cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString(
                    "¡Hola, ana.cuidado! Ya estás en tu espacio de cuidado.")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("data-bs-dismiss=\"alert\"")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("setTimeout"))));

        mvc.perform(get("/paciente/inicio").session(sesion).cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(
                    "¡Hola, ana.cuidado! Ya estás en tu espacio de cuidado."))));

        mvc.perform(get("/cuenta/registro"))
            .andExpect(status().isOk());
        mvc.perform(get("/cuenta/ingresar"))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("novalidate")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("top-0 start-0 mt-2")));
    }

    @Test
    @Transactional
    void alIniciarSesionDesdeSolicitarAtencionVuelveYAbreElFormulario() throws Exception {
        mvc.perform(post("/cuenta/registro").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("nombreCompleto", "Ana García")
                .param("email", "ana.solicitud@example.com")
                .param("username", "ana-solicitud")
                .param("password", "abc"))
            .andExpect(status().is3xxRedirection());

        MockHttpSession sesion = (MockHttpSession) mvc.perform(get("/cuenta/ingresar")
                .param("continuar", "solicitud"))
            .andExpect(status().isOk())
            .andExpect(model().attribute("continuarSolicitud", true))
            .andReturn().getRequest().getSession(false);

        var inicioSesion = mvc.perform(post("/cuenta/ingresar").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()).session(sesion)
                .param("username", "ana-solicitud")
                .param("password", "abc"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/?abrirSolicitud=true"))
            .andReturn();
        Cookie cookie = inicioSesion.getResponse().getCookie(JwtCookieUtil.COOKIE_NAME);

        mvc.perform(get("/").param("abrirSolicitud", "true").cookie(cookie))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("data-open-on-load=\"true\"")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("id=\"modalSolicitud\"")));
    }

    private CuentaPaciente guardarCuenta(String username) {
        CuentaPaciente cuenta = new CuentaPaciente();
        cuenta.setUsername(username);
        cuenta.setPassword("hash-de-prueba");
        cuenta.setNombreCompleto("Cuenta de prueba");
        cuenta.setEmail(username + "@example.com");
        cuenta.setRol("PACIENTE");
        cuenta.setActivo(true);
        return cuentas.saveAndFlush(cuenta);
    }

    private Solicitud solicitud() {
        return new Solicitud(null, "Contacto de prueba", "987654321", "Paciente de prueba", 75,
            TipoServicio.ADULTO_MAYOR, "Surco", LocalDate.now().plusDays(1), TurnoAtencion.MANANA,
            "Solicitud de prueba", null, null);
    }
    @Test
    @Transactional
    void jwtDeCuentaInactivaORolCambiadoNoAutorizaAcceso() throws Exception {
        CuentaPaciente cuenta = guardarCuenta("jwt-vigencia");
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));
        cuenta.setActivo(false);
        cuentas.saveAndFlush(cuenta);
        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/cuenta/ingresar"));

        cuenta.setActivo(true);
        cuenta.setRol("CUIDADOR");
        cuentas.saveAndFlush(cuenta);
        mvc.perform(get("/paciente/inicio").cookie(cookie))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/cuenta/ingresar"));
    }

    @Test
    @Transactional
    void registroNoPuedeAsignarRolAdminNiSobrescribirCuentaExistente() throws Exception {
        CuentaPaciente admin = guardarCuenta("registro-admin-protegido");
        admin.setRol("ADMIN");
        cuentas.saveAndFlush(admin);
        mvc.perform(post("/cuenta/registro")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("id", admin.getId().toString())
                .param("rol", "ADMIN")
                .param("activo", "false")
                .param("nombreCompleto", "Usuario Prueba")
                .param("email", "registro-seguro@example.com")
                .param("username", "registro-seguro")
                .param("password", "clave-segura"))
            .andExpect(status().is3xxRedirection());
        assertThat(cuentas.findByUsername("registro-seguro").orElseThrow().getRol()).isEqualTo("PACIENTE");
        assertThat(cuentas.findByUsername("registro-admin-protegido").orElseThrow().getRol()).isEqualTo("ADMIN");
    }

    @Test
    @Transactional
    void accionesConCookieExigenCsrf() throws Exception {
        CuentaPaciente cuenta = guardarCuenta("jwt-csrf");
        Cookie cookie = new Cookie(JwtCookieUtil.COOKIE_NAME,
            jwtUtil.generarToken(cuenta.getUsername(), "PACIENTE"));
        mvc.perform(post("/paciente/registros/ocultar").cookie(cookie)
                .param("tipo", "PEDIDO").param("codigo", "ALV-001"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/cuenta/salir").cookie(cookie))
            .andExpect(status().isForbidden());
    }}
