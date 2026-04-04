/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.util.FlowController;
import io.github.palexdev.materialfx.controls.MFXButton;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

/**
 * FXML Controller class
 *
 * @author User
 */
public class FuncionariosController extends Controller implements Initializable {

    @FXML
    private MFXButton btnRegistroClientes;
    @FXML
    private MFXButton btnGestionDefichas;
    @FXML
    private MFXButton btnSalirfuncionario;
    @FXML
    private Label lblNombreFuncionario;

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
    private void onActionBtnRegistroClientes(ActionEvent event) {
        FlowController.getInstance().goView("FuncionariosRegistroView");
    }

    @FXML
    private void onActionBtnGestionDeFichas(ActionEvent event) {
        FlowController.getInstance().goView("FuncionariosFichasView");
    }

    @FXML
    private void onActionBtnSalirFuncionario(ActionEvent event) {
        FlowController.getInstance().salir();
    }
    
}
