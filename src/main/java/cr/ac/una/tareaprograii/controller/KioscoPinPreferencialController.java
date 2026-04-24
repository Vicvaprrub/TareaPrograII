/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.Formato;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseEvent;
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
        
        pswClaveFuncionario.delegateSetTextFormatter(Formato.getInstance().maxLengthFormat(6));
        
        //Ahora llama el teclado para ingresar el pin numerico, sin el boton de confirmar para evitar errores
        pswClaveFuncionario.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
    try {
        Stage stage = (Stage) pswClaveFuncionario.getScene().getWindow();

        double x = pswClaveFuncionario.localToScreen(pswClaveFuncionario.getBoundsInLocal()).getMinX();
        double y = pswClaveFuncionario.localToScreen(pswClaveFuncionario.getBoundsInLocal()).getMaxY();

        FlowController.getInstance().goViewInWindowModalAtPosition("TecladoKioscoView",stage,false,x,y);

        TecladoKioscoController controller = (TecladoKioscoController) FlowController.getInstance().getController("TecladoKioscoView");

        controller.setCampoDestino(pswClaveFuncionario);
        controller.setLimitePin(6);
        controller.setMostrarConfirmar(false);
    } catch (Exception ex) {
        ex.printStackTrace();
    }
});
        
        
    }    
    @Override
    public void initialize() {
      
    }
//Confirma que sea el pin
    @FXML
    private void onActionBtnConfirmar (ActionEvent event) {
        String pinIngresado = pswClaveFuncionario.getText().trim();
        if(pinIngresado.isEmpty()){
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "Debe ingresar el pin de administrador");
            return;
        }
        
        try {
            String content = Files.readString(Path.of("parametros.json"));
            Gson gson = new Gson();
            ParametrosEmpresa parametros = gson.fromJson(content, ParametrosEmpresa.class);
            if(parametros ==  null || parametros.getPinAdministrador() == null){
                new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "No hay pin configurado en parametros");
                return;
            }
            if(pinIngresado.equals(parametros.getPinAdministrador())){
                new Mensaje().showModal(Alert.AlertType.INFORMATION, "Exito", getStage(), "Acceso preferencial concedido. La ficha es preferencial");
                ((Stage)btnConfirmar.getScene().getWindow()).close();
                pswClaveFuncionario.clear();
            }
            else{
                new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "Pin incorrecto. Acceso denegado");
                pswClaveFuncionario.clear();
            }
        } catch (Exception e) {
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "Error al cargar los parametros");
            e.printStackTrace();
        }
       
    }
}
