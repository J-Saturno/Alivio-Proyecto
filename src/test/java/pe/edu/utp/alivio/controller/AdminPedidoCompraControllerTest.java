package pe.edu.utp.alivio.controller;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.ItemPedidoCompra;
import pe.edu.utp.alivio.model.PedidoCompra;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.PedidoCompraRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
    "alivio.admin.security.enabled=true",
    "alivio.admin.username=coordinador",
    "alivio.admin.password=clave-de-prueba"
})
@AutoConfigureMockMvc
class AdminPedidoCompraControllerTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private PedidoCompraRepository pedidos;

    @Autowired
    private CuentaPacienteRepository cuentas;

    @BeforeEach
    void limpiarPedidos() {
        pedidos.deleteAll();
    }

    @Test
    @Transactional
    void muestraCompradorYAccionesModalesEnLista() throws Exception {
        PedidoCompra pedido = guardarPedido();
        MockHttpSession sesion = ingresarComoAdmin();

        mvc.perform(get("/admin/pedidos").session(sesion))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/pedidos"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(pedido.getCodigo())))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Contacto")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("María Contacto")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("maria.contacto@example.com")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Ana Ruiz"))))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("987654321")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("ana.ruiz@example.com"))))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Silla de ruedas estándar")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-bs-target=\"#modalVerPedido\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-bs-target=\"#modalEstadoPedido\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "data-bs-target=\"#modalConfirmarEliminacion\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"modalConfirmarEliminacion\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("ALV-P001")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Av. Los Álamos 123")));
    }

    @Test
    @Transactional
    void actualizaEstadoDelPedidoDesdeLaAccionAdministrativa() throws Exception {
        PedidoCompra pedido = guardarPedido();
        MockHttpSession sesion = ingresarComoAdmin();

        mvc.perform(post("/admin/pedidos/{id}/estado", pedido.getId())
                .session(sesion)
                .with(csrf())
                .param("estado", "EN_PREPARACION"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/pedidos"));

        assertThat(pedidos.findById(pedido.getId()).orElseThrow().getEstado())
            .isEqualTo("EN_PREPARACION");
    }

    @Test
    @Transactional
    void eliminaElPedidoConConfirmacionAdministrativa() throws Exception {
        PedidoCompra pedido = guardarPedido();
        MockHttpSession sesion = ingresarComoAdmin();

        mvc.perform(post("/admin/pedidos/{id}/eliminar", pedido.getId())
                .session(sesion)
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/pedidos"));

        assertThat(pedidos.findById(pedido.getId())).isEmpty();
    }

    @Test
    void requiereAccesoAdministrativo() throws Exception {
        mvc.perform(get("/admin/pedidos"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/cuenta/ingresar"));
    }

    private PedidoCompra guardarPedido() {
        CuentaPaciente cuenta = cuentas.findByUsername("pedido-admin-test").orElseGet(() -> {
            CuentaPaciente nueva = new CuentaPaciente();
            nueva.setUsername("pedido-admin-test");
            nueva.setPassword("hash-de-prueba");
            nueva.setNombreCompleto("Ana Ruiz");
            nueva.setEmail("ana.ruiz@example.com");
            nueva.setRol("PACIENTE");
            nueva.setActivo(true);
            return cuentas.saveAndFlush(nueva);
        });

        PedidoCompra pedido = new PedidoCompra();
        pedido.setCuenta(cuenta);
        pedido.setTotal(new BigDecimal("900.00"));
        pedido.setNombreContacto("María Contacto");
        pedido.setCorreoContacto("maria.contacto@example.com");
        pedido.setTelefonoContacto("987654321");
        pedido.setDistrito("San Borja");
        pedido.setDireccionEntrega("Av. Los Álamos 123");
        ItemPedidoCompra item = new ItemPedidoCompra();
        item.setProductoCodigo("ALV-P001");
        item.setProductoNombre("Silla de ruedas estándar");
        item.setPrecioUnitario(new BigDecimal("450.00"));
        item.setCantidad(2);
        item.setSubtotal(new BigDecimal("900.00"));
        pedido.agregarItem(item);
        return pedidos.saveAndFlush(pedido);
    }

    private MockHttpSession ingresarComoAdmin() throws Exception {
        MvcResult ingreso = mvc.perform(get("/cuenta/ingresar")).andReturn();
        CsrfToken token = (CsrfToken) ingreso.getRequest().getAttribute("_csrf");
        MockHttpSession sesion = (MockHttpSession) ingreso.getRequest().getSession(false);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .post("/cuenta/ingresar").session(sesion)
                .param(token.getParameterName(), token.getToken())
                .param("username", "coordinador")
                .param("password", "clave-de-prueba"))
            .andExpect(status().is3xxRedirection());
        return sesion;
    }
}
