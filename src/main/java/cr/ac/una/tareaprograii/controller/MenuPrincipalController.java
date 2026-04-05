/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.util.FlowController;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class MenuPrincipalController extends Controller implements Initializable {

    @FXML
    private Button btnAdministrador;
    @FXML
    private Button btnFuncionarios;
    @FXML
    private Button btnKiosco;
    @FXML
    private Button btnProyeccion;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    @FXML
    private void onActionBtnAdministrador(ActionEvent event) {
        FlowController.getInstance().goViewInWindow("AdministradorView");
        ((Stage)btnAdministrador.getScene().getWindow()).close();
    }
    
    @FXML
    private void onActionBtnFuncionarios(ActionEvent event) {
        FlowController.getInstance().goViewInWindow("FuncionariosView");
        ((Stage)btnFuncionarios.getScene().getWindow()).close();
    }

    @FXML
    private void onActionBtnKiosco(ActionEvent event) {
        FlowController.getInstance().goViewInWindow("KioscoView");
        ((Stage)btnKiosco.getScene().getWindow()).close();
    }

    @FXML
    private void onActionBtnProyeccion(ActionEvent event) {
        FlowController.getInstance().goViewInWindow("ProyeccionView");
        ((Stage)btnProyeccion.getScene().getWindow()).close();
    }
    
    @FXML
    private void onActionBtnSalir(ActionEvent event) {
        FlowController.getInstance().salir();
    }

    @Override
    public void initialize() {
        
    }
    
}
