package cl.duoc.luzescena.model;

public class Proyector extends ReservaIluminacion {
    private String resolucion;
    private String soporte;

    // CONSTRUCTOR
    public Proyector(String codigo, String descripcion, int jornadas, Organizador organizador,
                     String resolucion, String soporte) {
        super(codigo, descripcion, jornadas, organizador);
        setResolucion(resolucion);
        setSoporte(soporte);
    }

    // GETTERS
    public String getResolucion() {
        return resolucion;
    }

    public String getSoporte() {
        return soporte;
    }

    // SETTERS
    public void setResolucion(String resolucion) {
        if (resolucion == null || resolucion.isBlank()) {
            throw new IllegalArgumentException("Resolucion obligatoria.");
        }
        String limpio = resolucion.trim();
        if (!limpio.equals("HD") && !limpio.equals("Full HD")) {
            throw new IllegalArgumentException("Resolucion invalida: debe ser HD o Full HD.");
        }
        this.resolucion = limpio;
    }

    public void setSoporte(String soporte) {
        if (soporte == null || soporte.isBlank()) {
            throw new IllegalArgumentException("Soporte obligatorio.");
        }
        String limpio = soporte.trim();
        if (!limpio.equals("Mesa") && !limpio.equals("Trípode")) {
            throw new IllegalArgumentException("Soporte invalido: debe ser Mesa o Trípode.");
        }
        this.soporte = limpio;
    }

    @Override
    public double calcularValor() {
        double tarifaResolucion;
        if (resolucion.equals("Full HD")) {
            tarifaResolucion = 3500;
        } else {
            tarifaResolucion = 2000;
        }

        double recargoSoporte;
        if (soporte.equals("Trípode")) {
            recargoSoporte = 500;
        } else {
            recargoSoporte = 0;
        }

        return getJornadas() * (tarifaResolucion + recargoSoporte);
    }

    @Override
    public String obtenerResumen() {
        return "Proyector " + getCodigo() + " | " + getDescripcion()
                + " | Organizador: " + getOrganizador().getNombreOrg()
                + " | " + getJornadas() + " jornadas, " + resolucion + ", soporte " + soporte
                + " | Valor: $" + (long) calcularValor();
    }
}