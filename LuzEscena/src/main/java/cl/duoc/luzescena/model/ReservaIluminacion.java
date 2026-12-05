package cl.duoc.luzescena.model;

public abstract class ReservaIluminacion implements Resumible {
    private String codigo;
    private String descripcion;
    private int jornadas;
    private Organizador organizador;

    // CONSTRUCTOR
    public ReservaIluminacion(String codigo, String descripcion, int jornadas, Organizador organizador) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setJornadas(jornadas);
        setOrganizador(organizador);
    }

    // GETTERS
    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getJornadas() {
        return jornadas;
    }

    public Organizador getOrganizador() {
        return organizador;
    }

    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    public EstadoSolicitud getEstado(){
        return estado;
    }

    //SETTERS
    private void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Codigo obligatorio.");
        }
        String limpio = codigo.trim();
        if (!limpio.matches("LUZ-\\d{4}")) {
            throw new IllegalArgumentException("Codigo invalido: debe tener formato LUZ-0000.");
        }
        this.codigo = limpio;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("Descripcion obligatoria");
        }
        this.descripcion = descripcion.trim();
    }

    public void setJornadas(int jornadas) {
        if (jornadas < 1 || jornadas > 100) {
            throw new IllegalArgumentException("Jornadas debe estar entre 1 y 100.");
        }
        this.jornadas = jornadas;
    }

    private void setOrganizador(Organizador organizador) {
        if (organizador == null){
            throw new IllegalArgumentException("Organizador obligatorio.");
        }
        this.organizador = organizador;
    }

    // METODOS
    public abstract double calcularValor();

    public void avanzarEstado(){
        this.estado = estado.siguiente();
    }

}
