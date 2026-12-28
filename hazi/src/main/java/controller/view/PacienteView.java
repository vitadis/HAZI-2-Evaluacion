package controller.view;

import controller.component.FichaPaciente;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Paciente;

public class PacienteView implements Initializable {

    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cbFiltroEstado;
    @FXML
    private Button btnNuevoPaciente;
    @FXML
    private Button btnEditarFicha;

    @FXML
    private TableView<Paciente> tblPacientes;
    @FXML
    private TableColumn<Paciente, String> colId;
    @FXML
    private TableColumn<Paciente, String> colDni;
    @FXML
    private TableColumn<Paciente, String> colNombreCompleto;
    @FXML
    private TableColumn<Paciente, String> colFechaNacimiento;
    @FXML
    private TableColumn<Paciente, String> colTelefono;
    @FXML
    private TableColumn<Paciente, String> colAlergias;

    @FXML
    private StackPane contenedorFicha;
    @FXML
    private VBox boxSeguimientos;

    private final ObservableList<Paciente> listaPacientes = FXCollections.observableArrayList();
    private FilteredList<Paciente> listaFiltrada;
    private FichaPaciente fichaController;
    private Paciente pacienteSeleccionado;
    private int siguienteId = 1;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarTabla();
        cargarComponenteFicha();
        cargarDatosPrueba();
        configurarFiltro();
        btnEditarFicha.setDisable(true);
    }

    private void configurarFiltro() {
        listaFiltrada = new FilteredList<>(listaPacientes, p -> true);

        SortedList<Paciente> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tblPacientes.comparatorProperty());

        tblPacientes.setItems(listaOrdenada);
    }

    @FXML
    private void onBuscarKeyTyped(KeyEvent event) {
        Platform.runLater(this::aplicarFiltro);
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() != null
                ? txtBuscar.getText().trim().toLowerCase()
                : "";

        listaFiltrada.setPredicate(paciente -> {
            if (texto.isEmpty()) {
                return true;
            }

            String nombreCompleto = (paciente.getNombre() + " " + paciente.getApellido()).toLowerCase();
            String dni = paciente.getDni() != null ? paciente.getDni().toLowerCase() : "";
            String telefono = paciente.getTelefono() != null ? paciente.getTelefono().toLowerCase() : "";

            return nombreCompleto.contains(texto)
                    || dni.contains(texto)
                    || telefono.contains(texto);
        });
    }

    private void cargarDatosPrueba() {
        listaPacientes.addAll(
                new Paciente(
                        siguienteId++,
                        "12345678A",
                        "Lucía",
                        "Gómez Ruiz",
                        "SAN-001234",
                        "Mujer",
                        LocalDate.of(1992, 5, 14),
                        "611223344",
                        "lucia.gomez@email.com",
                        "Calle Mayor 12, Bilbao",
                        "Penicilina",
                        "O+"
                ),
                new Paciente(
                        siguienteId++,
                        "87654321B",
                        "Carlos",
                        "Martín Pérez",
                        "SAN-005678",
                        "Hombre",
                        LocalDate.of(1985, 11, 3),
                        "622334455",
                        "carlos.martin@email.com",
                        "Av. Libertad 45, San Sebastián",
                        "",
                        "A+"
                ),
                new Paciente(
                        siguienteId++,
                        "45678912C",
                        "Ane",
                        "Etxebarria López",
                        "SAN-009012",
                        "Mujer",
                        LocalDate.of(2001, 2, 28),
                        "633445566",
                        "ane.etxebarria@email.com",
                        "Gran Vía 8, Vitoria-Gasteiz",
                        "Polen, frutos secos",
                        "B-"
                ),
                new Paciente(
                        siguienteId++,
                        "33445566D",
                        "Jon",
                        "Arrieta Solís",
                        "SAN-003344",
                        "Hombre",
                        LocalDate.of(1974, 8, 19),
                        "644556677",
                        "jon.arrieta@email.com",
                        "Calle Sol 22, Bilbao",
                        null,
                        "AB+"
                ),
                new Paciente(
                        siguienteId++,
                        "99887766E",
                        "Elena",
                        "Navarro Díaz",
                        "SAN-007788",
                        "Mujer",
                        LocalDate.of(1998, 12, 9),
                        "655667788",
                        "elena.navarro@email.com",
                        "Plaza Nueva 5, Bilbao",
                        "Ibuprofeno",
                        "O-"
                )
        );
    }

    private void configurarTabla() {
        colId.setCellValueFactory(cell -> new SimpleStringProperty(
                String.valueOf(cell.getValue().getIdPaciente())
        ));
        colDni.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDni()
        ));
        colNombreCompleto.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getNombre() + " " + cell.getValue().getApellido()
        ));
        colFechaNacimiento.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFechaNacimiento() != null
                ? cell.getValue().getFechaNacimiento().toString()
                : ""
        ));
        colTelefono.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getTelefono()
        ));
        colAlergias.setCellValueFactory(cell -> {
            String alergias = cell.getValue().getAlergias();
            boolean tiene = alergias != null && !alergias.isBlank();
            return new SimpleStringProperty(tiene ? "Sí" : "No");
        });

        tblPacientes.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            pacienteSeleccionado = newVal;
            mostrarPacienteSeleccionado();
        });
    }

    private void cargarComponenteFicha() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/layout/component/FichaPaciente.fxml")
            );
            Parent fichaNode = loader.load();
            fichaController = loader.getController();

            fichaController.setOnGuardar(paciente -> {
                if (fichaController.getModo() == FichaPaciente.Modo.CREAR) {
                    paciente.setIdPaciente(siguienteId++);
                    listaPacientes.add(paciente);
                    System.out.println("Crear paciente: " + paciente);
                } else {
                    int index = listaPacientes.indexOf(pacienteSeleccionado);
                    if (index >= 0) {
                        listaPacientes.set(index, paciente);
                    }
                    System.out.println("Actualizar paciente: " + paciente);
                }
                pacienteSeleccionado = paciente;
                tblPacientes.getSelectionModel().select(paciente);
                fichaController.setModo(FichaPaciente.Modo.VISUALIZAR);
                actualizarVisibilidadPaneles(true);
            });

            fichaController.setOnCancelar(() -> {
                fichaController.setDatos(pacienteSeleccionado);
                fichaController.setModo(FichaPaciente.Modo.VISUALIZAR);
                actualizarVisibilidadPaneles(pacienteSeleccionado != null);
            });

            fichaController.setOnVerHistorial(paciente -> {
                System.out.println("Abrir historial médico de: " + paciente.getNombre() + " " + paciente.getApellido());
            });

            contenedorFicha.getChildren().setAll(fichaNode);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void mostrarPacienteSeleccionado() {
        if (fichaController == null) {
            return;
        }
        fichaController.setDatos(pacienteSeleccionado);
        fichaController.setModo(FichaPaciente.Modo.VISUALIZAR);
        actualizarVisibilidadPaneles(pacienteSeleccionado != null);
    }

    private void actualizarVisibilidadPaneles(boolean hayPaciente) {
        boolean esVisualizar = fichaController.getModo() == FichaPaciente.Modo.VISUALIZAR;
        btnEditarFicha.setVisible(esVisualizar);
        btnEditarFicha.setManaged(esVisualizar);
        btnEditarFicha.setDisable(!hayPaciente);

        boolean mostrarSeguimientos = hayPaciente && fichaController.getModo() != FichaPaciente.Modo.CREAR;
        boxSeguimientos.setVisible(mostrarSeguimientos);
        boxSeguimientos.setManaged(mostrarSeguimientos);
    }

    @FXML
    private void onNuevoPaciente() {
        if (fichaController == null) {
            return;
        }
        tblPacientes.getSelectionModel().clearSelection();
        pacienteSeleccionado = null;
        fichaController.setModo(FichaPaciente.Modo.CREAR);
        actualizarVisibilidadPaneles(false);
    }

    @FXML
    private void onEditarFicha() {
        if (fichaController == null || pacienteSeleccionado == null) {
            return;
        }
        fichaController.setModo(FichaPaciente.Modo.MODIFICABLE);
        actualizarVisibilidadPaneles(true);
    }
}
