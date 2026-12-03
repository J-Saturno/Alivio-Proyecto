package pe.edu.utp.alivio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import pe.edu.utp.alivio.model.CategoriaProducto;
import pe.edu.utp.alivio.model.OfertaProducto;
import pe.edu.utp.alivio.repository.OfertaProductoRepository;

class ProductoCatalogoServiceTest {
    private final OfertaProductoRepository repository = mock(OfertaProductoRepository.class);
    private final ProductoCatalogoService service = new ProductoCatalogoService(repository);

    @Test
    void obtieneLasOfertasDesdeElRepositorioYConvierteLosDatosDeVenta() {
        OfertaProducto oferta = new OfertaProducto();
        oferta.setCodigo("ALV-P001");
        oferta.setNombre("Silla de ruedas estándar");
        oferta.setDescripcion("Equipo de apoyo");
        oferta.setCategoria(CategoriaProducto.MOVILIDAD);
        oferta.setTipoCodigo("VENTA");
        oferta.setIcono("fa-wheelchair");
        oferta.setPrecio(new BigDecimal("450.00"));
        when(repository.findAll(Sort.by(Sort.Direction.ASC, "codigo"))).thenReturn(java.util.List.of(oferta));

        var productos = service.listarTodos();

        assertThat(productos).singleElement().satisfies(producto -> {
            assertThat(producto.getCodigo()).isEqualTo("ALV-P001");
            assertThat(producto.getNombre()).isEqualTo("Silla de ruedas estándar");
            assertThat(producto.isVenta()).isTrue();
            assertThat(producto.getPrecio()).isEqualByComparingTo("450.00");
        });
        verify(repository).findAll(Sort.by(Sort.Direction.ASC, "codigo"));
    }

    @Test
    void buscaUnaOfertaPorSuCodigoPersistente() {
        OfertaProducto oferta = new OfertaProducto();
        oferta.setCodigo("ALV-P001");
        oferta.setNombre("Silla de ruedas estándar");
        oferta.setCategoria(CategoriaProducto.MOVILIDAD);
        oferta.setTipoCodigo("VENTA");
        oferta.setIcono("fa-wheelchair");
        when(repository.findByCodigo("ALV-P001")).thenReturn(Optional.of(oferta));

        assertThat(service.buscarPorCodigo("ALV-P001"))
            .hasValueSatisfying(producto -> assertThat(producto.getCodigo()).isEqualTo("ALV-P001"));
    }
}
