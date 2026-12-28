package controller.view;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class InicioView implements Initializable {

    @FXML
    private FlowPane contenedorPaneles;

    @FXML
    private VBox cardProximasCitas;
    @FXML
    private VBox cardResumenPacientes;
    @FXML
    private VBox cardCitasPendientes;
    @FXML
    private VBox cardNotificaciones;

    @FXML
    private ListView<String> ListaProximasCitas;
    @FXML
    private ListView<String> ListListaResumenDeTusPacientes;
    @FXML
    private ListView<String> ListasTusCitasPendientes;
    @FXML
    private ListView<String> ListasNotificaciones;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarResponsive();
        cargarDatosRaw();
    }

    private void configurarResponsive() {
        List<VBox> cards = List.of(
                cardProximasCitas,
                cardResumenPacientes,
                cardCitasPendientes,
                cardNotificaciones
        );

        contenedorPaneles.widthProperty().addListener((obs, oldW, newW) -> {
            double anchoDisponible = newW.doubleValue()
                    - contenedorPaneles.getPadding().getLeft()
                    - contenedorPaneles.getPadding().getRight();

            // 2 columnas si hay espacio suficiente, 1 columna si la ventana es estrecha
            int columnas = anchoDisponible >= 600 ? 2 : 1;
            double gapTotal = (columnas - 1) * contenedorPaneles.getHgap();
            double anchoCard = Math.max(260, (anchoDisponible - gapTotal) / columnas);

            for (VBox card : cards) {
                card.setPrefWidth(anchoCard);
            }
        });
    }

    private void cargarDatosRaw() {
        ListaProximasCitas.setItems(FXCollections.observableArrayList(
                "09:30 - Lucía Gómez (Revisión general)",
                "10:15 - Carlos Martín (Control de tensión)",
                "11:00 - Ane Etxebarria (Resultados analítica)",
                "12:30 - Jon Arrieta (Primera consulta)",
                "16:00 - Elena Navarro (Seguimiento)"
        ));

        ListListaResumenDeTusPacientes.setItems(FXCollections.observableArrayList(
                "Pacientes totales: 42",
                "Nuevos este mes: 6",
                "Pacientes con alergias registradas: 14",
                "Revisiones completadas esta semana: 19",
                "Pendientes de seguimiento: 8"
        ));

        ListasTusCitasPendientes.setItems(FXCollections.observableArrayList(
                "Confirmar cita - Marta Ruiz (Mañana 10:00)",
                "Reprogramar - Pablo Soto (Pendiente)",
                "Pendiente de firma - Informe #1042",
                "Confirmar analítica - Sergio Vega (Jueves 08:30)"
        ));

        ListasNotificaciones.setItems(FXCollections.observableArrayList(
                "Nuevo resultado de laboratorio para Ane Etxebarria",
                "Recordatorio: reunión de equipo a las 14:00",
                "Actualización de datos de contacto: Lucía Gómez",
                "Copia de seguridad completada correctamente"
        ));
    }
}
