package pe.edu.utp.alivio.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
class InicioControllerTest {
    @Autowired
    MockMvc mvc;

    @Test
    void muestraLaPortada() throws Exception {
        mvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(view().name("inicio"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Ver servicios <span")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "/img/salud.png")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Atención domiciliaria")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "href=\"/productos?categoria=MOVILIDAD\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "href=\"/productos?categoria=BIENESTAR\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "href=\"/productos?categoria=SALUD\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "href=\"/productos?categoria=PROTECCION\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "href=\"/productos?categoria=ASEO_DIARIO\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("<button class=\"fw-semibold btn-salud"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString(">Mi cuenta<"))));
        mvc.perform(get("/"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "/cuenta/ingresar?continuar=solicitud")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("id=\"modalSolicitud\""))));
    }

    @Test
    void muestraLaPaginaNosotros() throws Exception {
        var response = mvc.perform(get("/nosotros"))
            .andExpect(status().isOk())
            .andExpect(view().name("nosotros"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Preguntas frecuentes")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "/img/nosotros.webp")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Atención continua garantizada y sin interrupciones")));
        String html = response.andReturn().getResponse().getContentAsString();
        org.assertj.core.api.Assertions.assertThat(html)
            .contains("about-process", "Escuchamos tu situación", "Diseñamos el Plan a Medida",
                "Inicio y Adaptación Guiada", "Control y Reporte Continuo",
                "/img/solicitud.jpg", "/img/veterinario.png",
                "/img/cuidar.jpeg", "/img/paciente.jpg");
        org.assertj.core.api.Assertions.assertThat(html.indexOf("id=\"about-continuity-title\""))
            .isLessThan(html.indexOf("id=\"about-process-title\""));
        org.assertj.core.api.Assertions.assertThat(html.indexOf("id=\"about-process-title\""))
            .isLessThan(html.indexOf("id=\"about-faq-title\""));
    }

    @Test
    void muestraCatalogoConProductosDeEjemploYLayoutCompartido() throws Exception {
        mvc.perform(get("/productos"))
            .andExpect(status().isOk())
            .andExpect(view().name("productos"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Silla de ruedas estándar")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Tensiómetro digital")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Comprar ahora")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Consultar alquiler")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "data-bs-toggle=\"offcanvas\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "class=\"offcanvas offcanvas-end catalog-cart-drawer\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString(
                    "data-bs-dismiss=\"offcanvas\">Seguir explorando"))))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"checkoutButton\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Total a pagar")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "src=\"/img/productos/silla-ruedas-estandar.jpg\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "src=\"/img/productos/tensiometro-digital.jpg\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Pago de demostración")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "No se realizará ningún cobro")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"purchaseTotal\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString(
                    "Agrega el producto al carrito para revisar tu solicitud de compra."))))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"rentalForm\" novalidate")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"rentalPhonePrefix\">+51")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "placeholder=\"987654321\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("placeholder=\"9XXXXXXXX\""))))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "data-validation-for=\"direccionEntrega\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "modal-dialog-scrollable modal-xl")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "data-default-message=\"Ingresa un celular de nueve dígitos\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"checkoutForm\" novalidate")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"checkoutModal\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"checkoutPhone\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"returnToCartButton\" data-bs-dismiss=\"modal\">Volver al carrito")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Finalizar compra")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "data-validation-for=\"telefonoContacto\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("data-bs-dismiss=\"modal\">Atrás</button>"))))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("rentalSuccessModal")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Explora Alivio")));
    }

    @Test
    void filtraCatalogoPorCategoriaYTipoDeOferta() throws Exception {
        mvc.perform(get("/productos").param("categoria", "MOVILIDAD").param("tipo", "VENTA"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Silla de ruedas estándar")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Caminador de aluminio con ruedas"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Tensiómetro digital"))));
    }

    @Test
    void muestraCatalogoCompletoDeServiciosConEncabezadoYPie() throws Exception {
        mvc.perform(get("/servicios"))
            .andExpect(status().isOk())
            .andExpect(view().name("servicios"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Higiene y aseo personal integral")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Orientación nutricional en casa")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("service-catalog-art")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("src=\"/img/servicios/cuidado.jpg\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("src=\"/img/servicios/nutricion.jpg\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Me interesa")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("confirmServiceReservationModal")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"reservationDetailsForm\" novalidate")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"confirmServiceReservationForm\" novalidate")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "role=\"alert\" hidden>Revisa los campos señalados.")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "data-validation-for=\"fechaInicio\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"reservationPhonePrefix\">+51")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "id=\"editReservation\">Atrás</button>")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("data-bs-dismiss=\"modal\">Atrás</button>"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString(">Cancelar</button>"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("placeholder=\"9XXXXXXXX\""))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("¿Qué incluye?"))))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Al confirmar, enviaremos tu solicitud"))))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("50.00")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Explora Alivio")));
    }

    @Test
    void filtraServiciosPorCategoria() throws Exception {
        mvc.perform(get("/servicios").param("categoria", "ENFERMERIA_DOMICILIO"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "Curación de heridas de alta y baja complejidad")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Higiene y aseo personal integral"))));
    }

    @Test
    void redirigeAlLoginSiSeIntentaAbrirLaSolicitudSinSesion() throws Exception {
        mvc.perform(get("/").param("abrirSolicitud", "true"))
            .andExpect(status().is3xxRedirection())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .redirectedUrl("/cuenta/ingresar?continuar=solicitud"));
    }
}
