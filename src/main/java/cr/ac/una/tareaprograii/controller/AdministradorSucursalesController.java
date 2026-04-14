/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.util.FlowController;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import cr.ac.una.tareaprograii.App;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.util.AppContext;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class AdministradorSucursalesController extends Controller implements Initializable  {

    @FXML
    private Button btnAgregar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnEditar;
    @FXML
    private VBox vboxCenter;
    @FXML
    private VBox vboxSucursales;
    
    private ListaSucursales ObjSucursales;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
     @Override
    public void initialize() {
        //Guardar referencia de este controller
        AppContext.getInstance().set("AdministradorSucursalesController", this);
        
        cargarSucursales();
        
        // Cargar la vista previa de Sucursales en el center por defecto
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/SucursalesVistaPreviaView.fxml"), FlowController.getInstance().getIdioma());
            Node sucursalesView = loader.load();
            vboxCenter.getChildren().clear();
            vboxCenter.getChildren().add(sucursalesView);
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(AdministradorSucursalesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error cargando vista previa de Sucursales", ex);
        }
    }

    private void onActionBtnMantenimientoEstaciones(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        // Limpiar loader anterior para evitar conflictos de nodos
        FlowController.getInstance().limpiarLoader("SucursalesView");
        FlowController.getInstance().goView("SucursalesEstacionesView", stage);
    }

    @FXML
    private void onActionBtnAgregar(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().limpiarLoader("SucursalesView");
        FlowController.getInstance().goViewInWindowModal("SucursalesAgregarView", stage, Boolean.FALSE);
    }

    @FXML
    private void onActionBtnEliminar(ActionEvent event) {
        
        
        SucursalesVistaPreviaController controller = (SucursalesVistaPreviaController) AppContext.getInstance().get("SucursalesVistaPreviaController");
            if(controller!= null){
                controller.eliminarSucursal();
            } 
        
        
       
    }

    @FXML
    private void onActionBtnEditar(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().limpiarLoader("SucursalesView");
        FlowController.getInstance().goViewInWindowModal("SucursalesAgregarView", stage, Boolean.FALSE);
    }
    
    private void cargarSucursales(){
        try{
        String content = Files.readString(Path.of("sucursales.json"));
            Gson data = new Gson();
            ObjSucursales = data.fromJson(content,ListaSucursales.class);
            
            vboxSucursales.getChildren().clear();
            if(ObjSucursales != null && ObjSucursales.ListaSucursales != null){
                for(Sucursal sucursal : ObjSucursales.ListaSucursales){
                    agregarSucursalAlVBox(sucursal);
                    
                    
                    
                    
                    
                    
                }
            }
        }
        catch(Exception ex){
            java.util.logging.Logger.getLogger(AdministradorSucursalesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error cargando Sucursales", ex);

        }
    }
    
    public void agregarSucursalAlVBox(Sucursal sucursal){
        Button btnSucursal = new Button (sucursal.getNombre());
        btnSucursal.setId("btn"+sucursal.getNombre());
        btnSucursal.setUserData(sucursal);
        btnSucursal.setOnAction(e->{
            FlowController.getInstance().goViewInWindow("SucursalesEstacionesView");
           System.out.println("Sucursal seleccionada: "+sucursal.getNombre());
        });
        vboxSucursales.getChildren().add(btnSucursal);
    }
}
