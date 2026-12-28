package controller.component;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import model.Paciente;

public class FichaPaciente implements Initializable {

    public enum Modo {
        VISUALIZAR,
        MODIFICABLE,
        CREAR
    }

    private Modo modo = Modo.VISUALIZAR;
    private Consumer<Paciente> onGuardar;
    private Runnable onCancelar;

    @FXML
    private Label lblTituloFicha;
    @FXML
    private TextField txtId;
    @FXML
    private TextField txtDni;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellido;
    @FXML
    private TextField txtNumSanidad;
    @FXML
    private ComboBox<String> cbSexo;
    @FXML
    private DatePicker dpFechaNacimiento;
    @FXML
    private ComboBox<String> cbGrupoSangre;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtDireccion;
    @FXML
    private TextArea txtAlergias;
    @FXML
    private HBox boxAcciones;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        txtId.setEditable(false);
        txtId.setDisable(true);
        aplicarModo();
    }

    public Modo getModo() {
        return modo;
    }

    public void setModo(Modo modo) {
        if (modo != null) {
            this.modo = modo;
            aplicarModo();
        }
    }

    public void setDatos(Paciente paciente) {
        limpiarTodosLosErrores();
        if (paciente == null) {
            limpiarCampos();
            return;
        }
        txtId.setText(paciente.getIdPaciente() > 0 ? String.valueOf(paciente.getIdPaciente()) : "");
        txtDni.setText(paciente.getDni());
        txtNombre.setText(paciente.getNombre());
        txtApellido.setText(paciente.getApellido());
        txtNumSanidad.setText(paciente.getNumSanidad());
        cbSexo.setValue(paciente.getSexo());
        dpFechaNacimiento.setValue(paciente.getFechaNacimiento());
        cbGrupoSangre.setValue(paciente.getGrupoSangre());
        txtTelefono.setText(paciente.getTelefono());
        txtEmail.setText(paciente.getEmail());
        txtDireccion.setText(paciente.getDireccion());
        txtAlergias.setText(paciente.getAlergias());
    }

    public void setOnGuardar(Consumer<Paciente> onGuardar) {
        this.onGuardar = onGuardar;
    }

    public void setOnCancelar(Runnable onCancelar) {
        this.onCancelar = onCancelar;
    }

    private void aplicarModo() {
        boolean editable = (modo == Modo.MODIFICABLE || modo == Modo.CREAR);

        if (modo == Modo.CREAR) {
            limpiarCampos();
            lblTituloFicha.setText("Nuevo paciente");
            btnGuardar.setText("Crear paciente");
        } else if (modo == Modo.MODIFICABLE) {
            lblTituloFicha.setText("Editar paciente");
            btnGuardar.setText("Guardar cambios");
        } else {
            lblTituloFicha.setText("Información del paciente");
        }

        // El ID siempre es automático
        txtId.setEditable(false);
        txtId.setDisable(true);

        txtDni.setEditable(editable);
        txtNombre.setEditable(editable);
        txtApellido.setEditable(editable);
        txtNumSanidad.setEditable(editable);
        cbSexo.setDisable(!editable);
        dpFechaNacimiento.setDisable(!editable);
        cbGrupoSangre.setDisable(!editable);
        txtTelefono.setEditable(editable);
        txtEmail.setEditable(editable);
        txtDireccion.setEditable(editable);
        txtAlergias.setEditable(editable);

        boxAcciones.setVisible(editable);
        boxAcciones.setManaged(editable);
    }

    private void limpiarCampos() {
        txtId.clear();
        txtDni.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtNumSanidad.clear();
        cbSexo.getSelectionModel().clearSelection();
        dpFechaNacimiento.setValue(null);
        cbGrupoSangre.getSelectionModel().clearSelection();
        txtTelefono.clear();
        txtEmail.clear();
        txtDireccion.clear();
        txtAlergias.clear();
    }

    private void marcarError(Control control) {
        if (!control.getStyleClass().contains("campo-error")) {
            control.getStyleClass().add("campo-error");
        }
    }

    private void limpiarError(Control control) {
        control.getStyleClass().remove("campo-error");
    }

    private void limpiarTodosLosErrores() {
        limpiarError(txtDni);
        limpiarError(txtNombre);
        limpiarError(txtApellido);
        limpiarError(txtTelefono);
        limpiarError(dpFechaNacimiento);
    }

    @FXML
    private void onGuardar() {
        limpiarTodosLosErrores();

        if (!formularioValido()) {
            return;
        }

        int id = 0;
        if (txtId.getText() != null && !txtId.getText().isBlank()) {
            id = Integer.parseInt(txtId.getText().trim());
        }

        Paciente paciente = new Paciente(
                id,
                txtDni.getText().trim(),
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                txtNumSanidad.getText() != null ? txtNumSanidad.getText().trim() : "",
                cbSexo.getValue(),
                dpFechaNacimiento.getValue(),
                txtTelefono.getText().trim(),
                txtEmail.getText() != null ? txtEmail.getText().trim() : "",
                txtDireccion.getText() != null ? txtDireccion.getText().trim() : "",
                txtAlergias.getText() != null ? txtAlergias.getText().trim() : "",
                cbGrupoSangre.getValue()
        );

        if (onGuardar != null) {
            onGuardar.accept(paciente);
        }
    }

    @FXML
    private void onCancelar() {
        limpiarTodosLosErrores();
        if (onCancelar != null) {
            onCancelar.run();
        }
    }

    private boolean formularioValido() {
        boolean valido = true;

        if (txtDni.getText() == null || txtDni.getText().isBlank()) {
            marcarError(txtDni);
            valido = false;
        }
        if (txtNombre.getText() == null || txtNombre.getText().isBlank()) {
            marcarError(txtNombre);
            valido = false;
        }
        if (txtApellido.getText() == null || txtApellido.getText().isBlank()) {
            marcarError(txtApellido);
            valido = false;
        }
        if (txtTelefono.getText() == null || txtTelefono.getText().isBlank()) {
            marcarError(txtTelefono);
            valido = false;
        }
        if (dpFechaNacimiento.getValue() == null) {
            marcarError(dpFechaNacimiento);
            valido = false;
        }

        return valido;
    }
}
