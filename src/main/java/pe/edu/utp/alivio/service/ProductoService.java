package pe.edu.utp.alivio.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.alivio.model.CodigoRegistro;
import pe.edu.utp.alivio.model.Producto;
import pe.edu.utp.alivio.repository.ProductoRepository;

@Service
@Transactional(readOnly = true)
public class ProductoService {
    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public List<Producto> listarTodos() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Producto buscarPorCodigo(String codigo) {
        return CodigoRegistro.id(codigo, "PROD").flatMap(repository::findById)
            .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
    }

    @Transactional
    public Producto registrar(Producto producto) {
        validar(producto);
        return repository.save(producto);
    }

    @Transactional
    public Producto actualizar(String codigo, Producto cambios) {
        validar(cambios);
        Producto actual = bloquear(codigo);
        actual.setNombre(cambios.getNombre());
        actual.setDescripcion(cambios.getDescripcion());
        actual.setImagenUrl(cambios.getImagenUrl());
        actual.setPrecio(cambios.getPrecio());
        actual.setStock(cambios.getStock());
        actual.setCategoria(cambios.getCategoria());
        actual.setFechaVencimiento(cambios.getFechaVencimiento());
        return actual;
    }

    @Transactional
    public void eliminar(String codigo) {
        repository.delete(bloquear(codigo));
    }

    private Producto bloquear(String codigo) {
        return CodigoRegistro.id(codigo, "PROD").flatMap(repository::findById)
            .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
    }

    private void validar(Producto producto) {
        if (producto == null) throw new IllegalArgumentException("El producto es obligatorio");
        producto.setNombre(producto.getNombre() == null ? null : producto.getNombre().trim());
        producto.setImagenUrl(producto.getImagenUrl() == null ? null : producto.getImagenUrl().trim());
    }
}
