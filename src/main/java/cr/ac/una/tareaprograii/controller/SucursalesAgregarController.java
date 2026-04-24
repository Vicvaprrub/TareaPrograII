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
 * @author vicda
 */
public class SucursalesAgregarController extends Controller implements Initializable {

    @FXML
    private Button btnGuardar;
    @FXML
    private MFXTextField txfNombreSucursal;
    
    private ListaSucursales ObjSucursales;
    @FXML
    private MFXTextField txfCantidadEstaciones;
    @FXML
    private Button btnCancelar;
    @FXML
    private MFXTextField txfUbicacion;

    private boolean sucursalEnEdicion = false;
    private Sucursal sucursalEditando = null;
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @Override
    public void initialize() {
        cargarDatos();
        Sucursal sucursalAEditar = (Sucursal) AppContext.getInstance().get("SucursalAEditar");
        if(sucursalAEditar != null){
            sucursalEnEdicion= true;
            sucursalEditando = sucursalAEditar;
            txfNombreSucursal.setText(sucursalAEditar.getNombre());
            String ubicacion = sucursalAEditar.getUbicacion();
            txfUbicacion.setText(ubicacion != null ? ubicacion : "");
            txfCantidadEstaciones.setText(String.valueOf(sucursalAEditar.getEstaciones().size()));
            btnGuardar.setText("Guardar Cambios");
            AppContext.getInstance().set("SucursalAEditar", null);
        }
        else{
            txfNombreSucursal.clear();
            txfUbicacion.clear();
            txfCantidadEstaciones.clear();
            sucursalEnEdicion=false;
            btnGuardar.setText("Agregar Sucursal");
        }
    }
    
    // Metodo que carga las sucursales guardadas para agregar o editar.
    private void cargarDatos(){
        try {
            String content = Files.readString(Path.of("sucursales.json"));
            Gson data = new Gson();
            ObjSucursales = data.fromJson(content, ListaSucursales.class);
            if(ObjSucursales == null || ObjSucursales.ListaSucursales == null){
                ObjSucursales = new ListaSucursales();
                ObjSucursales.ListaSucursales = new ArrayList<>();
            }
        } catch (Exception e) {
        }
    }
    
    // Metodo que valida los datos antes de guardar la sucursal.
    private boolean validarCampos(){
        String nombre = txfNombreSucursal.getText().trim();
        String ubicacion = txfUbicacion.getText().trim();
        String cantidad = txfCantidadEstaciones.getText().trim();
        if(nombre.isEmpty()){
            new Mensaje().showModal(Alert.AlertType.WARNING, "", getStage(), "Por favor, ingresa un nombre para la sucursal");
            return false;
        }
        if(ubicacion.isEmpty()){
            new Mensaje().showModal(Alert.AlertType.WARNING, "", getStage(), "Por favor, ingresa una ubicacion");
            return false;
        }
        if(cantidad.isEmpty()){
            new Mensaje().showModal(Alert.AlertType.WARNING, "", getStage(), "Por favor, ingresa la cantidad de estaciones de la sucursal");
            return false;
        }
        try {
            int cantidadNum = Integer.parseInt(cantidad);
            if(cantidadNum <=0){
                new Mensaje().showModal(Alert.AlertType.WARNING, "", getStage(), "La cantidad de estaciones debe ser mayor a 0");
                return false;
            }
        } catch (NumberFormatException ex) {
            new Mensaje().showModal(Alert.AlertType.WARNING, "", getStage(), "La cantidad de estaciones debe ser un numero valido");
            return false;
        }
        return true;
    }

    @FXML
   // Metodo que guarda una sucursal nueva o actualiza la seleccionada.
   private void onActionBtnGuardar(ActionEvent event) {
       if(!validarCampos()){
           return;
       }
    try {
        if(sucursalEnEdicion){
            System.out.println("Editando sucursal: "+ sucursalEditando.getNombre());
            for(Sucursal s : ObjSucursales.ListaSucursales){
                if(s.getId() == sucursalEditando.getId()){
                    s.setNombre(txfNombreSucursal.getText().trim());
                    s.setUbicacion(txfUbicacion.getText().trim());
                    int cantidadActual = sucursalEditando.getEstaciones().size();
                    int cantidadNueva = Integer.parseInt(txfCantidadEstaciones.getText().trim());
                    if(cantidadNueva > cantidadActual){
                        for(int i =cantidadActual; i <cantidadNueva; i++){
                            Estacion nueva = new Estacion("Estacion" + (i+1), false, new ArrayList<>());
                            s.getEstaciones().add(nueva);
                        }
                    }
                    else if(cantidadNueva < cantidadActual){
                        while(s.getEstaciones().size() > cantidadNueva){
                            s.getEstaciones().remove(s.getEstaciones().size() -1);
                        }
                    }
                    break;
                }
            }
        }
        else{
            System.out.println("Agregando nueva sucursal");
            int cantidadEstaciones = Integer.parseInt(txfCantidadEstaciones.getText().trim());
            List<Estacion> estaciones = new ArrayList<>();
            for (int i = 0; i < cantidadEstaciones; i++) {
                Estacion estacion = new Estacion("Estacion" + (i + 1), false, new ArrayList<>());
                estaciones.add(estacion);
            }
            int nuevoId = 1;
            if (ObjSucursales != null && ObjSucursales.ListaSucursales != null && !ObjSucursales.ListaSucursales.isEmpty()) {
                for (Sucursal s : ObjSucursales.ListaSucursales) {
                    if (s.getId() >= nuevoId) {
                        nuevoId = s.getId() + 1;
                    }
                }
            }
            Sucursal nuevaSucursal = new Sucursal( txfNombreSucursal.getText(), estaciones, nuevoId, txfUbicacion.getText().trim());
            ObjSucursales.ListaSucursales.add(nuevaSucursal);
        }
        Gson data = new Gson();
        java.nio.file.Files.writeString(Paths.get("sucursales.json"), data.toJson(ObjSucursales));        
        AdministradorSucursalesController controller =
                (AdministradorSucursalesController) AppContext.getInstance().get("AdministradorSucursalesController");
        System.out.println("Controller encontrado: "+ (controller != null));
        if (controller != null) {
            controller.cargarSucursales();
            System.out.println("Tabla refrescada");
        }
        String mensaje = sucursalEnEdicion ? "La sucursal se actualizo correctamente." : "La sucursal se guardo correctamente.";
        new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), mensaje);
        ((Stage) btnGuardar.getScene().getWindow()).close();
    } catch (IOException e) {
        e.printStackTrace();
        new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(), "Error al guardar: " + e.getMessage());
    }
}

    @FXML
    // Metodo que cierra la ventana de sucursales sin guardar cambios.
    private void onActionBtnCancelar(ActionEvent event) {
        ((Stage)btnCancelar.getScene().getWindow()).close();

    }

    
}
