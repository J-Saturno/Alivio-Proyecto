package pe.edu.utp.alivio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.PedidoCompra;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.PedidoCompraRepository;
import pe.edu.utp.alivio.web.CompraRequest;
import pe.edu.utp.alivio.web.ProductoCatalogo;
import pe.edu.utp.alivio.model.CategoriaProducto;

class PedidoCompraServiceTest {
    private final CuentaPacienteRepository cuentas = mock(CuentaPacienteRepository.class);
    private final PedidoCompraRepository pedidos = mock(PedidoCompraRepository.class);
    private final ProductoCatalogoService catalogo = mock(ProductoCatalogoService.class);
    private final PedidoCompraService service =
        new PedidoCompraService(catalogo, cuentas, pedidos);

    @Test
    void registraLosDatosDelCheckoutYAsociaPedidoConLaCuentaAutenticada() {
        CuentaPaciente cuenta = new CuentaPaciente();
        cuenta.setUsername("comprador-test");
        when(cuentas.findByUsername("comprador-test")).thenReturn(Optional.of(cuenta));
        when(catalogo.buscarPorCodigo("ALV-P001")).thenReturn(Optional.of(new ProductoCatalogo(
            "ALV-P001", "Silla de ruedas estándar", "Equipo de apoyo",
            CategoriaProducto.MOVILIDAD, "VENTA", "fa-wheelchair",
            new java.math.BigDecimal("450.00"), null, null, null)));
        when(pedidos.save(any(PedidoCompra.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        CompraRequest solicitud = new CompraRequest(
            "Ana Ruiz", "ana.contacto@example.com", "987654321", "San Borja", "Av. Los Álamos 123",
            "Tocar el timbre", List.of(new CompraRequest.Item("ALV-P001", 2)));

        service.registrar("comprador-test", solicitud);

        ArgumentCaptor<PedidoCompra> captor = ArgumentCaptor.forClass(PedidoCompra.class);
        verify(pedidos).save(captor.capture());
        PedidoCompra pedido = captor.getValue();
        assertThat(pedido.getCuenta()).isSameAs(cuenta);
        assertThat(pedido.getNombreContacto()).isEqualTo("Ana Ruiz");
        assertThat(pedido.getCorreoContacto()).isEqualTo("ana.contacto@example.com");
        assertThat(pedido.getTelefonoContacto()).isEqualTo("987654321");
        assertThat(pedido.getDistrito()).isEqualTo("San Borja");
        assertThat(pedido.getDireccionEntrega()).isEqualTo("Av. Los Álamos 123");
        assertThat(pedido.getIndicaciones()).isEqualTo("Tocar el timbre");
        assertThat(pedido.getItems()).hasSize(1);
        assertThat(pedido.getTotal().toPlainString()).isEqualTo("900.00");
    }
}
