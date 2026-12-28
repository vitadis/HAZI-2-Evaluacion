package controller.view;

import com.hazi.App;
import controller.component.PasswordToggleField;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class LoginView implements Initializable {

    @FXML
    private TextField txtUsuario;
    @FXML
    private PasswordToggleField campoPasswordController;
    @FXML
    private Label lblError;
    @FXML
    private Button btnIniciarSesion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        txtUsuario.textProperty().addListener((obs, oldV, newV) -> ocultarError());
        campoPasswordController.textProperty().addListener((obs, oldV, newV) -> ocultarError());
    }

    @FXML
    private void onIniciarSesion() {
        String usuario = txtUsuario.getText() != null ? txtUsuario.getText().trim() : "";
        String password = campoPasswordController.getText() != null ? campoPasswordController.getText() : "";

        if (usuario.isEmpty() || password.isEmpty()) {
            mostrarError("Introduce el usuario y la contraseña.");
            return;
        }

        if ("usuario".equals(usuario) && "1234".equals(password)) {
            abrirNavegacion();
        } else {
            mostrarError("Usuario o contraseña incorrectos.");
        }
    }

    private void abrirNavegacion() {
        try {
            App.setRoot("/layout/view/Navegador");
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana principal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void ocultarError() {
        lblError.setText("");
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
