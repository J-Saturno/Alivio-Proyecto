package pe.edu.utp.alivio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import pe.edu.utp.alivio.model.CategoriaProducto;
import pe.edu.utp.alivio.model.TipoServicio;
import pe.edu.utp.alivio.model.TurnoAtencion;
import pe.edu.utp.alivio.web.SolicitudForm;
import pe.edu.utp.alivio.web.ProductoCatalogo;
import pe.edu.utp.alivio.service.ProductoCatalogoService;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
public class InicioController {
    private final ProductoCatalogoService productoCatalogoService;

    public InicioController(ProductoCatalogoService productoCatalogoService) {
        this.productoCatalogoService = productoCatalogoService;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(defaultValue = "false") boolean abrirSolicitud,
                         Authentication authentication, Model model) {
        boolean usuarioCuenta = authentication != null && authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_PACIENTE")
                || authority.getAuthority().equals("ROLE_CUIDADOR"));
        if (abrirSolicitud && !usuarioCuenta) {
            return "redirect:/cuenta/ingresar?continuar=solicitud";
        }
        model.addAttribute("tiposServicio", TipoServicio.values());
        model.addAttribute("turnos", TurnoAtencion.values());
        model.addAttribute("abrirSolicitud", abrirSolicitud);
        model.addAttribute("usuarioCuenta", usuarioCuenta);
        model.addAttribute("etiquetasServicio", Map.of(
            TipoServicio.ADULTO_MAYOR, "Cuidado del adulto mayor",
            TipoServicio.CURACIONES_POSTOPERATORIO, "Curaciones y cuidado postoperatorio",
            TipoServicio.INYECTABLES_TRATAMIENTOS, "Inyectables y tratamientos indicados",
            TipoServicio.ACOMPANAMIENTO_DOMICILIARIO, "Acompañamiento domiciliario"));
        model.addAttribute("etiquetasTurno", Map.of(
            TurnoAtencion.MANANA, "Mañana", TurnoAtencion.TARDE, "Tarde",
            TurnoAtencion.NOCHE, "Noche", TurnoAtencion.DOCE_HORAS, "12 horas",
            TurnoAtencion.VEINTICUATRO_HORAS, "24 horas"));
        if (!model.containsAttribute("formAnterior")) {
            model.addAttribute("formAnterior", new SolicitudForm());
        }
        return "inicio";
    }

    @GetMapping("/productos")
    public String productos(@RequestParam(defaultValue = "") String tipo,
                            @RequestParam(defaultValue = "") String categoria,
                            @RequestParam(defaultValue = "") String busqueda,
                            @RequestParam(defaultValue = "false") boolean continuarCompra,
                            Model model) {
        String tipoSeleccionado = tipo.toUpperCase(Locale.ROOT);
        if (!List.of("VENTA", "ALQUILER").contains(tipoSeleccionado)) {
            tipoSeleccionado = "";
        }

        String categoriaSeleccionada = categoria.toUpperCase(Locale.ROOT);
        List<String> categoriasValidas = java.util.Arrays.stream(CategoriaProducto.values())
            .map(categoriaProducto -> categoriaProducto.name())
            .toList();
        if (!categoriasValidas.contains(categoriaSeleccionada)) {
            categoriaSeleccionada = "";
        }

        String textoBusqueda = busqueda.trim();
        String consulta = textoBusqueda.toLowerCase(Locale.ROOT);
        String filtroTipo = tipoSeleccionado;
        String filtroCategoria = categoriaSeleccionada;
        List<ProductoCatalogo> productos = productoCatalogoService.listarTodos().stream()
            .filter(producto -> filtroTipo.isEmpty() || producto.getTipoCodigo().equals(filtroTipo))
            .filter(producto -> filtroCategoria.isEmpty()
                || producto.getCategoria().name().equals(filtroCategoria))
            .filter(producto -> consulta.isEmpty()
                || producto.getNombre().toLowerCase(Locale.ROOT).contains(consulta)
                || producto.getDescripcion().toLowerCase(Locale.ROOT).contains(consulta)
                || producto.getCategoria().getEtiqueta().toLowerCase(Locale.ROOT).contains(consulta))
            .toList();

        model.addAttribute("productos", productos);
        model.addAttribute("categorias", CategoriaProducto.values());
        model.addAttribute("tipoSeleccionado", tipoSeleccionado);
        model.addAttribute("categoriaSeleccionada", categoriaSeleccionada);
        model.addAttribute("busqueda", textoBusqueda);
        model.addAttribute("continuarCompra", continuarCompra);
        return "productos";
    }

    @GetMapping("/nosotros")
    public String nosotros() {
        return "nosotros";
    }
}
