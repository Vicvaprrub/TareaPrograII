/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.util.FlowController;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author Jothsiel
 */
public class KioscoPinPreferencialController extends Controller implements Initializable {

    @FXML
    private MFXButton btnConfirmar;
    @FXML
    private AnchorPane root;
    @FXML
    private MFXPasswordField pswClaveFuncionario;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    @Override
    public void initialize() {
      
    }

    @FXML
    private void onActionBtnConfirmar (ActionEvent event) {
       ((Stage)btnConfirmar.getScene().getWindow()).close();
    }
}
