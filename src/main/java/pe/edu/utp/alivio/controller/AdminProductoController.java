package pe.edu.utp.alivio.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.edu.utp.alivio.model.CategoriaProducto;
import pe.edu.utp.alivio.model.Producto;
import pe.edu.utp.alivio.service.ProductoService;
import pe.edu.utp.alivio.web.ProductoForm;

@Controller
@RequestMapping("/admin/productos")
public class AdminProductoController {
    private final ProductoService service;

    public AdminProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        prepararInventario(model);
        model.addAttribute("productoForm", new ProductoForm());
        model.addAttribute("edicionProductoForm", new ProductoForm());
        return "admin/productos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("productoForm", new ProductoForm());
        model.addAttribute("categoriasProducto", CategoriaProducto.values());
        model.addAttribute("accion", "nuevo");
        return "admin/producto-formulario";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("productoForm") ProductoForm form,
            BindingResult binding, Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            prepararInventario(model);
            model.addAttribute("edicionProductoForm", new ProductoForm());
            model.addAttribute("accion", "nuevo");
            model.addAttribute("mostrarModalProducto", true);
            return "admin/productos";
        }
        service.registrar(form.toProducto());
        redirect.addFlashAttribute("mensaje", "Producto registrado correctamente");
        return "redirect:/admin/productos";
    }

    @GetMapping("/{codigo}")
    public String ver(@PathVariable String codigo, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("producto", service.buscarPorCodigo(codigo));
            return "admin/producto-detalle";
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
            return "redirect:/admin/productos";
        }
    }

    @GetMapping("/{codigo}/editar")
    public String editar(@PathVariable String codigo, Model model, RedirectAttributes redirect) {
        try {
            Producto producto = service.buscarPorCodigo(codigo);
            model.addAttribute("productoForm", ProductoForm.from(producto));
            model.addAttribute("producto", producto);
            model.addAttribute("codigo", codigo);
            model.addAttribute("categoriasProducto", CategoriaProducto.values());
            model.addAttribute("accion", "editar");
            return "admin/producto-formulario";
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
            return "redirect:/admin/productos";
        }
    }

    @PostMapping("/{codigo}")
    public String actualizar(@PathVariable String codigo,
            @Valid @ModelAttribute("edicionProductoForm") ProductoForm form,
            BindingResult binding, Model model, RedirectAttributes redirect) {
        try {
            service.buscarPorCodigo(codigo);
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
            return "redirect:/admin/productos";
        }
        if (binding.hasErrors()) {
            prepararInventario(model);
            model.addAttribute("productoForm", new ProductoForm());
            model.addAttribute("edicionProductoForm", form);
            model.addAttribute("codigoEdicion", codigo);
            model.addAttribute("mostrarModalEdicion", true);
            return "admin/productos";
        }
        service.actualizar(codigo, form.toProducto());
        redirect.addFlashAttribute("mensaje", "Producto actualizado correctamente");
        return "redirect:/admin/productos";
    }

    @GetMapping("/{codigo}/eliminar")
    public String confirmarEliminacion(@PathVariable String codigo, Model model, RedirectAttributes redirect) {
        try {
            Producto producto = service.buscarPorCodigo(codigo);
            model.addAttribute("titulo", "Eliminar producto " + producto.getCodigo());
            model.addAttribute("detalle", "Se eliminará el producto «" + producto.getNombre() + "» del inventario.");
            model.addAttribute("postAction", "/admin/productos/" + producto.getCodigo() + "/eliminar");
            model.addAttribute("volver", "/admin/productos");
            return "admin/confirmar-eliminacion";
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
            return "redirect:/admin/productos";
        }
    }

    @PostMapping("/{codigo}/eliminar")
    public String eliminar(@PathVariable String codigo, RedirectAttributes redirect) {
        try {
            service.eliminar(codigo);
            redirect.addFlashAttribute("mensaje", "Producto " + codigo + " eliminado");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/admin/productos";
    }

    private void prepararInventario(Model model) {
        var productos = service.listarTodos();
        model.addAttribute("productos", productos);
        model.addAttribute("categoriasProducto", CategoriaProducto.values());
        model.addAttribute("mostrarModalProducto", false);
        model.addAttribute("mostrarModalEdicion", false);
        model.addAttribute("codigoEdicion", null);
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("productosDisponibles",
            productos.stream().filter(producto -> producto.getStock() != null && producto.getStock() > 10).count());
        model.addAttribute("productosSinStock",
            productos.stream().filter(producto -> producto.getStock() == null || producto.getStock() == 0).count());
        model.addAttribute("productosStockBajo",
            productos.stream().filter(producto -> producto.getStock() != null
                && producto.getStock() > 0 && producto.getStock() <= 10).count());
    }
}
