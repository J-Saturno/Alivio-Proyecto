package pe.edu.utp.alivio.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos_compra")
public class PedidoCompra {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "pedido_compra_seq")
    @SequenceGenerator(name = "pedido_compra_seq", sequenceName = "pedido_compra_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private CuentaPaciente cuenta;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(nullable = false, length = 30)
    private String estado = "PENDIENTE";

    @Column(nullable = false)
    private LocalDateTime fechaPedido;

    @Column(length = 100)
    private String nombreContacto;

    @Column(length = 100)
    private String correoContacto;

    @Column(length = 9)
    private String telefonoContacto;

    @Column(length = 80)
    private String distrito;

    @Column(length = 250)
    private String direccionEntrega;

    @Column(length = 150)
    private String indicaciones;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedidoCompra> items = new ArrayList<>();

    @PrePersist
    void alCrear() {
        if (fechaPedido == null) fechaPedido = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getCodigo() { return id == null ? null : "COM-%04d".formatted(id); }
    public CuentaPaciente getCuenta() { return cuenta; }
    public void setCuenta(CuentaPaciente cuenta) { this.cuenta = cuenta; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getEstadoEtiqueta() { return EstadoPedidoCompra.desde(estado).getEtiqueta(); }
    public String getEstadoClaseBadge() { return EstadoPedidoCompra.desde(estado).getClaseBadge(); }
    public LocalDateTime getFechaPedido() { return fechaPedido; }
    public String getNombreContacto() { return nombreContacto; }
    public void setNombreContacto(String nombreContacto) { this.nombreContacto = nombreContacto; }
    public String getCorreoContacto() { return correoContacto; }
    public void setCorreoContacto(String correoContacto) { this.correoContacto = correoContacto; }
    public String getTelefonoContacto() { return telefonoContacto; }
    public void setTelefonoContacto(String telefonoContacto) { this.telefonoContacto = telefonoContacto; }
    public String getDistrito() { return distrito; }
    public void setDistrito(String distrito) { this.distrito = distrito; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public void setDireccionEntrega(String direccionEntrega) { this.direccionEntrega = direccionEntrega; }
    public String getIndicaciones() { return indicaciones; }
    public void setIndicaciones(String indicaciones) { this.indicaciones = indicaciones; }
    public List<ItemPedidoCompra> getItems() { return items; }

    public void agregarItem(ItemPedidoCompra item) {
        item.setPedido(this);
        items.add(item);
    }
}
