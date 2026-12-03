package pe.edu.utp.alivio.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.EstadoSolicitudAlquiler;
import pe.edu.utp.alivio.model.SolicitudAlquiler;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.SolicitudAlquilerRepository;
import pe.edu.utp.alivio.web.ProductoCatalogo;
import pe.edu.utp.alivio.web.SolicitudAlquilerForm;

@Service
public class SolicitudAlquilerService {
    private final ProductoCatalogoService productoCatalogoService;
    private final SolicitudAlquilerRepository solicitudAlquilerRepository;
    private final CuentaPacienteRepository cuentas;

    public SolicitudAlquilerService(ProductoCatalogoService productoCatalogoService,
                                    SolicitudAlquilerRepository solicitudAlquilerRepository,
                                    CuentaPacienteRepository cuentas) {
        this.productoCatalogoService = productoCatalogoService;
        this.solicitudAlquilerRepository = solicitudAlquilerRepository;
        this.cuentas = cuentas;
    }

    @Transactional
    public SolicitudAlquiler crear(SolicitudAlquilerForm form, String username) {
        ProductoCatalogo producto = productoCatalogoService.buscarPorCodigo(form.getProductoCodigo())
            .filter(productoDisponible -> productoDisponible.isAlquiler())
            .orElseThrow(() -> new IllegalArgumentException("El producto seleccionado no está disponible para alquiler."));

        CuentaPaciente cuenta = cuentas.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("No se encontró la cuenta para registrar la solicitud."));
        SolicitudAlquiler solicitud = new SolicitudAlquiler();
        aplicarDatos(solicitud, producto, form);
        solicitud.setNombreContacto(form.getNombreContacto());
        solicitud.setCuenta(cuenta);
        return solicitudAlquilerRepository.save(solicitud);
    }

    @Transactional
    public SolicitudAlquiler actualizar(Long id, SolicitudAlquilerForm form) {
        SolicitudAlquiler solicitud = solicitudAlquilerRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Solicitud de alquiler no encontrada."));
        ProductoCatalogo producto = productoCatalogoService.buscarPorCodigo(form.getProductoCodigo())
            .filter(productoDisponible -> productoDisponible.isAlquiler())
            .orElseThrow(() -> new IllegalArgumentException("El producto seleccionado no está disponible para alquiler."));

        aplicarDatos(solicitud, producto, form);
        solicitud.setNombreContacto(form.getNombreContacto());
        return solicitudAlquilerRepository.save(solicitud);
    }

    @Transactional
    public SolicitudAlquiler cambiarEstado(Long id, EstadoSolicitudAlquiler estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona un estado válido.");
        }
        SolicitudAlquiler solicitud = solicitudAlquilerRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Solicitud de alquiler no encontrada."));
        solicitud.setEstado(estado);
        return solicitudAlquilerRepository.save(solicitud);
    }

    @Transactional(readOnly = true)
    public List<SolicitudAlquiler> listarParaCuenta(String username) {
        return solicitudAlquilerRepository.findAllByCuentaUsernameOrderByFechaSolicitudDesc(username);
    }

    private void aplicarDatos(SolicitudAlquiler solicitud, ProductoCatalogo producto,
                              SolicitudAlquilerForm form) {
        BigDecimal envioInstalacion = form.isRequiereInstalacion()
            ? producto.getEnvioInstalacion()
            : BigDecimal.ZERO;
        BigDecimal totalInicial = producto.getTarifaMensual()
            .add(producto.getGarantiaReembolsable())
            .add(envioInstalacion);
        solicitud.setProductoCodigo(producto.getCodigo());
        solicitud.setProductoNombre(producto.getNombre());
        solicitud.setTelefonoContacto(form.getTelefonoContacto());
        solicitud.setDireccionEntrega(form.getDireccionEntrega());
        solicitud.setPlazoMeses(form.getPlazoMeses());
        solicitud.setFechaEntrega(form.getFechaEntrega());
        solicitud.setRequiereInstalacion(form.isRequiereInstalacion());
        solicitud.setTarifaMensual(producto.getTarifaMensual());
        solicitud.setGarantiaReembolsable(producto.getGarantiaReembolsable());
        solicitud.setEnvioInstalacion(envioInstalacion);
        solicitud.setTotalInicial(totalInicial);
    }
}
