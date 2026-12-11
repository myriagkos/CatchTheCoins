module com.example.catchthecoins {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.catchthecoins to javafx.fxml;
    exports com.example.catchthecoins;
}