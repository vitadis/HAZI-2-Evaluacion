package com.hazi;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * JavaFX App
 */
public class App extends Application {
    
    private static Scene scene;
    
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("/layout/view/Login"), 640, 480);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
    
    public static void setRoot(String fxmlPath) throws IOException {
        scene.setRoot(loadFXML(fxmlPath));
    }
    
    private static Parent loadFXML(String fxmlPath) throws IOException {
        // Asegura que empiece por "/" (ruta absoluta desde resources)
        String path = fxmlPath.startsWith("/") ? fxmlPath : "/" + fxmlPath;
        if (!path.endsWith(".fxml")) {
            path += ".fxml";
        }
        
        URL resource = App.class.getResource(path);
        if (resource == null) {
            throw new IOException("No se encontró el FXML en: " + path);
        }
        
        FXMLLoader fxmlLoader = new FXMLLoader(resource);
        return fxmlLoader.load();
    }
    
    public static void main(String[] args) {
        launch();
    }
}
