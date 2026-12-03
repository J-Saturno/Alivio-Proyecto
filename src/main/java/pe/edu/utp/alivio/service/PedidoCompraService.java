package pe.edu.utp.alivio.service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.EstadoPedidoCompra;
import pe.edu.utp.alivio.model.ItemPedidoCompra;
import pe.edu.utp.alivio.model.PedidoCompra;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.repository.PedidoCompraRepository;
import pe.edu.utp.alivio.web.CompraRequest;
import pe.edu.utp.alivio.web.ProductoCatalogo;

@Service
public class PedidoCompraService {
    private final ProductoCatalogoService catalogo;
    private final CuentaPacienteRepository cuentas;
    private final PedidoCompraRepository pedidos;

    public PedidoCompraService(ProductoCatalogoService catalogo, CuentaPacienteRepository cuentas,
                               PedidoCompraRepository pedidos) {
        this.catalogo = catalogo;
        this.cuentas = cuentas;
        this.pedidos = pedidos;
    }

    @Transactional
    public PedidoCompra registrar(String username, CompraRequest solicitud) {
        List<CompraRequest.Item> items = solicitud.items();
        if (items == null || items.isEmpty() || items.size() > 10) {
            throw new IllegalArgumentException("El carrito no contiene productos válidos.");
        }
        CuentaPaciente cuenta = cuentas.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("No se encontró la cuenta para registrar el pedido."));
        PedidoCompra pedido = new PedidoCompra();
        pedido.setCuenta(cuenta);
        pedido.setNombreContacto(solicitud.nombreContacto());
        pedido.setCorreoContacto(solicitud.correoContacto());
        pedido.setTelefonoContacto(solicitud.telefonoContacto());
        pedido.setDistrito(solicitud.distrito());
        pedido.setDireccionEntrega(solicitud.direccionEntrega());
        pedido.setIndicaciones(solicitud.indicaciones());
        BigDecimal total = BigDecimal.ZERO;
        Set<String> codigos = new HashSet<>();

        for (CompraRequest.Item solicitado : items) {
            if (solicitado == null || solicitado.cantidad() < 1 || solicitado.cantidad() > 20
                    || solicitado.codigo() == null || !codigos.add(solicitado.codigo())) {
                throw new IllegalArgumentException("Revisa los productos y cantidades del carrito.");
            }
            ProductoCatalogo producto = catalogo.buscarPorCodigo(solicitado.codigo())
                .filter(productoDisponible -> productoDisponible.isVenta())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Uno de los productos ya no está disponible para la venta."));
            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(solicitado.cantidad()));
            ItemPedidoCompra item = new ItemPedidoCompra();
            item.setProductoCodigo(producto.getCodigo());
            item.setProductoNombre(producto.getNombre());
            item.setPrecioUnitario(producto.getPrecio());
            item.setCantidad(solicitado.cantidad());
            item.setSubtotal(subtotal);
            pedido.agregarItem(item);
            total = total.add(subtotal);
        }

        pedido.setTotal(total);
        return pedidos.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoCompra> listarParaCuenta(String username) {
        return pedidos.listarParaCuenta(username);
    }

    @Transactional(readOnly = true)
    public List<PedidoCompra> listarTodosParaAdministracion() {
        return pedidos.listarTodosParaAdministracion();
    }

    @Transactional
    public PedidoCompra cambiarEstado(Long id, String estado) {
        EstadoPedidoCompra nuevoEstado = EstadoPedidoCompra.desde(estado);
        PedidoCompra pedido = pedidos.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        pedido.setEstado(nuevoEstado.name());
        return pedido;
    }

    @Transactional
    public String eliminar(Long id) {
        PedidoCompra pedido = pedidos.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado."));
        String codigo = pedido.getCodigo();
        pedidos.delete(pedido);
        return codigo;
    }
}
