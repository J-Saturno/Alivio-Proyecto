package pe.edu.utp.alivio.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pe.edu.utp.alivio.model.CuentaPaciente;
import pe.edu.utp.alivio.model.OrigenSolicitud;
import pe.edu.utp.alivio.model.Solicitud;
import pe.edu.utp.alivio.model.TipoServicio;
import pe.edu.utp.alivio.model.TurnoAtencion;
import pe.edu.utp.alivio.repository.CuentaPacienteRepository;
import pe.edu.utp.alivio.web.ReservaServicioForm;
import pe.edu.utp.alivio.service.ServicioCatalogoService.ServicioCatalogo;

@Service
public class ReservaServicioService {
    private final ServicioCatalogoService catalogo;
    private final SolicitudService solicitudService;
    private final CuentaPacienteRepository cuentas;

    public ReservaServicioService(ServicioCatalogoService catalogo, SolicitudService solicitudService,
                                  CuentaPacienteRepository cuentas) {
        this.catalogo = catalogo;
        this.solicitudService = solicitudService;
        this.cuentas = cuentas;
    }

    public SolicitudService.RegistroSolicitud crear(ReservaServicioForm form) {
        ServicioCatalogo servicio = catalogo.buscarPorNombre(form.getServicioNombre())
            .orElseThrow(() -> new IllegalArgumentException("El servicio seleccionado no está disponible."));

        Solicitud solicitud = new Solicitud();
        solicitud.setOrigen(OrigenSolicitud.RESERVA_SERVICIO);
        solicitud.setServicioSolicitado(servicio.getNombre());
        solicitud.setNombreContacto(form.getNombreCompleto());
        solicitud.setTelefonoContacto(form.getTelefono());
        solicitud.setNombrePaciente(form.getNombreCompleto());
        solicitud.setTipoServicio(tipoSolicitud(servicio));
        solicitud.setDistrito(form.getDistrito());
        solicitud.setFechaRequerida(form.getFechaInicio());
        solicitud.setTurno("DIA".equals(form.getTurno()) ? TurnoAtencion.DOCE_HORAS : TurnoAtencion.NOCHE);
        solicitud.setDescripcion(descripcionSolicitud(servicio, form));

        CuentaPaciente cuenta = obtenerCuentaPaciente();
        return solicitudService.crearConSeguimiento(solicitud, cuenta);
    }

    private TipoServicio tipoSolicitud(ServicioCatalogo servicio) {
        return switch (servicio.getCategoriaCodigo()) {
            case "CUIDADO_DOMICILIARIO" ->
                servicio.getNombre().startsWith("Acompañamiento")
                    ? TipoServicio.ACOMPANAMIENTO_DOMICILIARIO
                    : TipoServicio.ADULTO_MAYOR;
            case "ENFERMERIA_DOMICILIO" ->
                servicio.getNombre().startsWith("Inyectables")
                    ? TipoServicio.INYECTABLES_TRATAMIENTOS
                    : TipoServicio.CURACIONES_POSTOPERATORIO;
            default -> TipoServicio.ACOMPANAMIENTO_DOMICILIARIO;
        };
    }

    private String descripcionSolicitud(ServicioCatalogo servicio, ReservaServicioForm form) {
        String profesional = "AUTOMATICA".equals(form.getProfesionalPreferido())
            ? "Asignación automática"
            : "Contactar antes de asignar";
        String frecuencia = switch (form.getFrecuencia()) {
            case "DIARIA" -> "Todos los días";
            case "LUNES_A_VIERNES" -> "De lunes a viernes";
            case "FINES_DE_SEMANA" -> "Fines de semana";
            default -> "Una vez";
        };
        String turno = "DIA".equals(form.getTurno())
            ? "Día (7:00 am - 7:00 pm)"
            : "Noche (7:00 pm - 7:00 am)";
        String detalles = "Servicio: " + servicio.getNombre()
            + ". Frecuencia: " + frecuencia
            + ". Modalidad: " + turno
            + ". Profesional: " + profesional
            + ". Costo estimado por turno: S/ " + catalogo.costoReferencialPorTurno().toPlainString() + ".";
        if (form.getObservaciones() != null && !form.getObservaciones().isBlank()) {
            detalles += " Observaciones: " + form.getObservaciones();
        }
        return detalles;
    }

    private CuentaPaciente obtenerCuentaPaciente() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getAuthorities().stream().noneMatch(authority ->
                    authority.getAuthority().equals("ROLE_PACIENTE")
                        || authority.getAuthority().equals("ROLE_CUIDADOR"))) {
            return null;
        }
        return cuentas.findByUsername(authentication.getName())
            .orElseThrow(() -> new IllegalStateException(
                "No se encontró la cuenta autenticada para asociar el seguimiento."));
    }
}
