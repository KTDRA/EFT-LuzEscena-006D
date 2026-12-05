package cl.duoc.luzescena.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class FormController {
    @FXML private Button btnCancelar;

    @FXML
    private void onGuardar() { }

    @FXML
    private void onCancelar() {
        btnCancelar.getScene().getWindow().hide();
    }
}

// Estimado Pedro: Este controller no nos pertenece, fue meramente creado para testear las ventanas y ver el diseño.
// Le encargo encarecidamente desarrollar un controller a la altura de las grandes mentes que somos.
// Siempre suyo, Tomás