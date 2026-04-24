/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package cr.ac.una.tareaprograii.controller;

import com.google.gson.Gson;
import cr.ac.una.tareaprograii.model.ListaSucursales;
import cr.ac.una.tareaprograii.model.ParametrosEmpresa;
import cr.ac.una.tareaprograii.model.Sucursal;
import cr.ac.una.tareaprograii.util.FlowController;
import cr.ac.una.tareaprograii.util.Formato;
import cr.ac.una.tareaprograii.util.Mensaje;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author User
 */
public class AdministradorParametrosController extends Controller implements Initializable {

    @FXML
    private MFXTextField txfNombreEmpresa;
    @FXML
    private MFXButton btnGuardarNombre;
    private ParametrosEmpresa ObjParametro;
    private String rutaLogoSeleccionado;
    @FXML
    private TextArea taFunciones;
    @FXML
    private MFXTextField txfTextoCinta;
    @FXML
    private HBox logoContainerPanel;
    @FXML
    private ImageView imgLogo;
    @FXML
    private MFXButton btnSeleccionarLogo;
   
    @FXML
    private MFXButton btnCancelar;
    @FXML
    private MFXPasswordField pswPin;
    @FXML
    private MFXTextField txfSucursalActual;
    @FXML
    private MFXTextField txfEstacionActual;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarParametros();
        //Formatos
        taFunciones.setTextFormatter(new TextFormatter<>(change -> {
            if (change.getControlNewText().matches("[a-zA-Z0-9.,\\s]*") && change.getControlNewText().length() <= 150) {
                return change;
            }
            return null;
        }));
        //Validaciones
        pswPin.delegateSetTextFormatter(Formato.getInstance().maxLengthFormat(6));
    }    

    private void cargarParametros(){
        try {
            String content = Files.readString(Path.of("parametros.json"));
            Gson data = new Gson();
            ObjParametro = data.fromJson(content,ParametrosEmpresa.class);
            
            if(ObjParametro != null){
            txfNombreEmpresa.setText(ObjParametro.getNombre() != null ? ObjParametro.getNombre() : "");
            taFunciones.setText(ObjParametro.getFunciones() != null ? ObjParametro.getFunciones() : "");
            txfTextoCinta.setText(ObjParametro.getTextoCintaProyeccion() != null ? ObjParametro.getTextoCintaProyeccion() : "");
            pswPin.setText(ObjParametro.getPinAdministrador() != null ? ObjParametro.getPinAdministrador() : "");
            txfSucursalActual.setText(ObjParametro.getSucursalActual() != null ? ObjParametro.getSucursalActual() : "");
            txfEstacionActual.setText(ObjParametro.getEstacionActual() != null ? ObjParametro.getEstacionActual() : "");
            rutaLogoSeleccionado = ObjParametro.getRutaLogo();
            if(rutaLogoSeleccionado != null && !rutaLogoSeleccionado.isEmpty()){
                File archivoLogo = new File(rutaLogoSeleccionado);
                if(archivoLogo.exists()){
                    imgLogo.setImage(new Image(archivoLogo.toURI().toString()));
                }
            }

            }
            
        } catch (Exception e) {
            ObjParametro = new ParametrosEmpresa("","","","");
            e.printStackTrace();
        }
    }
    
    @FXML
    // Metodo que valida y guarda los parametros de la empresa.
    private void onActionGuardarNombre(ActionEvent event) {
        if(txfNombreEmpresa.getText().isEmpty()){
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "El nombre de la empresa es obligatorio.");
            return;
        }
        if(taFunciones.getText().isEmpty()){
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "Las principales funciones son obligatorias.");
            return;
        }
        if(rutaLogoSeleccionado == null || rutaLogoSeleccionado.isEmpty()){
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "Debe seleccionar un logo.");
            return;
        }
        String pin = pswPin.getText().trim();
        if(pin.isEmpty()){
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "El PIN de administrador es obligatorio.");
            return;
        }
        if(!pin.matches("^[0-9]+$")){
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "El PIN debe contener solo digitos.");
            return;
        }
        if(pin.length()>6){
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "El PIN no puede exceder los 6 digitos.");
            return;
        }
        String sucursalActual = txfSucursalActual.getText() != null ? txfSucursalActual.getText().trim() : "";
        String estacionActual = txfEstacionActual.getText() != null ? txfEstacionActual.getText().trim() : "";
        
        // Validar sucursalActual
        if(sucursalActual.isEmpty()){
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "La sucursal actual es obligatoria.");
            return;
        }
        
        try {
            // Cargar sucursales desde archivo
            String contentSuc = Files.readString(Path.of("sucursales.json"));
            Gson gson = new Gson();
            ListaSucursales listaSucursales = gson.fromJson(contentSuc, ListaSucursales.class);
            
            // Validar que la sucursal existe
            Sucursal sucurseleccionada = null;
            if(listaSucursales != null && listaSucursales.ListaSucursales != null){
                for(Sucursal suc : listaSucursales.ListaSucursales){
                    if(suc.getNombre().equals(sucursalActual)){
                        sucurseleccionada = suc;
                        break;
                    }
                }
            }
            
            if(sucurseleccionada == null){
                new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "La sucursal '" + sucursalActual + "' no existe en el sistema.");
                return;
            }
            
            // Validar estacionActual
            if(estacionActual.isEmpty()){
                new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "La estación actual es obligatoria.");
                return;
            }
            
            // Validar que la estación existe en la sucursal
            boolean estacionExiste = false;
            if(sucurseleccionada.getEstaciones() != null){
                for(int i = 0; i < sucurseleccionada.getEstaciones().size(); i++){
                    if(sucurseleccionada.getEstaciones().get(i).getNombre().equals(estacionActual)){
                        estacionExiste = true;
                        break;
                    }
                }
            }
            
            if(!estacionExiste){
                new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), 
                    "La estación '" + estacionActual + "' no existe en la sucursal '" + sucursalActual + "'.");
                return;
            }
            
            // Si todas las validaciones pasaron, proceder a guardar
            ObjParametro.setNombre(txfNombreEmpresa.getText());
            ObjParametro.setFunciones(taFunciones.getText());
            ObjParametro.setTextoCintaProyeccion(txfTextoCinta.getText() != null ? txfTextoCinta.getText().trim() : "");
            ObjParametro.setRutaLogo(rutaLogoSeleccionado);
            ObjParametro.setPinAdministrador(pin);
            ObjParametro.setSucursalActual(sucursalActual);
            ObjParametro.setEstacionActual(estacionActual);
            
            Gson data = new Gson();
            Files.writeString(Paths.get("parametros.json"), data.toJson(ObjParametro));
            new Mensaje().showModal(Alert.AlertType.INFORMATION, "Éxito", getStage(), "Los parametros se guardaron correctamente.");
        } catch (Exception e) {
            new Mensaje().showModal(Alert.AlertType.ERROR, "Error", getStage(), "Error al guardar los parametros.");
            e.printStackTrace();
        }
    }
    
    public void initialize(){
        
    }

    @FXML
    // Metodo que permite seleccionar y guardar el logo de la empresa.
    private void onActionSeleccionarLogo(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecccionar Logo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imagenes", "*.png", "*.jpg", "*.gif", "*.bmp")
        );
        
        File archivo = fileChooser.showOpenDialog(getStage());
        
        if(archivo != null){
            try {
                File carpeta = new File("fotos");
                if(!carpeta.exists()){
                    carpeta.mkdirs();
                }
                String nombreArchivo ="logo_" + System.currentTimeMillis() + ".png";
                File destino = new File(carpeta, nombreArchivo);
                
                Files.copy(archivo.toPath(), destino.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                
                rutaLogoSeleccionado = "fotos/" + nombreArchivo;
                new Mensaje().showModal(Alert.AlertType.INFORMATION, "", getStage(), "Logo seleccionado correctamente.");
                imgLogo.setImage(new Image(destino.toURI().toString()));
            } catch (Exception e) {
                new Mensaje().showModal(Alert.AlertType.ERROR, "", getStage(), "Error al seleccionar el logo.");
                e.printStackTrace();
            }
        }
    }

    @FXML
    // Metodo que cierra la ventana de parametros sin guardar cambios nuevos.
    private void onActionBtnCancelar(ActionEvent event) {
        ((Stage)btnCancelar.getScene().getWindow()).close();
    }
}
