package cl.duoc.luzescena.model;

public class FocoLED extends ReservaIluminacion {
    private int potencia;
    private String montaje;

    // CONSTRUCTOR
    public FocoLED(String codigo, String descripcion, int jornadas, Organizador organizador, int potencia, String montaje) {
        super(codigo, descripcion, jornadas, organizador);
        setPotencia(potencia);
        setMontaje(montaje);
    }

    // GETTERS
    public int getPotencia() {
        return potencia;
    }

    public String getMontaje() {
        return montaje;
    }


    // SETTERS
    public void setPotencia(int potencia) {
        if (potencia < 1 || potencia > 500){
            throw new IllegalArgumentException("La potencia debe estar entre 1 y 500");
        }
        this.potencia = potencia;
    }

    public void setMontaje(String montaje) {
        if (montaje == null || montaje.isBlank()){
            throw new IllegalArgumentException("Montaje obligatorio.");
        }
        String limpio = montaje.trim();
        if (!limpio.equals("Básico") && !limpio.equals("Reforzado")){
            throw new IllegalArgumentException("Montaje invalido: debe ser [Básico] o [Reforzado]");
        }
        this.montaje = limpio;
    }

    @Override
    public double calcularValor() {
        double tarifa;
        if (montaje.equals("Reforzado")){
            tarifa = 150;
        } else {
            tarifa = 50;
        }
        return getJornadas() * potencia * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "FocoLED " + getCodigo() + " | " + getDescripcion()
                + " | Organizador: " + getOrganizador().getNombreOrg()
                + " | " + getJornadas() + " jornadas, " + potencia + " W, montaje " + montaje
                + " | Valor: $" + (long) calcularValor();
    }
}
