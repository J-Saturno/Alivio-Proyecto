package pe.edu.utp.alivio.controller;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.utp.alivio.model.Solicitud;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.service.SolicitudService;
import pe.edu.utp.alivio.service.SolicitudValidationException;
import pe.edu.utp.alivio.web.SolicitudForm;

@Controller
public class SolicitudPublicaController {
    private final SolicitudService service;
    private final CuentaPacienteRepository cuentas;

    public SolicitudPublicaController(SolicitudService service, CuentaPacienteRepository cuentas) {
        this.service = service;
        this.cuentas = cuentas;
    }

    @PostMapping("/solicitudes")
    public String registrar(@Valid @ModelAttribute SolicitudForm form, BindingResult binding,
                            RedirectAttributes redirect) {
        if (!usuarioCuentaAutenticado()) {
            return "redirect:/cuenta/ingresar?continuar=solicitud";
        }
        if (binding.hasErrors()) {
            Map<String, String> valoresRechazados = new HashMap<>();
            Map<String, String> errores = new LinkedHashMap<>();
            for (FieldError error : binding.getFieldErrors()) {
                if (error.isBindingFailure() && error.getRejectedValue() != null) {
                    valoresRechazados.put(error.getField(), error.getRejectedValue().toString());
                }
                errores.putIfAbsent(error.getField(), error.isBindingFailure()
                    ? mensajeCampo(error.getField()) : error.getDefaultMessage());
            }
            mostrarErrores(redirect, form, errores, valoresRechazados);
            return "redirect:/";
        }
        try {
            CuentaPaciente cuenta = obtenerCuentaPaciente();
            var registro = service.crearConSeguimiento(form.toSolicitud(), cuenta);
            Solicitud creada = registro.solicitud();
            redirect.addFlashAttribute("solicitudCreada", creada.getCodigo());
            redirect.addFlashAttribute("enlaceSeguimiento", "/seguimiento/" + registro.token());
            if (cuenta != null) {
                redirect.addFlashAttribute("seguimientoEnCuenta", true);
            }
        } catch (SolicitudValidationException error) {
            mostrarErrores(redirect, form, error.getErrores(), Map.of());
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("errorSolicitud", "No pudimos registrar la solicitud. Revisa los datos e inténtalo de nuevo.");
            redirect.addFlashAttribute("formAnterior", form);
        }
        return "redirect:/";
    }

    private CuentaPaciente obtenerCuentaPaciente() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return cuentas.findByUsername(authentication.getName())
            .orElseThrow(() -> new IllegalStateException(
                "No se encontró la cuenta autenticada para asociar el seguimiento."));
    }

    private boolean usuarioCuentaAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated()
            && authentication.getAuthorities().stream().anyMatch(authority ->
                authority.getAuthority().equals("ROLE_PACIENTE")
                    || authority.getAuthority().equals("ROLE_CUIDADOR"));
    }

    private void mostrarErrores(RedirectAttributes redirect, SolicitudForm form,
                               Map<String, String> errores, Map<String, String> valoresRechazados) {
        redirect.addFlashAttribute("errorSolicitud", "Revisa los datos ingresados e inténtalo de nuevo");
        redirect.addFlashAttribute("formAnterior", form);
        redirect.addFlashAttribute("erroresSolicitud", errores);
        redirect.addFlashAttribute("valoresRechazados", valoresRechazados);
        boolean primerPaso = errores.keySet().stream().anyMatch(campo ->
            campo.equals("nombreContacto") || campo.equals("telefonoContacto")
                || campo.equals("nombrePaciente") || campo.equals("edadPaciente")
                || campo.equals("tipoServicio"));
        redirect.addFlashAttribute("pasoErrorSolicitud", primerPaso ? 0 : 1);
    }

    private String mensajeCampo(String campo) {
        return switch (campo) {
            case "edadPaciente" -> "Ingresa una edad válida entre 0 y 120, o deja el campo vacío.";
            case "tipoServicio" -> "Selecciona uno de los servicios disponibles.";
            case "fechaRequerida" -> "Ingresa una fecha válida en formato AAAA-MM-DD.";
            case "turno" -> "Selecciona un turno válido.";
            case "telefonoContacto" -> "Ingresa un celular de nueve dígitos que empiece con 9.";
            case "nombreContacto" -> "Indica el nombre de contacto.";
            case "nombrePaciente" -> "Indica el nombre del paciente.";
            case "distrito" -> "Indica el distrito de atención.";
            case "descripcion" -> "Describe brevemente la necesidad de atención.";
            default -> "Revisa este campo.";
        };
    }
}
