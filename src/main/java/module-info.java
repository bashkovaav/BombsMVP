module com.example.bombsmvp {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.bombsmvp to javafx.fxml;
    exports com.example.bombsmvp;
}