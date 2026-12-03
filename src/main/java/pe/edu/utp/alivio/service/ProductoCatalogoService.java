package pe.edu.utp.alivio.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.alivio.model.OfertaProducto;
import pe.edu.utp.alivio.repository.OfertaProductoRepository;
import pe.edu.utp.alivio.web.ProductoCatalogo;

@Service
@Transactional(readOnly = true)
public class ProductoCatalogoService {
    private final OfertaProductoRepository repository;

    public ProductoCatalogoService(OfertaProductoRepository repository) {
        this.repository = repository;
    }

    public List<ProductoCatalogo> listarTodos() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "codigo")).stream()
            .map(this::convertir)
            .toList();
    }

    public Optional<ProductoCatalogo> buscarPorCodigo(String codigo) {
        return repository.findByCodigo(codigo).map(this::convertir);
    }

    private ProductoCatalogo convertir(OfertaProducto producto) {
        return new ProductoCatalogo(producto.getCodigo(), producto.getNombre(),
            producto.getDescripcion(), producto.getCategoria(), producto.getTipoCodigo(),
            producto.getIcono(), producto.getPrecio(), producto.getTarifaMensual(),
            producto.getGarantiaReembolsable(), producto.getEnvioInstalacion());
    }
}
