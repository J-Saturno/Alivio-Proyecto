package pe.edu.utp.alivio.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.SolicitudAlquiler;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.SolicitudAlquilerRepository;
import pe.edu.utp.alivio.web.ProductoCatalogo;
import pe.edu.utp.alivio.web.SolicitudAlquilerForm;
import pe.edu.utp.alivio.model.CategoriaProducto;

class SolicitudAlquilerServiceTest {
    private final SolicitudAlquilerRepository repository = mock(SolicitudAlquilerRepository.class);
    private final CuentaPacienteRepository cuentas = mock(CuentaPacienteRepository.class);
    private final ProductoCatalogoService catalogo = mock(ProductoCatalogoService.class);
    private final SolicitudAlquilerService service =
        new SolicitudAlquilerService(catalogo, repository, cuentas);

    @Test
    void calculaElTotalConTarifasDelCatalogoYGuardaLaSolicitud() {
        when(repository.save(any(SolicitudAlquiler.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        CuentaPaciente cuenta = new CuentaPaciente();
        cuenta.setUsername("alquiler-test");
        when(cuentas.findByUsername("alquiler-test")).thenReturn(java.util.Optional.of(cuenta));
        when(catalogo.buscarPorCodigo("ALV-P002")).thenReturn(Optional.of(productoAlquiler()));
        SolicitudAlquilerForm form = formularioValido();
        form.setRequiereInstalacion(true);

        service.crear(form, "alquiler-test");

        ArgumentCaptor<SolicitudAlquiler> captor = ArgumentCaptor.forClass(SolicitudAlquiler.class);
        verify(repository).save(captor.capture());
        SolicitudAlquiler solicitud = captor.getValue();
        assertEquals("Silla de ruedas reclinable", solicitud.getProductoNombre());
        assertEquals("600.00", solicitud.getTotalInicial().toPlainString());
        assertEquals("250.00", solicitud.getTarifaMensual().toPlainString());
        assertEquals("300.00", solicitud.getGarantiaReembolsable().toPlainString());
        assertEquals("50.00", solicitud.getEnvioInstalacion().toPlainString());
        assertEquals(cuenta, solicitud.getCuenta());
    }

    @Test
    void rechazaProductosQueNoSonDeAlquilerSinGuardar() {
        SolicitudAlquilerForm form = formularioValido();
        form.setProductoCodigo("ALV-P001");
        when(catalogo.buscarPorCodigo("ALV-P001")).thenReturn(Optional.of(new ProductoCatalogo(
            "ALV-P001", "Silla de ruedas estándar", "Equipo de apoyo",
            CategoriaProducto.MOVILIDAD, "VENTA", "fa-wheelchair",
            new java.math.BigDecimal("450.00"), null, null, null)));

        assertThrows(IllegalArgumentException.class, () -> service.crear(form, "alquiler-test"));

        verifyNoInteractions(repository);
    }

    private SolicitudAlquilerForm formularioValido() {
        SolicitudAlquilerForm form = new SolicitudAlquilerForm();
        form.setProductoCodigo("ALV-P002");
        form.setNombreContacto("María Pérez");
        form.setTelefonoContacto("912345678");
        form.setDireccionEntrega("Av. Principal 123");
        form.setPlazoMeses(3);
        form.setFechaEntrega(LocalDate.now().plusDays(1));
        return form;
    }

    private ProductoCatalogo productoAlquiler() {
        return new ProductoCatalogo("ALV-P002", "Silla de ruedas reclinable",
            "Equipo de apoyo", CategoriaProducto.MOVILIDAD, "ALQUILER",
            "fa-wheelchair-move", null, new java.math.BigDecimal("250.00"),
            new java.math.BigDecimal("300.00"), new java.math.BigDecimal("50.00"));
    }
}
