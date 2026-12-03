package pe.edu.utp.alivio.model;

public enum CategoriaProducto {
    MOVILIDAD("Movilidad"),
    BIENESTAR("Bienestar"),
    SALUD("Salud"),
    PROTECCION("Protección"),
    ASEO_DIARIO("Aseo diario");

    private final String etiqueta;

    CategoriaProducto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
