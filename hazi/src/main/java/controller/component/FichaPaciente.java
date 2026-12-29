package controller.component;

import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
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

    private static final Pattern PATRON_DNI = Pattern.compile("^[0-9]{8}[A-Za-z]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9]{9}$");
    private static final Pattern PATRON_EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Modo modo = Modo.VISUALIZAR;
    private Paciente pacienteActual;
    private Consumer<Paciente> onGuardar;
    private Runnable onCancelar;
    private Consumer<Paciente> onVerHistorial;
    private final Map<Control, ContextMenu> popupsError = new HashMap<>();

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
    private Button btnVerHistorial;
    @FXML
    private HBox boxAcciones;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarLimpiezaEnTiempoReal();
        bloquearDiasFuturos(dpFechaNacimiento);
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
        this.pacienteActual = paciente;
        limpiarTodosLosErrores();
        if (paciente == null) {
            limpiarCampos();
            actualizarBotonHistorial();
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
        actualizarBotonHistorial();
    }

    public void setOnGuardar(Consumer<Paciente> onGuardar) {
        this.onGuardar = onGuardar;
    }

    public void setOnCancelar(Runnable onCancelar) {
        this.onCancelar = onCancelar;
    }

    public void setOnVerHistorial(Consumer<Paciente> onVerHistorial) {
        this.onVerHistorial = onVerHistorial;
    }

    private void configurarLimpiezaEnTiempoReal() {
        txtDni.textProperty().addListener((obs, oldV, newV) -> limpiarError(txtDni));
        txtNombre.textProperty().addListener((obs, oldV, newV) -> limpiarError(txtNombre));
        txtApellido.textProperty().addListener((obs, oldV, newV) -> limpiarError(txtApellido));
        txtTelefono.textProperty().addListener((obs, oldV, newV) -> limpiarError(txtTelefono));
        txtEmail.textProperty().addListener((obs, oldV, newV) -> limpiarError(txtEmail));
        dpFechaNacimiento.valueProperty().addListener((obs, oldV, newV) -> limpiarError(dpFechaNacimiento));
    }

    private void bloquearDiasFuturos(DatePicker datePicker) {
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date != null && date.isAfter(LocalDate.now())) {
                    setDisable(true);
                }
            }
        });
    }

    private void aplicarModo() {
        limpiarTodosLosErrores();
        boolean editable = (modo == Modo.MODIFICABLE || modo == Modo.CREAR);

        if (modo == Modo.CREAR) {
            pacienteActual = null;
            limpiarCampos();
            lblTituloFicha.setText("Nuevo paciente");
            btnGuardar.setText("Crear paciente");
        } else if (modo == Modo.MODIFICABLE) {
            lblTituloFicha.setText("Editar paciente");
            btnGuardar.setText("Guardar cambios");
        } else {
            lblTituloFicha.setText("Información del paciente");
        }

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

        actualizarBotonHistorial();
    }

    private void actualizarBotonHistorial() {
        boolean mostrar = (modo == Modo.VISUALIZAR);
        btnVerHistorial.setVisible(mostrar);
        btnVerHistorial.setManaged(mostrar);
        btnVerHistorial.setDisable(pacienteActual == null);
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

    private void marcarError(Control control, String mensaje) {
        if (!control.getStyleClass().contains("campo-error")) {
            control.getStyleClass().add("campo-error");
        }

        ContextMenu popup = popupsError.computeIfAbsent(control, c -> {
            ContextMenu cm = new ContextMenu();
            cm.setAutoHide(false);
            return cm;
        });
        MenuItem item = new MenuItem(mensaje);
        item.setDisable(true);
        popup.getItems().setAll(item);
        popup.show(control, Side.BOTTOM, 0, 2);
    }

    private void limpiarError(Control control) {
        control.getStyleClass().remove("campo-error");

        ContextMenu popup = popupsError.get(control);
        if (popup != null) {
            popup.hide();
        }
    }

    private void limpiarTodosLosErrores() {
        limpiarError(txtDni);
        limpiarError(txtNombre);
        limpiarError(txtApellido);
        limpiarError(dpFechaNacimiento);
        limpiarError(txtTelefono);
        limpiarError(txtEmail);
    }

    @FXML
    private void onVerHistorial() {
        if (onVerHistorial != null && pacienteActual != null) {
            onVerHistorial.accept(pacienteActual);
        }
    }

    @FXML
    private void onGuardar() {
        limpiarTodosLosErrores();

        if (!validarFormulario()) {
            return;
        }

        int id = 0;
        if (txtId.getText() != null && !txtId.getText().isBlank()) {
            id = Integer.parseInt(txtId.getText().trim());
        }

        Paciente paciente = new Paciente(
                id,
                txtDni.getText().trim().toUpperCase(),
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

    private boolean validarFormulario() {
        boolean valido = true;

        String dni = txtDni.getText() != null ? txtDni.getText().trim() : "";
        if (dni.isEmpty()) {
            marcarError(txtDni, "DNI obligatorio (12345678A)");
            valido = false;
        } else if (!PATRON_DNI.matcher(dni).matches()) {
            marcarError(txtDni, "Formato DNI incorrecto (8 números y 1 letra)");
            valido = false;
        }

        if (txtNombre.getText() == null || txtNombre.getText().isBlank()) {
            marcarError(txtNombre, "El nombre es obligatorio");
            valido = false;
        }

        if (txtApellido.getText() == null || txtApellido.getText().isBlank()) {
            marcarError(txtApellido, "El apellido es obligatorio");
            valido = false;
        }

        LocalDate fechaNac = dpFechaNacimiento.getValue();
        if (fechaNac == null) {
            marcarError(dpFechaNacimiento, "Fecha de nacimiento obligatoria");
            valido = false;
        } else if (fechaNac.isAfter(LocalDate.now())) {
            marcarError(dpFechaNacimiento, "La fecha no puede ser futura");
            valido = false;
        }

        String telefono = txtTelefono.getText() != null ? txtTelefono.getText().trim() : "";
        if (telefono.isEmpty()) {
            marcarError(txtTelefono, "Teléfono obligatorio (9 dígitos)");
            valido = false;
        } else if (!PATRON_TELEFONO.matcher(telefono).matches()) {
            marcarError(txtTelefono, "Formato incorrecto (9 dígitos)");
            valido = false;
        }

        String email = txtEmail.getText() != null ? txtEmail.getText().trim() : "";
        if (!email.isEmpty() && !PATRON_EMAIL.matcher(email).matches()) {
            marcarError(txtEmail, "Formato de email incorrecto");
            valido = false;
        }

        return valido;
    }
}
