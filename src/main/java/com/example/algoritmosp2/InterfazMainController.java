package com.example.algoritmosp2;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
public class InterfazMainController {
    @FXML private InterfazActualidadController interfazActualidadController;
    @FXML private InterfazPandemiaController  interfazPandemiaController;
    @FXML private Button resumenButton;
    private int terminarCount = 0;
    @FXML
    private void initialize() {
        resumenButton.setDisable(true);
        interfazActualidadController.setFin(this::terminarSimulacion);
        interfazPandemiaController.setFin(this::terminarSimulacion);
    }
    // Muestra el resumen de la simulación
    private void terminarSimulacion() {
        terminarCount++;
        if (terminarCount >= 2) {
            TextArea text = new TextArea(interfazActualidadController.getSimulacionActualidad().getResumen() + "\n\n" +
                    interfazPandemiaController.getSimulacion().getResumen());
            text.setEditable(false);
            text.setWrapText(true);
            text.setPrefSize(500, 500);
            resumenButton.setDisable(false);
            resumenButton.addEventHandler(ActionEvent.ACTION, event -> {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Resumen");
                alert.setHeaderText(null);
                alert.getDialogPane().setContent(text);
                alert.getDialogPane().setPrefSize(500, 500);
                alert.showAndWait();
            });
        }
    }
}
