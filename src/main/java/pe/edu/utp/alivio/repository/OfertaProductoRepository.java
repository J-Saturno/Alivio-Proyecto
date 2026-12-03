package pe.edu.utp.alivio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.utp.alivio.model.OfertaProducto;

public interface OfertaProductoRepository extends JpaRepository<OfertaProducto, String> {
    Optional<OfertaProducto> findByCodigo(String codigo);
}
