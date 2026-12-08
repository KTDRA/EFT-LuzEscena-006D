package cl.duoc.luzescena.controller;

import cl.duoc.luzescena.dao.PersistenciaException;
import cl.duoc.luzescena.model.EstadoSolicitud;
import cl.duoc.luzescena.model.FocoLED;
import cl.duoc.luzescena.model.Proyector;
import cl.duoc.luzescena.model.ReservaIluminacion;
import cl.duoc.luzescena.repository.ReservaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final Locale LOCALE_CL = Locale.of("es", "CL");

    @FXML private TextField txtBuscar;
    @FXML private TableView<ReservaIluminacion> tabla;
    @FXML private TableColumn<ReservaIluminacion, String> colCodigo;
    @FXML private TableColumn<ReservaIluminacion, String> colTipo;
    @FXML private TableColumn<ReservaIluminacion, String> colEntidad;
    @FXML private TableColumn<ReservaIluminacion, String> colEstado;
    @FXML private TableColumn<ReservaIluminacion, String> colValor;

    @FXML private Button btnNueva;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private Label lblMensaje;

    private final ReservaRepository repository = new ReservaRepository();
    private final ObservableList<ReservaIluminacion> reservas = FXCollections.observableArrayList();
    private FilteredList<ReservaIluminacion> reservasFiltradas;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarBusquedaYOrden();
        configurarSeleccion();
        cargarReservas();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCodigo()));

        colTipo.setCellValueFactory(data -> {
            ReservaIluminacion r = data.getValue();
            String tipo = (r instanceof FocoLED) ? "Foco LED"
                    : (r instanceof Proyector) ? "Proyector"
                    : r.getClass().getSimpleName();
            return new SimpleStringProperty(tipo);
        });

        colEntidad.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getOrganizador().toString()));

        colEstado.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEstado().toString()));

        colValor.setCellValueFactory(data ->
                new SimpleStringProperty(formatearMoneda(data.getValue().calcularValor())));
    }

    private void configurarBusquedaYOrden() {
        reservasFiltradas = new FilteredList<>(reservas, r -> true);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            String filtro = (nuevo == null) ? "" : nuevo.trim().toLowerCase(LOCALE_CL);
            reservasFiltradas.setPredicate(r -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return r.getCodigo().toLowerCase(LOCALE_CL).contains(filtro)
                        || r.getOrganizador().getNombreOrg().toLowerCase(LOCALE_CL).contains(filtro)
                        || r.getOrganizador().getCodigoOrg().toLowerCase(LOCALE_CL).contains(filtro);
            });
            lblMensaje.setText("Mostrando " + reservasFiltradas.size() + " de " + reservas.size() + " solicitudes.");
        });

        SortedList<ReservaIluminacion> ordenadas = new SortedList<>(reservasFiltradas);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenadas);
    }

    private void configurarSeleccion() {
        actualizarEstadoBotones(null);

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            actualizarEstadoBotones(seleccionada);
            if (seleccionada != null) {
                lblMensaje.setText(seleccionada.obtenerResumen());
            }
        });
    }

    private void actualizarEstadoBotones(ReservaIluminacion seleccionada) {
        boolean sinSeleccion = (seleccionada == null);
        btnEditar.setDisable(sinSeleccion);
        btnEliminar.setDisable(sinSeleccion);
        btnAvanzar.setDisable(sinSeleccion || seleccionada.getEstado().esFinal());
    }

    private void cargarReservas() {
        try {
            List<ReservaIluminacion> lista = repository.listarTodas();
            reservas.setAll(lista);
            lblMensaje.setText("Se cargaron " + lista.size() + " solicitudes.");
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al cargar solicitudes: " + e.getMessage());
            mostrarError("Error de conexión", "No se pudieron cargar las solicitudes desde la base de datos.", e.getMessage());
        }
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ReservaIluminacion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Seleccione una solicitud para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        ReservaIluminacion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Seleccione una solicitud para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText(seleccionada.getDescripcion() + "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isEmpty() || resultado.get() != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminar(seleccionada.getCodigo());
            cargarReservas();
            lblMensaje.setText("Solicitud " + seleccionada.getCodigo() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            lblMensaje.setText("Error al eliminar: " + e.getMessage());
            mostrarError("Error al eliminar", "No se pudo eliminar la solicitud " + seleccionada.getCodigo(), e.getMessage());
        }
    }

    @FXML
    private void onAvanzar() {
        ReservaIluminacion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Seleccione una solicitud para avanzar su estado.");
            return;
        }

        if (seleccionada.getEstado().esFinal()) {
            lblMensaje.setText("La solicitud " + seleccionada.getCodigo() + " ya está finalizada.");
            return;
        }

        try {
            EstadoSolicitud siguienteEstado = seleccionada.getEstado().siguiente();
            repository.actualizarEstado(seleccionada.getCodigo(), siguienteEstado);
            seleccionada.avanzarEstado();
            tabla.refresh();
            actualizarEstadoBotones(seleccionada);
            lblMensaje.setText("Solicitud " + seleccionada.getCodigo() + " avanzada a: " + seleccionada.getEstado());
        } catch (IllegalStateException | PersistenciaException e) {
            lblMensaje.setText("Error al avanzar estado: " + e.getMessage());
            mostrarError("Error al actualizar estado", "No se pudo cambiar el estado de " + seleccionada.getCodigo(), e.getMessage());
        }
    }

    private void abrirFormulario(ReservaIluminacion reservaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/luzescena/view/form-view.fxml"));
            Parent root = loader.load();

            FormController formController = loader.getController();
            formController.configurar(repository, reservaAEditar);

            Stage ventana = new Stage();
            ventana.setScene(new Scene(root));
            ventana.setTitle(reservaAEditar == null ? "Nueva solicitud" : "Editar solicitud " + reservaAEditar.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setResizable(false);
            ventana.showAndWait();

            if (formController.isGuardado()) {
                cargarReservas();
                lblMensaje.setText(reservaAEditar == null
                        ? "Solicitud creada correctamente."
                        : "Solicitud " + reservaAEditar.getCodigo() + " actualizada correctamente.");
            }
        } catch (IOException e) {
            lblMensaje.setText("Error al abrir el formulario.");
            mostrarError("Error de interfaz", "No se pudo cargar la ventana del formulario.", e.getMessage());
        }
    }

    private String formatearMoneda(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    private void mostrarError(String titulo, String cabecera, String detalle) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecera);
        alerta.setContentText(detalle);
        alerta.showAndWait();
    }
}