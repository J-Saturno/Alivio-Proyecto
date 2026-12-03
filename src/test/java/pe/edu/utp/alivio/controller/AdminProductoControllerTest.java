package pe.edu.utp.alivio.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.alivio.model.Producto;
import pe.edu.utp.alivio.repository.ProductoRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@org.springframework.transaction.annotation.Transactional
@AutoConfigureMockMvc
class AdminProductoControllerTest {
    @Autowired MockMvc mvc;
    @Autowired ProductoRepository productos;

    @Test
    void muestraTablaVaciaCuandoNoHayProductos() throws Exception {
        productos.deleteAll();

        var response = mvc.perform(get("/admin/productos"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/productos"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("<th scope=\"col\">Código</th>")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Productos")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Disponibles")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Sin stock")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Stock bajo")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("modalNuevoProducto")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("modalEditarProducto")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Todavía no hay productos registrados.")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("/js/admin-productos.js")))
            .andReturn();

        String html = response.getResponse().getContentAsString();
        int inicioModal = html.indexOf("id=\"modalNuevoProducto\"");
        int inicioEdicion = html.indexOf("id=\"modalEditarProducto\"");
        assertThat(html.substring(inicioModal, inicioEdicion))
            .doesNotContain("Descripción")
            .doesNotContain("Cancelar")
            .doesNotContain("Indica la URL de la imagen")
            .contains("Guardar producto");
    }

    @Test
    void estadoSeCalculaConUmbralDeStockBajo() {
        Producto producto = new Producto();

        producto.setStock(0);
        assertThat(producto.getEstado()).isEqualTo("Agotado");
        producto.setStock(10);
        assertThat(producto.getEstado()).isEqualTo("Bajo");
        producto.setStock(11);
        assertThat(producto.getEstado()).isEqualTo("Disponible");
    }

    @Test
    void creaMuestraActualizaYEliminaProducto() throws Exception {
        mvc.perform(post("/admin/productos")
                .param("nombre", "Andador plegable")
                .param("descripcion", "Soporte estable para caminar")
                .param("imagenUrl", "https://example.com/andador.jpg")
                .param("precio", "129.90")
                .param("stock", "4")
                .param("categoria", "MOVILIDAD")
                .param("fechaVencimiento", "2027-03-15"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/productos"))
            .andExpect(flash().attribute("mensaje", "Producto registrado correctamente"));

        var producto = productos.findAll().get(0);
        String codigo = "PROD-%03d".formatted(producto.getId());
        assertThat(producto.getEstado()).isEqualTo("Bajo");
        assertThat(producto.getDescripcion()).isEqualTo("Soporte estable para caminar");
        assertThat(producto.getCategoria().getEtiqueta()).isEqualTo("Movilidad");
        assertThat(producto.getFechaVencimiento()).hasToString("2027-03-15");

        mvc.perform(get("/admin/productos"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/productos"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(codigo)))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Andador plegable")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-bs-target=\"#modalEditarProducto\">Editar</button>")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(">Ver</button>")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString(">Eliminar</button>")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-delete-action=\"/admin/productos/"
                + codigo + "/eliminar\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"modalConfirmarEliminacion\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-descripcion=\"Soporte estable para caminar\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("<th scope=\"col\">Vencimiento</th>")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-precio=\"129.90\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("text-bg-danger")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-categoria=\"Movilidad\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-vencimiento=\"15/03/2027\"")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("<th scope=\"col\">Stock</th>"))));

        mvc.perform(get("/admin/productos/{codigo}", codigo))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/producto-detalle"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Bajo")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Movilidad")));

        mvc.perform(post("/admin/productos/{codigo}", codigo)
                .param("nombre", "")
                .param("descripcion", "x".repeat(1001))
                .param("imagenUrl", "https://example.com/andador.jpg")
                .param("precio", "129.90")
                .param("stock", "4")
                .param("categoria", "MOVILIDAD"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/productos"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-error-modal=\"true\"")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("editarDescripcionError")));

        mvc.perform(post("/admin/productos/{codigo}", codigo)
                .param("nombre", "Andador ajustable")
                .param("descripcion", "Altura ajustable")
                .param("imagenUrl", "https://example.com/andador-ajustable.jpg")
                .param("precio", "159.50")
                .param("stock", "0")
                .param("categoria", "MOVILIDAD")
                .param("fechaVencimiento", "2027-03-15"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/productos"));
        Producto actualizado = productos.findById(producto.getId()).orElseThrow();
        assertThat(actualizado.getEstado()).isEqualTo("Agotado");
        assertThat(actualizado.getDescripcion()).isEqualTo("Altura ajustable");
        mvc.perform(get("/admin/productos"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                "class=\"badge text-bg-secondary\">Agotado</span>")));

        mvc.perform(get("/admin/productos/{codigo}/eliminar", codigo))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/confirmar-eliminacion"));
        mvc.perform(post("/admin/productos/{codigo}/eliminar", codigo))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/productos"));
        assertThat(productos.existsById(producto.getId())).isFalse();
    }

    @Test
    void muestraErroresDeValidacionAlRegistrarProducto() throws Exception {
        mvc.perform(post("/admin/productos")
                .param("nombre", "")
                .param("imagenUrl", "javascript:alert(1)")
                .param("precio", "-1")
                .param("stock", "-2")
                .param("categoria", ""))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/productos"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Indica el nombre del producto")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("URL de imagen válida")))
            .andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Indica la URL de la imagen"))))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("El precio debe ser mayor que cero")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("El stock no puede ser negativo")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Selecciona una categoría")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("data-error-modal=\"true\"")));
        assertThat(productos.count()).isZero();
    }
}
