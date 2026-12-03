package pe.edu.utp.alivio.config;

import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.Profesional;
import pe.edu.utp.alivio.model.Solicitud;
import pe.edu.utp.alivio.model.TipoProfesional;
import pe.edu.utp.alivio.model.TipoServicio;
import pe.edu.utp.alivio.model.TurnoAtencion;
import pe.edu.utp.alivio.service.ProfesionalService;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.PedidoCompraRepository;
import pe.edu.utp.alivio.service.PedidoCompraService;
import pe.edu.utp.alivio.service.SolicitudService;
import pe.edu.utp.alivio.web.CompraRequest;

@Configuration
@ConditionalOnProperty(name = "alivio.demo.enabled", havingValue = "true")
public class DatosDemoConfig {
    @Bean
    @Order(2)
    public CommandLineRunner datosDemo(ProfesionalService profesionales, SolicitudService solicitudes,
            CuentaPacienteRepository cuentas, PedidoCompraService compras,
            PedidoCompraRepository pedidos, BCryptPasswordEncoder passwordEncoder,
            @Value("${alivio.demo.password:}") String password) {
        return args -> {
            if (password == null || password.isBlank()) {
                throw new IllegalStateException(
                    "Configura ALIVIO_DEMO_PASSWORD antes de activar ALIVIO_DEMO_ENABLED");
            }

            if (profesionales.listarTodos().isEmpty() && solicitudes.listar("", null).isEmpty()) {
                profesionales.registrar(new Profesional(null, "Ana Torres", TipoProfesional.LICENCIADA,
                    "912345678", "Surco", TipoServicio.ADULTO_MAYOR, true));
                profesionales.registrar(new Profesional(null, "Rosa Medina", TipoProfesional.TECNICA,
                    "923456789", "Miraflores", TipoServicio.CURACIONES_POSTOPERATORIO, true));
                profesionales.registrar(new Profesional(null, "Elena Vargas", TipoProfesional.TECNICA,
                    "934567890", "San Borja", TipoServicio.ACOMPANAMIENTO_DOMICILIARIO, false));

                solicitudes.crear(new Solicitud(null, "María Salas", "945678901", "Julia Salas", 76,
                    TipoServicio.ADULTO_MAYOR, "Surco", LocalDate.now().plusDays(1),
                    TurnoAtencion.MANANA, "Necesita apoyo y compañía durante la mañana.", null, null));
                solicitudes.crear(new Solicitud(null, "Carlos Ríos", "956789012", "Teresa Ríos", 64,
                    TipoServicio.CURACIONES_POSTOPERATORIO, "Miraflores", LocalDate.now().plusDays(2),
                    TurnoAtencion.TARDE, "Solicita coordinación para curaciones indicadas.", null, null));
            }

            registrarTecnicaSiFalta(profesionales, "900000011", "Lucía Paredes", "Surco",
                TipoServicio.ADULTO_MAYOR);
            registrarTecnicaSiFalta(profesionales, "900000012", "Diana Flores", "Miraflores",
                TipoServicio.INYECTABLES_TRATAMIENTOS);

            registrarPacienteSiFalta(cuentas, passwordEncoder, password,
                "demo.maria", "María Duarte", "demo.maria@example.com");
            registrarPacienteSiFalta(cuentas, passwordEncoder, password,
                "demo.carlos", "Carlos Vega", "demo.carlos@example.com");

            registrarPedidoSiFalta(compras, pedidos, "demo.maria", "María Duarte",
                "demo.maria@example.com", "900000001", "Surco", "Av. Ejemplo 100",
                "DEMO-PED-001", List.of(new CompraRequest.Item("ALV-P001", 1),
                    new CompraRequest.Item("ALV-P006", 1)));
            registrarPedidoSiFalta(compras, pedidos, "demo.maria", "María Duarte",
                "demo.maria@example.com", "900000001", "Surco", "Av. Ejemplo 100",
                "DEMO-PED-002", List.of(new CompraRequest.Item("ALV-P009", 1)));
            registrarPedidoSiFalta(compras, pedidos, "demo.carlos", "Carlos Vega",
                "demo.carlos@example.com", "900000002", "Miraflores", "Jr. Muestra 200",
                "DEMO-PED-003", List.of(new CompraRequest.Item("ALV-P007", 1),
                    new CompraRequest.Item("ALV-P010", 1)));
        };
    }

    private void registrarTecnicaSiFalta(ProfesionalService profesionales, String telefono,
            String nombre, String distrito, TipoServicio especialidad) {
        boolean existe = profesionales.listarTodos().stream()
            .anyMatch(profesional -> telefono.equals(profesional.getTelefono()));
        if (!existe) {
            profesionales.registrar(new Profesional(null, nombre, TipoProfesional.TECNICA,
                telefono, distrito, especialidad, true));
        }
    }

    private void registrarPacienteSiFalta(CuentaPacienteRepository cuentas,
            BCryptPasswordEncoder passwordEncoder, String password,
            String username, String nombre, String email) {
        CuentaPaciente cuenta = cuentas.findByUsername(username).orElse(null);
        if (cuenta != null) {
            if (!"PACIENTE".equals(cuenta.getRol()) || !email.equals(cuenta.getEmail())) {
                throw new IllegalStateException("El usuario de demostración " + username
                    + " ya existe con otros datos");
            }
            return;
        }
        cuenta = new CuentaPaciente();
        cuenta.setUsername(username);
        cuenta.setNombreCompleto(nombre);
        cuenta.setEmail(email);
        cuenta.setPassword(passwordEncoder.encode(password));
        cuenta.setRol("PACIENTE");
        cuenta.setActivo(true);
        cuentas.save(cuenta);
    }

    private void registrarPedidoSiFalta(PedidoCompraService compras,
            PedidoCompraRepository pedidos, String username, String nombre,
            String email, String telefono, String distrito, String direccion,
            String marca, List<CompraRequest.Item> items) {
        boolean existe = pedidos.listarParaCuenta(username).stream()
            .anyMatch(pedido -> marca.equals(pedido.getIndicaciones()));
        if (!existe) {
            compras.registrar(username, new CompraRequest(nombre, email, telefono, distrito,
                direccion, marca, items));
        }
    }
}
