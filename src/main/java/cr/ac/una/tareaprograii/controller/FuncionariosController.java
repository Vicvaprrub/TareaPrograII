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
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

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
    private Label lblNombreFuncionario;
    @FXML
    private Button btnRegresar;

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
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        // Limpiar el loader anterior antes de cargar el nuevo
        FlowController.getInstance().limpiarLoader("FuncionariosFichasView");
        FlowController.getInstance().goViewInWindowModal("FuncionariosRegistroView", stage, Boolean.FALSE);
    }

    @FXML
    private void onActionBtnGestionDeFichas(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        // Limpiar el loader anterior antes de cargar el nuevo
        FlowController.getInstance().limpiarLoader("FuncionariosRegistroView");
        FlowController.getInstance().goView("FuncionariosFichasView", stage);
    }

    @FXML
    private void onActionBtnRegresar(ActionEvent event) {
        FlowController.getInstance().goMain();
        ((Stage)btnRegresar.getScene().getWindow()).close();
    }
    
}
