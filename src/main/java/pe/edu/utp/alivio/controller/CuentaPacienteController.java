package pe.edu.utp.alivio.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.TipoRegistroCuenta;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.service.CuentaRegistroOcultoService;
import pe.edu.utp.alivio.service.PedidoCompraService;
import pe.edu.utp.alivio.service.SeguimientoService;
import pe.edu.utp.alivio.service.SolicitudAlquilerService;
import pe.edu.utp.alivio.validacion.Textos;
import pe.edu.utp.alivio.web.SeguimientoVinculoForm;

@Controller
public class CuentaPacienteController {
    private final CuentaPacienteRepository cuentas;
    private final PasswordEncoder passwordEncoder;
    private final SeguimientoService seguimiento;
    private final PedidoCompraService pedidos;
    private final SolicitudAlquilerService alquileres;
    private final CuentaRegistroOcultoService registrosOcultos;

    public CuentaPacienteController(CuentaPacienteRepository cuentas, PasswordEncoder passwordEncoder,
            SeguimientoService seguimiento, PedidoCompraService pedidos, SolicitudAlquilerService alquileres,
            CuentaRegistroOcultoService registrosOcultos) {
        this.cuentas = cuentas;
        this.passwordEncoder = passwordEncoder;
        this.seguimiento = seguimiento;
        this.pedidos = pedidos;
        this.alquileres = alquileres;
        this.registrosOcultos = registrosOcultos;
    }

    @InitBinder("cuenta")
    public void protegerRegistro(WebDataBinder binder) {
        binder.setDisallowedFields("id", "rol", "activo");
    }

    @GetMapping("/cuenta/ingresar")
    public String ingresar(@RequestParam(defaultValue = "") String continuar, HttpSession session, Model model) {
        model.addAttribute("continuarAlquiler", "alquiler".equals(continuar));
        if ("solicitud".equals(continuar)) {
            session.setAttribute("continuarSolicitud", System.currentTimeMillis());
        }
        if ("compra".equals(continuar)) {
            session.setAttribute("continuarCompra", System.currentTimeMillis());
        }
        Object momentoContinuar = session.getAttribute("continuarSolicitud");
        boolean continuarSolicitud = momentoContinuar instanceof Long momento
            && System.currentTimeMillis() - momento < 15 * 60 * 1000;
        if (!continuarSolicitud) {
            session.removeAttribute("continuarSolicitud");
        }
        model.addAttribute("continuarSolicitud", continuarSolicitud);
        Object momentoCompra = session.getAttribute("continuarCompra");
        boolean continuarCompra = momentoCompra instanceof Long momento
            && System.currentTimeMillis() - momento < 15 * 60 * 1000;
        if (!continuarCompra) {
            session.removeAttribute("continuarCompra");
        }
        model.addAttribute("continuarCompra", continuarCompra);
        return "cuenta/ingresar";
    }

    @GetMapping("/cuenta/registro")
    public String registro(Model model) {
        if (!model.containsAttribute("cuenta")) model.addAttribute("cuenta", new CuentaPaciente());
        return "cuenta/registro";
    }

    @PostMapping("/cuenta/registro")
    public String crear(@Valid @ModelAttribute("cuenta") CuentaPaciente cuenta,
                        BindingResult binding,
                        RedirectAttributes redirect) {
        cuenta.setNombreCompleto(Textos.linea(cuenta.getNombreCompleto()));
        cuenta.setUsername(Textos.linea(cuenta.getUsername()));
        cuenta.setEmail(Textos.linea(cuenta.getEmail()));
        if (!Textos.nombreValido(cuenta.getNombreCompleto())) {
            binding.rejectValue("nombreCompleto", "nombre.invalido",
                "Ingresa un nombre válido con letras");
        }
        if (cuenta.getUsername() != null
                && !cuenta.getUsername().matches("[A-Za-z0-9._-]{3,50}")) {
            binding.rejectValue("username", "usuario.invalido",
                "El usuario debe tener entre 3 y 50 caracteres y usar letras, números, punto, guion o guion bajo");
        }
        if (cuenta.getUsername() != null && cuentas.existsByUsername(cuenta.getUsername())) {
            binding.rejectValue("username", "usuario.duplicado", "Este usuario ya está registrado");
        }
        cuenta.setRol("PACIENTE");
        if (binding.hasErrors()) return "cuenta/registro";
        cuenta.setPassword(passwordEncoder.encode(cuenta.getPassword()));
        cuenta.setActivo(true);
        cuentas.save(cuenta);
        redirect.addFlashAttribute("mensaje", "Cuenta creada. Ya puedes iniciar sesión.");
        return "redirect:/cuenta/ingresar";
    }

    @GetMapping("/paciente/inicio")
    public String inicio(HttpSession session, Model model, Principal principal) {
        Object mensajeInicioSesion = session.getAttribute("mensajeInicioSesion");
        if (mensajeInicioSesion != null) {
            model.addAttribute("mensajeInicioSesion", mensajeInicioSesion);
            session.removeAttribute("mensajeInicioSesion");
        }
        String username = principal.getName();
        Set<String> ocultos = registrosOcultos.listarClavesOcultas(username);
        model.addAttribute("seguimientos", seguimiento.listarParaCuenta(username).stream()
            .filter(registro -> !ocultos.contains(TipoRegistroCuenta.SEGUIMIENTO.clave(registro.codigo())))
            .toList());
        model.addAttribute("pedidos", pedidos.listarParaCuenta(username).stream()
            .filter(registro -> !ocultos.contains(TipoRegistroCuenta.PEDIDO.clave(registro.getCodigo())))
            .toList());
        model.addAttribute("alquileres", alquileres.listarParaCuenta(username).stream()
            .filter(registro -> !ocultos.contains(TipoRegistroCuenta.ALQUILER.clave(registro.getCodigo())))
            .toList());
        if (!model.containsAttribute("seguimientoForm")) {
            model.addAttribute("seguimientoForm", new SeguimientoVinculoForm());
        }
        return "cuenta/inicio";
    }

    @GetMapping("/paciente/seguimiento/{codigo}")
    public String verSeguimiento(@PathVariable String codigo, Principal principal, Model model,
            HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("X-Robots-Tag", "noindex, nofollow");
        seguimiento.consultarParaCuenta(principal.getName(), codigo)
            .ifPresentOrElse(
                resumen -> model.addAttribute("resumen", resumen),
                () -> response.setStatus(HttpServletResponse.SC_NOT_FOUND));
        return "seguimiento";
    }

    @PostMapping("/paciente/seguimiento/vincular")
    public String vincularSeguimiento(@Valid @ModelAttribute("seguimientoForm") SeguimientoVinculoForm form,
            BindingResult binding, Principal principal,
            RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            redirect.addFlashAttribute("seguimientoForm", form);
            redirect.addFlashAttribute(BindingResult.MODEL_KEY_PREFIX + "seguimientoForm", binding);
            redirect.addFlashAttribute("errorSeguimiento", binding.getFieldError().getDefaultMessage());
            return "redirect:/paciente/inicio";
        }
        try {
            seguimiento.vincularAcuenta(form.getEnlaceSeguimiento(), principal.getName());
            redirect.addFlashAttribute("mensajeSeguimiento", "Seguimiento agregado a Mi cuidado.");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("errorSeguimiento", error.getMessage());
            redirect.addFlashAttribute("seguimientoForm", form);
        }
        return "redirect:/paciente/inicio";
    }

    @PostMapping("/paciente/registros/ocultar")
    public String ocultarRegistro(@RequestParam TipoRegistroCuenta tipo, @RequestParam String codigo,
            Principal principal, RedirectAttributes redirect) {
        try {
            registrosOcultos.ocultar(principal.getName(), tipo, codigo);
            redirect.addFlashAttribute("mensajeRegistroOculto",
                "Se quitó de Mi espacio. El registro seguirá disponible para el equipo de Alivio.");
        } catch (IllegalArgumentException error) {
            redirect.addFlashAttribute("errorRegistroOculto", error.getMessage());
        }
        return "redirect:/paciente/inicio";
    }
}
