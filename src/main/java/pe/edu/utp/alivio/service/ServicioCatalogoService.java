package pe.edu.utp.alivio.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.alivio.model.OfertaServicio;
import pe.edu.utp.alivio.repository.OfertaServicioRepository;

@Service
@Transactional(readOnly = true)
public class ServicioCatalogoService {
    private static final BigDecimal COSTO_REFERENCIAL_POR_TURNO = new BigDecimal("50.00");
    private final OfertaServicioRepository repository;

    public ServicioCatalogoService(OfertaServicioRepository repository) {
        this.repository = repository;
    }

    public List<FiltroServicio> listarCategorias() {
        Map<String, FiltroServicio> categorias = new TreeMap<>();
        repository.findAll(Sort.by(Sort.Direction.ASC, "categoriaCodigo"))
            .forEach(servicio -> categorias.putIfAbsent(servicio.getCategoriaCodigo(),
                new FiltroServicio(servicio.getCategoriaCodigo(), servicio.getCategoria())));
        return List.copyOf(categorias.values());
    }

    public List<ServicioCatalogo> listarTodos() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
            .map(this::convertir)
            .toList();
    }

    public Optional<ServicioCatalogo> buscarPorNombre(String nombre) {
        return repository.findByNombre(nombre).map(this::convertir);
    }

    public BigDecimal costoReferencialPorTurno() {
        return COSTO_REFERENCIAL_POR_TURNO;
    }

    private ServicioCatalogo convertir(OfertaServicio servicio) {
        return new ServicioCatalogo(servicio.getNombre(), servicio.getDescripcion(),
            servicio.getCategoriaCodigo(), servicio.getCategoria(), servicio.getIcono());
    }

    public static class FiltroServicio {
        private final String codigo;
        private final String etiqueta;

        public FiltroServicio(String codigo, String etiqueta) {
            this.codigo = codigo;
            this.etiqueta = etiqueta;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getEtiqueta() {
            return etiqueta;
        }
    }

    public static class ServicioCatalogo {
        private final String nombre;
        private final String descripcion;
        private final String categoriaCodigo;
        private final String categoria;
        private final String icono;

        public ServicioCatalogo(String nombre, String descripcion, String categoriaCodigo,
                                String categoria, String icono) {
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.categoriaCodigo = categoriaCodigo;
            this.categoria = categoria;
            this.icono = icono;
        }

        public String getNombre() {
            return nombre;
        }

        public String getDescripcion() {
            return descripcion;
        }

        public String getCategoriaCodigo() {
            return categoriaCodigo;
        }

        public String getCategoria() {
            return categoria;
        }

        public String getIcono() {
            return icono;
        }

        public String getImagenUrl() {
            return switch (categoriaCodigo) {
                case "CUIDADO_DOMICILIARIO" -> "/img/servicios/cuidado.jpg";
                case "ENFERMERIA_DOMICILIO" -> "/img/servicios/enfermeria.jpg";
                case "REHABILITACION_FISIOTERAPIA" -> "/img/servicios/rehabilitacion.webp";
                case "PODOLOGIA_NUTRICION" -> "/img/servicios/nutricion.jpg";
                default -> "/img/servicios/cuidado.jpg";
            };
        }
    }
}
