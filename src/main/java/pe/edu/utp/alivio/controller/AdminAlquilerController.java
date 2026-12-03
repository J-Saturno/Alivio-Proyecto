package pe.edu.utp.alivio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import pe.edu.utp.alivio.model.EstadoSolicitudAlquiler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.alivio.repository.SolicitudAlquilerRepository;
import pe.edu.utp.alivio.service.ProductoCatalogoService;
import pe.edu.utp.alivio.service.SolicitudAlquilerService;
import pe.edu.utp.alivio.web.SolicitudAlquilerForm;

@Controller
@RequestMapping("/admin/alquileres")
public class AdminAlquilerController {
    private final SolicitudAlquilerRepository solicitudAlquilerRepository;
    private final SolicitudAlquilerService solicitudAlquilerService;
    private final ProductoCatalogoService productoCatalogoService;

    public AdminAlquilerController(SolicitudAlquilerRepository solicitudAlquilerRepository,
            SolicitudAlquilerService solicitudAlquilerService, ProductoCatalogoService productoCatalogoService) {
        this.solicitudAlquilerRepository = solicitudAlquilerRepository;
        this.solicitudAlquilerService = solicitudAlquilerService;
        this.productoCatalogoService = productoCatalogoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("solicitudes", solicitudAlquilerRepository.findAllByOrderByFechaSolicitudDesc());
        model.addAttribute("estadosAlquiler", EstadoSolicitudAlquiler.values());
        model.addAttribute("productosAlquiler", productoCatalogoService.listarTodos().stream()
            .filter(producto -> producto.isAlquiler()).toList());
        Object idEdicion = model.getAttribute("idEdicion");
        if (idEdicion instanceof Long id) {
            solicitudAlquilerRepository.findById(id)
                .ifPresent(solicitud -> model.addAttribute("estadoEdicion", solicitud.getEstado()));
        }
        if (!model.containsAttribute("solicitudAlquilerForm")) {
            model.addAttribute("solicitudAlquilerForm", new SolicitudAlquilerForm());
        }
        if (!model.containsAttribute("mostrarModalEdicion")) {
            model.addAttribute("mostrarModalEdicion", false);
        }
        return "admin/alquileres";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        var solicitud = solicitudAlquilerRepository.findById(id);
        if (solicitud.isEmpty()) {
            redirect.addFlashAttribute("error", "Solicitud de alquiler no encontrada.");
            return "redirect:/admin/alquileres";
        }
        model.addAttribute("solicitud", solicitud.get());
        return "admin/alquiler-detalle";
    }

    @GetMapping("/{id}/eliminar")
    public String confirmarEliminacion(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        var solicitud = solicitudAlquilerRepository.findById(id);
        if (solicitud.isEmpty()) {
            redirect.addFlashAttribute("error", "Solicitud de alquiler no encontrada.");
            return "redirect:/admin/alquileres";
        }
        model.addAttribute("titulo", "Eliminar solicitud de alquiler " + solicitud.get().getCodigo());
        model.addAttribute("detalle",
            "Se eliminará la solicitud de " + solicitud.get().getNombreContacto()
                + " para alquilar " + solicitud.get().getProductoNombre() + ".");
        model.addAttribute("postAction", "/admin/alquileres/" + id + "/eliminar");
        model.addAttribute("volver", "/admin/alquileres");
        return "admin/confirmar-eliminacion";
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
            @Valid @ModelAttribute("solicitudAlquilerForm") SolicitudAlquilerForm form,
            BindingResult binding, Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("mostrarModalEdicion", true);
            model.addAttribute("idEdicion", id);
            return listar(model);
        }
        try {
            solicitudAlquilerService.actualizar(id, form);
            redirect.addFlashAttribute("mensaje", "Solicitud de alquiler actualizada.");
        } catch (IllegalArgumentException error) {
            binding.reject("solicitudAlquiler", error.getMessage());
            model.addAttribute("mostrarModalEdicion", true);
            model.addAttribute("idEdicion", id);
            return listar(model);
        }
        return "redirect:/admin/alquileres";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam EstadoSolicitudAlquiler estado,
            RedirectAttributes redirect) {
        try {
            solicitudAlquilerService.cambiarEstado(id, estado);
            redirect.addFlashAttribute("mensaje",
                "Estado actualizado. El usuario ya puede verlo en Mi espacio.");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/admin/alquileres";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        var solicitud = solicitudAlquilerRepository.findById(id);
        if (solicitud.isEmpty()) {
            redirect.addFlashAttribute("error", "Solicitud de alquiler no encontrada.");
            return "redirect:/admin/alquileres";
        }
        solicitudAlquilerRepository.delete(solicitud.get());
        redirect.addFlashAttribute("mensaje", "Solicitud de alquiler " + solicitud.get().getCodigo() + " eliminada.");
        return "redirect:/admin/alquileres";
    }
}
