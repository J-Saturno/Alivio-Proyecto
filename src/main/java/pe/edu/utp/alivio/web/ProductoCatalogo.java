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
