/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXButton;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * FXML Controller class
 *
 * @author vicda
 */
public class SucursalesVistaPreviaController extends Controller implements Initializable {

    @FXML
    public TableView<Sucursal> tvSucursales;

    private ListaSucursales ObjSucursales;
    @FXML
    private TableColumn<Sucursal, String> colNombreSucursal;
    @FXML
    private MFXButton btnEliminarSucursal;
    @FXML
    private TableColumn<Sucursal, Void> colEstacionesSucur;

    
    /**
     * Initializes the controller class.
     */
    @Override
public void initialize(URL url, ResourceBundle rb) {

    colNombreSucursal.setCellValueFactory(new PropertyValueFactory<>("nombre"));

    // columna de botones
    colEstacionesSucur.setCellFactory(param -> new TableCell<Sucursal, Void>() {

        private MFXButton btn = new MFXButton("Estaciones");

        {
            btn.setOnAction(event -> {

                Sucursal sucursal = getTableView().getItems().get(getIndex());

                FlowController.getInstance().goViewInWindowParaSucursal("SucursalesEstacionesView",sucursal.getId());
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);

            if (empty) {
                setGraphic(null);
            } else {
                setGraphic(btn);
            }
        }
    });

    cargarSucursales();
}   

    @Override
    public void initialize() {
        
        
        
        
        
        
        
    }
    
    private void cargarSucursales(){
         
        try{
        String content = Files.readString(Path.of("sucursales.json"));
            Gson data = new Gson();
            ObjSucursales = data.fromJson(content,ListaSucursales.class);
            
            
            if(ObjSucursales != null && ObjSucursales.ListaSucursales != null){
                for(Sucursal sucursal : ObjSucursales.ListaSucursales){
                  tvSucursales.getItems().add(sucursal );
                    
                    
                    
                    
                    
                    
                }
            }
        }
        catch(Exception ex){
            java.util.logging.Logger.getLogger(AdministradorSucursalesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error cargando Sucursales", ex);

        }
        
    }

    @FXML
    private void onActionBtnEliminarSucursal(ActionEvent event) {
        eliminarSucursal();
}
        
    public void eliminarSucursal(){
        
        
         Sucursal seleccionada = tvSucursales.getSelectionModel().getSelectedItem();

    if (seleccionada != null) {

     
        boolean confirmar = new Mensaje().showConfirmation(
                "Eliminar Sucursal",
                getStage(),
                "¿Seguro que deseas eliminar la sucursal: " + seleccionada.getNombre() + "?"
        );

       
        if (confirmar) {

            ObjSucursales.ListaSucursales.removeIf(s -> s.getId() == seleccionada.getId());

            try {
                Gson data = new Gson();
                Files.writeString(Paths.get("sucursales.json"), data.toJson(ObjSucursales));
            } catch (IOException e) {
                e.printStackTrace();
            }

            tvSucursales.getItems().setAll(ObjSucursales.ListaSucursales);
        }
    }
        
    }   
 
    
}
