package com.example.algoritmosp2;

import Logica.SimulacionActualidad;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.Duration;

public class InterfazActualidadController {
    // Componentes
    @FXML private TextArea caja0, caja1, caja2, caja3, caja4, caja5, caja6, caja7, caja8, caja9, caja10, caja11;
    @FXML private TextField txtTiempo;
    // Atributos manejo de interfaz
    private TextArea[] areas;
    private SimulacionActualidad simulacion;
    private Timeline bucleUI;
    private Runnable accionAlTerminar;
    private boolean flag = false;
    // Inicializa los componentes de la interfaz
    @FXML
    public void initialize() {
        areas = new TextArea[]{caja0,caja1,caja2,caja3,caja4,caja5,caja6,caja7,caja8,caja9,caja10,caja11};
        simulacion = new SimulacionActualidad();
        simulacion.setVelocidad(1);
        simulacion.comenzar();
        bucleUI = new Timeline(new KeyFrame(Duration.millis(100), e -> actualizarUI()));
        bucleUI.setCycleCount(Timeline.INDEFINITE);
        bucleUI.play();
    }
    // Retorna la simulación
    public SimulacionActualidad getSimulacionActualidad() {
        return simulacion;
    }
    // Registra una acción para ejecutarla al terminar
    public void setFin(Runnable r) { this.accionAlTerminar = r; }
    // Refresca la interfaz
    private void actualizarUI() {
        double t = simulacion.getTiempo();
        String tStr = String.format("%.1f", t);
        txtTiempo.setText("Tiempo: " + tStr + " s" );
        int[] porCaja = simulacion.getNumClientesPorCaja();
        for (int i = 0; i < areas.length; i++) {
            int n = (i < porCaja.length) ? porCaja[i] : 0;
            if (n < 0) n = 0;
            areas[i].setText(String.valueOf(n));
        }
        if (!simulacion.continuarSimulacion() && !flag) {
            flag = true;
            if (bucleUI != null) bucleUI.stop();
            if (accionAlTerminar != null) accionAlTerminar.run();
        }
    }
}
