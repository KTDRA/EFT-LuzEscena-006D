package cl.duoc.luzescena;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class App extends Application {

    // Pon aquí los archivos que están en resources/.../audio
    private static final String[] PISTAS = {"Alive.mp3", "Disconnected.mp3", "GiveItUp.mp3", "InternetFriends.mp3","PartyMonster.mp3","PsychoLooper.mp3","RazorSharp.mp3"};

    private MediaPlayer reproductor;
    private int indice = 0;
    private boolean pausado = false;
    private double volumen = 0.3;

    private final Label lblPista = new Label();
    private final Button btnPausa = new Button("Pausa");

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cl/duoc/luzescena/view/main-view.fxml"));
        Parent vista = loader.load();

        HBox barra = crearBarraMusica();
        StackPane raiz = new StackPane(vista, barra);
        StackPane.setAlignment(barra, Pos.TOP_RIGHT);
        StackPane.setMargin(barra, new Insets(8));

        stage.setTitle("LuzEscena");
        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(
                App.class.getResource("/cl/duoc/luzescena/css/luzescena.css").toExternalForm());
        stage.setScene(escena);
        stage.setOnCloseRequest(e -> {
            if (reproductor != null) reproductor.stop();
        });
        stage.show();

        reproducir(0);
    }

    private HBox crearBarraMusica() {
        Button btnAnterior = new Button("Anterior");
        Button btnSiguiente = new Button("Siguiente");

        btnAnterior.setOnAction(e -> reproducir(indice - 1));
        btnSiguiente.setOnAction(e -> reproducir(indice + 1));
        btnPausa.setOnAction(e -> alternarPausa());

        Slider sliderVolumen = new Slider(0, 0.5, volumen);
        sliderVolumen.setPrefWidth(90);
        sliderVolumen.valueProperty().addListener((obs, viejo, nuevo) -> {
            volumen = nuevo.doubleValue();
            if (reproductor != null) reproductor.setVolume(volumen);
        });

        lblPista.setStyle("-fx-text-fill: white;");
        lblPista.setMinWidth(110);

        HBox barra = new HBox(8, lblPista, btnAnterior, btnPausa, btnSiguiente, sliderVolumen);
        barra.setAlignment(Pos.CENTER);
        barra.setStyle("-fx-background-color: rgba(153, 102, 204, 0.9);"
                + "-fx-background-radius: 10; -fx-padding: 6 10 6 10;");
        // Sin esto el StackPane estira la barra y cubre toda la ventana
        barra.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return barra;
    }

    private void reproducir(int i) {
        if (reproductor != null) {
            reproductor.stop();
            reproductor.dispose();
        }
        indice = (i + PISTAS.length) % PISTAS.length;   // da la vuelta al llegar al final o al inicio
        pausado = false;
        btnPausa.setText("Pausa");

        String archivo = PISTAS[indice];
        lblPista.setText(archivo.replace(".mp3", ""));

        URL url = App.class.getResource("/cl/duoc/luzescena/audio/" + archivo);
        if (url == null) {
            lblPista.setText("No existe: " + archivo);
            System.err.println("No se encontró el audio: " + archivo);
            return;
        }

        Media media = new Media(url.toExternalForm());
        media.setOnError(() -> System.err.println("Error Media: " + media.getError()));

        reproductor = new MediaPlayer(media);
        reproductor.setOnError(() -> System.err.println("Error Player: " + reproductor.getError()));
        reproductor.setOnEndOfMedia(() -> reproducir(indice + 1));   // al terminar pasa a la siguiente
        reproductor.setVolume(volumen);
        reproductor.play();
    }

    private void alternarPausa() {
        if (reproductor == null) return;
        if (pausado) {
            reproductor.play();
            btnPausa.setText("Pausa");
        } else {
            reproductor.pause();
            btnPausa.setText("Play");
        }
        pausado = !pausado;
    }

    public static void main(String[] args) {
        launch(args);
    }
}