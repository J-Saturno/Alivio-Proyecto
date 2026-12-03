package pe.edu.utp.alivio.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.alivio.model.RegistroOcultoCuenta;
import pe.edu.utp.alivio.model.TipoRegistroCuenta;

public interface RegistroOcultoCuentaRepository extends JpaRepository<RegistroOcultoCuenta, Long> {
    List<RegistroOcultoCuenta> findByCuentaUsername(String username);

    boolean existsByCuentaUsernameAndTipoAndCodigo(String username, TipoRegistroCuenta tipo, String codigo);
}
