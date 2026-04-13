/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.App;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.AppContext;
import cr.ac.una.tareaprograii.util.FlowController;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class AdministradorTramitesController extends Controller implements Initializable {

    @FXML
    private VBox vboxCenter;
    @FXML
    private VBox vboxMiddle;
    @FXML
    private Button btnAgregarTramite;
    @FXML
    private TableView<?> tablaTramites;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnEditar;
    
    

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @Override
    public void initialize() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/TramitesResultadosBusquedaView.fxml"), FlowController.getInstance().getIdioma());
            Node tramitesView = loader.load();
            vboxMiddle.getChildren().clear();
            vboxMiddle.getChildren().add(tramitesView);
            FXMLLoader loader1 = new FXMLLoader(App.class.getResource("view/TramitesVistaPreviaView.fxml"), FlowController.getInstance().getIdioma());
            Node tramitesView1 = loader1.load();
            TramitesVistaPreviaController controller = loader1.getController();
            AppContext.getInstance().set("TramitesVistaPreviaController", controller);
            vboxCenter.getChildren().clear();
            vboxCenter.getChildren().add(tramitesView1);
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(AdministradorTramitesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error cargando vista previa de Tramites", ex);
        }
    }

    @FXML
    private void onActionBtnAgregarTramite(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().goViewInWindowModal("AdministradorAgregarTramite", stage, Boolean.FALSE);
        TramitesVistaPreviaController controller = (TramitesVistaPreviaController) AppContext.getInstance().get("TramitesVistaPreviaController");
            if(controller!= null){
                controller.recargarTramites();
            }
    }

    @FXML
    private void onActionBtnEliminar(ActionEvent event) {
    }

    @FXML
    private void onActionBtnEditar(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().goViewInWindowModal("AdministradorAgregarTramite", stage, Boolean.FALSE);
        TramitesVistaPreviaController controller = (TramitesVistaPreviaController) AppContext.getInstance().get("TramitesVistaPreviaController");
            if(controller!= null){
                controller.recargarTramites();
            }
    }
    
}
