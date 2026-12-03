package pe.edu.utp.alivio.model;

public enum TipoRegistroCuenta {
    SEGUIMIENTO,
    PEDIDO,
    ALQUILER;

    public String clave(String codigo) {
        return name() + ":" + codigo;
    }
}
