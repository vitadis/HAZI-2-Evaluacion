package controller.view;

import controller.component.CardInforme;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.layout.FlowPane;

public class InformeView implements Initializable {

    public enum Rol {
        DOCTOR, // Solo ve la card GENERAL
        JEFE    // Ve la card GENERAL y la card JEFE
    }

    @FXML
    private FlowPane contenedorCards;

    private Rol rol = Rol.JEFE;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarCardsSegunRol();
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        if (rol != null) {
            this.rol = rol;
            cargarCardsSegunRol();
        }
    }

    private void cargarCardsSegunRol() {
        if (contenedorCards == null) {
            return;
        }

        contenedorCards.getChildren().clear();

        // Todos los roles ven la card GENERAL
        agregarCard(CardInforme.Modo.GENERAL, null);

        // Si es JEFE, además se añade la card JEFE
        if (rol == Rol.JEFE) {
            agregarCard(
                CardInforme.Modo.JEFE,
                List.of("Cardiología", "Pediatría", "Traumatología")
            );
        }
    }

    private void agregarCard(CardInforme.Modo modo, List<String> especialidades) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/layout/component/CardInforme.fxml")
            );
            Parent cardNode = loader.load();
            CardInforme cardController = loader.getController();

            cardController.setModo(modo);

            if (especialidades != null) {
                cardController.setEspecialidades(especialidades);
            }

            cardController.setOnGenerar(datos -> {
                System.out.println("Informe solicitado (" + rol + "): " + datos);
            });

            contenedorCards.getChildren().add(cardNode);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}