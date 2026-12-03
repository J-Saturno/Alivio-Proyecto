package pe.edu.utp.alivio.config;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.edu.utp.alivio.model.Profesional;
import pe.edu.utp.alivio.model.TipoProfesional;
import pe.edu.utp.alivio.model.TipoServicio;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.PedidoCompraRepository;
import pe.edu.utp.alivio.service.ProfesionalService;
import pe.edu.utp.alivio.service.PedidoCompraService;
import pe.edu.utp.alivio.service.SolicitudService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@org.springframework.boot.test.context.SpringBootTest
@org.springframework.transaction.annotation.Transactional
class DatosDemoConfigTest {
    @org.springframework.beans.factory.annotation.Autowired ProfesionalService profesionales;
    @org.springframework.beans.factory.annotation.Autowired SolicitudService solicitudes;
    @org.springframework.beans.factory.annotation.Autowired CuentaPacienteRepository cuentas;
    @org.springframework.beans.factory.annotation.Autowired PedidoCompraRepository pedidos;
    @org.springframework.beans.factory.annotation.Autowired PedidoCompraService compras;
    @org.springframework.beans.factory.annotation.Autowired BCryptPasswordEncoder passwordEncoder;

    private org.springframework.boot.CommandLineRunner runner(String password) {
        return new DatosDemoConfig().datosDemo(profesionales, solicitudes, cuentas,
            compras, pedidos, passwordEncoder, password);
    }

    @Test
    void cargaPacientesPedidosYEnfermerasSoloUnaVez() throws Exception {
        var runner = runner("ClaveDemoDePrueba2026!");

        runner.run();
        assertThat(profesionales.listarTodos()).hasSize(5);
        assertThat(profesionales.listarTodos().stream()
            .filter(p -> p.getTipoProfesional() == TipoProfesional.TECNICA)).hasSize(4);
        assertThat(solicitudes.listar("", null)).hasSize(2)
            .allSatisfy(s -> assertThat(s.getFechaRequerida()).isAfterOrEqualTo(LocalDate.now()));
        assertThat(cuentas.findByUsername("demo.maria")).isPresent()
            .get().satisfies(c -> {
                assertThat(c.getRol()).isEqualTo("PACIENTE");
                assertThat(passwordEncoder.matches("ClaveDemoDePrueba2026!", c.getPassword())).isTrue();
            });
        assertThat(cuentas.findByUsername("demo.carlos")).isPresent();
        assertThat(pedidos.listarTodosParaAdministracion()).hasSize(3)
            .allSatisfy(p -> assertThat(p.getEstado()).isEqualTo("PENDIENTE"));

        runner.run();
        assertThat(profesionales.listarTodos()).hasSize(5);
        assertThat(solicitudes.listar("", null)).hasSize(2);
        assertThat(pedidos.listarTodosParaAdministracion()).hasSize(3);
    }

    @Test
    void conservaProfesionalesExistentesYAgregaSoloEjemplosFaltantes() throws Exception {
        profesionales.registrar(new Profesional(null, "Lucía Existente", TipoProfesional.TECNICA,
            "912345678", "Surco", TipoServicio.ADULTO_MAYOR, true));

        runner("ClaveDemoDePrueba2026!").run();

        assertThat(profesionales.listarTodos()).hasSize(3);
        assertThat(solicitudes.listar("", null)).isEmpty();
        assertThat(cuentas.findByUsername("demo.maria")).isPresent();
        assertThat(pedidos.listarTodosParaAdministracion()).hasSize(3);
    }

    @Test
    void exigeContrasenaAntesDeCrearCuentasDeDemostracion() {
        assertThatThrownBy(() -> runner(" ").run())
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("ALIVIO_DEMO_PASSWORD");
        assertThat(cuentas.findByUsername("demo.maria")).isEmpty();
    }
}
