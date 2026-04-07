/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.util.FlowController;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * FXML Controller class
 *
 * @author User
 */
public class ProyeccionController extends Controller implements Initializable {

    @FXML
    private Button btnRegresar;
    @FXML
    private Label textoMovil;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @Override
    public void initialize() {
     TranslateTransition animacion = new TranslateTransition(Duration.seconds(15), textoMovil);
     animacion.setFromX(600);
     animacion.setToX(-600);
     
     animacion.setCycleCount(TranslateTransition.INDEFINITE);
     animacion.play();
    }

    @FXML
    private void onActionBtnRegresar(ActionEvent event) {
        FlowController.getInstance().goMain();
        ((Stage)btnRegresar.getScene().getWindow()).close();
    }
}
