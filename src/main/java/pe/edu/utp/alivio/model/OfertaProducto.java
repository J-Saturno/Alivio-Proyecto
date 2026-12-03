package pe.edu.utp.alivio.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "catalogo_productos")
public class OfertaProducto {
    @Id
    @Column(nullable = false, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CategoriaProducto categoria;

    @Column(name = "tipo_codigo", nullable = false, length = 20)
    private String tipoCodigo;

    @Column(nullable = false, length = 60)
    private String icono;

    @Column(precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "tarifa_mensual", precision = 10, scale = 2)
    private BigDecimal tarifaMensual;

    @Column(name = "garantia_reembolsable", precision = 10, scale = 2)
    private BigDecimal garantiaReembolsable;

    @Column(name = "envio_instalacion", precision = 10, scale = 2)
    private BigDecimal envioInstalacion;

    public OfertaProducto() {
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public CategoriaProducto getCategoria() { return categoria; }
    public void setCategoria(CategoriaProducto categoria) { this.categoria = categoria; }
    public String getTipoCodigo() { return tipoCodigo; }
    public void setTipoCodigo(String tipoCodigo) { this.tipoCodigo = tipoCodigo; }
    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public BigDecimal getTarifaMensual() { return tarifaMensual; }
    public void setTarifaMensual(BigDecimal tarifaMensual) { this.tarifaMensual = tarifaMensual; }
    public BigDecimal getGarantiaReembolsable() { return garantiaReembolsable; }
    public void setGarantiaReembolsable(BigDecimal garantiaReembolsable) {
        this.garantiaReembolsable = garantiaReembolsable;
    }
    public BigDecimal getEnvioInstalacion() { return envioInstalacion; }
    public void setEnvioInstalacion(BigDecimal envioInstalacion) { this.envioInstalacion = envioInstalacion; }
}
