package controller.component;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class CardInforme implements Initializable {

    public enum Modo {
        GENERAL,
        JEFE
    }

    public record DatosFormulario(
        Modo modo,
        LocalDate desde,
        LocalDate hasta,
        String especialidad,
        String formato
    ) {}

    private Modo modo = Modo.GENERAL;
    private Consumer<DatosFormulario> onGenerar;

    @FXML private ImageView imgIcono;
    @FXML private Label lblTitulo;
    @FXML private Label lblSubtitulo;
    @FXML private DatePicker dpDesde;
    @FXML private DatePicker dpHasta;
    @FXML private VBox boxEspecialidad;
    @FXML private ComboBox<String> cbEspecialidad;
    @FXML private ComboBox<String> cbFormato;
    @FXML private Button btnGenerar;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        aplicarModo();
        bloquearDiasFuturos(dpDesde);
        bloquearDiasFuturos(dpHasta);
    }

    public void setModo(Modo modo) {
        if (modo != null) {
            this.modo = modo;
            aplicarModo();
        }
    }

    public Modo getModo() {
        return modo;
    }

    public void setEspecialidades(List<String> especialidades) {
        cbEspecialidad.getItems().setAll(especialidades);
    }

    public void setOnGenerar(Consumer<DatosFormulario> onGenerar) {
        this.onGenerar = onGenerar;
    }

    private void aplicarModo() {
        boolean esJefe = (this.modo == Modo.JEFE);

        boxEspecialidad.setVisible(esJefe);
        boxEspecialidad.setManaged(esJefe);
        cbEspecialidad.setDisable(!esJefe);
        limpiarError(cbEspecialidad);

        if (!esJefe) {
            cbEspecialidad.getSelectionModel().clearSelection();
        }

        lblSubtitulo.setText(
            esJefe
                ? "Selecciona el rango de fechas, la especialidad y el formato"
                : "Selecciona el rango de fechas y el formato de tu actividad"
        );

        String rutaImagen = esJefe
    ? "/multimedia/imagen/informe_jefe.png"
    : "/multimedia/imagen/informe_general.png";

        if (imgIcono != null && getClass().getResourceAsStream(rutaImagen) != null) {
            imgIcono.setImage(new Image(getClass().getResourceAsStream(rutaImagen)));
        }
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

    private void marcarError(Control control) {
        if (!control.getStyleClass().contains("campo-error")) {
            control.getStyleClass().add("campo-error");
        }
    }

    private void limpiarError(Control control) {
        control.getStyleClass().remove("campo-error");
    }

    private void limpiarTodosLosErrores() {
        limpiarError(dpDesde);
        limpiarError(dpHasta);
        limpiarError(cbFormato);
        limpiarError(cbEspecialidad);
    }

    @FXML
    private void onGenerarInforme() {
        limpiarTodosLosErrores();

        LocalDate desde = dpDesde.getValue();
        LocalDate hasta = dpHasta.getValue();
        String especialidad = cbEspecialidad.getValue();
        String formato = cbFormato.getValue();

        if (!formularioCompleto(desde, hasta, especialidad, formato)) {
            return;
        }

        if (onGenerar != null) {
            onGenerar.accept(new DatosFormulario(modo, desde, hasta, especialidad, formato));
        }
    }

    private boolean formularioCompleto(LocalDate desde, LocalDate hasta, String especialidad, String formato) {
        boolean valido = true;
        LocalDate hoy = LocalDate.now();

        if (desde == null || desde.isAfter(hoy)) {
            marcarError(dpDesde);
            valido = false;
        }
        if (hasta == null || hasta.isAfter(hoy)) {
            marcarError(dpHasta);
            valido = false;
        }
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            marcarError(dpDesde);
            marcarError(dpHasta);
            valido = false;
        }
        if (formato == null || formato.isBlank()) {
            marcarError(cbFormato);
            valido = false;
        }
        if (modo == Modo.JEFE && (especialidad == null || especialidad.isBlank())) {
            marcarError(cbEspecialidad);
            valido = false;
        }
        return valido;
    }
}