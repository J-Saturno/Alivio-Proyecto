package pe.edu.utp.alivio.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import pe.edu.utp.alivio.repository.CuentaPacienteRepository;

@Service
public class CuentaPacienteDetailsService implements UserDetailsService {
    private final CuentaPacienteRepository cuentas;

    public CuentaPacienteDetailsService(CuentaPacienteRepository cuentas) {
        this.cuentas = cuentas;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return cuentas.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Cuenta no encontrada"));
    }
}
