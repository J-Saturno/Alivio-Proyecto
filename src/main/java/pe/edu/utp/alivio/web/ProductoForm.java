package pe.edu.utp.alivio.web;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pe.edu.utp.alivio.model.CategoriaProducto;
import pe.edu.utp.alivio.model.Producto;
import pe.edu.utp.alivio.validacion.Textos;

public class ProductoForm {
    @NotBlank(message = "Indica el nombre del producto")
    @Size(max = 100, message = "El nombre debe tener como máximo 100 caracteres")
    private String nombre;

    @Size(max = 1000, message = "La descripción debe tener como máximo 1000 caracteres")
    private String descripcion;

    @NotNull(message = "Ingresa una URL de imagen válida que comience con http:// o https://")
    @Size(max = 500, message = "La URL debe tener como máximo 500 caracteres")
    @Pattern(regexp = "(?i)^https?://[^\\s]+$", message = "Ingresa una URL de imagen válida que comience con http:// o https://")
    private String imagenUrl;

    @NotNull(message = "Indica el precio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
    @Digits(integer = 8, fraction = 2, message = "El precio admite hasta 8 cifras enteras y 2 decimales")
    private BigDecimal precio;

    @NotNull(message = "Indica el stock")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Max(value = 999999, message = "El stock no puede superar 999999 unidades")
    private Integer stock;

    @NotNull(message = "Selecciona una categoría")
    private CategoriaProducto categoria;

    private LocalDate fechaVencimiento;

    public Producto toProducto() {
        Producto producto = new Producto();
        producto.setNombre(Textos.linea(nombre));
        producto.setDescripcion(descripcion == null ? null : descripcion.trim());
        producto.setImagenUrl(imagenUrl == null ? null : imagenUrl.trim());
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setCategoria(categoria);
        producto.setFechaVencimiento(fechaVencimiento);
        return producto;
    }

    public static ProductoForm from(Producto producto) {
        ProductoForm form = new ProductoForm();
        form.setNombre(producto.getNombre());
        form.setDescripcion(producto.getDescripcion());
        form.setImagenUrl(producto.getImagenUrl());
        form.setPrecio(producto.getPrecio());
        form.setStock(producto.getStock());
        form.setCategoria(producto.getCategoria());
        form.setFechaVencimiento(producto.getFechaVencimiento());
        return form;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Textos.linea(nombre);
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl == null ? null : imagenUrl.trim();
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public CategoriaProducto getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaProducto categoria) {
        this.categoria = categoria;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }
}
