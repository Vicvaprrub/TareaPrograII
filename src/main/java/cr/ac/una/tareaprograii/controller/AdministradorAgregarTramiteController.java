/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.AppContext;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author Jothsiel
 */
public class AdministradorAgregarTramiteController extends Controller implements Initializable {

    @FXML
    private Button btnAgregar;
    
    private ListaTramites ObjTramite;
    @FXML
    private MFXTextField txfNombreTramite;
    @FXML
    private Button btnCancelarCrTr; //CrTr = Crear Tramite, la pestaña se llama asi
    @FXML
    private VBox vboxTramite;
    @FXML
    private GridPane gridEstaciones;
    @FXML
    private Button btnGuardarAsTr;//AsTr = Asignar Tramite, la pestaña se llama asi
    @FXML
    private Button btnCancelarAsTr;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
     public void initialize(){
     try {
            String content = Files.readString(Path.of("tramites.json"));
            Gson data = new Gson();
            ObjTramite = data.fromJson(content,ListaTramites.class);
        } catch (IOException e){
            e.printStackTrace();
        }
     }

    @FXML
    private void onActionBtnAgregar(ActionEvent event) {
        
        Tramite nuevoTramite = new Tramite( txfNombreTramite.getText(), true);
        ObjTramite.ListaTramites.add(nuevoTramite);
        
        try{
            Gson data = new Gson();
            java.nio.file.Files.writeString(Paths.get("tramites.json"), data.toJson(ObjTramite));
            AdministradorTramitesController controller = (AdministradorTramitesController) AppContext.getInstance().get("AdministradorTramitesController");
            if(controller!= null){
                controller.recargarTramites();
            }
         new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "El Tramite se guardó correctamente.");
         ((Stage)btnAgregar.getScene().getWindow()).close();
        }catch (IOException e){
            e.printStackTrace();
        }
        
        
        
    }

    @FXML
    private void onActionBtnCancelarCrTr(ActionEvent event) {
    }

    @FXML
    private void onActionBtnGuardarAsTr(ActionEvent event) {
    }

    @FXML
    private void onActionBtnCancelarAsTr(ActionEvent event) {
    }
}
    
