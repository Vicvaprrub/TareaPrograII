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
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.scene.control.Alert;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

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
    @FXML
    private TableView<Sucursal> tvSucursales;
    @FXML
    private TableColumn<Sucursal, String> colNombreSucursal;
    @FXML
    private TableColumn<Sucursal, Void> colEstacionesSucur;
    @FXML
    private MFXTextField txfBusquedaSucursales;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        AppContext.getInstance().set("AdministradorSucursalesController", this);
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
    
    //Busqueda en tiempo real para las sucursales
        txfBusquedaSucursales.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrarSucursales(newValue);
        });

    cargarSucursales();
    }
    
     @Override
    public void initialize() {
        AppContext.getInstance().set("AdministradorSucursalesController", this);
        cargarSucursales();
    }
    
    private void filtrarSucursales(String filtro) {
        tvSucursales.getItems().clear();

        if (ObjSucursales == null || ObjSucursales.ListaSucursales == null) {
            return;
        }

        if (filtro == null || filtro.isEmpty()) {
            tvSucursales.getItems().addAll(ObjSucursales.ListaSucursales);
            return;
        }

        String filtroLower = filtro.toLowerCase();

        for (Sucursal sucursal : ObjSucursales.ListaSucursales) {
            if (sucursal.getNombre().toLowerCase().contains(filtroLower)) {

                tvSucursales.getItems().add(sucursal);
            }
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
        cargarSucursales();
    }

    @FXML
    private void onActionBtnEliminar(ActionEvent event) {
        eliminarSucursal();
    }

    @FXML
    private void onActionBtnEditar(ActionEvent event) {
        Sucursal seleccionada = tvSucursales.getSelectionModel().getSelectedItem();
        if(seleccionada == null){
            new Mensaje().showModal(Alert.AlertType.WARNING, "", getStage(), "Por favor, selecciona una sucursal para editar");
            return;
        }
        AppContext.getInstance().set("SucursalAEditar", seleccionada);
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().limpiarLoader("SucursalesView");
        FlowController.getInstance().goViewInWindowModal("SucursalesAgregarView", stage, Boolean.FALSE);
        cargarSucursales();
    }
    
    public void cargarSucursales(){
        try{
        String content = Files.readString(Path.of("sucursales.json"));
            Gson data = new Gson();
            ObjSucursales = data.fromJson(content,ListaSucursales.class);
            
            tvSucursales.getItems().clear();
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

            cargarSucursales();
        }
    }
        
    } 
}
