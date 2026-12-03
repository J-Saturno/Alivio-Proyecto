package pe.edu.utp.alivio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import pe.edu.utp.alivio.model.OfertaServicio;
import pe.edu.utp.alivio.repository.OfertaServicioRepository;

class ServicioCatalogoServiceTest {
    private final OfertaServicioRepository repository = mock(OfertaServicioRepository.class);
    private final ServicioCatalogoService service = new ServicioCatalogoService(repository);

    @Test
    void obtieneServiciosYCategoriasDesdeElRepositorioSinDuplicarCategorias() {
        OfertaServicio higiene = servicio("Higiene y aseo personal integral",
            "Cuidado en casa", "CUIDADO_DOMICILIARIO", "Cuidado Domiciliario");
        OfertaServicio compania = servicio("Acompañamiento en trámites y consultas externas",
            "Acompañamiento", "CUIDADO_DOMICILIARIO", "Cuidado Domiciliario");
        when(repository.findAll(Sort.by(Sort.Direction.ASC, "categoriaCodigo")))
            .thenReturn(List.of(higiene, compania));
        when(repository.findAll(Sort.by(Sort.Direction.ASC, "id")))
            .thenReturn(List.of(higiene, compania));

        assertThat(service.listarTodos()).hasSize(2)
            .extracting(servicioCatalogo -> servicioCatalogo.getNombre())
            .containsExactly("Higiene y aseo personal integral",
                "Acompañamiento en trámites y consultas externas");
        assertThat(service.listarCategorias()).singleElement().satisfies(categoria -> {
            assertThat(categoria.getCodigo()).isEqualTo("CUIDADO_DOMICILIARIO");
            assertThat(categoria.getEtiqueta()).isEqualTo("Cuidado Domiciliario");
        });
        verify(repository).findAll(Sort.by(Sort.Direction.ASC, "categoriaCodigo"));
    }

    private OfertaServicio servicio(String nombre, String descripcion,
            String codigoCategoria, String categoria) {
        OfertaServicio oferta = new OfertaServicio();
        oferta.setNombre(nombre);
        oferta.setDescripcion(descripcion);
        oferta.setCategoriaCodigo(codigoCategoria);
        oferta.setCategoria(categoria);
        oferta.setIcono("fa-heart");
        return oferta;
    }
}
