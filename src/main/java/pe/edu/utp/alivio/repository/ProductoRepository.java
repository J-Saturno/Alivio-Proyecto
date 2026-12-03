package pe.edu.utp.alivio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.utp.alivio.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
