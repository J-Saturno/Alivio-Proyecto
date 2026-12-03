package pe.edu.utp.alivio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.utp.alivio.model.OfertaServicio;

public interface OfertaServicioRepository extends JpaRepository<OfertaServicio, Long> {
    Optional<OfertaServicio> findByNombre(String nombre);
}
