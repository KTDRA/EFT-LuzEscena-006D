package cl.duoc.luzescena;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    // Debe ser un campo: si fuera una variable local, Java la borra de memoria y la música se corta sola
    private MediaPlayer reproductor;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/luzescena/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("LuzEscena");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> {
            if (reproductor != null) {
                reproductor.stop();
            }
        });
        stage.show();
        iniciarMusica();
    }

    private void iniciarMusica() {
        var recurso = App.class.getResource("/cl/duoc/luzescena/audio/musica.mp3");
        if (recurso == null) {
            System.err.println("No se encontró el archivo de música.");
            return;
        }

        Media media = new Media(recurso.toExternalForm());
        media.setOnError(() -> System.err.println("Error en el archivo: " + media.getError()));

        reproductor = new MediaPlayer(media);
        reproductor.setOnError(() -> System.err.println("Error del reproductor: " + reproductor.getError()));
        reproductor.setOnReady(() -> System.out.println("Música lista, reproduciendo."));
        reproductor.setCycleCount(MediaPlayer.INDEFINITE);   // en bucle
        reproductor.setVolume(0.1);                          // volumen bajo, de 0.0 a 1.0
        reproductor.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}