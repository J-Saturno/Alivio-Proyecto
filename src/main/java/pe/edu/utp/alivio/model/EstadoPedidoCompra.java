package pe.edu.utp.alivio.model;

import java.util.Locale;

public enum EstadoPedidoCompra {
    PENDIENTE("Pendiente de confirmación", "badge-pending"),
    CONFIRMADO("Confirmado", "badge-accepted"),
    EN_PREPARACION("En preparación", "badge-processing"),
    ENTREGADO("Entregado", "badge-accepted"),
    CANCELADO("Cancelado", "badge-rejected");

    private final String etiqueta;
    private final String claseBadge;

    EstadoPedidoCompra(String etiqueta, String claseBadge) {
        this.etiqueta = etiqueta;
        this.claseBadge = claseBadge;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getClaseBadge() {
        return claseBadge;
    }

    public static EstadoPedidoCompra desde(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("Selecciona un estado válido.");
        }
        try {
            return valueOf(estado.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("Selecciona un estado válido.");
        }
    }
}
