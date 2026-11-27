module com.example.bunkerpacifico {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.bunkerpacifico to javafx.fxml;
    exports com.example.bunkerpacifico;
}