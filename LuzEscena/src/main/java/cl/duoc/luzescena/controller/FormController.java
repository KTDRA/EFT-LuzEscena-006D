package cl.duoc.luzescena.controller;

import cl.duoc.luzescena.dao.PersistenciaException;
import cl.duoc.luzescena.model.FocoLED;
import cl.duoc.luzescena.model.Organizador;
import cl.duoc.luzescena.model.Proyector;
import cl.duoc.luzescena.model.ReservaIluminacion;
import cl.duoc.luzescena.repository.ReservaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

import java.util.Collections;
import java.util.List;

public class FormController {

    private static final String TIPO_FOCO = "Foco LED";
    private static final String TIPO_PROYECTOR = "Proyector";

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtJornadas;
    @FXML private ComboBox<String> cmbTipo;

    @FXML private ComboBox<Organizador> cmbOrganizador;
    @FXML private TextField txtEntCodigo;
    @FXML private TextField txtEntNombre;
    @FXML private TextField txtEntCorreo;

    @FXML private GridPane paneFoco;
    @FXML private TextField txtPotencia;
    @FXML private ComboBox<String> cmbMontaje;

    @FXML private GridPane paneProyector;
    @FXML private ComboBox<String> cmbResolucion;
    @FXML private ComboBox<String> cmbSoporte;

    @FXML private Label lblError;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private ReservaRepository repository;
    private ReservaIluminacion reservaOriginal;
    private List<Organizador> organizadoresExistentes = Collections.emptyList();
    private boolean guardado = false;
    private boolean cargandoDatos = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_FOCO, TIPO_PROYECTOR));
        cmbMontaje.setItems(FXCollections.observableArrayList("Básico", "Reforzado"));
        cmbResolucion.setItems(FXCollections.observableArrayList("HD", "Full HD"));
        cmbSoporte.setItems(FXCollections.observableArrayList("Mesa", "Trípode"));

        lblError.setText("");
        actualizarPanelesTipo(null);

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarPanelesTipo(nuevo));
        configurarExclusionOrganizador();
    }

    public void configurar(ReservaRepository repository, ReservaIluminacion reservaAEditar) {
        this.repository = repository;
        this.reservaOriginal = reservaAEditar;
        cargarOrganizadores();

        if (reservaAEditar == null) {
            lblTitulo.setText("Nueva solicitud");
            cmbTipo.setValue(TIPO_FOCO);
            return;
        }

        cargandoDatos = true;
        try {
            lblTitulo.setText("Editar solicitud " + reservaAEditar.getCodigo());
            txtCodigo.setText(reservaAEditar.getCodigo());
            txtCodigo.setDisable(true);
            txtDescripcion.setText(reservaAEditar.getDescripcion());
            txtJornadas.setText(String.valueOf(reservaAEditar.getJornadas()));

            Organizador org = reservaAEditar.getOrganizador();
            seleccionarOrganizadorPorCodigo(org);
            txtEntCodigo.setText(org.getCodigoOrg());
            txtEntNombre.setText(org.getNombreOrg());
            txtEntCorreo.setText(org.getCorreoOrg());

            cmbOrganizador.setDisable(true);
            txtEntCodigo.setDisable(true);
            txtEntNombre.setDisable(true);
            txtEntCorreo.setDisable(true);

            if (reservaAEditar instanceof FocoLED foco) {
                cmbTipo.setValue(TIPO_FOCO);
                txtPotencia.setText(String.valueOf(foco.getPotencia()));
                cmbMontaje.setValue(foco.getMontaje());
            } else if (reservaAEditar instanceof Proyector proyector) {
                cmbTipo.setValue(TIPO_PROYECTOR);
                cmbResolucion.setValue(proyector.getResolucion());
                cmbSoporte.setValue(proyector.getSoporte());
            }
        } finally {
            cargandoDatos = false;
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void cargarOrganizadores() {
        try {
            organizadoresExistentes = repository.listarOrganizadores();
            cmbOrganizador.setItems(FXCollections.observableArrayList(organizadoresExistentes));
        } catch (PersistenciaException e) {
            organizadoresExistentes = Collections.emptyList();
            mostrarError("No se pudieron cargar los organizadores existentes: " + e.getMessage());
        }
    }

    private void seleccionarOrganizadorPorCodigo(Organizador objetivo) {
        for (Organizador org : organizadoresExistentes) {
            if (org.getCodigoOrg().equals(objetivo.getCodigoOrg())) {
                cmbOrganizador.setValue(org);
                return;
            }
        }
        cmbOrganizador.getItems().add(objetivo);
        cmbOrganizador.setValue(objetivo);
    }

    private void configurarExclusionOrganizador() {
        cmbOrganizador.valueProperty().addListener((obs, anterior, nuevo) -> {
            if (cargandoDatos || nuevo == null) {
                return;
            }
            cargandoDatos = true;
            try {
                txtEntCodigo.clear();
                txtEntNombre.clear();
                txtEntCorreo.clear();
            } finally {
                cargandoDatos = false;
            }
        });

        Runnable limpiarComboSiEscribe = () -> {
            if (cargandoDatos) {
                return;
            }
            if (hayTextoNuevoOrganizador() && cmbOrganizador.getValue() != null) {
                cargandoDatos = true;
                try {
                    cmbOrganizador.setValue(null);
                } finally {
                    cargandoDatos = false;
                }
            }
        };

        txtEntCodigo.textProperty().addListener((obs, a, b) -> limpiarComboSiEscribe.run());
        txtEntNombre.textProperty().addListener((obs, a, b) -> limpiarComboSiEscribe.run());
        txtEntCorreo.textProperty().addListener((obs, a, b) -> limpiarComboSiEscribe.run());
    }

    private void actualizarPanelesTipo(String tipo) {
        boolean esFoco = TIPO_FOCO.equals(tipo);
        boolean esProyector = TIPO_PROYECTOR.equals(tipo);

        paneFoco.setVisible(esFoco);
        paneFoco.setManaged(esFoco);

        paneProyector.setVisible(esProyector);
        paneProyector.setManaged(esProyector);

        ajustarTamanoVentana();
    }

    @FXML
    private void onGuardar() {
        mostrarError("");
        try {
            String codigo = ReservaIluminacion.validarCodigo(txtCodigo.getText());
            if (reservaOriginal == null && repository.existeCodigo(codigo)) {
                throw new IllegalArgumentException("Ya existe una solicitud con el código " + codigo + ".");
            }
            String descripcion = ReservaIluminacion.validarDescripcion(txtDescripcion.getText());
            int jornadas = ReservaIluminacion.validarJornadas(
                    parsearEntero(txtJornadas.getText(), "La cantidad de jornadas debe ser un número entero.")
            );
            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Seleccione un tipo de equipo.");
            }

            Organizador organizador = resolverOrganizador();

            ReservaIluminacion reserva = construirReserva(tipo, codigo, descripcion, jornadas, organizador);

            if (reservaOriginal == null) {
                repository.guardar(reserva);
            } else {
                while (reserva.getEstado() != reservaOriginal.getEstado() && !reserva.getEstado().esFinal()) {
                    reserva.avanzarEstado();
                }
                repository.actualizar(reserva);
            }

            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private Organizador resolverOrganizador() {
        if (reservaOriginal != null) {
            return reservaOriginal.getOrganizador();
        }

        if (hayTextoNuevoOrganizador()) {
            String codigoOrg = txtEntCodigo.getText() == null ? "" : txtEntCodigo.getText().trim();
            boolean yaExiste = organizadoresExistentes.stream()
                    .anyMatch(o -> o.getCodigoOrg().equalsIgnoreCase(codigoOrg));
            if (yaExiste) {
                throw new IllegalArgumentException(
                        "El organizador " + codigoOrg + " ya existe. Selecciónelo en la lista de existentes.");
            }
            return new Organizador(codigoOrg, txtEntNombre.getText(), txtEntCorreo.getText());
        }

        Organizador seleccionado = cmbOrganizador.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException(
                    "Seleccione un organizador existente o ingrese los datos para registrar uno nuevo.");
        }
        return seleccionado;
    }

    private ReservaIluminacion construirReserva(String tipo, String codigo, String descripcion,
                                                int jornadas, Organizador organizador) {
        if (TIPO_FOCO.equals(tipo)) {
            int potencia = parsearEntero(txtPotencia.getText(), "La potencia debe ser un número entero.");
            return new FocoLED(codigo, descripcion, jornadas, organizador, potencia, cmbMontaje.getValue());
        }
        if (TIPO_PROYECTOR.equals(tipo)) {
            return new Proyector(codigo, descripcion, jornadas, organizador,
                    cmbResolucion.getValue(), cmbSoporte.getValue());
        }
        throw new IllegalArgumentException("Tipo de equipo no soportado: " + tipo);
    }

    private int parsearEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private boolean hayTextoNuevoOrganizador() {
        return !estaVacio(txtEntCodigo) || !estaVacio(txtEntNombre) || !estaVacio(txtEntCorreo);
    }

    private boolean estaVacio(TextField campo) {
        return campo.getText() == null || campo.getText().isBlank();
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje == null ? "" : mensaje);
        ajustarTamanoVentana();
    }

    private void ajustarTamanoVentana() {
        if (btnCancelar != null && btnCancelar.getScene() != null) {
            Window ventana = btnCancelar.getScene().getWindow();
            if (ventana != null) {
                ventana.sizeToScene();
            }
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        btnCancelar.getScene().getWindow().hide();
    }
}