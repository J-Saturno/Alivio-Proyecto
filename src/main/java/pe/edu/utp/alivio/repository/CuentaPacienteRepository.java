package pe.edu.utp.alivio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.utp.alivio.model.CuentaPaciente;

public interface CuentaPacienteRepository extends JpaRepository<CuentaPaciente, Long> {
    Optional<CuentaPaciente> findByUsername(String username);
    boolean existsByUsername(String username);
}
