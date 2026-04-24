/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.Estacion;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.ListaTramites;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.model.Tramite;
import cr.ac.una.tareaprograii.util.AppContext;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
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
    
    private ListaSucursales ObjSucursales;
    @FXML
    private MFXTextField txfNombreTramite;
    @FXML
    private Button btnCancelarCrTr; //CrTr = Crear Tramite, la pestaña se llama asi
    
    private boolean tramiteEnEdicion = false;
    
    private String nombreAnterior = null;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
     public void initialize(){
     cargarDatos();
     String nombreTramiteAEditar = (String) AppContext.getInstance().get("TramiteAEditar");
     if(nombreTramiteAEditar != null){
         nombreAnterior = nombreTramiteAEditar;
         txfNombreTramite.setText(nombreTramiteAEditar);
         btnAgregar.setText("Guardar Cambios");
         AppContext.getInstance().delete("TramiteAEditar");
         tramiteEnEdicion = true;
     }
     else{
         txfNombreTramite.clear();
         tramiteEnEdicion = false;
         btnAgregar.setText("Agregar Tramite");
     }
     }
     
     // Metodo que carga tramites y sucursales desde los archivos JSON.
     private void cargarDatos(){
         try {
            String content = Files.readString(Path.of("tramites.json"));
            Gson data = new Gson();
            ObjTramite = data.fromJson(content,ListaTramites.class);
            if(ObjTramite == null || ObjTramite.ListaTramites == null){
                ObjTramite = new ListaTramites();
                ObjTramite.ListaTramites = new ArrayList<>();
            }
        } catch (IOException e){
            e.printStackTrace();
            ObjTramite = new ListaTramites();
            ObjTramite.ListaTramites = new ArrayList<>();
        }
         try {
             String contentSuc = Files.readString(Path.of("sucursales.json"));
             Gson data = new Gson();
             ObjSucursales = data.fromJson(contentSuc, ListaSucursales.class);
         } catch (Exception e) {
         }
     }

    @FXML
    // Metodo que agrega o actualiza un tramite y guarda los cambios.
    private void onActionBtnAgregar(ActionEvent event) {
        String nuevoNombre = txfNombreTramite.getText().trim();
        if(nuevoNombre.isEmpty()){
            new Mensaje().showModal(Alert.AlertType.WARNING, "", getStage(), "Por favor, ingresa un nombre para el tramite");
            return;
        }
        try{
            if(tramiteEnEdicion){
                for(Tramite t : ObjTramite.ListaTramites){
                    if(t.getNombre().equals(nombreAnterior)){
                        t.setNombre(nuevoNombre);
                        break;
                    }
                }
                actualizarTramiteEnSucursales(nombreAnterior, nuevoNombre);
                Gson data = new Gson();
                Files.writeString(Paths.get("tramites.json"), data.toJson(ObjTramite));
                Files.writeString(Paths.get("sucursales.json"), data.toJson(ObjSucursales));
                refrescarTodosLosControladores();
            }
            else{
                Tramite nuevoTramite = new Tramite(nuevoNombre, true);
                ObjTramite.ListaTramites.add(nuevoTramite);
                Gson data = new Gson();
                Files.writeString(Paths.get("tramites.json"), data.toJson(ObjTramite));
            }
            String mensaje = tramiteEnEdicion ? "El tramite se actualizo correctamente." : "El tramite se guardo correctamente.";
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), mensaje);
            ((Stage)btnAgregar.getScene().getWindow()).close();
        }catch (IOException e){
            e.printStackTrace();
            new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(), "Error al guardar: "+ e.getMessage());
        }
    }
    
    // Metodo que refresca las vistas que dependen de la lista de tramites.
    private void refrescarTodosLosControladores(){
        try{
            AdministradorTramitesController adminController = (AdministradorTramitesController) AppContext.getInstance().get("AdministradorTramitesController");
            if(adminController!= null){
                adminController.recargarTramites();
            } 
            KioscoController kioscoController = (KioscoController) AppContext.getInstance().get("KioscoController");
            if(kioscoController != null){
                kioscoController.recargarTramites();
            }
        }catch(Exception e){
            e.printStackTrace();
        }
    }
    
    // Metodo que actualiza el nombre del tramite en todas las estaciones.
    private void actualizarTramiteEnSucursales(String nombreAnterior, String nombreNuevo){
        if(ObjSucursales == null || ObjSucursales.ListaSucursales == null){
            return;
        }
        for(Sucursal sucursal : ObjSucursales.ListaSucursales){
            if(sucursal.getEstaciones() != null){
                for(Estacion estacion : sucursal.getEstaciones()){
                    if(estacion.getTramites()!= null){
                        for(Tramite tramite : estacion.getTramites()){
                            if(tramite.getNombre().equals(nombreAnterior)){
                                tramite.setNombre(nombreNuevo);
                            }
                        }
                    }
                }
            }
        }
    }

    @FXML
    // Metodo que cierra la ventana de agregar o editar tramite.
    private void onActionBtnCancelarCrTr(ActionEvent event) {
        ((Stage)btnCancelarCrTr.getScene().getWindow()).close();

    }

}
    
