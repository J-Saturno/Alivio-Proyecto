package pe.edu.utp.alivio.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "solicitudes_alquiler")
public class SolicitudAlquiler {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "solicitud_alquiler_seq")
    @SequenceGenerator(name = "solicitud_alquiler_seq", sequenceName = "solicitud_alquiler_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false, length = 20)
    private String productoCodigo;

    @Column(nullable = false, length = 100)
    private String productoNombre;

    @Column(nullable = false, length = 100)
    private String nombreContacto;

    @ManyToOne(fetch = FetchType.LAZY)
    private CuentaPaciente cuenta;

    @Column(nullable = false, length = 9)
    private String telefonoContacto;

    @Column(nullable = false, length = 250)
    private String direccionEntrega;

    @Column(nullable = false)
    private Integer plazoMeses;

    @Column(nullable = false)
    private LocalDate fechaEntrega;

    @Column(nullable = false)
    private boolean requiereInstalacion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaMensual;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal garantiaReembolsable;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal envioInstalacion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalInicial;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitudAlquiler estado = EstadoSolicitudAlquiler.PENDIENTE;

    @Column(nullable = false)
    private LocalDateTime fechaSolicitud;

    @PrePersist
    void alCrear() {
        if (fechaSolicitud == null) {
            fechaSolicitud = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return id == null ? null : "ALQ-%04d".formatted(id);
    }

    public String getProductoCodigo() {
        return productoCodigo;
    }

    public void setProductoCodigo(String productoCodigo) {
        this.productoCodigo = productoCodigo;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }

    public String getNombreContacto() {
        return nombreContacto;
    }

    public void setNombreContacto(String nombreContacto) {
        this.nombreContacto = nombreContacto;
    }

    public CuentaPaciente getCuenta() {
        return cuenta;
    }

    public void setCuenta(CuentaPaciente cuenta) {
        this.cuenta = cuenta;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    public Integer getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(Integer plazoMeses) {
        this.plazoMeses = plazoMeses;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public boolean isRequiereInstalacion() {
        return requiereInstalacion;
    }

    public void setRequiereInstalacion(boolean requiereInstalacion) {
        this.requiereInstalacion = requiereInstalacion;
    }

    public BigDecimal getTarifaMensual() {
        return tarifaMensual;
    }

    public void setTarifaMensual(BigDecimal tarifaMensual) {
        this.tarifaMensual = tarifaMensual;
    }

    public BigDecimal getGarantiaReembolsable() {
        return garantiaReembolsable;
    }

    public void setGarantiaReembolsable(BigDecimal garantiaReembolsable) {
        this.garantiaReembolsable = garantiaReembolsable;
    }

    public BigDecimal getEnvioInstalacion() {
        return envioInstalacion;
    }

    public void setEnvioInstalacion(BigDecimal envioInstalacion) {
        this.envioInstalacion = envioInstalacion;
    }

    public BigDecimal getTotalInicial() {
        return totalInicial;
    }

    public void setTotalInicial(BigDecimal totalInicial) {
        this.totalInicial = totalInicial;
    }

    public EstadoSolicitudAlquiler getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitudAlquiler estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }
}
