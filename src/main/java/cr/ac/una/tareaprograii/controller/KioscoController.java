/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import cr.ac.una.tareaprograii.model.Estacion;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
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
    private Button btnRegresar;
    @FXML
    private GridPane gpKioskoTramites;
    
    
    private ListaSucursales objSucursales;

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
      
        objSucursales = ListaSucursales.leerJason();
        List<Tramite> lTramites = new ArrayList<Tramite>();
        
        for(Sucursal s : objSucursales.ListaSucursales){
            if(s.getId() == 2){
                for(Estacion e : s.estaciones){
                    
                    for(Tramite t : e.getTramites()){
                        
                        if(!lTramites.stream().filter(o -> o.getNombre().equals(t.getNombre())).findFirst().isPresent()){
                            lTramites.add(t);
                        }
                    }
                    
                    
                }
            }
        }
        
        int gpx = 0,gpy = 0;
        
        for(Tramite t : lTramites){
            
            MFXButton b = new MFXButton(t.getNombre());
            b.setOnAction(e->{
                new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(),
                t.getNombre() +"!");
            });
            
            gpKioskoTramites.add(b, gpy, gpx);
            gpy++;
            if(gpy > 1){
                gpx++;
                gpy =0;
            }
        }
    }

    @FXML
    private void onActionBtnRegresar(ActionEvent event) {
        FlowController.getInstance().goMain();
        ((Stage)btnRegresar.getScene().getWindow()).close();
    }
}