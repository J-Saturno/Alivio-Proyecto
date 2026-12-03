package pe.edu.utp.alivio.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.alivio.model.TipoProfesional;
import pe.edu.utp.alivio.model.TipoServicio;
import pe.edu.utp.alivio.service.PostulacionService;
import pe.edu.utp.alivio.web.NotaRevisionForm;
import pe.edu.utp.alivio.web.PostulacionEdicionForm;

@Controller
@RequestMapping("/admin/postulaciones")
public class AdminPostulacionController {
    private final PostulacionService service;

    public AdminPostulacionController(PostulacionService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("postulaciones", service.listar());
        model.addAttribute("tiposProfesional", TipoProfesional.values());
        model.addAttribute("especialidadesPostulacion", TipoServicio.values());
        if (!model.containsAttribute("revisionForm")) {
            model.addAttribute("revisionForm", new NotaRevisionForm());
        }
        if (!model.containsAttribute("postulacionEdicionForm")) {
            model.addAttribute("postulacionEdicionForm", new PostulacionEdicionForm());
        }
        if (!model.containsAttribute("mostrarModalRevision")) {
            model.addAttribute("mostrarModalRevision", false);
        }
        if (!model.containsAttribute("mostrarModalEdicionPostulacion")) {
            model.addAttribute("mostrarModalEdicionPostulacion", false);
        }
        return "admin/postulaciones";
    }

    @GetMapping("/{id}/cv")
    public ResponseEntity<byte[]> descargarCv(@PathVariable Long id) {
        byte[] contenido = service.buscar(id).getCvPdf();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"cv-postulacion-" + id + ".pdf\"")
            .header("X-Content-Type-Options", "nosniff")
            .contentType(MediaType.APPLICATION_PDF)
            .body(contenido);
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
            @Valid @ModelAttribute("postulacionEdicionForm") PostulacionEdicionForm form,
            BindingResult binding, Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            return mostrarErrorEdicion(id, model, redirect);
        }
        try {
            service.editar(id, form.toPostulacion(), form.getNotaRevision());
            redirect.addFlashAttribute("mensaje", "Postulación actualizada correctamente.");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/admin/postulaciones";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.eliminar(id);
            redirect.addFlashAttribute("mensaje",
                "Postulación eliminada. Si tenía una profesional asociada, se conservó.");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
        }
        return "redirect:/admin/postulaciones";
    }

    @PostMapping("/{id}/aceptar")
    public String aceptar(@PathVariable Long id,
            @Valid @ModelAttribute("revisionForm") NotaRevisionForm form, BindingResult binding,
            Model model, RedirectAttributes redirect) {
        if (!binding.hasErrors()) {
            try {
                service.aceptar(id, form.getNotaRevision());
                redirect.addFlashAttribute("mensaje", "Postulación aceptada. Contacta a la profesional por llamada o mensaje antes de coordinar su disponibilidad.");
            } catch (IllegalArgumentException error) {
                redirect.addFlashAttribute("error", error.getMessage());
                return "redirect:/admin/postulaciones";
            }
        }
        if (binding.hasErrors()) return mostrarErrorRevision(id, "aceptar", model, redirect);
        return "redirect:/admin/postulaciones";
    }

    @PostMapping("/{id}/rechazar")
    public String rechazar(@PathVariable Long id,
            @Valid @ModelAttribute("revisionForm") NotaRevisionForm form, BindingResult binding,
            Model model, RedirectAttributes redirect) {
        if (!binding.hasErrors()) {
            try {
                service.rechazar(id, form.getNotaRevision());
                redirect.addFlashAttribute("mensaje", "Postulación rechazada. Comunica la decisión por llamada o mensaje.");
            } catch (IllegalArgumentException error) {
                redirect.addFlashAttribute("error", error.getMessage());
                return "redirect:/admin/postulaciones";
            }
        }
        if (binding.hasErrors()) return mostrarErrorRevision(id, "rechazar", model, redirect);
        return "redirect:/admin/postulaciones";
    }

    private String mostrarErrorRevision(Long id, String accion, Model model, RedirectAttributes redirect) {
        if (service.listar().stream().noneMatch(postulacion -> postulacion.getId().equals(id))) {
            redirect.addFlashAttribute("error", "Postulación no encontrada");
            return "redirect:/admin/postulaciones";
        }
        model.addAttribute("mostrarModalRevision", true);
        model.addAttribute("idRevision", id);
        model.addAttribute("accionRevision", accion);
        model.addAttribute("nombreRevision", service.buscar(id).getNombreCompleto());
        return listar(model);
    }

    private String mostrarErrorEdicion(Long id, Model model, RedirectAttributes redirect) {
        try {
            service.buscar(id);
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("error", error.getMessage());
            return "redirect:/admin/postulaciones";
        }
        model.addAttribute("mostrarModalEdicionPostulacion", true);
        model.addAttribute("idEdicionPostulacion", id);
        return listar(model);
    }
}
