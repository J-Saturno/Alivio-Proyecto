package pe.edu.utp.alivio.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import pe.edu.utp.alivio.model.CategoriaProducto;
import pe.edu.utp.alivio.model.OfertaProducto;
import pe.edu.utp.alivio.model.OfertaServicio;
import pe.edu.utp.alivio.repository.OfertaProductoRepository;
import pe.edu.utp.alivio.repository.OfertaServicioRepository;

@Configuration
public class CatalogoInicialConfig {
    @Bean
    @Order(1)
    CommandLineRunner inicializarCatalogos(OfertaProductoRepository productos,
            OfertaServicioRepository servicios) {
        return args -> {
            for (ProductoInicial producto : productosIniciales()) {
                if (productos.findByCodigo(producto.codigo()).isEmpty()) {
                    productos.save(producto.toEntity());
                }
            }
            for (ServicioInicial servicio : serviciosIniciales()) {
                if (servicios.findByNombre(servicio.nombre()).isEmpty()) {
                    servicios.save(servicio.toEntity());
                }
            }
        };
    }

    private static List<ProductoInicial> productosIniciales() {
        return List.of(
            new ProductoInicial("ALV-P001", "Silla de ruedas estándar",
                "Estructura de acero reforzado, plegable y práctica para facilitar el traslado diario.",
                CategoriaProducto.MOVILIDAD, "VENTA", "fa-wheelchair",
                monto("450.00"), null, null, null),
            new ProductoInicial("ALV-P002", "Silla de ruedas reclinable",
                "Una alternativa cómoda para permanecer sentado durante periodos prolongados.",
                CategoriaProducto.MOVILIDAD, "ALQUILER", "fa-wheelchair-move",
                null, monto("250.00"), monto("300.00"), monto("50.00")),
            new ProductoInicial("ALV-P003", "Caminador de aluminio con ruedas",
                "Ligero y ajustable para brindar mayor estabilidad durante la marcha.",
                CategoriaProducto.MOVILIDAD, "ALQUILER", "fa-person-walking",
                null, monto("250.00"), monto("300.00"), monto("50.00")),
            new ProductoInicial("ALV-P004", "Cama clínica manual",
                "Facilita los cambios de posición y el descanso durante la recuperación en casa.",
                CategoriaProducto.BIENESTAR, "ALQUILER", "fa-bed",
                null, monto("250.00"), monto("300.00"), monto("50.00")),
            new ProductoInicial("ALV-P005", "Colchón antiescaras",
                "Superficie de apoyo pensada para favorecer el confort durante el reposo.",
                CategoriaProducto.BIENESTAR, "VENTA", "fa-mattress-pillow",
                monto("450.00"), null, null, null),
            new ProductoInicial("ALV-P006", "Tensiómetro digital",
                "Equipo de uso doméstico para apoyar el control regular de la presión arterial.",
                CategoriaProducto.SALUD, "VENTA", "fa-heart-pulse",
                monto("450.00"), null, null, null),
            new ProductoInicial("ALV-P007", "Oxímetro de pulso",
                "Dispositivo portátil para consultar la saturación de oxígeno y el pulso.",
                CategoriaProducto.SALUD, "VENTA", "fa-lungs",
                monto("450.00"), null, null, null),
            new ProductoInicial("ALV-P008", "Barra de apoyo para baño",
                "Complemento de seguridad para facilitar los movimientos en el baño.",
                CategoriaProducto.PROTECCION, "VENTA", "fa-shield-heart",
                monto("450.00"), null, null, null),
            new ProductoInicial("ALV-P009", "Silla para ducha",
                "Asiento estable que brinda apoyo durante la rutina de higiene personal.",
                CategoriaProducto.PROTECCION, "VENTA", "fa-person-shelter",
                monto("450.00"), null, null, null),
            new ProductoInicial("ALV-P010", "Kit de higiene personal",
                "Artículos básicos para acompañar el cuidado y la higiene diaria.",
                CategoriaProducto.ASEO_DIARIO, "VENTA", "fa-pump-soap",
                monto("450.00"), null, null, null)
        );
    }

    private static List<ServicioInicial> serviciosIniciales() {
        return List.of(
            new ServicioInicial("Higiene y aseo personal integral",
                "Asistencia en ducha, lavado en cama, higiene bucal y cambio de ropa según la capacidad motora.",
                "CUIDADO_DOMICILIARIO", "Cuidado Domiciliario", "fa-pump-soap"),
            new ServicioInicial("Acompañamiento en trámites y consultas externas",
                "Asistencia en traslados para citas médicas, análisis fuera del hogar o actividades recreativas.",
                "CUIDADO_DOMICILIARIO", "Cuidado Domiciliario", "fa-person-walking"),
            new ServicioInicial("Vigilancia y supervisión nocturna",
                "Monitoreo durante las horas de sueño para responder a llamados y apoyar en desplazamientos.",
                "CUIDADO_DOMICILIARIO", "Cuidado Domiciliario", "fa-moon"),
            new ServicioInicial("Movilización activa y pasiva en el hogar",
                "Asistencia técnica para el traslado de la cama al sillón y caminatas de mantenimiento.",
                "REHABILITACION_FISIOTERAPIA", "Rehabilitación y Fisioterapia", "fa-wheelchair-move"),
            new ServicioInicial("Ejercicios de equilibrio y marcha",
                "Rutinas de movimiento adaptadas para apoyar la estabilidad y la autonomía en casa.",
                "REHABILITACION_FISIOTERAPIA", "Rehabilitación y Fisioterapia", "fa-person-walking"),
            new ServicioInicial("Rehabilitación durante la recuperación",
                "Apoyo en ejercicios indicados para retomar progresivamente las actividades cotidianas.",
                "REHABILITACION_FISIOTERAPIA", "Rehabilitación y Fisioterapia", "fa-dumbbell"),
            new ServicioInicial("Curación de heridas de alta y baja complejidad",
                "Atención de heridas, úlceras por presión, quemaduras y cuidado postoperatorio.",
                "ENFERMERIA_DOMICILIO", "Enfermería a Domicilio", "fa-bandage"),
            new ServicioInicial("Inyectables y tratamientos indicados",
                "Apoyo profesional para la administración de tratamientos previamente indicados.",
                "ENFERMERIA_DOMICILIO", "Enfermería a Domicilio", "fa-syringe"),
            new ServicioInicial("Control de signos vitales",
                "Seguimiento de parámetros básicos de salud según las indicaciones del equipo tratante.",
                "ENFERMERIA_DOMICILIO", "Enfermería a Domicilio", "fa-heart-pulse"),
            new ServicioInicial("Podología preventiva a domicilio",
                "Cuidado de los pies y orientación para mantener una rutina de higiene segura.",
                "PODOLOGIA_NUTRICION", "Podología y Nutrición", "fa-shoe-prints"),
            new ServicioInicial("Orientación nutricional en casa",
                "Acompañamiento para organizar hábitos de alimentación acordes a las necesidades de cada persona.",
                "PODOLOGIA_NUTRICION", "Podología y Nutrición", "fa-apple-whole")
        );
    }

    private static BigDecimal monto(String valor) {
        return new BigDecimal(valor);
    }

    private record ProductoInicial(String codigo, String nombre, String descripcion,
            CategoriaProducto categoria, String tipoCodigo, String icono, BigDecimal precio,
            BigDecimal tarifaMensual, BigDecimal garantiaReembolsable, BigDecimal envioInstalacion) {
        private OfertaProducto toEntity() {
            OfertaProducto producto = new OfertaProducto();
            producto.setCodigo(codigo);
            producto.setNombre(nombre);
            producto.setDescripcion(descripcion);
            producto.setCategoria(categoria);
            producto.setTipoCodigo(tipoCodigo);
            producto.setIcono(icono);
            producto.setPrecio(precio);
            producto.setTarifaMensual(tarifaMensual);
            producto.setGarantiaReembolsable(garantiaReembolsable);
            producto.setEnvioInstalacion(envioInstalacion);
            return producto;
        }
    }

    private record ServicioInicial(String nombre, String descripcion, String categoriaCodigo,
            String categoria, String icono) {
        private OfertaServicio toEntity() {
            OfertaServicio servicio = new OfertaServicio();
            servicio.setNombre(nombre);
            servicio.setDescripcion(descripcion);
            servicio.setCategoriaCodigo(categoriaCodigo);
            servicio.setCategoria(categoria);
            servicio.setIcono(icono);
            return servicio;
        }
    }
}
