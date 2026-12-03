package pe.edu.utp.alivio.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.alivio.model.EstadoSolicitud;
import pe.edu.utp.alivio.model.OrigenSolicitud;
import pe.edu.utp.alivio.model.Solicitud;
import pe.edu.utp.alivio.service.SolicitudService;
import pe.edu.utp.alivio.web.SolicitudForm;
import pe.edu.utp.alivio.model.TipoServicio;
import pe.edu.utp.alivio.model.TurnoAtencion;

@Controller
@RequestMapping("/admin/servicios")
public class AdminReservaServicioController {
    private final SolicitudService solicitudService;

    public AdminReservaServicioController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("reservas", solicitudService.listarReservasServicio());
        model.addAttribute("tiposServicio", TipoServicio.values());
        model.addAttribute("turnos", TurnoAtencion.values());
        if (!model.containsAttribute("solicitudForm")) {
            model.addAttribute("solicitudForm", new SolicitudForm());
        }
        if (!model.containsAttribute("mostrarModalEdicion")) {
            model.addAttribute("mostrarModalEdicion", false);
        }
        return "admin/reservas-servicios";
    }

    @GetMapping("/{codigo}")
    public String ver(@PathVariable String codigo, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("reserva", buscarReserva(codigo));
            return "admin/reserva-servicio-detalle";
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", "Reserva de servicio no encontrada.");
            return "redirect:/admin/servicios";
        }
    }

    @GetMapping("/{codigo}/eliminar")
    public String confirmarEliminacion(@PathVariable String codigo, Model model, RedirectAttributes redirect) {
        Solicitud reserva;
        try {
            reserva = buscarReserva(codigo);
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", "Reserva de servicio no encontrada.");
            return "redirect:/admin/servicios";
        }
        if (reserva.getEstado() != EstadoSolicitud.PENDIENTE
                && reserva.getEstado() != EstadoSolicitud.CANCELADA) {
            redirect.addFlashAttribute("error",
                "Solo se pueden eliminar reservas pendientes o canceladas.");
            return "redirect:/admin/servicios";
        }
        model.addAttribute("titulo", "Eliminar reserva de servicio " + reserva.getCodigo());
        model.addAttribute("detalle",
            "Se eliminará la reserva de " + reserva.getNombreContacto()
                + " para " + reserva.getServicioSolicitado() + ".");
        model.addAttribute("postAction", "/admin/servicios/" + codigo + "/eliminar");
        model.addAttribute("volver", "/admin/servicios");
        return "admin/confirmar-eliminacion";
    }

    @PostMapping("/{codigo}/eliminar")
    public String eliminar(@PathVariable String codigo, RedirectAttributes redirect) {
        try {
            buscarReserva(codigo);
            solicitudService.eliminar(codigo);
            redirect.addFlashAttribute("mensaje", "Reserva de servicio " + codigo + " eliminada.");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/admin/servicios";
    }

    @PostMapping("/{codigo}/editar")
    public String editar(@PathVariable String codigo,
            @Valid @ModelAttribute("solicitudForm") SolicitudForm form,
            BindingResult binding, Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("mostrarModalEdicion", true);
            model.addAttribute("codigoEdicion", codigo);
            return listar(model);
        }
        try {
            buscarReserva(codigo);
            solicitudService.actualizar(codigo, form.toSolicitud());
            redirect.addFlashAttribute("mensaje", "Reserva de servicio " + codigo + " actualizada.");
        } catch (IllegalArgumentException error) {
            binding.reject("solicitud", error.getMessage());
            model.addAttribute("mostrarModalEdicion", true);
            model.addAttribute("codigoEdicion", codigo);
            return listar(model);
        }
        return "redirect:/admin/servicios";
    }

    private Solicitud buscarReserva(String codigo) {
        Solicitud solicitud = solicitudService.buscarPorCodigo(codigo);
        if (solicitud.getOrigen() != OrigenSolicitud.RESERVA_SERVICIO) {
            throw new IllegalArgumentException("Reserva de servicio no encontrada.");
        }
        return solicitud;
    }
}
