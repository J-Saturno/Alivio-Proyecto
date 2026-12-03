package pe.edu.utp.alivio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.alivio.model.EstadoPedidoCompra;
import pe.edu.utp.alivio.service.PedidoCompraService;

@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidoCompraController {
    private final PedidoCompraService pedidos;

    public AdminPedidoCompraController(PedidoCompraService pedidos) {
        this.pedidos = pedidos;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pedidos", pedidos.listarTodosParaAdministracion());
        model.addAttribute("estadosPedidoCompra", EstadoPedidoCompra.values());
        return "admin/pedidos";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
            @RequestParam String estado, RedirectAttributes redirect) {
        try {
            var pedido = pedidos.cambiarEstado(id, estado);
            redirect.addFlashAttribute("mensaje",
                "Estado del pedido " + pedido.getCodigo() + " actualizado a " + pedido.getEstadoEtiqueta() + ".");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/admin/pedidos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            String codigo = pedidos.eliminar(id);
            redirect.addFlashAttribute("mensaje", "Pedido " + codigo + " eliminado.");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/admin/pedidos";
    }
}
