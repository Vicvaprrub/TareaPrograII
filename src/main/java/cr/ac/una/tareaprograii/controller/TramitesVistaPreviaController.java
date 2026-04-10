/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.AppContext;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableView;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class TramitesVistaPreviaController extends Controller implements Initializable {

    /**
     * Initializes the controller class.
     */
    
    private ListaTramites ObjTramite;
    @FXML
    private TableView<Tramite> tablaTramites;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try{
        String content = Files.readString(Path.of("tramites.json"));
            Gson data = new Gson();
            ObjTramite = data.fromJson(content,ListaTramites.class);
            
            for(int i=0; i<ObjTramite.ListaTramites.size(); i++){
                
                tablaTramites.getItems().add(ObjTramite.ListaTramites.get(i));
            }
            
        }
        catch(Exception ex){
            java.util.logging.Logger.getLogger(AdministradorTramitesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error cargando vista previa de Tramites", ex);

        }
    }    

    public void recargarTramites(){
        try {
            String content = Files.readString(Path.of("tramites.json"));
            Gson data = new Gson();
            ObjTramite = data.fromJson(content, ListaTramites.class);
            tablaTramites.getItems().clear();
            for(int i =0; i< ObjTramite.ListaTramites.size(); i++){
            tablaTramites.getItems().add(ObjTramite.ListaTramites.get(i));
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(TramitesVistaPreviaController.class.getName()).log(java.util.logging.Level.SEVERE, "Error recargando vista previa de Tramites", ex);
        }
    }
    
    @Override
    public void initialize() {
        recargarTramites();
    }
    
}
