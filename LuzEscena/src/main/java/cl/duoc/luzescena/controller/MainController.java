package cl.duoc.luzescena.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private void onNueva() {
        System.out.println("Se pulsó Agregar");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/luzescena/view/form-view.fxml"));
            Stage ventana = new Stage();
            ventana.setScene(new Scene(loader.load()));
            ventana.setTitle("Nueva solicitud");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML private void onEditar() { }
    @FXML private void onEliminar() { }
    @FXML private void onAvanzar() { }
}

// Estimado Pedro: Este controller no nos pertenece, fue meramente creado para testear las ventanas y ver el diseño.
// Le encargo encarecidamente desarrollar un controller a la altura de las grandes mentes que somos.
// Siempre suyo, Tomás