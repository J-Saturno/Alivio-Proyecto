package pe.edu.utp.alivio.web;

import java.math.BigDecimal;
import pe.edu.utp.alivio.model.CategoriaProducto;

public class ProductoCatalogo {
    private final String codigo;
    private final String nombre;
    private final String descripcion;
    private final CategoriaProducto categoria;
    private final String tipoCodigo;
    private final String icono;
    private final BigDecimal precio;
    private final BigDecimal tarifaMensual;
    private final BigDecimal garantiaReembolsable;
    private final BigDecimal envioInstalacion;

    public ProductoCatalogo(String codigo, String nombre, String descripcion, CategoriaProducto categoria,
                            String tipoCodigo, String icono, BigDecimal precio, BigDecimal tarifaMensual,
                            BigDecimal garantiaReembolsable, BigDecimal envioInstalacion) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.tipoCodigo = tipoCodigo;
        this.icono = icono;
        this.precio = precio;
        this.tarifaMensual = tarifaMensual;
        this.garantiaReembolsable = garantiaReembolsable;
        this.envioInstalacion = envioInstalacion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public CategoriaProducto getCategoria() {
        return categoria;
    }

    public String getCategoriaCodigo() {
        return categoria.name();
    }

    public String getTipoCodigo() {
        return tipoCodigo;
    }

    public String getTipo() {
        return "ALQUILER".equals(tipoCodigo) ? "Alquiler" : "Venta";
    }

    public boolean isVenta() {
        return "VENTA".equals(tipoCodigo);
    }

    public boolean isAlquiler() {
        return "ALQUILER".equals(tipoCodigo);
    }

    public String getIcono() {
        return icono;
    }

    public String getImagenUrl() {
        return switch (codigo) {
            case "ALV-P001" -> "/img/productos/silla-ruedas-estandar.jpg";
            case "ALV-P002" -> "/img/productos/silla-ruedas-reclinable.jpg";
            case "ALV-P003" -> "/img/productos/caminador-ruedas.jpg";
            case "ALV-P004" -> "/img/productos/cama-clinica.jpg";
            case "ALV-P005" -> "/img/productos/colchon-antiescaras.jpg";
            case "ALV-P006" -> "/img/productos/tensiometro-digital.jpg";
            case "ALV-P007" -> "/img/productos/oximetro-pulso.jpg";
            case "ALV-P008" -> "/img/productos/barra-apoyo-bano.jpg";
            case "ALV-P009" -> "/img/productos/silla-ducha.jpg";
            case "ALV-P010" -> "/img/productos/kit-higiene.jpg";
            default -> switch (categoria) {
                case MOVILIDAD -> "/img/categorias/movilidad.png";
                case BIENESTAR -> "/img/categorias/bienestar.png";
                case SALUD -> "/img/categorias/salud.png";
                case PROTECCION -> "/img/categorias/proteccion.png";
                case ASEO_DIARIO -> "/img/categorias/aseo.png";
            };
        };
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public BigDecimal getTarifaMensual() {
        return tarifaMensual;
    }

    public BigDecimal getGarantiaReembolsable() {
        return garantiaReembolsable;
    }

    public BigDecimal getEnvioInstalacion() {
        return envioInstalacion;
    }

    public String getPrecioTexto() {
        if (isAlquiler()) {
            return "S/ " + tarifaMensual.toPlainString() + " al mes";
        }
        return "S/ " + precio.toPlainString();
    }
}
