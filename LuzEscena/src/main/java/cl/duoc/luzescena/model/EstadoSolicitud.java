package cl.duoc.luzescena.model;

public enum EstadoSolicitud {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String texto;

    EstadoSolicitud(String texto) {
        this.texto = texto;
    }

    public EstadoSolicitud siguiente() {
        return switch (this) {
            case PENDIENTE -> EN_PROCESO;
            case EN_PROCESO -> FINALIZADA;
            case FINALIZADA -> throw new IllegalStateException("La solicitud ya está finalizada.");
        };
    }

    public boolean esFinal() {
        return this == FINALIZADA;
    }

    @Override
    public String toString() {
        return texto;
    }
}