package pe.edu.utp.alivio.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.utp.alivio.model.PedidoCompra;

public interface PedidoCompraRepository extends JpaRepository<PedidoCompra, Long> {
    @Query("""
        select distinct pedido from PedidoCompra pedido
        join fetch pedido.cuenta
        left join fetch pedido.items
        order by pedido.fechaPedido desc
        """)
    List<PedidoCompra> listarTodosParaAdministracion();

    @Query("""
        select distinct pedido from PedidoCompra pedido
        left join fetch pedido.items
        where pedido.cuenta.username = :username
        order by pedido.fechaPedido desc
        """)
    List<PedidoCompra> listarParaCuenta(@Param("username") String username);
}
