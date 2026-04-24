/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.App;
import cr.ac.una.tareaprograii.model.Estacion;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.AppContext;
import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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
    private TableView<Tramite> tablaTramites;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnEditar;
    
    private ListaTramites ObjTramite;
    
    private ListaSucursales ObjSucursales;
    @FXML
    private MFXTextField txfBusquedaTramites;
    @FXML
    private TableColumn<Tramite, Boolean> colDisponible;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @Override
    public void initialize() {
        AppContext.getInstance().set("AdministradorTramitesController", this);
        colDisponible.setCellFactory(column -> new TableCell<Tramite, Boolean>(){
            private final CheckBox checkBox = new CheckBox();
            
            @Override
            protected void updateItem(Boolean item, boolean empty){
                super.updateItem(item, empty);
                if(empty || getTableRow() == null || getTableRow().getItem() == null){
                    setGraphic(null);
                }
                else{
                    Tramite tramite = (Tramite) getTableRow().getItem();
                    checkBox.setSelected(tramite.isActivo());
                    
                    // Actualizar el estado cuando el usuario cambie el checkbox
                    checkBox.setOnAction(e -> {
                        tramite.setActivo(checkBox.isSelected());
                        guardarTramites();
                    });
                    
                    setGraphic(checkBox);
                }
            }
        });
        recargarTramites();
        
        //Busqueda en tiempo real para el tramite
        txfBusquedaTramites.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrarTramites(newValue);
        });
        
        try {
        String contentSuc = Files.readString(Path.of("sucursales.json"));
        Gson data = new Gson();
        ObjSucursales = data.fromJson(contentSuc, ListaSucursales.class);
    } catch (IOException e) {
        e.printStackTrace();
    }
        
    }
    
    private void filtrarTramites(String filtro) {
        tablaTramites.getItems().clear();

        if (ObjTramite == null || ObjTramite.ListaTramites == null) {
            return;
        }

        if (filtro == null || filtro.isEmpty()) {
            tablaTramites.getItems().addAll(ObjTramite.ListaTramites);
            return;
        }

        String filtroLower = filtro.toLowerCase();

        for (Tramite tramite : ObjTramite.ListaTramites) {
            if (tramite.getNombre().toLowerCase().contains(filtroLower)) {

                tablaTramites.getItems().add(tramite);
            }
        }
    }
    
    // Metodo que recarga la lista de tramites desde el archivo.
    public void recargarTramites(){
        try {
            String content = Files.readString(Path.of("tramites.json"));
            Gson data = new Gson();
            ObjTramite = data.fromJson(content, ListaTramites.class);
            if(ObjTramite == null || ObjTramite.ListaTramites == null){
                ObjTramite = new ListaTramites();
                ObjTramite.ListaTramites = new ArrayList<>();
            }
            tablaTramites.getItems().clear();
            for(int i =0; i< ObjTramite.ListaTramites.size(); i++){
            tablaTramites.getItems().add(ObjTramite.ListaTramites.get(i));
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(AdministradorTramitesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error recargando Tramites", ex);
        }
    }
    
    // Metodo que guarda el estado actual de tramites y notifica cambios.
    private void guardarTramites(){
        try {
            Gson data = new Gson();
            Files.writeString(Paths.get("tramites.json"), data.toJson(ObjTramite));
            refrescarTodosLosControladores();
        } catch (IOException e) {
            java.util.logging.Logger.getLogger(AdministradorTramitesController.class.getName()).log(java.util.logging.Level.SEVERE, "Error guardando Tramites", e);
        }
    }

    @FXML
    // Metodo que abre la ventana para agregar un tramite nuevo.
    private void onActionBtnAgregarTramite(ActionEvent event) {
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().goViewInWindowModal("AdministradorAgregarTramite", stage, Boolean.FALSE);
        recargarTramites();
    }

    @FXML
// Metodo que elimina el tramite seleccionado y lo remueve de las sucursales.
private void onActionBtnEliminar(ActionEvent event) {

    Tramite seleccionado = tablaTramites.getSelectionModel().getSelectedItem();

    if (seleccionado != null) {

        boolean confirmar = new Mensaje().showConfirmation(
                "Eliminar Estacion",
                getStage(),
                "¿Seguro que deseas eliminar el trámite: " + seleccionado.getNombre() + "?"
        );

        if (confirmar) {
            String nombre = seleccionado.getNombre();
            ObjTramite.ListaTramites.removeIf(s -> s.getNombre().equals(nombre));

        for (Sucursal sucursal : ObjSucursales.ListaSucursales) {
             for (Estacion estacion : sucursal.getEstaciones()) {
                 estacion.getTramites().removeIf(t -> t.getNombre().equals(nombre));
             }
        }
        try {   
            Gson data = new Gson();
            Files.writeString(Paths.get("tramites.json"), data.toJson(ObjTramite));
            Files.writeString(Paths.get("sucursales.json"), data.toJson(ObjSucursales));
        } catch (IOException e) {
            e.printStackTrace();
        }
        refrescarTodosLosControladores();
        recargarTramites();
        new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "El tramite se elimino correctamente");
        }
    }
}

// Metodo que refresca controladores que usan la lista de tramites.
private void refrescarTodosLosControladores(){
    KioscoController kioscoController = (KioscoController) AppContext.getInstance().get("KioscoController");
    if(kioscoController != null){
        kioscoController.recargarTramites();
    }
}

    // Metodo que abre la ventana para editar el tramite seleccionado.
    @FXML
    private void onActionBtnEditar(ActionEvent event) {
        Tramite seleccionado = tablaTramites.getSelectionModel().getSelectedItem();
        if(seleccionado == null){
            new Mensaje().showModal(Alert.AlertType.WARNING,"", getStage(), "Por favor selecciona un tramite para editar");
            return;
        }
        AppContext.getInstance().set("TramiteAEditar", seleccionado.getNombre());
        Stage stage = (Stage)((Node) event.getSource()).getScene().getWindow();
        FlowController.getInstance().goViewInWindowModal("AdministradorAgregarTramite", stage, Boolean.FALSE);
        recargarTramites();
    }
}