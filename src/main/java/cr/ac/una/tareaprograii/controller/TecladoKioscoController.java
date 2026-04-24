/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXButton;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputControl;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author USUARIO UNA P
 */
public class TecladoKioscoController extends Controller implements Initializable {


    private TextInputControl campoDestino;
    
    private int limitePin = 13;
    private boolean mostrarConfirmar = true;
    
    @FXML
    private MFXButton btnConfirmarCedula;
    
    /**
     * Initializes the controller class.
     */
    
    public void setLimitePin(int limitePin) {
    this.limitePin = limitePin;
}
    public void setMostrarConfirmar(boolean mostrar) {
    this.mostrarConfirmar = mostrar;
    btnConfirmarCedula.setVisible(mostrar);
    btnConfirmarCedula.setManaged(mostrar);
}
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
     @Override
    public void initialize() {
        
    }

    
    public void setCampoDestino(TextInputControl campo) {
    this.campoDestino = campo;
}
    
    
   @FXML
private void onActionTeclado(ActionEvent event) {

    MFXButton b = (MFXButton) event.getSource();
    String valor = b.getText();

    if (campoDestino == null) return;

  
    if (valor.equals("Borrar")) {
        String t = campoDestino.getText();
        if (!t.isEmpty()) {
            campoDestino.setText(t.substring(0, t.length() - 1));
        }
    }

   
    else {
        campoDestino.appendText(valor);

        
        if (campoDestino.getText().length() == limitePin) {
            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene()
                    .getWindow();
            stage.close();
        }
    }
}

    @FXML
private void onActionConfirmarCedula(ActionEvent event) {
    if (campoDestino == null) return;
    
    String cedula = campoDestino.getText().trim();
    
    if (cedula.length() < 9 || cedula.length() == 11 || cedula.length() > 12) {
        new Mensaje().showModal(Alert.AlertType.INFORMATION, "Error", getStage(), "La identificación debe tener entre 9 o 12 dígitos.");
        return;
    }
    
    KioscoController kiosco = (KioscoController) FlowController.getInstance().getController("KioscoView");
    kiosco.validarClientePorCedula(cedula);
    
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
}
}
