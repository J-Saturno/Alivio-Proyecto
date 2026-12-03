package pe.edu.utp.alivio.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pe.edu.utp.alivio.model.CategoriaProducto;
import pe.edu.utp.alivio.model.OfertaProducto;
import pe.edu.utp.alivio.model.OfertaServicio;
import pe.edu.utp.alivio.repository.OfertaProductoRepository;
import pe.edu.utp.alivio.repository.OfertaServicioRepository;

class CatalogoInicialConfigTest {
    private final OfertaProductoRepository productos = mock(OfertaProductoRepository.class);
    private final OfertaServicioRepository servicios = mock(OfertaServicioRepository.class);

    @Test
    void cargaCatalogosInicialesSinDuplicarRegistrosExistentes() throws Exception {
        when(productos.findByCodigo(anyString())).thenReturn(Optional.empty());
        when(servicios.findByNombre(anyString())).thenReturn(Optional.empty());

        new CatalogoInicialConfig().inicializarCatalogos(productos, servicios).run();

        ArgumentCaptor<OfertaProducto> productoCaptor = ArgumentCaptor.forClass(OfertaProducto.class);
        ArgumentCaptor<OfertaServicio> servicioCaptor = ArgumentCaptor.forClass(OfertaServicio.class);
        verify(productos, times(10)).save(productoCaptor.capture());
        verify(servicios, times(11)).save(servicioCaptor.capture());

        OfertaProducto silla = productoCaptor.getAllValues().stream()
            .filter(producto -> producto.getCodigo().equals("ALV-P001"))
            .findFirst()
            .orElseThrow();
        assertThat(silla.getCategoria()).isEqualTo(CategoriaProducto.MOVILIDAD);
        assertThat(silla.getPrecio()).hasToString("450.00");
        boolean incluyeHigiene = false;
        boolean incluyeNutricion = false;
        for (OfertaServicio servicio : servicioCaptor.getAllValues()) {
            incluyeHigiene |= "Higiene y aseo personal integral".equals(servicio.getNombre());
            incluyeNutricion |= "Orientación nutricional en casa".equals(servicio.getNombre());
        }
        assertThat(incluyeHigiene).isTrue();
        assertThat(incluyeNutricion).isTrue();
    }

    @Test
    void noReemplazaRegistrosDeCatalogoExistentes() throws Exception {
        when(productos.findByCodigo(anyString())).thenReturn(Optional.of(new OfertaProducto()));
        when(servicios.findByNombre(anyString())).thenReturn(Optional.of(new OfertaServicio()));

        new CatalogoInicialConfig().inicializarCatalogos(productos, servicios).run();

        verify(productos, never()).save(any());
        verify(servicios, never()).save(any());
    }
}
