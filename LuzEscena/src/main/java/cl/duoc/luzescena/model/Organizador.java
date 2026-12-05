package cl.duoc.luzescena.model;

public class Organizador {
    private String codigoOrg;
    private String nombreOrg;
    private String correoOrg;

    // CONSTRUCTOR
    public Organizador(String codigoOrg, String nombreOrg, String correoOrg) {
        setCodigoOrg(codigoOrg);
        setNombreOrg(nombreOrg);
        setCorreoOrg(correoOrg);
    }

    // GETTERS
    public String getCodigoOrg() {
        return codigoOrg;
    }

    public String getNombreOrg() {
        return nombreOrg;
    }

    public String getCorreoOrg() {
        return correoOrg;
    }

    // SETTERS (privados: el organizador no se modifica después de crearse)
    private void setCodigoOrg(String codigoOrg) {
        if (codigoOrg == null || codigoOrg.isBlank()) {
            throw new IllegalArgumentException("Codigo de organizador obligatorio.");
        }
        String limpio = codigoOrg.trim();
        if (!limpio.matches("ENT-\\d{4}")) {
            throw new IllegalArgumentException("Codigo de organizador invalido: debe tener formato ENT-0000.");
        }
        this.codigoOrg = limpio;
    }

    private void setNombreOrg(String nombreOrg) {
        if (nombreOrg == null || nombreOrg.isBlank()) {
            throw new IllegalArgumentException("Nombre de organizador obligatorio.");
        }
        this.nombreOrg = nombreOrg.trim();
    }

    private void setCorreoOrg(String correoOrg) {
        if (correoOrg == null || correoOrg.isBlank()) {
            throw new IllegalArgumentException("Correo de organizador obligatorio.");
        }
        String limpio = correoOrg.trim();
        if (!limpio.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
            throw new IllegalArgumentException("Correo de organizador invalido.");
        }
        this.correoOrg = limpio;
    }

    @Override
    public String toString() {
        return codigoOrg + " - " + nombreOrg;
    }
}