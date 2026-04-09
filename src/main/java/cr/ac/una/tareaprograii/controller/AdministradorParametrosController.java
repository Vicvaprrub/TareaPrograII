/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author User
 */
public class AdministradorParametrosController extends Controller implements Initializable {

    @FXML
    private MFXTextField txfNombreEmpresa;
    @FXML
    private MFXButton btnGuardarNombre;
    private ParametrosEmpresa ObjParametro;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            String content = Files.readString(Path.of("parametros.json"));
            Gson data = new Gson();
            ObjParametro = data.fromJson(content,ParametrosEmpresa.class);
            txfNombreEmpresa.setText(ObjParametro.Nombre);
            
        } catch (Exception e) {
        }
    }    

    @FXML
    private void onActionGuardarNombre(ActionEvent event) {
        ObjParametro.setNombre(txfNombreEmpresa.getText());
        
        try{
            Gson data = new Gson();
            java.nio.file.Files.writeString(Paths.get("parametros.json"), data.toJson(ObjParametro));
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "El nombre se guardó correctamente.");
            ((Stage)btnGuardarNombre.getScene().getWindow()).close();
        }catch (IOException e){
            e.printStackTrace();
        }
    }
    
    public void initialize(){
        
    }
}
