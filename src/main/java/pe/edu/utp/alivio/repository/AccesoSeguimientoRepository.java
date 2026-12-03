package pe.edu.utp.alivio.repository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import pe.edu.utp.alivio.model.AccesoSeguimiento;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface AccesoSeguimientoRepository extends JpaRepository<AccesoSeguimiento, Long> {
    Optional<AccesoSeguimiento> findBySolicitudId(Long solicitudId);
    Optional<AccesoSeguimiento> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AccesoSeguimiento a where a.tokenHash = :tokenHash")
    Optional<AccesoSeguimiento> findByTokenHashParaActualizar(@Param("tokenHash") String tokenHash);

    @Query("select a from AccesoSeguimiento a join fetch a.solicitud "
        + "where a.cuentaPaciente.username = :username order by a.emitidoEn desc")
    List<AccesoSeguimiento> findByCuentaUsername(@Param("username") String username);

    @Query("select a from AccesoSeguimiento a join fetch a.solicitud s "
        + "where a.cuentaPaciente.username = :username and s.id = :solicitudId")
    Optional<AccesoSeguimiento> findByCuentaUsernameAndSolicitudId(
        @Param("username") String username, @Param("solicitudId") Long solicitudId);
}
