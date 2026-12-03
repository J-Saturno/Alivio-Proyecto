package pe.edu.utp.alivio.model;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "registros_cuenta_ocultos", uniqueConstraints = {
    @UniqueConstraint(name = "uk_registro_oculto_cuenta", columnNames = {"cuenta_id", "tipo", "codigo"})
})
public class RegistroOcultoCuenta {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "registro_oculto_cuenta_seq")
    @SequenceGenerator(name = "registro_oculto_cuenta_seq",
        sequenceName = "registro_oculto_cuenta_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private CuentaPaciente cuenta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoRegistroCuenta tipo;

    @Column(nullable = false, length = 20)
    private String codigo;

    @Column(nullable = false)
    private LocalDateTime fechaOcultado;

    @PrePersist
    void alCrear() {
        if (fechaOcultado == null) {
            fechaOcultado = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public CuentaPaciente getCuenta() {
        return cuenta;
    }

    public void setCuenta(CuentaPaciente cuenta) {
        this.cuenta = cuenta;
    }

    public TipoRegistroCuenta getTipo() {
        return tipo;
    }

    public void setTipo(TipoRegistroCuenta tipo) {
        this.tipo = tipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public LocalDateTime getFechaOcultado() {
        return fechaOcultado;
    }
}
