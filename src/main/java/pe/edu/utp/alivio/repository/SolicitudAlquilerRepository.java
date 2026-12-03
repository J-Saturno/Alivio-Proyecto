package pe.edu.utp.alivio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.utp.alivio.model.SolicitudAlquiler;
import java.util.List;

@Repository
public interface SolicitudAlquilerRepository extends JpaRepository<SolicitudAlquiler, Long> {
    List<SolicitudAlquiler> findAllByOrderByFechaSolicitudDesc();
    List<SolicitudAlquiler> findAllByCuentaUsernameOrderByFechaSolicitudDesc(String username);
}
