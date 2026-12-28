module com.hazi {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.hazi to javafx.fxml;
    opens controller.component to javafx.fxml;
    opens controller.view to javafx.fxml;
    opens model to javafx.base, javafx.fxml;

    exports com.hazi;
    exports controller.view;
    exports model;
}
