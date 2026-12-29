package controller.view;

import java.io.IOException;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class NavegadorView implements Initializable {

    @FXML
    private VBox opciones;
    @FXML
    private StackPane contenido;

    // Mapa ordenado: "Nombre del permiso / botón" -> "Ruta del FXML"
    private static final Map<String, String> VISTAS = new LinkedHashMap<>();

    static {
        VISTAS.put("Inicio", "/layout/view/Inicio.fxml");
        VISTAS.put("Paciente", "/layout/view/Paciente.fxml");
        VISTAS.put("Informe", "/layout/view/Informe.fxml");
    }

    private final ToggleGroup grupoNav = new ToggleGroup();
    private final Map<String, Node> vistasCargadas = new LinkedHashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Por defecto (mientras conectas el login), carga ambos módulos para probar
        setPermisos(List.of("Inicio","Paciente", "Informe"));
    }

    /**
     * Construye la barra de navegación y precarga únicamente las vistas
     * permitidas.
     *
     * @param permisos lista de nombres de módulos permitidos (ej. "Paciente",
     * "Informe")
     */
    public void setPermisos(List<String> permisos) {
        opciones.getChildren().clear();
        contenido.getChildren().clear();
        vistasCargadas.clear();

        if (permisos == null || permisos.isEmpty()) {
            return;
        }

        VISTAS.forEach((nombre, ruta) -> {
            if (!permisos.contains(nombre)) {
                return;
            }

            ToggleButton boton = crearBoton(nombre);
            opciones.getChildren().add(boton);
            cargarVista(nombre, ruta);
        });

        seleccionarPrimeraVista();
    }

    private ToggleButton crearBoton(String nombre) {
        ToggleButton boton = new ToggleButton(nombre);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.getStyleClass().add("nav-item");
        boton.setToggleGroup(grupoNav);
        boton.setOnAction(e -> navegar(boton));
        return boton;
    }

    private void cargarVista(String nombre, String ruta) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            Node vista = loader.load();

            vista.setVisible(false);
            vista.setManaged(false);
            contenido.getChildren().add(vista);
            vistasCargadas.put(nombre, vista);
        } catch (IOException e) {
            System.err.println("No se pudo cargar la vista '" + nombre + "' en: " + ruta);
            e.printStackTrace();
        }
    }

    private void seleccionarPrimeraVista() {
        if (opciones.getChildren().isEmpty()) {
            return;
        }
        ToggleButton primero = (ToggleButton) opciones.getChildren().get(0);
        navegar(primero);
    }

    private void navegar(ToggleButton elegido) {
        elegido.setSelected(true);
        mostrarVista(elegido.getText());
    }

    private void mostrarVista(String nombre) {
        vistasCargadas.forEach((clave, nodo) -> {
            boolean activa = clave.equals(nombre);
            nodo.setVisible(activa);
            nodo.setManaged(activa);
        });
    }
}
