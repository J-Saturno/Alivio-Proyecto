package pe.edu.utp.alivio.controller;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.edu.utp.alivio.service.ServicioCatalogoService;
import pe.edu.utp.alivio.service.ServicioCatalogoService.ServicioCatalogo;

@Controller
public class ServicioPublicoController {
    private final ServicioCatalogoService catalogo;

    public ServicioPublicoController(ServicioCatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/servicios")
    public String servicios(@RequestParam(defaultValue = "") String categoria,
                            @RequestParam(defaultValue = "") String busqueda,
                            Model model) {
        String categoriaSeleccionada = categoria.toUpperCase(Locale.ROOT);
        List<String> codigosCategoria = catalogo.listarCategorias().stream()
            .map(filtroServicio -> filtroServicio.getCodigo())
            .toList();
        if (!codigosCategoria.contains(categoriaSeleccionada)) {
            categoriaSeleccionada = "";
        }

        String textoBusqueda = busqueda.trim();
        String consulta = textoBusqueda.toLowerCase(Locale.ROOT);
        String filtroCategoria = categoriaSeleccionada;
        List<ServicioCatalogo> resultados = catalogo.listarTodos().stream()
            .filter(servicio -> filtroCategoria.isEmpty()
                || servicio.getCategoriaCodigo().equals(filtroCategoria))
            .filter(servicio -> consulta.isEmpty()
                || servicio.getNombre().toLowerCase(Locale.ROOT).contains(consulta)
                || servicio.getDescripcion().toLowerCase(Locale.ROOT).contains(consulta)
                || servicio.getCategoria().toLowerCase(Locale.ROOT).contains(consulta))
            .toList();

        model.addAttribute("servicios", resultados);
        model.addAttribute("categoriasServicio", catalogo.listarCategorias());
        model.addAttribute("costoReferencial", catalogo.costoReferencialPorTurno());
        model.addAttribute("categoriaSeleccionada", categoriaSeleccionada);
        model.addAttribute("busqueda", textoBusqueda);
        return "servicios";
    }

}
