package pe.edu.utp.alivio.service;

import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.alivio.model.CodigoRegistro;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.EstadoPedidoCompra;
import pe.edu.utp.alivio.model.EstadoSolicitud;
import pe.edu.utp.alivio.model.EstadoSolicitudAlquiler;
import pe.edu.utp.alivio.model.PedidoCompra;
import pe.edu.utp.alivio.model.RegistroOcultoCuenta;
import pe.edu.utp.alivio.model.SolicitudAlquiler;
import pe.edu.utp.alivio.model.TipoRegistroCuenta;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.PedidoCompraRepository;
import pe.edu.utp.alivio.repository.RegistroOcultoCuentaRepository;
import pe.edu.utp.alivio.repository.SolicitudAlquilerRepository;

@Service
public class CuentaRegistroOcultoService {
    private final CuentaPacienteRepository cuentas;
    private final RegistroOcultoCuentaRepository registros;
    private final PedidoCompraRepository pedidos;
    private final SolicitudAlquilerRepository alquileres;
    private final SeguimientoService seguimiento;

    public CuentaRegistroOcultoService(CuentaPacienteRepository cuentas,
            RegistroOcultoCuentaRepository registros, PedidoCompraRepository pedidos,
            SolicitudAlquilerRepository alquileres, SeguimientoService seguimiento) {
        this.cuentas = cuentas;
        this.registros = registros;
        this.pedidos = pedidos;
        this.alquileres = alquileres;
        this.seguimiento = seguimiento;
    }

    @Transactional(readOnly = true)
    public Set<String> listarClavesOcultas(String username) {
        return registros.findByCuentaUsername(username).stream()
            .map(registro -> registro.getTipo().clave(registro.getCodigo()))
            .collect(Collectors.toUnmodifiableSet());
    }

    @Transactional
    public void ocultar(String username, TipoRegistroCuenta tipo, String codigo) {
        if (username == null || username.isBlank() || tipo == null || codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("No se pudo identificar el registro de Mi espacio.");
        }
        if (registros.existsByCuentaUsernameAndTipoAndCodigo(username, tipo, codigo)) {
            return;
        }

        CuentaPaciente cuenta = cuentas.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("No se encontró la cuenta iniciada."));
        validarRegistroFinalizado(username, tipo, codigo);

        RegistroOcultoCuenta registro = new RegistroOcultoCuenta();
        registro.setCuenta(cuenta);
        registro.setTipo(tipo);
        registro.setCodigo(codigo);
        registros.save(registro);
    }

    private void validarRegistroFinalizado(String username, TipoRegistroCuenta tipo, String codigo) {
        switch (tipo) {
            case SEGUIMIENTO -> validarSeguimiento(username, codigo);
            case PEDIDO -> validarPedido(username, codigo);
            case ALQUILER -> validarAlquiler(username, codigo);
        }
    }

    private void validarSeguimiento(String username, String codigo) {
        EstadoSolicitud estado = seguimiento.consultarParaCuenta(username, codigo)
            .map(resumen -> resumen.estado())
            .orElseThrow(CuentaRegistroOcultoService::registroNoDisponible);
        if (estado != EstadoSolicitud.FINALIZADA && estado != EstadoSolicitud.CANCELADA) {
            throw new IllegalArgumentException("Solo puedes quitar solicitudes finalizadas o canceladas.");
        }
    }

    private void validarPedido(String username, String codigo) {
        PedidoCompra pedido = CodigoRegistro.id(codigo, "COM")
            .flatMap(pedidos::findById)
            .filter(registro -> registro.getCuenta() != null
                && username.equals(registro.getCuenta().getUsername()))
            .orElseThrow(CuentaRegistroOcultoService::registroNoDisponible);
        EstadoPedidoCompra estado = EstadoPedidoCompra.desde(pedido.getEstado());
        if (estado != EstadoPedidoCompra.ENTREGADO && estado != EstadoPedidoCompra.CANCELADO) {
            throw new IllegalArgumentException("Solo puedes quitar pedidos entregados o cancelados.");
        }
    }

    private void validarAlquiler(String username, String codigo) {
        SolicitudAlquiler alquiler = CodigoRegistro.id(codigo, "ALQ")
            .flatMap(alquileres::findById)
            .filter(registro -> registro.getCuenta() != null
                && username.equals(registro.getCuenta().getUsername()))
            .orElseThrow(CuentaRegistroOcultoService::registroNoDisponible);
        EstadoSolicitudAlquiler estado = alquiler.getEstado();
        if (estado != EstadoSolicitudAlquiler.ACEPTADA && estado != EstadoSolicitudAlquiler.RECHAZADA) {
            throw new IllegalArgumentException("Solo puedes quitar solicitudes de alquiler resueltas.");
        }
    }

    private static IllegalArgumentException registroNoDisponible() {
        return new IllegalArgumentException("No se encontró un registro disponible en Mi espacio.");
    }
}
