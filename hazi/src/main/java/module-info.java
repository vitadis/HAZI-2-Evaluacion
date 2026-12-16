module com.hazi {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.hazi to javafx.fxml;
    exports com.hazi;
}
