package controller.component;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.StringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

public class PasswordToggleField implements Initializable {

    @FXML
    private PasswordField pfPassword;
    @FXML
    private TextField tfPasswordVisible;
    @FXML
    private ToggleButton btnToggle;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tfPasswordVisible.textProperty().bindBidirectional(pfPassword.textProperty());
        aplicarVisibilidad(false);
    }

    @FXML
    private void onToggleVisibilidad() {
        boolean mostrar = btnToggle.isSelected();
        aplicarVisibilidad(mostrar);

        TextField activo = mostrar ? tfPasswordVisible : pfPassword;
        activo.requestFocus();
        activo.positionCaret(activo.getText().length());
    }

    private void aplicarVisibilidad(boolean mostrar) {
        tfPasswordVisible.setVisible(mostrar);
        tfPasswordVisible.setManaged(mostrar);

        pfPassword.setVisible(!mostrar);
        pfPassword.setManaged(!mostrar);

        btnToggle.setText(mostrar ? "Ocultar" : "Mostrar");
    }

    public String getText() {
        return pfPassword.getText();
    }

    public void setText(String texto) {
        pfPassword.setText(texto);
    }

    public void setPromptText(String prompt) {
        pfPassword.setPromptText(prompt);
        tfPasswordVisible.setPromptText(prompt);
    }

    public StringProperty textProperty() {
        return pfPassword.textProperty();
    }

    public void clear() {
        pfPassword.clear();
    }
}
