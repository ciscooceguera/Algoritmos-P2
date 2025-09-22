module com.example.algoritmosp2 {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.algoritmosp2 to javafx.fxml;
    exports com.example.algoritmosp2;
}