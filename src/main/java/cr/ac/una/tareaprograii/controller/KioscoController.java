/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.util.FlowController;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
/**
 * FXML Controller class
 *
 * @author User
 */
public class KioscoController extends Controller implements Initializable {

    @FXML
    private MFXButton btnImprimir;
    @FXML
    private MFXButton btnPreferencial;
    @FXML
    private BorderPane root;
    @FXML
    private MFXTextField txfCedula;
    @FXML
    private MFXButton btnRegistroKiosco;
    @FXML
    private Button btnRegresar;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    @FXML
    public void onActionBtnPreferencial(ActionEvent event){
        FlowController.getInstance().goViewInWindow("KioscoPinPreferencialView");
    }
    
    @Override
    public void initialize() {
      
    }

    @FXML
    private void onActionBtnRegistroKiosco(ActionEvent event) {
         FlowController.getInstance().goViewInWindow("funcionariosRegistroView");
    }

    @FXML
    private void onActionBtnRegresar(ActionEvent event) {
        FlowController.getInstance().goMain();
        ((Stage)btnRegresar.getScene().getWindow()).close();
    }
}