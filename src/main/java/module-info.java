module com.example.bunkerpacifico {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.bunkerpacifico to javafx.fxml;
    opens com.example.bunkerpacifico.controller to javafx.fxml;
    exports com.example.bunkerpacifico;
}